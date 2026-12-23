# SIPLab - Sistem Informasi Peminjaman Alat Laboratorium

UAS Praktek Pemrograman Berorientasi Obyek (SOB213) - Universitas Muria Kudus
NIM 202553091 - Varian SIPLab - Java Swing + MySQL (JDBC) + OpenPDF

## Kebutuhan
- JDK 17 atau lebih baru
- Maven 3.8+
- Visual Studio Code + Extension Pack for Java
- MySQL 8 (mulai dipakai Hari 2)

## Konfigurasi MySQL
1. Pastikan MySQL 8 berjalan, lalu jalankan script (membuat database `siplab` beserta data contoh):
   ```bash
   mysql -u root -p < database/siplab.sql
   ```
2. Buka `src/main/resources/db.properties`, sesuaikan `db.user` dan `db.password`.
   (File contoh: `db.properties.example`.)

## Cara menjalankan
```bash
mvn compile
mvn exec:java
```
Atau di VS Code: buka `src/main/java/com/siplab/Main.java`, klik **Run**.
Login bawaan: username `admin`, password `admin123`.

Demo konsol polymorphism (Hari 1):
```bash
mvn exec:java -Dexec.args="--demo"
```

## Pesan bila MySQL tidak terhubung
Aplikasi menampilkan dialog "Koneksi database gagal" berisi petunjuk, bukan stack trace.

## Struktur package
```
com.siplab
 |- Main
 |- model     Anggota, Mahasiswa, Dosen, Alat, AlatElektronik, AlatNonElektronik,
 |            Petugas, Peminjaman, DetailPeminjaman
 |- dao       Dao<T>, AnggotaDao, PetugasDao (Hari 2) | AlatDao (Hari 3) | PeminjamanDao (Hari 4)
 |- service   PeminjamanService (Hari 4)
 |- view      LoginForm, MenuUtama, FormAnggota (Hari 2) | FormAlat (Hari 3) | FormTransaksi (Hari 4)
 |- util      Koneksi, Sesi, Validasi, Format, LaporanPdf

Hari 5: view/FormLaporan, view/Ui, model/RekapAnggota
```

## Progres harian
- [x] Hari 1: setup, Class Diagram, ERD, class model, demo polymorphism
- [x] Hari 2: SQL, Koneksi, Dao, login, menu, CRUD Anggota
- [x] Hari 3: CRUD Alat, validasi, pencarian
- [x] Hari 4: transaksi master-detail, denda, commit/rollback
- [x] Hari 5: laporan, exception handling, pengujian, refactoring
