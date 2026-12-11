package controller;

import core.Role;
import core.Session;
import model.Khs;
import model.Mahasiswa;
import model.Periode;
import model.Prodi;
import repository.Database;
import service.ExportService;
import service.KhsService;
import view.ConsoleView;

import java.nio.file.Path;
import java.util.function.Consumer;

public class KhsController {
    private final Session session;
    private final Database database;
    private final KhsService khsService;
    private final ExportService exportService;
    private final ConsoleView view;
    private final AuthController authController;
    private Khs khsAktif;

    public KhsController(
            Session session,
            Database database,
            KhsService khsService,
            ExportService exportService,
            ConsoleView view,
            AuthController authController) {
        this.session = session;
        this.database = database;
        this.khsService = khsService;
        this.exportService = exportService;
        this.view = view;
        this.authController = authController;
    }

    public void view(Consumer<FrontController.Menu> dispatch) {
        while (session.isLoggedIn()) {
            khsAktif = pilihKhs();
            if (khsAktif == null) {
                authController.kembaliKePilihanPeranAtauLogout();
                return;
            }

            view.tampil(khsAktif);
            while (true) {
                int aksi = view.menuKhs();
                if (aksi == 0) {
                    break;
                }
                switch (aksi) {
                    case 1 -> dispatch.accept(FrontController.Menu.DOWNLOAD_KHS);
                    default -> throw new IllegalStateException("Pilihan menu KHS tidak valid.");
                }
            }
        }
    }

    public void download() {
        if (khsAktif != null) {
            Path file = exportService.generate(khsAktif, "DOWNLOAD");
            view.showMessage("File KHS berhasil dibuat: " + file);
        }
    }

    public void lihat() {
        if (khsAktif != null) {
            view.tampil(khsAktif);
        }
    }

    private Khs pilihKhs() {
        Role role = session.getActiveRole();
        if (role == null) {
            throw new IllegalStateException("Peran aktif tidak tersedia.");
        }

        if (role == Role.DEKAN) {
            while (true) {
                Prodi prodi = view.pilih(
                        "Program studi di fakultas",
                        khsService.prodiDiFakultas(session),
                        Prodi::nama);
                if (prodi == null) {
                    return null;
                }

                while (true) {
                    Periode periode = pilihPeriode();
                    if (periode == null) {
                        break;
                    }
                    Mahasiswa mahasiswa = pilihMahasiswa(
                            khsService.mahasiswaFakultas(session, prodi.id()));
                    if (mahasiswa != null) {
                        return khsService.getKhs(session, mahasiswa.nim(), periode);
                    }
                }
            }
        }

        if (role == Role.MAHASISWA) {
            Periode periode = pilihPeriode();
            return periode == null
                    ? null
                    : khsService.getKhs(session, session.getUserId(), periode);
        }

        var mahasiswaList = switch (role) {
            case KAPRODI -> khsService.mahasiswaProdi(session);
            case DOSEN -> khsService.mahasiswaBimbingan(session);
            default -> throw new IllegalStateException("Peran tidak dapat melihat KHS.");
        };
        while (true) {
            Periode periode = pilihPeriode();
            if (periode == null) {
                return null;
            }
            Mahasiswa mahasiswa = pilihMahasiswa(mahasiswaList);
            if (mahasiswa != null) {
                return khsService.getKhs(session, mahasiswa.nim(), periode);
            }
        }
    }

    private Periode pilihPeriode() {
        return view.pilih(
                "Periode",
                database.findAllPeriode(),
                item -> item.tahunAjaran() + " " + item.semester());
    }

    private Mahasiswa pilihMahasiswa(java.util.List<Mahasiswa> mahasiswa) {
        return view.pilih(
                "Mahasiswa",
                mahasiswa,
                item -> item.nama() + " (" + item.nim() + ")");
    }
}
