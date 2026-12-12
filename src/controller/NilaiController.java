package controller;

import java.util.function.Consumer;
import model.Kelas;
import model.Mahasiswa;
import model.Nilai;
import model.Periode;
import model.Prodi;
import repository.AcademicRepository;
import service.NilaiService;
import view.ConsoleView;

public class NilaiController {
    private final core.Session session;
    private final AcademicRepository academicRepository;
    private final NilaiService nilaiService;
    private final ConsoleView view;
    private Kelas kelasAktif;

    public NilaiController(
            core.Session session,
            AcademicRepository academicRepository,
            NilaiService nilaiService,
            ConsoleView view) {
        this.session = session;
        this.academicRepository = academicRepository;
        this.nilaiService = nilaiService;
        this.view = view;
    }

    public void list(Consumer<FrontController.Menu> dispatch) {
        Periode periode = view.pilih(
                "Periode",
                academicRepository.findAllPeriode(),
                item -> item.tahunAjaran() + " " + item.semester());
        if (periode == null) {
            return;
        }

        kelasAktif = view.pilih(
                "Matakuliah yang diampu",
                nilaiService.kelasDiampu(session, periode),
                item -> item.kode() + " - " + item.namaMatkul());
        if (kelasAktif == null) {
            return;
        }

        while (true) {
            int aksi = view.menuNilai();
            if (aksi == 0) {
                kelasAktif = null;
                return;
            }
            if (aksi == 1) {
                dispatch.accept(FrontController.Menu.LIHAT_NILAI);
            } else if (aksi == 2) {
                dispatch.accept(FrontController.Menu.INPUT_NILAI);
            } else if (aksi == 3) {
                dispatch.accept(FrontController.Menu.EDIT_NILAI);
            }
        }
    }

    public void lihat() {
        if (kelasAktif == null) {
            return;
        }
        for (Mahasiswa mahasiswa : nilaiService.pesertaKelas(kelasAktif)) {
            view.tampilMahasiswa(mahasiswa);
            view.tampilNilai(nilaiService.lihat(kelasAktif, mahasiswa.nim()));
        }
    }

    public void input() {
        if (kelasAktif == null) {
            return;
        }
        for (Mahasiswa mahasiswa : nilaiService.pesertaKelas(kelasAktif)) {
            view.tampilMahasiswa(mahasiswa);
            while (true) {
                double[] nilai = view.inputTugasUtsUas();
                try {
                    nilaiService.simpan(
                            session, kelasAktif, mahasiswa.nim(),
                            nilai[0], nilai[1], nilai[2]);
                    break;
                } catch (IllegalArgumentException e) {
                    view.showMessage(e.getMessage());
                }
            }
        }
    }

    public void edit() {
        if (kelasAktif == null) {
            return;
        }
        Mahasiswa mahasiswa = pilihPeserta(kelasAktif);
        if (mahasiswa == null) {
            return;
        }
        view.tampilMahasiswa(mahasiswa);
        Nilai nilaiLama = nilaiService.lihat(kelasAktif, mahasiswa.nim());
        view.tampilNilaiLama(nilaiLama);
        while (true) {
            double[] nilaiBaru = view.inputTugasUtsUas();
            try {
                nilaiService.simpan(
                        session, kelasAktif, mahasiswa.nim(),
                        nilaiBaru[0], nilaiBaru[1], nilaiBaru[2]);
                return;
            } catch (IllegalArgumentException e) {
                view.showMessage(e.getMessage());
            }
        }
    }

    public void publish() {
        String fakultas = view.pilih(
                "Fakultas", academicRepository.findAllFakultas(), item -> item);
        if (fakultas == null) {
            return;
        }
        Prodi prodi = view.pilih(
                "Program studi",
                academicRepository.findProdiByFakultas(fakultas),
                Prodi::nama);
        if (prodi == null) {
            return;
        }
        Periode periode = view.pilih(
                "Periode",
                academicRepository.findAllPeriode(),
                item -> item.tahunAjaran() + " " + item.semester());
        if (periode == null) {
            return;
        }
        Kelas kelas = view.pilih(
                "Matakuliah",
                nilaiService.kelasUntukPublish(prodi.id(), periode),
                item -> item.kode() + " - " + item.namaMatkul());
        if (kelas == null) {
            return;
        }
        if (view.konfirmasi("Publish nilai kelas ini?")) {
            nilaiService.publish(kelas);
            view.showMessage("Nilai berhasil dipublish.");
        } else {
            view.showMessage("Publish dibatalkan.");
        }
    }

    private Mahasiswa pilihPeserta(Kelas kelas) {
        return view.pilih(
                "Mahasiswa peserta kelas",
                nilaiService.pesertaKelas(kelas),
                item -> item.nama() + " (" + item.nim() + ")");
    }
}
