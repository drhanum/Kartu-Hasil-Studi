package model;

public class Kelas {
    private final String kode;
    private final String namaMatkul;
    private final int sks;
    private final Periode periode;
    private final String prodiId;
    private final String nidnPengampu;
    private boolean published;

    public Kelas(
            String kode,
            String namaMatkul,
            int sks,
            Periode periode,
            String prodiId,
            String nidnPengampu,
            boolean published) {
        if (kode == null || kode.isBlank()
                || namaMatkul == null || namaMatkul.isBlank()
                || sks <= 0
                || periode == null
                || prodiId == null || prodiId.isBlank()
                || nidnPengampu == null || nidnPengampu.isBlank()) {
            throw new IllegalArgumentException("Data kelas mata kuliah tidak valid.");
        }
        this.kode = kode;
        this.namaMatkul = namaMatkul;
        this.sks = sks;
        this.periode = periode;
        this.prodiId = prodiId;
        this.nidnPengampu = nidnPengampu;
        this.published = published;
    }

    public String kode() {
        return kode;
    }

    public String namaMatkul() {
        return namaMatkul;
    }

    public int sks() {
        return sks;
    }

    public Periode periode() {
        return periode;
    }

    public String prodiId() {
        return prodiId;
    }

    public String nidnPengampu() {
        return nidnPengampu;
    }

    public boolean published() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public String id() {
        return kode + "|" + periode.id() + "|" + prodiId;
    }

}
