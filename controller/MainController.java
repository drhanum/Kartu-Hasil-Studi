package controller;

import model.Dosen;
import model.Mahasiswa;
import model.Pengguna;
import model.Bpap;
import model.Dekan;
import service.AuthService;
import view.LoginView;
import view.MainView;

public class MainController {
    private final AuthService authService;
    private final MainView mainView;
    private final LoginView loginView;
    private final DosenController dosenController;
    private final MahasiswaController mahasiswaController;
    private final BpapController bpapController;
    private final DekanController dekanController;

    public MainController(AuthService authService, MainView mainView, LoginView loginView,
                          DosenController dosenController, MahasiswaController mahasiswaController,
                          BpapController bpapController, DekanController dekanController) {
        this.authService = authService;
        this.mainView = mainView;
        this.loginView = loginView;
        this.dosenController = dosenController;
        this.mahasiswaController = mahasiswaController;
        this.bpapController = bpapController;
        this.dekanController = dekanController;
    }

    public void run() {
        while (true) {
            mainView.showMenu();
            String pilihan = mainView.readChoice();
            if (pilihan.equals("2")) {
                mainView.showExitMessage();
                return;
            }
            if (!pilihan.equals("1")) {
                mainView.showInvalidChoice();
                continue;
            }

            Pengguna pengguna = login();
            if (pengguna instanceof Dosen dosen) {
                dosenController.run(dosen);
            } else if (pengguna instanceof Mahasiswa mahasiswa) {
                mahasiswaController.run(mahasiswa);
            } else if (pengguna instanceof Bpap bpap) {
                bpapController.run(bpap);
            } else if (pengguna instanceof Dekan dekan) {
                dekanController.run(dekan);
            }
        }
    }

    private Pengguna login() {
        while (true) {
            String username = loginView.readUsername();
            String password = loginView.readPassword();
            Pengguna pengguna = authService.authenticate(username, password);
            if (pengguna != null) return pengguna;
            loginView.showInvalidCredentials();
        }
    }
}
