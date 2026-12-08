package model;

public class Mahasiswa extends Pengguna {
    private String nim;
    private String prodi;
    private String fakultas;

    public Mahasiswa(String username, String password, String nama, String nim, String prodi, String fakultas) {
        super(username, password, nama);
        this.nim = nim;
        this.prodi = prodi;
        this.fakultas = fakultas;
    }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getProdi() { return prodi; }
    public void setProdi(String prodi) { this.prodi = prodi; }

    public String getFakultas() { return fakultas; }
    public void setFakultas(String fakultas) { this.fakultas = fakultas; }
}
