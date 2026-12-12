package app;

import controller.AuthController;
import controller.FrontController;
import controller.KhsController;
import controller.NilaiController;
import core.Role;
import core.Session;
import java.util.Scanner;
import model.User;
import repository.Database;
import service.AuthService;
import service.ExportService;
import service.KhsService;
import service.NilaiService;
import view.ConsoleView;

public class Main {
    public static void main(String[] args) {
        Database database = Database.buatDataDummy();
        Scanner scanner = new Scanner(System.in);
        ConsoleView view = new ConsoleView(scanner);
        Session session = new Session();

        AuthService authService = new AuthService(database);
        NilaiService nilaiService = new NilaiService(database);
        KhsService khsService = new KhsService(database);
        ExportService exportService = new ExportService();

        AuthController authController = new AuthController(authService, session, view);
        NilaiController nilaiController = new NilaiController(
                session, database, nilaiService, view);
        KhsController khsController = new KhsController(
                session, database, khsService, exportService, view);
        FrontController frontController = new FrontController(
                session, view, nilaiController, khsController);

        view.showAkunDummy(database.findAllUsers());
        while (authController.login()) {
            while (session.isLoggedIn()) {
                Role role = session.getActiveRole();
                tampilkanProfil(role, session, database, view);
                if (role == Role.DOSEN) {
                    int pilihan = view.menuDosen();
                    if (pilihan == 0) {
                        authController.kembaliKePilihanPeranAtauLogout();
                    } else if (pilihan == 1) {
                        frontController.handle(FrontController.Menu.BUKA_KHS);
                    } else if (pilihan == 2) {
                        frontController.handle(FrontController.Menu.MATKUL_DOSEN);
                    }
                } else if (role == Role.BPAP) {
                    int pilihan = view.menuBpap();
                    if (pilihan == 0) {
                        authController.logout();
                    } else if (pilihan == 1) {
                        frontController.handle(FrontController.Menu.PUBLISH_NILAI);
                    }
                } else {
                    int pilihan = view.menuKhsUtama(role);
                    if (pilihan == 0) {
                        authController.kembaliKePilihanPeranAtauLogout();
                    } else if (pilihan == 1) {
                        frontController.handle(FrontController.Menu.BUKA_KHS);
                    }
                }
            }
        }
        scanner.close();
    }

    private static void tampilkanProfil(
            Role role, Session session, Database database, ConsoleView view) {
        if (role == Role.BPAP) {
            return;
        }

        User user = switch (role) {
            case DOSEN, KAPRODI, DEKAN -> database.findDosenByNidn(session.getUserId())
                    .orElseThrow(() ->
                            new IllegalStateException("Data dosen tidak ditemukan."));
            case MAHASISWA -> database.findMahasiswaByNim(session.getUserId())
                    .orElseThrow(() ->
                            new IllegalStateException("Data mahasiswa tidak ditemukan."));
            case BPAP -> throw new IllegalStateException("Profil BPAP tidak ditampilkan.");
        };
        view.tampilProfil(user);
    }
}
