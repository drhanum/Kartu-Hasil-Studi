package service;

import model.Pengguna;
import repository.KhsRepository;

public class AuthService {
    private final KhsRepository repository;

    public AuthService(KhsRepository repository) {
        this.repository = repository;
    }

    public Pengguna authenticate(String username, String password) {
        Pengguna pengguna = repository.findUserByUsername(username);
        if (pengguna != null && pengguna.getPassword().equals(password)) {
            return pengguna;
        }
        return null;
    }
}
