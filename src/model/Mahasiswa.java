package model;

public class Mahasiswa extends User {
    private final String nim;
    private final String nama;
    private final String prodiId;
    private final String nidnDosenPA;

    // public Mahasiswa(String nim, String nama, String prodiId, String nidnDosenPA) {
    //     super(validasiNim(nim), "", "", TipeAkun.MAHASISWA, false);
    //     validasiProfil(nim, nama, prodiId, nidnDosenPA);
    //     this.nim = nim;
    //     this.nama = nama;
    //     this.prodiId = prodiId;
    //     this.nidnDosenPA = nidnDosenPA;
    // }

    public Mahasiswa(
            String nim,
            String username,
            String password,
            String nama,
            String prodiId,
            String nidnDosenPA) {
        super(validasiNim(nim), username, password, TipeAkun.MAHASISWA);
        validasiProfil(nim, nama, prodiId, nidnDosenPA);
        this.nim = nim;
        this.nama = nama;
        this.prodiId = prodiId;
        this.nidnDosenPA = nidnDosenPA;
    }

    private static void validasiProfil(
            String nim, String nama, String prodiId, String nidnDosenPA) {
        if (nim == null || nim.isBlank()
                || nama == null || nama.isBlank()
                || prodiId == null || prodiId.isBlank()) {
            throw new IllegalArgumentException("Data mahasiswa wajib diisi.");
        }
        if (nidnDosenPA == null || nidnDosenPA.isBlank()) {
            throw new IllegalArgumentException("NIDN dosen PA wajib diisi.");
        }
    }

    private static String validasiNim(String nim) {
        if (nim == null || nim.isBlank()) {
            throw new IllegalArgumentException("Data mahasiswa wajib diisi.");
        }
        return nim;
    }

    public String nim() {
        return nim;
    }

    public String nama() {
        return nama;
    }

    public String prodiId() {
        return prodiId;
    }

    public String nidnDosenPA() {
        return nidnDosenPA;
    }

    @Override
    public String deskripsiProfil() {
        return "Mahasiswa: " + nama + " | NIM: " + nim + " | Prodi: " + prodiId;
    }
}
