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
│   ├── DosenController.java
│   ├── MahasiswaController.java
│   └── MainController.java
├── model/
│   ├── Dosen.java
│   ├── Krs.java
│   ├── Mahasiswa.java
│   └── Pengguna.java
├── repository/
│   ├── KhsRepository.java
│   └── data/
│       ├── JsonData.java
│       ├── DosenData.java
│       ├── KrsData.java
│       ├── MahasiswaData.java
│       ├── dosen.json
│       ├── krs.json
│       └── mahasiswa.json
└── view/
    ├── DosenView.java
    ├── LoginView.java
    ├── MahasiswaView.java
    └── MainView.java
```

## Tanggung Jawab

- **Model** (`model/`): entitas pengguna, dosen, mahasiswa, dan KRS beserta perhitungan nilai.
- **View** (`view/`): menampilkan menu dan hasil serta membaca input CLI.
- **Controller** (`controller/`): mengatur alur login, menu, input nilai, dan permintaan KHS.
- **Repository** (`repository/`): menyediakan operasi pengambilan dan pembaruan data. Data mahasiswa, dosen, dan KRS berada di file JSON pada `repository/data/`.
- **Main**: merangkai dependensi dan memulai controller.

## Menjalankan Program

Gunakan JDK 17 atau lebih baru dari direktori project:

```sh
javac -d out Main.java
java -cp out Main
```

## Alur Program

Menu utama menyediakan login dan keluar. Setelah login, dosen dapat melihat atau menginput nilai untuk mata kuliah yang diampu; mahasiswa dapat meminta KHS berdasarkan periode. Logout akan mengembalikan pengguna ke menu utama. Pada pilihan mata kuliah, mahasiswa, atau periode, input `x` kembali satu tingkat.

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
