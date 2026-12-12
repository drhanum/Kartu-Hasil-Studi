package repository;

import java.util.List;
import java.util.Optional;
import model.Kelas;
import model.Mahasiswa;
import model.Nilai;
import model.Periode;

public interface NilaiRepository {
    List<Kelas> findKelasByDosenAndPeriode(String nidn, Periode periode);

    List<Mahasiswa> findMahasiswaByProdiId(String prodiId);

    Optional<Mahasiswa> findMahasiswaByNim(String nim);

    Optional<Nilai> findNilaiByNimAndKelas(String nim, Kelas kelas);

    void saveNilai(Kelas kelas, Nilai nilai);

    List<Kelas> findKelasByProdiAndPeriode(String prodiId, Periode periode);

    void setKelasPublished(Kelas kelas, boolean published);
}
