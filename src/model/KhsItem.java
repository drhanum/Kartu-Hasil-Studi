package model;

public record KhsItem(Kelas kelas, Nilai nilai) {
    public KhsItem {
        if (kelas == null || nilai == null) {
            throw new IllegalArgumentException("Data item KHS wajib diisi.");
        }
    }
}
