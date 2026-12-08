package controller;

import model.Dekan;
import model.Krs;
import model.Mahasiswa;
import repository.KhsRepository;
import view.DekanView;

import java.util.List;

public class DekanController {
    private final KhsRepository repository;
    private final DekanView view;

    public DekanController(KhsRepository repository, DekanView view) {
        this.repository = repository;
        this.view = view;
    }

    public void run(Dekan dekan) {
        List<String> fakultasList = repository.getDaftarFakultasForDekan(dekan);
        while (true) {
            view.showFakultasOptions(dekan.getNama(), fakultasList);
            String input = view.readChoice();
            if (input.equalsIgnoreCase("x")) {
                view.showLogoutMessage();
                return;
            }

            int fakultasIndex = parseIndex(input, fakultasList.size());
            if (fakultasIndex < 0) {
                view.showInvalidChoice();
                continue;
            }
            selectProdi(fakultasList.get(fakultasIndex));
        }
    }

    private void selectProdi(String fakultas) {
        List<String> prodiList = repository.getDaftarProdi(fakultas);
        while (true) {
            view.showProdiOptions(fakultas, prodiList);
            String input = view.readChoice();
            if (input.equalsIgnoreCase("x")) return;

            int prodiIndex = parseIndex(input, prodiList.size());
            if (prodiIndex < 0) {
                view.showInvalidChoice();
                continue;
            }
            selectMahasiswa(fakultas, prodiList.get(prodiIndex));
        }
    }

    private void selectMahasiswa(String fakultas, String prodi) {
        List<Mahasiswa> mahasiswaList = repository.getMahasiswaByFakultasAndProdi(fakultas, prodi);
        while (true) {
            view.showMahasiswaOptions(fakultas, prodi, mahasiswaList);
            String input = view.readChoice();
            if (input.equalsIgnoreCase("x")) return;

            int mahasiswaIndex = parseIndex(input, mahasiswaList.size());
            if (mahasiswaIndex < 0) {
                view.showInvalidChoice();
                continue;
            }

            Mahasiswa mahasiswa = mahasiswaList.get(mahasiswaIndex);
            List<Krs> daftarKrs = repository.getKrsByMahasiswa(mahasiswa.getNim());
            view.showScorecard(mahasiswa, daftarKrs, repository::getNamaMatkul, repository::isMatkulPublished);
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
