package repository.data;

import model.Krs;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public final class KrsData {
    private KrsData() {
    }

    public static List<Krs> createInternal() {
        return read("krs-internal.json");
    }

    public static List<Krs> createPublished() {
        return read("krs-published.json");
    }

    private static List<Krs> read(String fileName) {
        List<Krs> result = new ArrayList<>();
        for (Map<String, Object> data : JsonData.readObjectArray(fileName)) {
            Krs krs = new Krs(
                    JsonData.string(data, "nim"),
                    JsonData.string(data, "tahunAjaran"),
                    JsonData.string(data, "semester"),
                    JsonData.string(data, "kodeMatkul"),
                    JsonData.string(data, "namaMatkul"),
                    JsonData.integer(data, "sks"),
                    JsonData.string(data, "nidnDosen")
            );
            if (JsonData.bool(data, "sudahDinilai")) {
                krs.isiNilai(
                        JsonData.decimal(data, "nilaiTugas"),
                        JsonData.decimal(data, "nilaiUts"),
                        JsonData.decimal(data, "nilaiUas")
                );
            }
            result.add(krs);
        }
        return result;
    }

    public static void saveInternal(List<Krs> daftarKrs) {
        save("krs-internal.json", daftarKrs);
    }

    public static void savePublished(List<Krs> daftarKrs) {
        save("krs-published.json", daftarKrs);
    }

    private static void save(String fileName, List<Krs> daftarKrs) {
        List<Map<String, Object>> objects = new ArrayList<>();
        for (Krs krs : daftarKrs) {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("nim", krs.getNim());
            data.put("tahunAjaran", krs.getTahunAjaran());
            data.put("semester", krs.getSemester());
            data.put("kodeMatkul", krs.getKodeMatkul());
            data.put("namaMatkul", krs.getNamaMatkul());
            data.put("sks", krs.getSks());
            data.put("nidnDosen", krs.getNidnDosen());
            data.put("nilaiTugas", krs.getNilaiTugas());
            data.put("nilaiUts", krs.getNilaiUts());
            data.put("nilaiUas", krs.getNilaiUas());
            data.put("sudahDinilai", krs.isSudahDinilai());
            objects.add(data);
        }
        JsonData.writeObjectArray(fileName, objects);
    }
}
