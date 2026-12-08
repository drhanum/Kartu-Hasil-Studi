package controller;

import model.Dosen;
import model.Mahasiswa;
import model.Pengguna;
import repository.KhsRepository;
import view.LoginView;
import view.MainView;

public class MainController {
    private final KhsRepository repository;
    private final MainView mainView;
    private final LoginView loginView;
    private final DosenController dosenController;
    private final MahasiswaController mahasiswaController;

    public MainController(KhsRepository repository, MainView mainView, LoginView loginView,
                          DosenController dosenController, MahasiswaController mahasiswaController) {
        this.repository = repository;
        this.mainView = mainView;
        this.loginView = loginView;
        this.dosenController = dosenController;
        this.mahasiswaController = mahasiswaController;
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
            }
        }
    }

    private Pengguna login() {
        while (true) {
            String username = loginView.readUsername();
            String password = loginView.readPassword();
            Pengguna pengguna = repository.login(username, password);
            if (pengguna != null) return pengguna;
            loginView.showInvalidCredentials();
        }
    }
}
