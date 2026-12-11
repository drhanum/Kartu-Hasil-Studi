package repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import model.Dosen;
import model.Kelas;
import model.Mahasiswa;
import model.Nilai;
import model.Periode;
import model.Prodi;
import model.User;

public class Database {
    private final List<User> users = new ArrayList<>();
    private final List<Mahasiswa> mahasiswa = new ArrayList<>();
    private final List<Dosen> dosen = new ArrayList<>();
    private final List<Prodi> prodi = new ArrayList<>();
    private final List<Periode> periode = new ArrayList<>();
    private final List<Kelas> kelas = new ArrayList<>();
    private final Map<String, Map<String, Nilai>> nilaiPerKelas = new LinkedHashMap<>();

    public void addUser(User user) {
        users.removeIf(existing -> existing.id().equals(user.id()));
        users.add(user);
    }

    public void addMahasiswa(Mahasiswa data) {
        mahasiswa.removeIf(existing -> existing.nim().equals(data.nim()));
        mahasiswa.add(data);
        addUser(data);
    }

    public void addDosen(Dosen data) {
        dosen.removeIf(existing -> existing.nidn().equals(data.nidn()));
        dosen.add(data);
        addUser(data);
    }

    public void addProdi(Prodi data) {
        prodi.removeIf(existing -> existing.id().equals(data.id()));
        prodi.add(data);
    }

    public void addPeriode(Periode data) {
        periode.removeIf(existing -> existing.id().equals(data.id()));
        periode.add(data);
    }

    public void addKelas(Kelas data) {
        kelas.removeIf(existing -> existing.id().equals(data.id()));
        kelas.add(data);
        nilaiPerKelas.putIfAbsent(data.id(), new LinkedHashMap<>());
    }

    public void saveNilai(Kelas kelas, Nilai nilai) {
        if (kelas == null || nilai == null) {
            throw new IllegalArgumentException("Kelas dan nilai wajib diisi.");
        }
        nilaiPerKelas.computeIfAbsent(kelas.id(), key -> new LinkedHashMap<>())
                .put(nilai.nim(), nilai);
    }

    public List<User> findAllUsers() {
        return List.copyOf(users);
    }

    public Optional<User> findUserById(String id) {
        return users.stream().filter(user -> user.id().equals(id)).findFirst();
    }

    public Optional<User> findUserByUsername(String username) {
        return users.stream()
                .filter(user -> user.username() != null && user.username().equals(username))
                .findFirst();
    }

    public List<Mahasiswa> findAllMahasiswa() {
        return List.copyOf(mahasiswa);
    }

    public Optional<Mahasiswa> findMahasiswaByNim(String nim) {
        return mahasiswa.stream().filter(data -> data.nim().equals(nim)).findFirst();
    }

    public List<Mahasiswa> findMahasiswaByProdiId(String prodiId) {
        return mahasiswa.stream()
                .filter(data -> data.prodiId().equals(prodiId))
                .toList();
    }

    public List<Mahasiswa> findMahasiswaByNidnDosenPA(String nidn) {
        return mahasiswa.stream()
                .filter(data -> data.nidnDosenPA().equals(nidn))
                .toList();
    }

    public List<Dosen> findAllDosen() {
        return List.copyOf(dosen);
    }

    public Optional<Dosen> findDosenByNidn(String nidn) {
        return dosen.stream().filter(data -> data.nidn().equals(nidn)).findFirst();
    }

    public List<Prodi> findAllProdi() {
        return List.copyOf(prodi);
    }

    public Optional<Prodi> findProdiById(String id) {
        return prodi.stream().filter(data -> data.id().equals(id)).findFirst();
    }

    public List<Prodi> findProdiByFakultas(String fakultas) {
        return prodi.stream()
                .filter(data -> data.fakultas().equals(fakultas))
                .toList();
    }

    public List<String> findAllFakultas() {
        return prodi.stream()
                .map(Prodi::fakultas)
                .distinct()
                .toList();
    }

    public List<Periode> findAllPeriode() {
        return List.copyOf(periode);
    }

    public Optional<Periode> findPeriodeById(String id) {
        return periode.stream().filter(data -> data.id().equals(id)).findFirst();
    }

    public List<Kelas> findAllKelas() {
        return List.copyOf(kelas);
    }

    public Optional<Kelas> findKelasById(String id) {
        return kelas.stream().filter(data -> data.id().equals(id)).findFirst();
    }

    public List<Kelas> findKelasByPeriode(Periode targetPeriode) {
        return kelas.stream()
                .filter(data -> data.periode().equals(targetPeriode))
                .toList();
    }

    public List<Kelas> findKelasByDosenAndPeriode(String nidn, Periode targetPeriode) {
        return kelas.stream()
                .filter(data -> data.nidnPengampu().equals(nidn))
                .filter(data -> data.periode().equals(targetPeriode))
                .toList();
    }

    public List<Kelas> findKelasByProdiAndPeriode(String prodiId, Periode targetPeriode) {
        return kelas.stream()
                .filter(data -> data.prodiId().equals(prodiId))
                .filter(data -> data.periode().equals(targetPeriode))
                .toList();
    }

