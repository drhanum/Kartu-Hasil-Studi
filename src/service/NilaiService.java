package service;

import core.Session;
import model.Kelas;
import model.Mahasiswa;
import model.Nilai;
import model.Periode;
import repository.NilaiRepository;

import java.util.List;
import java.util.Objects;

public class NilaiService {
    private final NilaiRepository repository;

    public NilaiService(NilaiRepository repository) {
        this.repository = repository;
    }

    public List<Kelas> kelasDiampu(Session session, Periode periode) {
        return repository.findKelasByDosenAndPeriode(session.getUserId(), periode);
    }

    public List<Mahasiswa> pesertaKelas(Kelas kelas) {
        return repository.findMahasiswaByProdiId(kelas.prodiId());
    }

    public Nilai lihat(Kelas kelas, String nim) {
        return repository.findNilaiByNimAndKelas(nim, kelas).orElse(null);
    }

    public void simpan(
            Session session,
            Kelas kelas,
            String nim,
            double tugas,
            double uts,
            double uas) {
        if (session == null
                || kelas == null
                || !Objects.equals(kelas.nidnPengampu(), session.getUserId())) {
            throw new IllegalArgumentException("Hanya dosen pengampu yang dapat mengubah nilai.");
        }
        if (kelas.published()) {
            throw new IllegalStateException("Nilai sudah dipublish, tidak bisa diubah");
        }
        if (!nilaiValid(tugas) || !nilaiValid(uts) || !nilaiValid(uas)) {
            throw new IllegalArgumentException("Nilai harus 0 - 100");
        }
        if (repository.findMahasiswaByNim(nim)
                .filter(mahasiswa -> mahasiswa.prodiId().equals(kelas.prodiId()))
                .isEmpty()) {
            throw new IllegalArgumentException("Mahasiswa bukan peserta kelas.");
        }
        repository.saveNilai(kelas, new Nilai(nim, tugas, uts, uas));
    }

    public List<Kelas> kelasUntukPublish(String prodiId, Periode periode) {
        return repository.findKelasByProdiAndPeriode(prodiId, periode);
    }

    public void publish(Kelas kelas) {
        if (kelas.published()) {
            throw new IllegalStateException("Nilai sudah dipublish.");
        }

        long belumDinilai = repository.findMahasiswaByProdiId(kelas.prodiId()).stream()
                .filter(mahasiswa ->
                        repository.findNilaiByNimAndKelas(mahasiswa.nim(), kelas).isEmpty())
                .count();
        if (belumDinilai > 0) {
            throw new IllegalStateException(
                    "Tidak dapat memublikasikan nilai: "
                            + belumDinilai + " peserta belum dinilai.");
        }
        repository.setKelasPublished(kelas, true);
    }

    private boolean nilaiValid(double nilai) {
        return Double.isFinite(nilai) && nilai >= 0 && nilai <= 100;
    }
}
