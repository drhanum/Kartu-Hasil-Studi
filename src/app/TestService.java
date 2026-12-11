package app;

import core.Role;
import core.Session;
import model.Kelas;
import model.Khs;
import model.Mahasiswa;
import model.Periode;
import repository.Database;
import service.AuthService;
import service.ExportService;
import service.KhsService;
import service.NilaiService;

import java.nio.file.Path;

public class TestService {
    public static void main(String[] args) {
        Database database = Database.buatDataDummy();
        AuthService authService = new AuthService(database);
        NilaiService nilaiService = new NilaiService(database);
        KhsService khsService = new KhsService(database);
        ExportService exportService = new ExportService();

        var user = authService.login("dosen1", "pass123");
        Session session = new Session();
        authService.mulaiSesi(session, user, Role.DOSEN);

        Periode periode = database.findPeriodeById("2024/2025-GENAP")
                .orElseThrow();
        Kelas kelas = nilaiService.kelasDiampu(session, periode).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Kelas dosen tidak ditemukan."));
        for (Mahasiswa mahasiswa : nilaiService.pesertaKelas(kelas)) {
            nilaiService.simpan(session, kelas, mahasiswa.nim(), 80, 85, 90);
        }
        nilaiService.publish(kelas);

        Mahasiswa mahasiswa = nilaiService.pesertaKelas(kelas).get(0);
        Khs khs = khsService.getKhs(session, mahasiswa.nim(), periode);
        Path file = exportService.generate(khs, "DOWNLOAD");
        System.out.println("KHS berhasil dibuat: " + file);

        try {
            nilaiService.simpan(session, kelas, mahasiswa.nim(), 70, 70, 70);
            throw new AssertionError("Edit nilai setelah publish seharusnya ditolak.");
        } catch (IllegalStateException expected) {
            System.out.println("Kasus penolakan berhasil diuji: " + expected.getMessage());
        }
    }
}
