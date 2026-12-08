package view;

import model.Krs;
import model.Mahasiswa;

import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

public class DekanView {
    private final Scanner scanner;

    public DekanView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showFakultasOptions(String nama, List<String> fakultasList) {
        System.out.println("\n=== MENU DEKAN (" + nama + ") ===");
        System.out.println("Pilih fakultas:");
        for (int i = 0; i < fakultasList.size(); i++) {
            System.out.println((i + 1) + ". " + fakultasList.get(i));
        }
        System.out.println("x. Logout");
        System.out.print("Pilih: ");
    }

    public void showProdiOptions(String fakultas, List<String> prodiList) {
        System.out.println("\nPilih prodi (" + fakultas + "):");
        for (int i = 0; i < prodiList.size(); i++) {
            System.out.println((i + 1) + ". " + prodiList.get(i));
        }
        System.out.println("x. Kembali");
        System.out.print("Pilih: ");
    }

    public void showMahasiswaOptions(String fakultas, String prodi, List<Mahasiswa> mahasiswaList) {
        System.out.println("\nPilih mahasiswa (" + fakultas + " - " + prodi + "):");
        for (int i = 0; i < mahasiswaList.size(); i++) {
            Mahasiswa mahasiswa = mahasiswaList.get(i);
            System.out.println((i + 1) + ". " + mahasiswa.getNama() + " [" + mahasiswa.getNim() + "]");
        }
        System.out.println("x. Kembali");
        System.out.print("Pilih: ");
    }

    public void showScorecard(Mahasiswa mahasiswa, List<Krs> daftarKrs,
                              Function<String, String> courseNames,
                              Function<String, Boolean> publicationStatus) {
        System.out.println("\n========== KARTU HASIL STUDI INTERNAL ==========");
        System.out.println("Nama     : " + mahasiswa.getNama());
        System.out.println("NIM      : " + mahasiswa.getNim());
        System.out.println("Prodi    : " + mahasiswa.getProdi());
        System.out.println("Fakultas : " + mahasiswa.getFakultas());
        if (daftarKrs.isEmpty()) {
            System.out.println("Belum ada data KRS untuk mahasiswa ini.");
            return;
        }

        for (Krs krs : daftarKrs) {
            System.out.printf("%nPeriode: %s | [%s] %s | SKS: %d%n",
                    krs.getPeriode(), krs.getKodeMatkul(), courseNames.apply(krs.getKodeMatkul()), krs.getSks());
            System.out.println("Status publikasi: "
                    + (publicationStatus.apply(krs.getKodeMatkul()) ? "Published" : "Unpublished"));
            if (krs.isSudahDinilai()) {
                System.out.printf("Tugas: %.1f | UTS: %.1f | UAS: %.1f | Total: %.2f | Grade: %s%n",
                        krs.getNilaiTugas(), krs.getNilaiUts(), krs.getNilaiUas(),
                        krs.getNilaiAkhir(), krs.getGrade());
            } else {
                System.out.println("Tugas: - | UTS: - | UAS: - | Total: - | Grade: -");
            }
        }
    }

    public String readChoice() {
        return scanner.nextLine().trim();
    }

    public void showInvalidChoice() {
        System.out.println("Pilihan tidak valid.");
    }

    public void showLogoutMessage() {
        System.out.println("Logout berhasil.");
    }
}
