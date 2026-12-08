package repository;

import model.Dosen;
import model.Krs;
import model.Mahasiswa;
import model.Pengguna;
import model.Bpap;
import model.Dekan;
import repository.data.BpapData;
import repository.data.DekanData;
import repository.data.DosenData;
import repository.data.KrsData;
import repository.data.MahasiswaData;

import java.util.ArrayList;
import java.util.List;

public class KhsRepository {
    private final List<Mahasiswa> daftarMahasiswa = new ArrayList<>(MahasiswaData.create());
    private final List<Dosen> daftarDosen = new ArrayList<>(DosenData.create());
    private final List<Bpap> daftarBpap = new ArrayList<>(BpapData.create());
    private final List<Dekan> daftarDekan = new ArrayList<>(DekanData.create());
    private final List<Krs> daftarKrsInternal = new ArrayList<>(KrsData.createInternal());
    private final List<Krs> daftarKrsPublished = new ArrayList<>(KrsData.createPublished());

    public Pengguna findUserByUsername(String username) {
        for (Mahasiswa mahasiswa : daftarMahasiswa) {
            if (mahasiswa.getUsername().equals(username)) return mahasiswa;
        }
        for (Dosen dosen : daftarDosen) {
            if (dosen.getUsername().equals(username)) return dosen;
        }
        for (Bpap bpap : daftarBpap) {
            if (bpap.getUsername().equals(username)) return bpap;
        }
        for (Dekan dekan : daftarDekan) {
            if (dekan.getUsername().equals(username)) return dekan;
        }
        return null;
    }

    public List<String> getDaftarFakultasForDekan(Dekan dekan) {
        List<String> hasil = new ArrayList<>();
        for (Mahasiswa mahasiswa : daftarMahasiswa) {
            String fakultas = mahasiswa.getFakultas();
            if (fakultas.equals(dekan.getFakultas()) && !hasil.contains(fakultas)) {
                hasil.add(fakultas);
            }
        }
        return hasil;
    }

    public List<String> getDaftarProdi(String fakultas) {
        List<String> hasil = new ArrayList<>();
        for (Mahasiswa mahasiswa : daftarMahasiswa) {
            if (mahasiswa.getFakultas().equals(fakultas) && !hasil.contains(mahasiswa.getProdi())) {
                hasil.add(mahasiswa.getProdi());
            }
        }
        return hasil;
    }

    public List<Mahasiswa> getMahasiswaByFakultasAndProdi(String fakultas, String prodi) {
        List<Mahasiswa> hasil = new ArrayList<>();
        for (Mahasiswa mahasiswa : daftarMahasiswa) {
            if (mahasiswa.getFakultas().equals(fakultas) && mahasiswa.getProdi().equals(prodi)) {
                hasil.add(mahasiswa);
            }
        }
        return hasil;
    }

    public List<Krs> getKrsByMahasiswa(String nim) {
        List<Krs> hasil = new ArrayList<>();
        for (Krs krs : daftarKrsInternal) {
            if (krs.getNim().equals(nim)) hasil.add(krs.copy());
        }
        return hasil;
    }

    public String getNamaMatkul(String kodeMatkul) {
        for (Krs krs : daftarKrsInternal) {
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
        for (Krs krs : daftarKrsInternal) {
            if (krs.getKodeMatkul().equals(kodeMatkul)) hasil.add(krs);
        }
        return hasil;
    }

    public List<String> getDaftarMatkul() {
        List<String> hasil = new ArrayList<>();
        for (Krs krs : daftarKrsInternal) {
            if (!hasil.contains(krs.getKodeMatkul())) hasil.add(krs.getKodeMatkul());
        }
        return hasil;
    }

    public boolean isMatkulPublished(String kodeMatkul) {
        int internalCount = 0;
        int publishedCount = 0;
        for (Krs krs : daftarKrsInternal) {
            if (!krs.getKodeMatkul().equals(kodeMatkul)) continue;
            internalCount++;
            Krs published = findPublishedRecord(krs);
            if (published == null || !hasSameGrades(krs, published)) return false;
        }
        for (Krs krs : daftarKrsPublished) {
            if (krs.getKodeMatkul().equals(kodeMatkul)) publishedCount++;
        }
        return internalCount > 0 && internalCount == publishedCount;
    }

    public void publishMatkul(String kodeMatkul) {
        List<Krs> hasil = new ArrayList<>();
        for (Krs krs : daftarKrsPublished) {
            if (!krs.getKodeMatkul().equals(kodeMatkul)) hasil.add(krs);
        }
        for (Krs krs : daftarKrsInternal) {
            if (krs.getKodeMatkul().equals(kodeMatkul)) hasil.add(krs.copy());
        }
        KrsData.savePublished(hasil);
        daftarKrsPublished.clear();
        daftarKrsPublished.addAll(hasil);
    }

    public List<String> getDaftarPeriode(String nim) {
        List<String> hasil = new ArrayList<>();
        for (Krs krs : daftarKrsInternal) {
            if (krs.getNim().equals(nim) && !hasil.contains(krs.getPeriode())) hasil.add(krs.getPeriode());
        }
        return hasil;
    }

    public List<Krs> getKrsByPeriode(String nim, String periode) {
        List<Krs> hasil = new ArrayList<>();
        for (Krs internal : daftarKrsInternal) {
            if (!internal.getNim().equals(nim) || !internal.getPeriode().equals(periode)) continue;
            Krs published = findPublishedRecord(internal);
            hasil.add(published == null ? new Krs(
                    internal.getNim(),
                    internal.getTahunAjaran(),
                    internal.getSemester(),
                    internal.getKodeMatkul(),
                    internal.getNamaMatkul(),
                    internal.getSks(),
                    internal.getNidnDosen()
            ) : published.copy());
        }
        return hasil;
    }

    public void updateNilai(Krs krs, double tugas, double uts, double uas) {
        krs.isiNilai(tugas, uts, uas);
        KrsData.saveInternal(daftarKrsInternal);
    }

    private Krs findPublishedRecord(Krs internal) {
        for (Krs published : daftarKrsPublished) {
            if (published.getNim().equals(internal.getNim())
                    && published.getTahunAjaran().equals(internal.getTahunAjaran())
                    && published.getSemester().equals(internal.getSemester())
                    && published.getKodeMatkul().equals(internal.getKodeMatkul())) {
                return published;
            }
        }
        return null;
    }

    private boolean hasSameGrades(Krs internal, Krs published) {
        return internal.isSudahDinilai() == published.isSudahDinilai()
                && Double.compare(internal.getNilaiTugas(), published.getNilaiTugas()) == 0
                && Double.compare(internal.getNilaiUts(), published.getNilaiUts()) == 0
                && Double.compare(internal.getNilaiUas(), published.getNilaiUas()) == 0;
    }
}
