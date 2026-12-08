package repository.data;

import model.Mahasiswa;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class MahasiswaData {
    private MahasiswaData() {
    }

    public static List<Mahasiswa> create() {
        List<Mahasiswa> result = new ArrayList<>();
        for (Map<String, Object> data : JsonData.readObjectArray("mahasiswa.json")) {
            result.add(new Mahasiswa(
                    JsonData.string(data, "username"),
                    JsonData.string(data, "password"),
                    JsonData.string(data, "nama"),
                    JsonData.string(data, "nim"),
                    JsonData.string(data, "prodi"),
                    JsonData.string(data, "fakultas")
            ));
        }
        return result;
    }
}
