package repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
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

public class Database implements
        NilaiRepository,
        AuthRepository,
        KhsRepository,
        PeriodeRepository,
        AcademicRepository {
    private static final Path DIREKTORI_DATA_DUMMY = Path.of("data", "seed");

    private final List<User> users = new ArrayList<>();
    private final List<Mahasiswa> mahasiswa = new ArrayList<>();
    private final List<Dosen> dosen = new ArrayList<>();
    private final List<Prodi> prodi = new ArrayList<>();
    private final List<Periode> periode = new ArrayList<>();
    private final List<Kelas> kelas = new ArrayList<>();
    private final Map<String, Map<String, Nilai>> nilaiPerKelas = new LinkedHashMap<>();
    private final Path direktoriPenyimpanan;
    private boolean penyimpananAktif;

    public Database() {
        this(Path.of("data"));
    }

    public Database(Path direktoriPenyimpanan) {
        this.direktoriPenyimpanan = direktoriPenyimpanan;
    }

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
        Map<String, Nilai> nilaiKelas =
                nilaiPerKelas.computeIfAbsent(kelas.id(), key -> new LinkedHashMap<>());
        Nilai sebelumnya = nilaiKelas.put(nilai.nim(), nilai);
        if (penyimpananAktif) {
            try {
                simpanNilaiKelas(kelas);
            } catch (IllegalStateException e) {
                if (sebelumnya == null) {
                    nilaiKelas.remove(nilai.nim());
                    if (nilaiKelas.isEmpty()) {
                        nilaiPerKelas.remove(kelas.id());
                    }
                } else {
                    nilaiKelas.put(nilai.nim(), sebelumnya);
                }
                throw e;
            }
        }
    }

    public void setKelasPublished(Kelas kelas, boolean published) {
        if (kelas == null) {
            throw new IllegalArgumentException("Kelas wajib diisi.");
        }
        boolean sebelumnya = kelas.published();
        kelas.setPublished(published);
        if (penyimpananAktif) {
            try {
                simpanSemuaStatusKelas();
            } catch (IllegalStateException e) {
                kelas.setPublished(sebelumnya);
                throw e;
            }
        }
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
        return buatDataDummy(Path.of("data"));
    }

    public static Database buatDataDummy(Path direktoriPenyimpanan) {
        Database database = new Database(direktoriPenyimpanan);
        database.muatDataDummy(DIREKTORI_DATA_DUMMY);
        database.muatDataTersimpan();
        database.penyimpananAktif = true;
        return database;
    }

    private void muatDataDummy(Path direktori) {
        muatProdi(direktori.resolve("prodi.csv"));
        muatPeriode(direktori.resolve("periode.csv"));
        muatAkun(direktori.resolve("akun.csv"));
        muatDosen(direktori.resolve("dosen.csv"));
        muatMahasiswa(direktori.resolve("mahasiswa.csv"));
        muatKelas(direktori.resolve("kelas.csv"));
    }

    private void muatProdi(Path file) {
        for (String[] kolom : bacaCsv(file, "id", "nama", "fakultas")) {
            addProdi(new Prodi(kolom[0], kolom[1], kolom[2]));
        }
    }

    private void muatPeriode(Path file) {
        List<String[]> baris = bacaCsv(file, "tahunAjaran", "semester");
        for (int i = 0; i < baris.size(); i++) {
            String[] kolom = baris.get(i);
            Periode.Semester semester = parseEnum(
                    Periode.Semester.class, kolom[1], file, i + 2);
            addPeriode(new Periode(kolom[0], semester));
        }
    }

    private void muatAkun(Path file) {
        List<String[]> baris = bacaCsv(file, "id", "username", "password", "tipe");
        for (int i = 0; i < baris.size(); i++) {
            String[] kolom = baris.get(i);
            User.TipeAkun tipe = parseEnum(User.TipeAkun.class, kolom[3], file, i + 2);
            addUser(new User(kolom[0], kolom[1], kolom[2], tipe));
        }
    }

    private void muatDosen(Path file) {
        List<String[]> baris = bacaCsv(
                file, "nidn", "nama", "prodiId", "jabatan", "prodiJabatan", "fakultasJabatan");
        for (int i = 0; i < baris.size(); i++) {
            String[] kolom = baris.get(i);
            int nomorBaris = i + 2;
            User akun = findUserById(kolom[0])
                    .filter(data -> data.tipeAkun() == User.TipeAkun.DOSEN)
                    .orElseThrow(() -> formatPenyimpananError(file, nomorBaris));
            if (findProdiById(kolom[2]).isEmpty()) {
                throw formatPenyimpananError(file, nomorBaris);
            }
            Dosen.Jabatan jabatan = parseEnum(Dosen.Jabatan.class, kolom[3], file, nomorBaris);
            addDosen(new Dosen(
                    kolom[0],
                    akun.username(),
                    akun.password(),
                    kolom[1],
                    kolom[2],
                    jabatan,
                    nilaiOpsional(kolom[4]),
                    nilaiOpsional(kolom[5])));
        }
    }

    private void muatMahasiswa(Path file) {
        List<String[]> baris = bacaCsv(
                file, "nim", "nama", "prodiId", "nidnDosenPA");
        for (int i = 0; i < baris.size(); i++) {
            String[] kolom = baris.get(i);
            int nomorBaris = i + 2;
            User akun = findUserById(kolom[0])
                    .filter(data -> data.tipeAkun() == User.TipeAkun.MAHASISWA)
                    .orElseThrow(() -> formatPenyimpananError(file, nomorBaris));
            if (findProdiById(kolom[2]).isEmpty()
                    || findDosenByNidn(kolom[3]).isEmpty()) {
                throw formatPenyimpananError(file, nomorBaris);
            }
            addMahasiswa(new Mahasiswa(
                    kolom[0],
                    akun.username(),
                    akun.password(),
                    kolom[1],
                    kolom[2],
                    kolom[3]));
        }
    }

    private void muatKelas(Path file) {
        List<String[]> baris = bacaCsv(
                file, "kode", "namaMatkul", "sks", "periodeId",
                "prodiId", "nidnPengampu", "published");
        for (int i = 0; i < baris.size(); i++) {
            String[] kolom = baris.get(i);
            int nomorBaris = i + 2;
            Periode periodeData = findPeriodeById(kolom[3])
                    .orElseThrow(() -> formatPenyimpananError(file, nomorBaris));
            if (findProdiById(kolom[4]).isEmpty()
                    || findDosenByNidn(kolom[5]).isEmpty()) {
                throw formatPenyimpananError(file, nomorBaris);
            }
            int sks;
            try {
                sks = Integer.parseInt(kolom[2]);
            } catch (NumberFormatException e) {
                throw formatPenyimpananError(file, nomorBaris);
            }
            boolean published = parseBoolean(kolom[6], file, nomorBaris);
            addKelas(new Kelas(
                    kolom[0], kolom[1], sks, periodeData, kolom[4], kolom[5], published));
        }
    }

    private List<String[]> bacaCsv(Path file, String... header) {
        try {
            List<String> baris = Files.readAllLines(file, StandardCharsets.UTF_8);
            if (baris.isEmpty() || !Arrays.equals(parseBarisCsv(baris.get(0), file, 1), header)) {
                throw formatPenyimpananError(file, 1);
            }
            List<String[]> hasil = new ArrayList<>();
            for (int i = 1; i < baris.size(); i++) {
                String[] kolom = parseBarisCsv(baris.get(i), file, i + 1);
                if (kolom.length != header.length) {
                    throw formatPenyimpananError(file, i + 1);
                }
                hasil.add(kolom);
            }
            return hasil;
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Gagal membaca data dummy dari " + file + ": " + e.getMessage(), e);
        }
    }

    private String[] parseBarisCsv(String baris, Path file, int nomorBaris) {
        List<String> kolom = new ArrayList<>();
        StringBuilder nilai = new StringBuilder();
        boolean dalamKutip = false;
        boolean kutipDitutup = false;
        for (int i = 0; i < baris.length(); i++) {
            char karakter = baris.charAt(i);
            if (dalamKutip) {
                if (karakter == '"') {
                    if (i + 1 < baris.length() && baris.charAt(i + 1) == '"') {
                        nilai.append('"');
                        i++;
                    } else {
                        dalamKutip = false;
                        kutipDitutup = true;
                    }
                } else {
                    nilai.append(karakter);
                }
            } else if (karakter == ',') {
                kolom.add(nilai.toString());
                nilai.setLength(0);
                kutipDitutup = false;
            } else if (karakter == '"' && nilai.length() == 0 && !kutipDitutup) {
                dalamKutip = true;
            } else if (kutipDitutup) {
                throw formatPenyimpananError(file, nomorBaris);
            } else if (karakter == '"') {
                throw formatPenyimpananError(file, nomorBaris);
            } else {
                nilai.append(karakter);
            }
        }
        if (dalamKutip) {
            throw formatPenyimpananError(file, nomorBaris);
        }
        kolom.add(nilai.toString());
        return kolom.toArray(new String[0]);
    }

    private <T extends Enum<T>> T parseEnum(
            Class<T> jenis, String nilai, Path file, int nomorBaris) {
        try {
            return Enum.valueOf(jenis, nilai);
        } catch (IllegalArgumentException e) {
            throw formatPenyimpananError(file, nomorBaris);
        }
    }

    private boolean parseBoolean(String nilai, Path file, int nomorBaris) {
        if (!"true".equals(nilai) && !"false".equals(nilai)) {
            throw formatPenyimpananError(file, nomorBaris);
        }
        return Boolean.parseBoolean(nilai);
    }

    private String nilaiOpsional(String nilai) {
        return nilai.isBlank() ? null : nilai;
    }

    private void muatDataTersimpan() {
        muatNilaiPerKelas();
        muatNilaiLegacy();
        muatStatusKelas();
    }

    private void muatNilaiPerKelas() {
        for (Kelas kelasData : kelas) {
            Path file = fileNilaiKelas(kelasData);
            if (Files.exists(file)) {
                muatBarisNilaiKelas(file, kelasData);
            }
        }
    }

    private void muatBarisNilaiKelas(Path file, Kelas kelasData) {
        try {
            List<String> baris = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 1; i < baris.size(); i++) {
                int nomorBaris = i + 1;
                String[] kolom = baris.get(i).split(",", -1);
                if (kolom.length != 4) {
                    throw formatPenyimpananError(file, nomorBaris);
                }
                Mahasiswa mahasiswaData = findMahasiswaByNim(kolom[0])
                        .filter(data -> data.prodiId().equals(kelasData.prodiId()))
                        .orElseThrow(() -> formatPenyimpananError(file, nomorBaris));
                double tugas = parseNilai(kolom[1], file, nomorBaris);
                double uts = parseNilai(kolom[2], file, nomorBaris);
                double uas = parseNilai(kolom[3], file, nomorBaris);
                nilaiPerKelas.computeIfAbsent(kelasData.id(), key -> new LinkedHashMap<>())
                        .put(mahasiswaData.nim(), new Nilai(mahasiswaData.nim(), tugas, uts, uas));
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Gagal membaca data nilai dari " + file + ": " + e.getMessage(), e);
        }
    }

    private void muatNilaiLegacy() {
        Path file = direktoriPenyimpanan.resolve("nilai.csv");
        if (!Files.exists(file)) {
            return;
        }
        try {
            List<String> baris = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 1; i < baris.size(); i++) {
                int nomorBaris = i + 1;
                String[] kolom = baris.get(i).split(",", -1);
                if (kolom.length != 5) {
                    throw formatPenyimpananError(file, nomorBaris);
                }
                Kelas kelasData = findKelasById(kolom[0])
                        .orElseThrow(() -> formatPenyimpananError(file, nomorBaris));
                if (Files.exists(fileNilaiKelas(kelasData))) {
                    continue;
                }
                Mahasiswa mahasiswaData = findMahasiswaByNim(kolom[1])
                        .filter(data -> data.prodiId().equals(kelasData.prodiId()))
                        .orElseThrow(() -> formatPenyimpananError(file, nomorBaris));
                double tugas = parseNilai(kolom[2], file, nomorBaris);
                double uts = parseNilai(kolom[3], file, nomorBaris);
                double uas = parseNilai(kolom[4], file, nomorBaris);
                nilaiPerKelas.computeIfAbsent(kelasData.id(), key -> new LinkedHashMap<>())
                        .put(mahasiswaData.nim(), new Nilai(mahasiswaData.nim(), tugas, uts, uas));
            }
            for (Kelas kelasData : kelas) {
                if (!Files.exists(fileNilaiKelas(kelasData))
                        && !nilaiPerKelas.getOrDefault(kelasData.id(), Map.of()).isEmpty()) {
                    simpanNilaiKelas(kelasData);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Gagal membaca data nilai dari " + file + ": " + e.getMessage(), e);
        }
    }

    private void muatStatusKelas() {
        Path file = direktoriPenyimpanan.resolve("status_kelas.csv");
        if (!Files.exists(file)) {
            return;
        }
        try {
            List<String> baris = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 1; i < baris.size(); i++) {
                int nomorBaris = i + 1;
                String[] kolom = baris.get(i).split(",", -1);
                if (kolom.length != 2
                        || (!kolom[1].equals("true") && !kolom[1].equals("false"))) {
                    throw formatPenyimpananError(file, i + 1);
                }
                Kelas kelasData = findKelasById(kolom[0])
                        .orElseThrow(() -> formatPenyimpananError(file, nomorBaris));
                kelasData.setPublished(Boolean.parseBoolean(kolom[1]));
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Gagal membaca status kelas dari " + file + ": " + e.getMessage(), e);
        }
    }

    private double parseNilai(String nilai, Path file, int nomorBaris) {
        try {
            double hasil = Double.parseDouble(nilai);
            if (!Double.isFinite(hasil) || hasil < 0 || hasil > 100) {
                throw formatPenyimpananError(file, nomorBaris);
            }
            return hasil;
        } catch (NumberFormatException e) {
            throw formatPenyimpananError(file, nomorBaris);
        }
    }

    private IllegalStateException formatPenyimpananError(Path file, int nomorBaris) {
        return new IllegalStateException(
                "Format data tidak valid pada " + file + ", baris " + nomorBaris + ".");
    }

    private void simpanNilaiKelas(Kelas kelasData) {
        Path file = fileNilaiKelas(kelasData);
        List<String> baris = new ArrayList<>();
        baris.add("nim,tugas,uts,uas");
        nilaiPerKelas.getOrDefault(kelasData.id(), Map.of())
                .values()
                .forEach(nilai ->
                        baris.add(nilai.nim()
                                + "," + nilai.tugas()
                                + "," + nilai.uts()
                                + "," + nilai.uas()));
        tulisFile(file, baris, "nilai");
    }

    private Path fileNilaiKelas(Kelas kelasData) {
        String kode = kelasData.kode().replaceAll("[^A-Za-z0-9-]", "");
        String tahunAjaran = kelasData.periode().tahunAjaran();
        String[] rentang = tahunAjaran.split("[/\\\\-]", -1);
        if (rentang.length == 2
                && rentang[0].matches("\\d{4}")
                && rentang[1].matches("\\d{4}")) {
            tahunAjaran = rentang[0].substring(2) + rentang[1].substring(2);
        } else {
            tahunAjaran = tahunAjaran.replaceAll("[^A-Za-z0-9]", "");
        }
        String semester = kelasData.periode().semester().name().toLowerCase();
        return direktoriPenyimpanan.resolve("nilai")
                .resolve(kode + "_" + tahunAjaran + "_" + semester + ".csv");
    }

    private void simpanSemuaStatusKelas() {
        Path file = direktoriPenyimpanan.resolve("status_kelas.csv");
        List<String> baris = new ArrayList<>();
        baris.add("kelasId,published");
        for (Kelas kelasData : kelas) {
            baris.add(kelasData.id() + "," + kelasData.published());
        }
        tulisFile(file, baris, "status kelas");
    }

    private void tulisFile(Path file, List<String> baris, String jenisData) {
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, baris, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Gagal menyimpan " + jenisData + " ke " + file + ": " + e.getMessage(), e);
        }
    }
}
