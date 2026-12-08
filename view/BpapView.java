package view;

import model.Krs;

import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

public class BpapView {
    private final Scanner scanner;

    public BpapView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showCourseOptions(String nama, List<String> courses, List<String> names, List<Boolean> published) {
        System.out.println("\n=== MENU BPAP (" + nama + ") ===");
        System.out.println("\nPilih mata kuliah untuk publikasi nilai:");
        for (int i = 0; i < courses.size(); i++) {
            System.out.printf("%d. [%s] %s - %s%n", i + 1, courses.get(i), names.get(i),
                    published.get(i) ? "Published" : "Unpublished");
        }
        System.out.println("x. Logout");
        System.out.print("Pilih: ");
    }

    public String readChoice() {
        return scanner.nextLine().trim();
    }

    public void showCourseScores(String kodeMatkul, String namaMatkul, boolean published, List<Krs> daftar,
                                 Function<String, String> names) {
        System.out.printf("%nTabel nilai [%s] %s%n", kodeMatkul, namaMatkul);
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

    public void showPublishPrompt(String kodeMatkul, String namaMatkul, boolean alreadyPublished) {
        System.out.printf("%nMata kuliah: [%s] %s%n", kodeMatkul, namaMatkul);
        System.out.println("Status: " + (alreadyPublished ? "Published" : "Unpublished"));
        System.out.println("1. " + (alreadyPublished ? "Publish ulang nilai terbaru" : "Publish nilai"));
        System.out.println("x. Kembali");
        System.out.print("Pilih: ");
    }

    public void showInvalidChoice() {
        System.out.println("Pilihan tidak valid.");
    }

    public void showPublishedMessage(String kodeMatkul) {
        System.out.println("Nilai mata kuliah " + kodeMatkul + " berhasil dipublikasikan.");
    }

    public void showLogoutMessage() {
        System.out.println("Logout berhasil.");
    }
}
