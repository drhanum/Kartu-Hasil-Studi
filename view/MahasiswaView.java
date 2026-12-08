package view;

import model.Krs;
import model.Mahasiswa;

import java.util.List;
import java.util.Scanner;

public class MahasiswaView {
    private final Scanner scanner;

    public MahasiswaView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showMenu(String nama) {
        System.out.println("\n=== MENU MAHASISWA (" + nama + ") ===");
        System.out.println("1. Req KHS");
        System.out.println("2. Logout");
        System.out.print("Pilih: ");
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

    public void showPeriodOptions(List<String> periods) {
        System.out.println("\nPilih periode:");
        for (int i = 0; i < periods.size(); i++) {
            System.out.println((i + 1) + ". " + periods.get(i));
        }
        System.out.println("x. Keluar");
        System.out.print("Pilih: ");
    }

    public void showKhs(Mahasiswa mahasiswa, String periode, List<Krs> daftar,
                        int jumlahSks, int sksTernilai, double ips) {
        System.out.println("\n========== KARTU HASIL STUDI ==========");
        System.out.println("Nama    : " + mahasiswa.getNama());
        System.out.println("NIM     : " + mahasiswa.getNim());
        System.out.println("Periode : " + periode);
        System.out.println("---------------------------------------");
        System.out.printf("%-32s %-6s %3s %7s %6s %5s%n", "Mata Kuliah", "Kode", "SKS", "N.Mutu", "Bobot", "Grade");

        for (Krs krs : daftar) {
            if (krs.isSudahDinilai()) {
                System.out.printf("%-32s %-6s %3d %7.2f %6.2f %5s%n", krs.getNamaMatkul(), krs.getKodeMatkul(),
                        krs.getSks(), krs.getNilaiMutu(), krs.getBobot(), krs.getGrade());
            } else {
                System.out.printf("%-32s %-6s %3d %7s %6s %5s%n", krs.getNamaMatkul(), krs.getKodeMatkul(),
                        krs.getSks(), "-", "-", "-");
            }
        }

        System.out.println("---------------------------------------");
        System.out.println("Jumlah SKS : " + jumlahSks);
        System.out.printf("IPS        : %.2f%n", ips);
        if (sksTernilai < jumlahSks) {
            System.out.println("(IPS hanya dihitung dari matkul yang sudah dinilai)");
        }
    }
}
