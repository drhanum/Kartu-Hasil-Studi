package repository.data;

import model.Dosen;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;

public final class DosenData {
    private DosenData() {
    }

    public static List<Dosen> create() {
        List<Dosen> result = new ArrayList<>();
        for (Map<String, Object> data : JsonData.readObjectArray("dosen.json")) {
            result.add(new Dosen(
                    JsonData.string(data, "username"),
                    JsonData.string(data, "password"),
                    JsonData.string(data, "nama"),
                    JsonData.string(data, "nidn"),
                    JsonData.stringList(data, "listMatkulDiampu"),
                    JsonData.string(data, "fakultas")
            ));
        }
        return result;
    }
}
