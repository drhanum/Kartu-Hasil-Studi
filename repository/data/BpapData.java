package repository.data;

import model.Bpap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class BpapData {
    private BpapData() {
    }

    public static List<Bpap> create() {
        List<Bpap> result = new ArrayList<>();
        for (Map<String, Object> data : JsonData.readObjectArray("bpap.json")) {
            result.add(new Bpap(
                    JsonData.string(data, "username"),
                    JsonData.string(data, "password"),
                    JsonData.string(data, "nama")
            ));
        }
        return result;
    }
}
