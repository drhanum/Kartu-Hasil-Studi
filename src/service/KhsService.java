package service;

import core.Role;
import core.Session;
import model.Kelas;
import model.Khs;
import model.KhsItem;
import model.Mahasiswa;
import model.Nilai;
import model.Periode;
import model.Prodi;
import repository.KhsRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class KhsService {
    private final KhsRepository repository;

    public KhsService(KhsRepository repository) {
        this.repository = repository;
    }

    public List<Mahasiswa> mahasiswaBimbingan(Session session) {
        requireRole(session, Role.DOSEN);
        return repository.findMahasiswaByNidnDosenPA(session.getUserId());
    }

    public List<Mahasiswa> mahasiswaProdi(Session session) {
        requireRole(session, Role.KAPRODI);
        return repository.findMahasiswaByProdiId(session.getProdiId());
    }

    public List<Mahasiswa> mahasiswaFakultas(Session session, String prodiId) {
        requireRole(session, Role.DEKAN);
        boolean prodiDalamFakultas = repository.findProdiById(prodiId)
                .map(Prodi::fakultas)
                .filter(fakultas -> Objects.equals(fakultas, session.getFakultasId()))
                .isPresent();
        if (!prodiDalamFakultas) {
            throw new IllegalArgumentException(
                    "Program studi berada di luar lingkup fakultas Anda.");
        }
        return repository.findMahasiswaByProdiId(prodiId);
    }

    public List<Mahasiswa> mahasiswaYangBolehDilihat(Session session) {
        if (session == null || session.getActiveRole() == null) {
            throw new IllegalArgumentException("Peran aktif tidak tersedia.");
        }
        return switch (session.getActiveRole()) {
            case MAHASISWA -> repository.findMahasiswaByNim(session.getUserId())
                    .map(List::of)
                    .orElseGet(List::of);
            case DOSEN -> mahasiswaBimbingan(session);
            case KAPRODI -> mahasiswaProdi(session);
            case DEKAN -> {
                List<Mahasiswa> hasil = new ArrayList<>();
                for (Prodi prodi : prodiDiFakultas(session)) {
                    hasil.addAll(repository.findMahasiswaByProdiId(prodi.id()));
                }
                yield List.copyOf(hasil);
            }
            case BPAP -> throw new IllegalArgumentException(
                    "BPAP tidak memiliki akses melihat KHS.");
        };
    }

    public void cekBolehLihat(Session session, Mahasiswa mahasiswa) {
        boolean boleh = mahasiswa != null
                && mahasiswaYangBolehDilihat(session).stream()
                .anyMatch(data -> data.nim().equals(mahasiswa.nim()));
        if (!boleh) {
            throw new IllegalArgumentException(
                    "Mahasiswa berada di luar lingkup akses Anda.");
        }
    }

    public List<Prodi> prodiDiFakultas(Session session) {
        requireRole(session, Role.DEKAN);
        return repository.findProdiByFakultas(session.getFakultasId());
    }

    public Khs getKhs(Session session, String nim, Periode periode) {
        Mahasiswa mahasiswa = repository.findMahasiswaByNim(nim)
                .orElseThrow(() ->
                        new IllegalArgumentException("Mahasiswa tidak ditemukan."));
        cekBolehLihat(session, mahasiswa);

        List<KhsItem> items = new ArrayList<>();
        for (Kelas kelas : repository.findKelasByPeriode(periode)) {
            if (!kelas.prodiId().equals(mahasiswa.prodiId()) || !kelas.published()) {
                continue;
            }
            Nilai nilai = repository.findNilaiByNimAndKelas(nim, kelas).orElse(null);
            if (nilai != null) {
                items.add(new KhsItem(kelas, nilai));
            }
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("KHS belum dipublish");
        }

        double totalBobotSks = items.stream()
                .mapToDouble(item ->
                        item.nilai().bobot() * item.kelas().sks())
                .sum();
        int totalSks = items.stream()
                .mapToInt(item -> item.kelas().sks())
                .sum();
        double ips = Math.round((totalBobotSks / totalSks) * 100.0) / 100.0;
        return new Khs(mahasiswa, periode, items, ips);
    }

    private void requireRole(Session session, Role role) {
        if (session == null || session.getActiveRole() != role) {
            throw new IllegalArgumentException("Aksi tidak sesuai dengan peran aktif.");
        }
    }
}
