package service;

import model.Khs;
import model.KhsItem;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExportService {
    public Path generate(Khs khs, String mode) {
        if (!"DOWNLOAD".equals(mode)) {
            throw new IllegalArgumentException("Mode ekspor harus DOWNLOAD.");
        }

        String tahunAjaran = formatTahunAjaran(khs.periode().tahunAjaran());
        String semester = khs.periode().semester().name().toLowerCase(Locale.ROOT);
        Path folder = Path.of("data", "export");
        Path file = folder.resolve("KHS_" + khs.mahasiswa().nim()
                + "_" + tahunAjaran
                + "_" + semester
                + "_" + mode + ".txt");

        List<String> lines = new ArrayList<>();
        lines.add("KARTU HASIL STUDI (KHS)");
        lines.add(khs.mahasiswa().nim() + " | " + khs.mahasiswa().nama());
        lines.add("Periode: " + khs.periode().tahunAjaran()
                + " " + khs.periode().semester());
        lines.add("------------------------------------------------------------");
        lines.add("MATKUL|SKS|TUGAS|UTS|UAS|AKHIR|HURUF|BOBOT");
        for (KhsItem item : khs.items()) {
            lines.add(String.format(Locale.ROOT, "%s|%d|%.2f|%.2f|%.2f|%.2f|%s|%.1f",
                    item.kelas().namaMatkul(),
                    item.kelas().sks(),
                    item.nilai().tugas(),
                    item.nilai().uts(),
                    item.nilai().uas(),
                    item.nilai().nilaiAkhir(),
                    item.nilai().huruf(),
                    item.nilai().bobot()));
        }
        lines.add(String.format(Locale.ROOT, "IPS|%.2f", khs.ips()));

        try {
            Files.createDirectories(folder);
            Files.write(file, lines, StandardCharsets.UTF_8);
            return file;
        } catch (IOException e) {
            throw new RuntimeException("Gagal menulis file KHS: " + e.getMessage(), e);
        }
    }

    private String formatTahunAjaran(String tahunAjaran) {
        String[] rentang = tahunAjaran.split("[/\\\\-]", -1);
        if (rentang.length == 2
                && rentang[0].matches("\\d{4}")
                && rentang[1].matches("\\d{4}")) {
            return rentang[0].substring(2) + rentang[1].substring(2);
        }
        return tahunAjaran.replace("/", "").replace("\\", "").replace("-", "");
    }
}
