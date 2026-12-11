package service;

import core.Role;
import core.Session;
import model.Dosen;
import model.User;
import repository.Database;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AuthService {
    private final Database database;

    public AuthService(Database database) {
        this.database = database;
    }

    public User login(String username, String password) {
        return database.findUserByUsername(username)
                .filter(user -> Objects.equals(user.password(), password))
                .orElseThrow(() ->
                        new IllegalArgumentException("Username atau password salah"));
    }

    public List<Role> peranTersedia(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Akun tidak valid.");
        }

        return switch (user.tipeAkun()) {
            case MAHASISWA -> List.of(Role.MAHASISWA);
            case BPAP -> List.of(Role.BPAP);
            case DOSEN -> peranDosen(database.findDosenByNidn(user.id())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Data dosen tidak ditemukan.")));
        };
    }

    public void mulaiSesi(Session session, User user, Role role) {
        if (session == null || user == null || !peranTersedia(user).contains(role)) {
            throw new IllegalArgumentException("Peran tidak tersedia untuk akun ini.");
        }

        String prodiId = null;
        String fakultasId = null;
        if (role == Role.KAPRODI || role == Role.DEKAN) {
            Dosen dosen = database.findDosenByNidn(user.id())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Data dosen tidak ditemukan."));
            prodiId = dosen.prodiJabatan();
            fakultasId = dosen.fakultasJabatan();
        }

        session.login(user.id());
        session.masukSebagai(role, prodiId, fakultasId);
    }

    private List<Role> peranDosen(Dosen dosen) {
        List<Role> roles = new ArrayList<>();
        roles.add(Role.DOSEN);
        if (dosen.jabatan() == Dosen.Jabatan.KAPRODI) {
            roles.add(Role.KAPRODI);
        } else if (dosen.jabatan() == Dosen.Jabatan.DEKAN) {
            roles.add(Role.DEKAN);
        }
        return List.copyOf(roles);
    }
}
