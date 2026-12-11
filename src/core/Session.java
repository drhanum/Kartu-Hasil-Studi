package core;

public class Session {
    private String userId;
    private Role activeRole;
    private String prodiId;
    private String fakultasId;

    public boolean isLoggedIn() {
        return userId != null;
    }

    public String getUserId() {
        return userId;
    }

    public Role getActiveRole() {
        return activeRole;
    }

    public String getProdiId() {
        return prodiId;
    }

    public String getFakultasId() {
        return fakultasId;
    }

    public void masukSebagai(Role role, String prodiId, String fakultasId) {
        if (userId == null) {
            throw new IllegalStateException("Login terlebih dahulu.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Peran aktif wajib diisi.");
        }
        this.activeRole = role;
        this.prodiId = prodiId;
        this.fakultasId = fakultasId;
    }

    public void login(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("ID pengguna wajib diisi.");
        }
        this.userId = userId;
        this.activeRole = null;
        this.prodiId = null;
        this.fakultasId = null;
    }

    public void logout() {
        userId = null;
        activeRole = null;
        prodiId = null;
        fakultasId = null;
    }
}
