package controller;

import model.Bpap;
import repository.KhsRepository;
import view.BpapView;

import java.util.ArrayList;
import java.util.List;

public class BpapController {
    private final KhsRepository repository;
    private final BpapView view;

    public BpapController(KhsRepository repository, BpapView view) {
        this.repository = repository;
        this.view = view;
    }

    public void run(Bpap bpap) {
        List<String> courses = repository.getDaftarMatkul();
        while (true) {
            List<String> names = new ArrayList<>();
            List<Boolean> published = new ArrayList<>();
            for (String course : courses) {
                names.add(repository.getNamaMatkul(course));
                published.add(repository.isMatkulPublished(course));
            }
            view.showCourseOptions(bpap.getNama(), courses, names, published);
            String input = view.readChoice();
            if (input.equalsIgnoreCase("x")) {
                view.showLogoutMessage();
                return;
            }

            int index = parseIndex(input, courses.size());
            if (index < 0) {
                view.showInvalidChoice();
                continue;
            }
            publishCourse(courses.get(index));
        }
    }

    private void publishCourse(String kodeMatkul) {
        view.showCourseScores(kodeMatkul, repository.getNamaMatkul(kodeMatkul),
                repository.isMatkulPublished(kodeMatkul), repository.getKrsByMatkul(kodeMatkul),
                repository::getNamaMahasiswa);
        while (true) {
            boolean alreadyPublished = repository.isMatkulPublished(kodeMatkul);
            view.showPublishPrompt(kodeMatkul, repository.getNamaMatkul(kodeMatkul), alreadyPublished);
            String input = view.readChoice();
            if (input.equalsIgnoreCase("x")) return;
            if (!input.equals("1")) {
                view.showInvalidChoice();
                continue;
            }

            repository.publishMatkul(kodeMatkul);
            view.showPublishedMessage(kodeMatkul);
            return;
        }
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
