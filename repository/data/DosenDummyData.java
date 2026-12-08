package repository.data;

import model.Dosen;

import java.util.List;

public final class DosenDummyData {
    private DosenDummyData() {
    }

    public static List<Dosen> create() {
        return List.of(
                new Dosen("IFD001", "Ary001", "Ary Budi", "IFD001", List.of("IF101", "IF103")),
                new Dosen("IFD002", "Simon002", "Simon Barus", "IFD002", List.of("IF102", "IF104"))
        );
    }
}