    public List<Kelas> findKelasByFakultasAndPeriode(
            String fakultas, Periode targetPeriode) {
        return kelas.stream()
                .filter(data -> data.periode().equals(targetPeriode))
                .filter(data -> findProdiById(data.prodiId())
                        .map(Prodi::fakultas)
                        .filter(fakultas::equals)
                        .isPresent())
                .toList();
    }

    public List<Nilai> findNilaiByKelas(Kelas kelas) {
        return List.copyOf(nilaiPerKelas
                .getOrDefault(kelas.id(), Map.of())
                .values());
    }

    public Optional<Nilai> findNilaiByNimAndKelas(String nim, Kelas kelas) {
        return Optional.ofNullable(nilaiPerKelas
                .getOrDefault(kelas.id(), Map.of())
                .get(nim));
    }

    public List<Nilai> findNilaiByNim(String nim) {
        return nilaiPerKelas.values().stream()
                .map(byNim -> byNim.get(nim))
                .filter(value -> value != null)
                .toList();
    }

    public static Database buatDataDummy() {
        Database database = new Database();
        Prodi ti = new Prodi("TI", "Teknik Informatika", "Fakultas Teknologi");
        Prodi si = new Prodi("SI", "Sistem Informasi", "Fakultas Teknologi");
        Prodi mi = new Prodi("MI", "Matematika", "Fakultas Sains");
        database.addProdi(ti);
        database.addProdi(si);
        database.addProdi(mi);

        Periode ganjil = new Periode("2024/2025", Periode.Semester.GANJIL);
        Periode genap = new Periode("2024/2025", Periode.Semester.GENAP);
        database.addPeriode(ganjil);
        database.addPeriode(genap);

        database.addDosen(new Dosen(
                "D001", "dosen1", "pass123", "Dr. Simon Pranata Barus, S.Kom, M.Kom", "TI",
                Dosen.Jabatan.NONE, null, null));
        database.addDosen(new Dosen(
                "D002", "dosen2", "pass123", "Dr. Kurnia Muludi Siregar, M.Sc", "TI",
                Dosen.Jabatan.KAPRODI, "TI", null));
        database.addDosen(new Dosen(
                "D003", "dosen3", "pass123", "Eliando Kilapong, S.Kom, M.Ti", "SI",
                Dosen.Jabatan.DEKAN, null, "Fakultas Teknologi"));
        database.addDosen(new Dosen(
                "D004", "dosen4", "pass123", "Ary Budi Warsito, S.Kom, M.Kom", "SI",
                Dosen.Jabatan.NONE, null, null));
        database.addDosen(new Dosen(
                "D005", "dosen5", "pass123", "Prya Artha Widjaya, S.T, MIT", "MI",
                Dosen.Jabatan.NONE, null, null));

        database.addMahasiswa(new Mahasiswa(
                "2401001", "mhs2401001", "pass123", "Dwi Riani Hanum", "TI", "D001"));
        database.addMahasiswa(new Mahasiswa(
                "2401002", "mhs2401002", "pass123", "Naomi Najla Meuthia", "TI", "D002"));
        database.addMahasiswa(new Mahasiswa(
                "2402001", "mhs2402001", "pass123", "Christian Mulyawan", "SI", "D003"));
        database.addMahasiswa(new Mahasiswa(
                "2402002", "mhs2402002", "pass123", "Theophilus Conary Chang", "SI", "D004"));
        database.addMahasiswa(new Mahasiswa(
                "2403001", "mhs2403001", "pass123", "Afif Yulistian", "MI", "D005"));
        database.addMahasiswa(new Mahasiswa(
                "2403002", "mhs2403002", "pass123", "Raditya Dika", "MI", "D005"));
        database.addUser(new User(
                "BPAP01", "bpap", "pass123", User.TipeAkun.BPAP));

        Kelas pboGanjil = new Kelas(
                "IF201", "Pemrograman Berorientasi Objek", 3, ganjil, "TI", "D002", false);
        Kelas basisDataGanjil = new Kelas(
                "SI201", "Basis Data", 3, ganjil, "SI", "D004", false);
        Kelas matematikaGanjil = new Kelas(
                "MA101", "Kalkulus Dasar", 2, ganjil, "MI", "D005", false);
        Kelas strukturDataGenap = new Kelas(
                "IF202", "Struktur Data", 3, genap, "TI", "D001", false);
        Kelas basisDataGenap = new Kelas(
                "SI201", "Basis Data", 3, genap, "SI", "D003", false);
        Kelas matematikaGenap = new Kelas(
                "MA101", "Matematika Diskrit", 2, genap, "MI", "D005", false);
        database.addKelas(pboGanjil);
        database.addKelas(basisDataGanjil);
        database.addKelas(matematikaGanjil);
        database.addKelas(strukturDataGenap);
        database.addKelas(basisDataGenap);
        database.addKelas(matematikaGenap);

        // database.saveNilai(pboGanjil, new Nilai("2401001", 88, 82, 91));
        // database.saveNilai(pboGanjil, new Nilai("2401002", 75, 79, 80));
        // database.saveNilai(basisDataGanjil, new Nilai("2402001", 92, 90, 94));
        // database.saveNilai(basisDataGanjil, new Nilai("2402002", 83, 78, 88));
        return database;
    }
}
