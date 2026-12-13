package model;

public class Dosen extends User {
    private final String nidn;
    private final String nama;
    private final String prodiId;
    private final Jabatan jabatan;
    private final String prodiJabatan;
    private final String fakultasJabatan;

    // public Dosen(String nidn, String nama, String prodiId) {
    //     super(validasiNidn(nidn), "", "", TipeAkun.DOSEN, false);
    //     this.nidn = wajib(nidn, "NIDN dosen wajib diisi.");
    //     this.nama = wajib(nama, "Data dosen wajib diisi.");
    //     this.prodiId = wajib(prodiId, "Data dosen wajib diisi.");
    //     this.jabatan = Jabatan.NONE;
    //     this.prodiJabatan = null;
    //     this.fakultasJabatan = null;
    // }

    public Dosen(
            String nidn,
            String username,
            String password,
            String nama,
            String prodiId,
            Jabatan jabatan,
            String prodiJabatan,
            String fakultasJabatan) {
        super(validasiNidn(nidn), username, password, TipeAkun.DOSEN);
        this.nidn = wajib(nidn, "NIDN dosen wajib diisi.");
        this.nama = wajib(nama, "Data dosen wajib diisi.");
        this.prodiId = wajib(prodiId, "Data dosen wajib diisi.");
        if (jabatan == null) {
            throw new IllegalArgumentException("Jabatan dosen wajib diisi.");
        }
        if (jabatan == Jabatan.KAPRODI
                && (prodiJabatan == null || prodiJabatan.isBlank())) {
            throw new IllegalArgumentException("Kaprodi wajib memiliki program studi.");
        }
        if (jabatan == Jabatan.DEKAN
                && (fakultasJabatan == null || fakultasJabatan.isBlank())) {
            throw new IllegalArgumentException("Dekan wajib memiliki fakultas.");
        }
        this.jabatan = jabatan;
        this.prodiJabatan = prodiJabatan;
        this.fakultasJabatan = fakultasJabatan;
    }

    public enum Jabatan {
        NONE,
        KAPRODI,
        DEKAN
    }

    private static String wajib(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private static String validasiNidn(String nidn) {
        return wajib(nidn, "Data dosen wajib diisi.");
    }

    public String nidn() {
        return nidn;
    }

    public String nama() {
        return nama;
    }

    public String prodiId() {
        return prodiId;
    }

    public Jabatan jabatan() {
        return jabatan;
    }

    public String prodiJabatan() {
        return prodiJabatan;
    }

    public String fakultasJabatan() {
        return fakultasJabatan;
    }

    @Override
    public String deskripsiProfil() {
        return "Dosen: " + nama + " | NIDN: " + nidn + " | Prodi: " + prodiId;
    }
}
