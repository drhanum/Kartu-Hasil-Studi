package controller;

import model.Dosen;
import model.Krs;
import repository.KhsRepository;
import view.DosenView;

import java.util.ArrayList;
import java.util.List;

public class DosenController {
    private final KhsRepository repository;
    private final DosenView view;

    public DosenController(KhsRepository repository, DosenView view) {
        this.repository = repository;
        this.view = view;
    }

    public void run(Dosen dosen) {
        while (true) {
            view.showMenu(dosen.getNama());
            switch (view.readChoice()) {
                case "1" -> showGrades(dosen);
                case "2" -> inputGrades(dosen);
                case "3" -> {
                    view.showLogoutMessage();
                    return;
                }
                default -> view.showInvalidChoice();
            }
        }
    }

    private void showGrades(Dosen dosen) {
        List<String> courses = dosen.getListMatkulDiampu();
        for (String kodeMatkul : courses) {
            view.showCourseGrades(kodeMatkul, repository.getNamaMatkul(kodeMatkul),
                    repository.isMatkulPublished(kodeMatkul),
                    repository.getKrsByMatkul(kodeMatkul), repository::getNamaMahasiswa);
        }
    }

    private void inputGrades(Dosen dosen) {
        List<String> courses = dosen.getListMatkulDiampu();
        while (true) {
            List<String> courseNames = new ArrayList<>();
            List<Boolean> published = new ArrayList<>();
            for (String kode : courses) {
                courseNames.add(repository.getNamaMatkul(kode));
                published.add(repository.isMatkulPublished(kode));
            }
            view.showCourseOptions(courseNames, published);
            String input = view.readChoice();
            if (input.equalsIgnoreCase("x")) return;

            int courseIndex = parseIndex(input, courses.size());
            if (courseIndex < 0) {
                view.showInvalidChoice();
                continue;
            }

            String kodeMatkul = courses.get(courseIndex);
            List<Krs> participants = repository.getKrsByMatkul(kodeMatkul);
            while (true) {
                List<String> studentNames = new ArrayList<>();
                for (Krs krs : participants) {
                    studentNames.add(repository.getNamaMahasiswa(krs.getNim())
                            + " [" + krs.getNim() + "] - " + krs.getPeriode());
                }
                view.showStudentOptions(repository.getNamaMatkul(kodeMatkul), studentNames);
                input = view.readChoice();
                if (input.equalsIgnoreCase("x")) break;
                if (input.equals("0")) {
                    inputGradesForQueue(participants);
                    continue;
                }

                int studentIndex = parseIndex(input, participants.size());
                if (studentIndex < 0) {
                    view.showInvalidChoice();
                    continue;
                }

                Krs krs = participants.get(studentIndex);
                view.showStudentAndCourse(repository.getNamaMahasiswa(krs.getNim()), krs);
                double tugas = view.readScore("1. Tugas");
                double uts = view.readScore("2. UTS  ");
                double uas = view.readScore("3. UAS  ");
                repository.updateNilai(krs, tugas, uts, uas);
                view.showSavedMessage();
            }
        }
    }

    private void inputGradesForQueue(List<Krs> participants) {
        view.showQueueModeStarted(participants.size());
        for (Krs krs : participants) {
            view.showStudentAndCourse(repository.getNamaMahasiswa(krs.getNim()), krs);
            double tugas = view.readScore("1. Tugas");
            double uts = view.readScore("2. UTS  ");
            double uas = view.readScore("3. UAS  ");
            repository.updateNilai(krs, tugas, uts, uas);
            view.showSavedMessage();
        }
        view.showQueueModeCompleted();
    }

    private int parseIndex(String input, int size) {
        try {
            int index = Integer.parseInt(input);
            return index >= 1 && index <= size ? index - 1 : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
