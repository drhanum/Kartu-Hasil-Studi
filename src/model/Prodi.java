package model;

public class Prodi {
    private final String id;
    private final String nama;
    private final String fakultas;

    public Prodi(String id, String nama, String fakultas) {
        if (id == null || id.isBlank()
                || nama == null || nama.isBlank()
                || fakultas == null || fakultas.isBlank()) {
            throw new IllegalArgumentException("Data program studi wajib diisi.");
        }
        this.id = id;
        this.nama = nama;
        this.fakultas = fakultas;
    }

    public String id() {
        return id;
    }

    public String nama() {
        return nama;
    }

    public String fakultas() {
        return fakultas;
    }

    public String fakultasId() {
        return fakultas;
    }
}
