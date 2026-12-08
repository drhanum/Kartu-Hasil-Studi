package controller;

import model.Krs;
import model.Mahasiswa;
import repository.KhsRepository;
import view.MahasiswaView;

import java.util.List;

public class MahasiswaController {
    private final KhsRepository repository;
    private final MahasiswaView view;

    public MahasiswaController(KhsRepository repository, MahasiswaView view) {
        this.repository = repository;
        this.view = view;
    }

    public void run(Mahasiswa mahasiswa) {
        while (true) {
            view.showMenu(mahasiswa.getNama());
            switch (view.readChoice()) {
                case "1" -> requestKhs(mahasiswa);
                case "2" -> {
                    view.showLogoutMessage();
                    return;
                }
                default -> view.showInvalidChoice();
            }
        }
    }

    private void requestKhs(Mahasiswa mahasiswa) {
        List<String> periods = repository.getDaftarPeriode(mahasiswa.getNim());
        while (true) {
            view.showPeriodOptions(periods);
            String input = view.readChoice();
            if (input.equalsIgnoreCase("x")) return;

            int index = parseIndex(input, periods.size());
            if (index < 0) {
                view.showInvalidChoice();
                continue;
            }

            String periode = periods.get(index);
            List<Krs> daftar = repository.getKrsByPeriode(mahasiswa.getNim(), periode);
            int jumlahSks = 0;
            int sksTernilai = 0;
            double totalMutu = 0;
            for (Krs krs : daftar) {
                jumlahSks += krs.getSks();
                if (krs.isSudahDinilai()) {
                    sksTernilai += krs.getSks();
                    totalMutu += krs.getBobot();
                }
            }
            double ips = sksTernilai == 0 ? 0 : totalMutu / sksTernilai;
            view.showKhs(mahasiswa, periode, daftar, jumlahSks, sksTernilai, ips);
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
