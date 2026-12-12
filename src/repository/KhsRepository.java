package repository;

import java.util.List;
import java.util.Optional;
import model.Kelas;
import model.Mahasiswa;
import model.Nilai;
import model.Periode;
import model.Prodi;

public interface KhsRepository {
    List<Mahasiswa> findMahasiswaByNidnDosenPA(String nidn);

    List<Mahasiswa> findMahasiswaByProdiId(String prodiId);

    Optional<Mahasiswa> findMahasiswaByNim(String nim);

    Optional<Prodi> findProdiById(String id);

    List<Prodi> findProdiByFakultas(String fakultas);

    List<Kelas> findKelasByPeriode(Periode periode);

    Optional<Nilai> findNilaiByNimAndKelas(String nim, Kelas kelas);
}
