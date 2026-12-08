# Sistem Kartu Hasil Studi (KHS) – CLI Java

| No. | Topik | Nama |
|---|---|---|
| 1 | Class Pengguna | Theo |
| 2 | Class Dosen | Christian |
| 3 | Class Mahasiswa | Naomi |
| 4 | Class Main & Pengelola Data | Hanum |

Program CLI untuk mengelola nilai dan KHS. Program menerapkan OOP dan MVC; data dibaca dari dan disimpan ke file JSON pada `repository/data/`.

## Struktur Project

```text
khs/
├── Main.java
├── controller/
│   ├── BpapController.java
│   ├── DekanController.java
│   ├── DosenController.java
│   ├── MahasiswaController.java
│   └── MainController.java
├── model/
│   ├── Bpap.java
│   ├── Dekan.java
│   ├── Dosen.java
│   ├── Krs.java
│   ├── Mahasiswa.java
│   └── Pengguna.java
├── repository/
│   ├── KhsRepository.java
│   └── data/
│       ├── JsonData.java
│       ├── BpapData.java
│       ├── DekanData.java
│       ├── DosenData.java
│       ├── KrsData.java
│       ├── MahasiswaData.java
│       ├── dosen.json
│       ├── bpap.json
│       ├── dekan.json
│       ├── krs-internal.json
│       ├── krs-published.json
│       └── mahasiswa.json
├── service/
│   └── AuthService.java
└── view/
    ├── BpapView.java
    ├── DekanView.java
    ├── DosenView.java
    ├── LoginView.java
    ├── MahasiswaView.java
    └── MainView.java
```

## Tanggung Jawab

- **Model** (`model/`): entitas pengguna, dosen, mahasiswa, BPAP, Dekan, dan KRS beserta perhitungan nilai.
- **View** (`view/`): menampilkan menu dosen, mahasiswa, BPAP, Dekan, login, dan hasil serta membaca input CLI.
- **Controller** (`controller/`): mengatur alur login, menu, input nilai, publikasi nilai, permintaan KHS, dan akses scorecard Dekan.
- **Repository** (`repository/`): menyediakan operasi pengambilan dan pembaruan data. Nilai internal dosen disimpan dalam `krs-internal.json`; salinan yang telah diterbitkan BPAP disimpan terpisah dalam `krs-published.json`.
- **Service** (`service/`): menangani autentikasi pengguna.
- **Main**: merangkai dependensi dan memulai controller.

## Menjalankan Program

Gunakan JDK 17 atau lebih baru dari direktori project:

```sh
javac -d out Main.java
java -cp out Main
```

## Alur Program

Menu utama menyediakan login dan keluar. Dosen dapat melihat atau menginput nilai untuk mata kuliah yang diampu; saat memilih mahasiswa, opsi `0` mengaktifkan mode antrean untuk memasukkan nilai semua mahasiswa secara berurutan. Perubahan nilai hanya masuk ke data internal. BPAP memilih mata kuliah dan menerbitkan atau menerbitkan ulang tabel nilainya; mahasiswa hanya melihat nilai dari publikasi terakhir. Dekan dapat menelusuri mahasiswa di fakultasnya melalui pilihan fakultas, prodi, lalu mahasiswa, dan melihat scorecard dari data internal termasuk nilai yang belum dipublikasikan. Mahasiswa, dosen, dan Dekan saat ini berada di fakultas FSKOM. Logout mengembalikan pengguna ke menu utama. Pada pilihan mata kuliah, mahasiswa, prodi, atau fakultas, input `x` kembali satu tingkat atau keluar.

Akun BPAP awal: username `bpap001`, password `bpap123` (dapat diubah pada `repository/data/bpap.json`).
Akun Dekan awal: username `dekan001`, password `dekan123` (dapat diubah pada `repository/data/dekan.json`).

## Aturan Penilaian

**Total nilai** = 50% Tugas + 25% UTS + 25% UAS

| Total Nilai | Grade | Nilai Mutu |
|---|---|---|
| 85–100 | A | 4.0 |
| 80–84 | A- | 3.5 |
| 70–79 | B | 3.0 |
| 65–69 | B- | 2.5 |
| 55–64 | C | 2.0 |
| 40–54 | D | 1.0 |
| 0–39 | E | 0.0 |

- **Bobot** = SKS × Nilai Mutu
- **IPS** = Σ Bobot / Σ SKS, dihitung dari mata kuliah yang sudah dinilai
- **Jumlah SKS** = total SKS semua mata kuliah pada periode tersebut
- Input nilai harus berupa angka 0–100.
