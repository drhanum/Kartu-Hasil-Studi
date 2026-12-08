package model;

public class Dekan extends Pengguna {
    private String fakultas;

    public Dekan(String username, String password, String nama, String fakultas) {
        super(username, password, nama);
        this.fakultas = fakultas;
    }

    public String getFakultas() { return fakultas; }
    public void setFakultas(String fakultas) { this.fakultas = fakultas; }
}
