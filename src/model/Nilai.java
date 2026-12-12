package model;

public record Nilai(String nim, double tugas, double uts, double uas) {
    public Nilai {
        if (nim == null || nim.isBlank()) {
            throw new IllegalArgumentException("NIM wajib diisi.");
        }
    }

    public double nilaiAkhir() {
        return tugas * 0.5 + uts * 0.25 + uas * 0.25;
    }

    public String huruf() {
        double akhir = nilaiAkhir();
        if (akhir >= 85) return "A";
        if (akhir >= 70) return "B";
        if (akhir >= 60) return "C";
        if (akhir >= 50) return "D";
        return "E";
    }

    public double bobot() {
        return switch (huruf()) {
            case "A" -> 4.0;
            case "B" -> 3.0;
            case "C" -> 2.0;
            case "D" -> 1.0;
            default -> 0.0;
        };
    }
}
