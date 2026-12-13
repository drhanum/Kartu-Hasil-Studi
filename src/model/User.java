package model;

public class User {
    private final String id;
    private final String username;
    private final String password;
    private final TipeAkun tipeAkun;

    public User(String id, String username, String password, TipeAkun tipeAkun) {
        if (id == null || id.isBlank()
                || tipeAkun == null
                || username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Data akun wajib diisi.");
        }
        this.id = id;
        this.username = username;
        this.password = password;
        this.tipeAkun = tipeAkun;
    }

    // protected User(
    //         String id,
    //         String username,
    //         String password,
    //         TipeAkun tipeAkun,
    //         boolean validateCredentials) {
    //     if (id == null || id.isBlank()
    //             || tipeAkun == null
    //             || (validateCredentials
    //             && ((username == null || username.isBlank())
    //             || (password == null || password.isBlank())))) {
    //         throw new IllegalArgumentException("Data akun wajib diisi.");
    //     }
    //     this.id = id;
    //     this.username = username;
    //     this.password = password;
    //     this.tipeAkun = tipeAkun;
    // }

    public String id() {
        return id;
    }

    public String username() {
        return username;
    }

    public String password() {
        return password;
    }

    public TipeAkun tipeAkun() {
        return tipeAkun;
    }

    public String deskripsiProfil() {
        return "Akun " + tipeAkun + " | ID: " + id;
    }

    public enum TipeAkun {
        MAHASISWA,
        DOSEN,
        BPAP
    }
}
