package view;

import java.util.Scanner;

public class MainView {
    private final Scanner scanner;

    public MainView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showMenu() {
        System.out.println("\n=== MAIN MENU ===");
        System.out.println("1. Login");
        System.out.println("2. Exit Program");
        System.out.print("Pilih: ");
    }

    public String readChoice() {
        return scanner.nextLine().trim();
    }

    public void showInvalidChoice() {
        System.out.println("Pilihan tidak valid.");
    }

    public void showExitMessage() {
        System.out.println("Program selesai.");
    }
}
