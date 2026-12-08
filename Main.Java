import controller.MainController;
import controller.DosenController;
import controller.MahasiswaController;
import controller.BpapController;
import controller.DekanController;
import repository.KhsRepository;
import service.AuthService;
import view.DosenView;
import view.LoginView;
import view.MainView;
import view.MahasiswaView;
import view.BpapView;
import view.DekanView;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        KhsRepository repository = new KhsRepository();

        MainController controller = new MainController(
                new AuthService(repository),
                new MainView(scanner),
                new LoginView(scanner),
                new DosenController(repository, new DosenView(scanner)),
                new MahasiswaController(repository, new MahasiswaView(scanner)),
                new BpapController(repository, new BpapView(scanner)),
                new DekanController(repository, new DekanView(scanner))
        );
        controller.run();
    }
}
