package model;

import java.util.List;

public record Khs(Mahasiswa mahasiswa, Periode periode, List<KhsItem> items, double ips) {
    public Khs {
        if (mahasiswa == null || periode == null || items == null) {
            throw new IllegalArgumentException("Data KHS wajib diisi.");
        }
        items = List.copyOf(items);
    }
}
