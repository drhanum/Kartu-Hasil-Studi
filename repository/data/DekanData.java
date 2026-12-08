package repository.data;

import model.Dekan;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class DekanData {
    private DekanData() {
    }

    public static List<Dekan> create() {
        List<Dekan> result = new ArrayList<>();
        for (Map<String, Object> data : JsonData.readObjectArray("dekan.json")) {
            result.add(new Dekan(
                    JsonData.string(data, "username"),
                    JsonData.string(data, "password"),
                    JsonData.string(data, "nama"),
                    JsonData.string(data, "fakultas")
            ));
        }
        return result;
    }
}
