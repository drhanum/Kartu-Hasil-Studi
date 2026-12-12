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
                + "_" + mode + ".csv");

        List<String> lines = new ArrayList<>();
        lines.add(csvRow(
                "NIM", "Nama", "Tahun Ajaran", "Semester", "Mata Kuliah", "SKS",
                "Tugas", "UTS", "UAS", "Akhir", "Huruf", "Bobot", "IPS"));
        for (KhsItem item : khs.items()) {
            lines.add(csvRow(
                    khs.mahasiswa().nim(),
                    khs.mahasiswa().nama(),
                    khs.periode().tahunAjaran(),
                    khs.periode().semester().name(),
                    item.kelas().namaMatkul(),
                    Integer.toString(item.kelas().sks()),
                    String.format(Locale.ROOT, "%.2f", item.nilai().tugas()),
                    String.format(Locale.ROOT, "%.2f", item.nilai().uts()),
                    String.format(Locale.ROOT, "%.2f", item.nilai().uas()),
                    String.format(Locale.ROOT, "%.2f", item.nilai().nilaiAkhir()),
                    item.nilai().huruf(),
                    String.format(Locale.ROOT, "%.1f", item.nilai().bobot()),
                    String.format(Locale.ROOT, "%.2f", khs.ips())));
        }
        if (khs.items().isEmpty()) {
            lines.add(csvRow(
                    khs.mahasiswa().nim(),
                    khs.mahasiswa().nama(),
                    khs.periode().tahunAjaran(),
                    khs.periode().semester().name(),
                    "", "", "", "", "", "", "", "",
                    String.format(Locale.ROOT, "%.2f", khs.ips())));
        }

        try {
            Files.createDirectories(folder);
            Files.write(file, lines, StandardCharsets.UTF_8);
            return file;
        } catch (IOException e) {
            throw new RuntimeException("Gagal menulis file KHS: " + e.getMessage(), e);
        }
    }

    private String csvRow(String... values) {
        List<String> escapedValues = new ArrayList<>(values.length);
        for (String value : values) {
            if (value.contains(",") || value.contains("\"")
                    || value.contains("\n") || value.contains("\r")) {
                escapedValues.add("\"" + value.replace("\"", "\"\"") + "\"");
            } else {
                escapedValues.add(value);
            }
        }
        return String.join(",", escapedValues);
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
