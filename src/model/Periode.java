package model;

public record Periode(String tahunAjaran, Semester semester) {
    public Periode {
        if (tahunAjaran == null || tahunAjaran.isBlank() || semester == null) {
            throw new IllegalArgumentException("Data periode wajib diisi.");
        }
    }

    public String id() {
        return tahunAjaran + "-" + semester.name();
    }

    public enum Semester {
        GANJIL,
        GENAP
    }
}
