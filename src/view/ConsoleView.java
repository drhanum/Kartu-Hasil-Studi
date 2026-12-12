package view;

import core.Role;
import model.Khs;
import model.KhsItem;
import model.Mahasiswa;
import model.Nilai;
import model.User;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.Function;

public class ConsoleView {
    private final Scanner scanner;

    public ConsoleView(Scanner scanner) {
        this.scanner = scanner;
    }

    public <T> T pilih(String judul, List<T> data, Function<T, String> label) {
        if (data.isEmpty()) {
            showMessage("Tidak ada data untuk: " + judul);
            return null;
        }

        while (true) {
            System.out.println("\n" + judul + ":");
            for (int i = 0; i < data.size(); i++) {
                System.out.printf("%d. %s%n", i + 1, label.apply(data.get(i)));
            }
            System.out.println("0. Kembali");
            System.out.print("Pilih: ");
            String input = bacaBaris();
            if (input == null) {
                return null;
            }
            Integer pilihan = parseAngka(input);
            if (pilihan != null && pilihan == 0) {
                return null;
            }
            if (pilihan != null && pilihan >= 1 && pilihan <= data.size()) {
                return data.get(pilihan - 1);
            }
            showMessage("Input tidak valid");
        }
    }

    public int pilihMenu(String judul, String... opsi) {
        while (true) {
            System.out.println("\n" + judul + ":");
            for (int i = 0; i < opsi.length; i++) {
                System.out.printf("%d. %s%n", i + 1, opsi[i]);
            }
            System.out.println("0. Kembali");
            System.out.print("Pilih: ");
            String input = bacaBaris();
            if (input == null) {
                return 0;
            }
            Integer pilihan = parseAngka(input);
            if (pilihan != null && pilihan >= 0 && pilihan <= opsi.length) {
                return pilihan;
            }
            showMessage("Input tidak valid");
        }
    }

    public String[] inputLogin() {
        System.out.print("\nUsername (kosong untuk keluar): ");
        String usernameInput = bacaBaris();
        if (usernameInput == null) {
            return new String[]{"", ""};
        }
        String username = usernameInput.trim();
        if (username.isEmpty()) {
            return new String[]{"", ""};
        }
        System.out.print("Password: ");
        String password = bacaBaris();
        if (password == null) {
            password = "";
        }
        return new String[]{username, password};
    }

    public int pilihPeran(List<Role> roles) {
        while (true) {
            System.out.println("\nMasuk sebagai:");
            for (int i = 0; i < roles.size(); i++) {
                System.out.printf("%d. %s%n", i + 1, namaPeran(roles.get(i)));
            }
            System.out.println("0. Log out");
            System.out.print("Pilih: ");
            String input = bacaBaris();
            if (input == null) {
                return 0;
            }
            Integer pilihan = parseAngka(input);
            if (pilihan != null && pilihan >= 0 && pilihan <= roles.size()) {
                return pilihan;
            }
            showMessage("Input tidak valid");
        }
    }

    public void showAkunDummy(List<User> users) {
        System.out.println("Akun dummy (password semua: pass123):");
        for (User user : users) {
            System.out.printf("- %-12s %-10s (%s)%n",
                    user.username(), user.id(), user.tipeAkun());
        }
    }

    public void tampilProfil(User user) {
        System.out.println(user.deskripsiProfil());
    }

    public int menuDosen() {
        return pilihMenu("Menu Dosen",
                "Lihat KHS mahasiswa bimbingan",
                "Matakuliah");
    }

    public int menuNilai() {
        return pilihMenu("Menu Nilai",
                "Lihat nilai",
                "Input nilai",
                "Edit nilai");
    }

    public int menuKhs() {
        return pilihMenu("Menu KHS", "Download");
    }

    public int menuKhsUtama(Role role) {
        return pilihMenu("Menu " + namaPeran(role), "Lihat KHS");
    }

    public int menuBpap() {
        return pilihMenu("Menu BPAP", "Publish nilai");
    }

    public void tampilMahasiswa(Mahasiswa mahasiswa) {
        System.out.println(mahasiswa.deskripsiProfil());
    }

    public void tampilNilai(Nilai nilai) {
        if (nilai == null) {
            showMessage("Nilai belum diinput.");
            return;
        }
        System.out.printf("Tugas: %.2f | UTS: %.2f | UAS: %.2f | Akhir: %.2f | Huruf: %s%n",
                nilai.tugas(), nilai.uts(), nilai.uas(),
                nilai.nilaiAkhir(), nilai.huruf());
    }

    public void tampilNilaiLama(Nilai nilai) {
        System.out.println("Nilai lama:");
        tampilNilai(nilai);
    }

    public double[] inputTugasUtsUas() {
        return new double[]{
                inputNilai("Nilai tugas: "),
                inputNilai("Nilai UTS: "),
                inputNilai("Nilai UAS: ")
        };
    }

    public boolean konfirmasi(String pesan) {
        while (true) {
            System.out.print(pesan + " (y/n): ");
            String input = bacaBaris();
            if (input == null) {
                return false;
            }
            String jawaban = input.trim();
            if (jawaban.equalsIgnoreCase("y")) {
                return true;
            }
            if (jawaban.equalsIgnoreCase("n")) {
                return false;
            }
            showMessage("Input tidak valid, masukkan y atau n.");
        }
    }

    public void tampil(Khs khs) {
        System.out.println("KARTU HASIL STUDI (KHS)");
        System.out.println(khs.mahasiswa().nim() + " | " + khs.mahasiswa().nama());
        System.out.println("Periode: " + khs.periode().tahunAjaran()
                + " " + khs.periode().semester());
        System.out.println("MATKUL | SKS | TUGAS | UTS | UAS | AKHIR | HURUF | BOBOT");
        for (KhsItem item : khs.items()) {
            System.out.printf(Locale.ROOT, "%s | %d | %.2f | %.2f | %.2f | %.2f | %s | %.1f%n",
                    item.kelas().namaMatkul(),
                    item.kelas().sks(),
                    item.nilai().tugas(),
                    item.nilai().uts(),
                    item.nilai().uas(),
                    item.nilai().nilaiAkhir(),
                    item.nilai().huruf(),
                    item.nilai().bobot());
        }
        System.out.printf(Locale.ROOT, "IPS: %.2f%n", khs.ips());
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    private double inputNilai(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = bacaBaris();
            if (input == null) {
                throw new IllegalStateException("Input berakhir.");
            }
            try {
                return Double.parseDouble(input.trim());
            } catch (NumberFormatException e) {
                showMessage("Input tidak valid, masukkan angka.");
            }
        }
    }

    private String bacaBaris() {
        try {
            return scanner.nextLine();
        } catch (java.util.NoSuchElementException e) {
            return null;
        }
    }

    private Integer parseAngka(String input) {
        try {
            return Integer.valueOf(input.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String namaPeran(Role role) {
        return switch (role) {
            case DOSEN -> "Dosen";
            case KAPRODI -> "Kaprodi (sesuai database)";
            case DEKAN -> "Dekan (sesuai database)";
            case MAHASISWA -> "Mahasiswa";
            case BPAP -> "BPAP";
        };
    }
}
