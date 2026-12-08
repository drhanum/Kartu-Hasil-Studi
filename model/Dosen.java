package model;

import java.util.ArrayList;
import java.util.List;

public class Dosen extends Pengguna {
    private String nidn;
    private List<String> listMatkulDiampu;
    private String fakultas;

    public Dosen(String username, String password, String nama, String nidn, List<String> listMatkulDiampu,
                 String fakultas) {
        super(username, password, nama);
        this.nidn = nidn;
        this.listMatkulDiampu = new ArrayList<>(listMatkulDiampu);
        this.fakultas = fakultas;
    }

    public String getNidn() { return nidn; }
    public void setNidn(String nidn) { this.nidn = nidn; }

    public List<String> getListMatkulDiampu() { return new ArrayList<>(listMatkulDiampu); }
    public void setListMatkulDiampu(List<String> list) { this.listMatkulDiampu = new ArrayList<>(list); }

    public String getFakultas() { return fakultas; }
    public void setFakultas(String fakultas) { this.fakultas = fakultas; }
}
