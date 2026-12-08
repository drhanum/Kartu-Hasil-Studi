package repository.data;

import model.Mahasiswa;

import java.util.List;

public final class MahasiswaDummyData {
    private MahasiswaDummyData() {
    }

    public static List<Mahasiswa> create() {
        return List.of(
                new Mahasiswa("20255520001", "Naomi001", "Naomi", "20255520001", "Informatika"),
                new Mahasiswa("20255520002", "Theo001", "Theophilus", "20255520002", "Informatika"),
                new Mahasiswa("20255520003", "Christian001", "Christian", "20255520003", "Informatika")
        );
    }
}
