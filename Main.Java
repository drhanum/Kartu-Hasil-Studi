import controller.MainController;
import controller.DosenController;
import controller.MahasiswaController;
import repository.KhsRepository;
import view.DosenView;
import view.LoginView;
import view.MainView;
import view.MahasiswaView;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        KhsRepository repository = new KhsRepository();

        MainController controller = new MainController(
                repository,
                new MainView(scanner),
                new LoginView(scanner),
                new DosenController(repository, new DosenView(scanner)),
                new MahasiswaController(repository, new MahasiswaView(scanner))
        );
        controller.run();
    }
}
