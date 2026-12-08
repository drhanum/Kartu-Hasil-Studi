package view;

import java.util.Scanner;

public class LoginView {
    private final Scanner scanner;

    public LoginView(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readUsername() {
        System.out.println("\n--- LOGIN ---");
        System.out.print("Username : ");
        return scanner.nextLine().trim();
    }

    public String readPassword() {
        System.out.print("Password : ");
        return scanner.nextLine().trim();
    }

    public void showInvalidCredentials() {
        System.out.println("Username atau password salah!");
    }
}
