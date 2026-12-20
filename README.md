# SIPLab - Sistem Informasi Peminjaman Alat Laboratorium

UAS Praktek Pemrograman Berorientasi Obyek (SOB213) - Universitas Muria Kudus
NIM 202553091 - Varian SIPLab - Java Swing + MySQL (JDBC) + OpenPDF

## Kebutuhan
- JDK 17 atau lebih baru
- Maven 3.8+
- Visual Studio Code + Extension Pack for Java
- MySQL 8 (mulai dipakai Hari 2)

## Cara menjalankan (status Hari 1: demo konsol)
```bash
mvn compile
mvn exec:java
```
Atau di VS Code: buka `src/main/java/com/siplab/Main.java`, klik **Run**.

## Konfigurasi MySQL (dipakai mulai Hari 2)
1. Jalankan script `database/siplab.sql` di MySQL.
2. Salin `src/main/resources/db.properties.example` menjadi `db.properties`, lalu isi user/password.

## Struktur package
```
com.siplab
 |- Main
 |- model     Anggota, Mahasiswa, Dosen, Alat, AlatElektronik, AlatNonElektronik,
 |            Petugas, Peminjaman, DetailPeminjaman
 |- dao       (Hari 2+) Dao<T>, AnggotaDao, AlatDao, PeminjamanDao
 |- service   (Hari 4)  PeminjamanService
 |- view      (Hari 2+) form Swing
 |- util      (Hari 2)  Koneksi
```

## Progres harian
- [x] Hari 1: setup, Class Diagram, ERD, class model, demo polymorphism
- [ ] Hari 2: SQL, Koneksi, Dao, login, menu, CRUD Anggota
- [ ] Hari 3: CRUD Alat, validasi, pencarian
- [ ] Hari 4: transaksi master-detail, denda, commit/rollback
- [ ] Hari 5: laporan, exception handling, pengujian, refactoring
