package view;

import model.Krs;

import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

public class DosenView {
    private final Scanner scanner;

    public DosenView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showMenu(String nama) {
        System.out.println("\n=== MENU DOSEN (" + nama + ") ===");
        System.out.println("1. View Nilai");
        System.out.println("2. Input Nilai");
        System.out.println("3. Logout");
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

    public void showCourseGrades(String kodeMatkul, String namaMatkul, boolean published, List<Krs> daftar,
                                 Function<String, String> names) {
        System.out.println("\n[" + kodeMatkul + "] " + namaMatkul);
        System.out.println("Status publikasi: " + (published ? "Published" : "Unpublished"));
        System.out.printf("%-20s %-9s %7s %7s %7s %7s %-5s%n",
                "Nama", "NIM", "Tugas", "UTS", "UAS", "Total", "Grade");
        for (Krs krs : daftar) {
            String nama = names.apply(krs.getNim());
            if (krs.isSudahDinilai()) {
                System.out.printf("%-20s %-9s %7.1f %7.1f %7.1f %7.2f %-5s%n", nama, krs.getNim(),
                        krs.getNilaiTugas(), krs.getNilaiUts(), krs.getNilaiUas(),
                        krs.getNilaiAkhir(), krs.getGrade());
            } else {
                System.out.printf("%-20s %-9s %7s %7s %7s %7s %-5s%n", nama, krs.getNim(),
                        "-", "-", "-", "-", "-");
            }
        }
    }

    public void showCourseOptions(List<String> courses, List<Boolean> published) {
        System.out.println("\nPilih mata kuliah:");
        for (int i = 0; i < courses.size(); i++) {
            System.out.println((i + 1) + ". " + courses.get(i) + " - "
                    + (published.get(i) ? "Published" : "Unpublished"));
        }
        System.out.println("x. Keluar");
        System.out.print("Pilih: ");
    }

    public void showStudentOptions(String courseName, List<String> students) {
        System.out.println("\nPilih mahasiswa (" + courseName + "):");
        for (int i = 0; i < students.size(); i++) {
            System.out.println((i + 1) + ". " + students.get(i));
        }
        System.out.println("0. Mode antrean (input nilai semua mahasiswa)");
        System.out.println("x. Keluar");
        System.out.print("Pilih: ");
    }

    public void showQueueModeStarted(int studentCount) {
        System.out.println("\nMode antrean dimulai untuk " + studentCount + " mahasiswa.");
    }

    public void showQueueModeCompleted() {
        System.out.println("Mode antrean selesai.");
    }

    public void showStudentAndCourse(String nama, Krs krs) {
        System.out.println("\nNama MS    : " + nama);
        System.out.println("NIM MS     : " + krs.getNim());
        System.out.println("Mata kuliah: " + krs.getNamaMatkul());
    }

    public double readScore(String label) {
        while (true) {
            System.out.print(label + " (0-100): ");
            try {
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (Double.isFinite(value) && value >= 0 && value <= 100) return value;
            } catch (NumberFormatException ignored) {
                // Invalid input is reported below.
            }
            System.out.println("Nilai harus angka 0-100.");
        }
    }

    public void showSavedMessage() {
        System.out.println("Nilai tersimpan.");
    }

}
