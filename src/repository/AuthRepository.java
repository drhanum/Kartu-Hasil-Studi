package repository;

import java.util.Optional;
import model.Dosen;
import model.User;

public interface AuthRepository {
    Optional<User> findUserByUsername(String username);

    Optional<Dosen> findDosenByNidn(String nidn);
}
