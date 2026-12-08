package repository.data;

import model.Krs;

import java.util.List;

public final class KrsDummyData {
    private KrsDummyData() {
    }

    public static List<Krs> create() {
        return List.of(
                new Krs("20255520001", "2025/2026", "ganjil", "IF101", "Algoritma dan Pemrograman", 3, "IFD001"),
                new Krs("20255520001", "2025/2026", "ganjil", "IF102", "Pemrograman Berorientasi Objek", 3, "IFD002"),
                new Krs("20255520001", "2025/2026", "genap", "IF103", "Basis Data", 3, "IFD001"),
                new Krs("20255520001", "2025/2026", "genap", "IF104", "Struktur Data", 4, "IFD002"),
                new Krs("20255520001", "2026/2027", "ganjil", "IF103", "Basis Data", 3, "IFD001"),
                new Krs("20255520002", "2025/2026", "ganjil", "IF101", "Algoritma dan Pemrograman", 3, "IFD001"),
                new Krs("20255520002", "2025/2026", "ganjil", "IF102", "Pemrograman Berorientasi Objek", 3, "IFD002"),
                new Krs("20255520002", "2025/2026", "genap", "IF103", "Basis Data", 3, "IFD001"),
                new Krs("20255520002", "2025/2026", "genap", "IF104", "Struktur Data", 4, "IFD002"),
                new Krs("20255520002", "2026/2027", "ganjil", "IF102", "Pemrograman Berorientasi Objek", 3, "IFD002"),
                new Krs("20255520003", "2025/2026", "ganjil", "IF101", "Algoritma dan Pemrograman", 3, "IFD001"),
                new Krs("20255520003", "2025/2026", "ganjil", "IF102", "Pemrograman Berorientasi Objek", 3, "IFD002"),
                new Krs("20255520003", "2025/2026", "genap", "IF103", "Basis Data", 3, "IFD001"),
                new Krs("20255520003", "2025/2026", "genap", "IF104", "Struktur Data", 4, "IFD002")
        );
    }
}
