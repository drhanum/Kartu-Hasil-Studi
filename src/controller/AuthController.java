package controller;

import core.Role;
import core.Session;
import model.User;
import service.AuthService;
import view.ConsoleView;

import java.util.List;

public class AuthController {
    private final AuthService authService;
    private final Session session;
    private final ConsoleView view;
    private User userAktif;

    public AuthController(AuthService authService, Session session, ConsoleView view) {
        this.authService = authService;
        this.session = session;
        this.view = view;
    }

    public boolean login() {
        while (true) {
            String[] kredensial = view.inputLogin();
            if (kredensial[0].isBlank()) {
                return false;
            }
            try {
                User user = authService.login(kredensial[0], kredensial[1]);
                List<Role> roles = authService.peranTersedia(user);
                if (roles.size() == 1) {
                    mulaiSesi(user, roles.get(0));
                    return true;
                }
                if (pilihPeran(user, roles)) {
                    return true;
                }
            } catch (IllegalArgumentException e) {
                view.showMessage(e.getMessage());
            }
        }
    }

    public void logout() {
        session.logout();
        userAktif = null;
    }

    public void kembaliKePilihanPeranAtauLogout() {
        if (userAktif == null) {
            logout();
            return;
        }
        List<Role> roles = authService.peranTersedia(userAktif);
        if (roles.size() > 1) {
            if (!pilihPeran(userAktif, roles)) {
                logout();
            }
        } else {
            logout();
        }
    }

    private boolean pilihPeran(User user, List<Role> roles) {
        int pilihan = view.pilihPeran(roles);
        if (pilihan == 0) {
            session.logout();
            userAktif = null;
            return false;
        }
        mulaiSesi(user, roles.get(pilihan - 1));
        return true;
    }

    private void mulaiSesi(User user, Role role) {
        authService.mulaiSesi(session, user, role);
        userAktif = user;
    }
}
