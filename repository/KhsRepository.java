package repository;

import model.Dosen;
import model.Krs;
import model.Mahasiswa;
import model.Pengguna;
import repository.data.DosenData;
import repository.data.KrsData;
import repository.data.MahasiswaData;

import java.util.ArrayList;
import java.util.List;

public class KhsRepository {
    private final List<Mahasiswa> daftarMahasiswa = new ArrayList<>(MahasiswaData.create());
    private final List<Dosen> daftarDosen = new ArrayList<>(DosenData.create());
    private final List<Krs> daftarKrs = new ArrayList<>(KrsData.create());

    public Pengguna login(String username, String password) {
        for (Mahasiswa mahasiswa : daftarMahasiswa) {
            if (mahasiswa.getUsername().equals(username) && mahasiswa.getPassword().equals(password)) return mahasiswa;
        }
        for (Dosen dosen : daftarDosen) {
            if (dosen.getUsername().equals(username) && dosen.getPassword().equals(password)) return dosen;
        }
        return null;
    }

    public String getNamaMatkul(String kodeMatkul) {
        for (Krs krs : daftarKrs) {
            if (krs.getKodeMatkul().equals(kodeMatkul)) return krs.getNamaMatkul();
        }
        return kodeMatkul;
    }

    public String getNamaMahasiswa(String nim) {
        for (Mahasiswa mahasiswa : daftarMahasiswa) {
            if (mahasiswa.getNim().equals(nim)) return mahasiswa.getNama();
        }
        return "-";
    }

    public List<Krs> getKrsByMatkul(String kodeMatkul) {
        List<Krs> hasil = new ArrayList<>();
        for (Krs krs : daftarKrs) {
            if (krs.getKodeMatkul().equals(kodeMatkul)) hasil.add(krs);
        }
        return hasil;
    }

    public List<String> getDaftarPeriode(String nim) {
        List<String> hasil = new ArrayList<>();
        for (Krs krs : daftarKrs) {
            if (krs.getNim().equals(nim) && !hasil.contains(krs.getPeriode())) hasil.add(krs.getPeriode());
        }
        return hasil;
    }

    public List<Krs> getKrsByPeriode(String nim, String periode) {
        List<Krs> hasil = new ArrayList<>();
        for (Krs krs : daftarKrs) {
            if (krs.getNim().equals(nim) && krs.getPeriode().equals(periode)) hasil.add(krs);
        }
        return hasil;
    }

    public void updateNilai(Krs krs, double tugas, double uts, double uas) {
        krs.isiNilai(tugas, uts, uas);
        KrsData.save(daftarKrs);
    }
}
