-- =====================================================================
-- SIPLab - Sistem Informasi Peminjaman Alat Laboratorium
-- Script database: DDL 5 tabel + data contoh
-- Cara pakai: mysql -u root -p < database/siplab.sql
-- (script ini membuat ulang database dari nol: aman dipakai untuk memulihkan data)
-- =====================================================================
DROP DATABASE IF EXISTS siplab;
CREATE DATABASE siplab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE siplab;

-- ---------- DDL ----------
CREATE TABLE petugas (
  id       INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(30)  NOT NULL UNIQUE,
  password VARCHAR(64)  NOT NULL,              -- SHA-256 heksadesimal
  nama     VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE anggota (
  id     INT AUTO_INCREMENT PRIMARY KEY,
  nama   VARCHAR(100) NOT NULL,
  no_hp  VARCHAR(15),
  jenis  ENUM('MAHASISWA','DOSEN') NOT NULL,
  nim    VARCHAR(20) UNIQUE,                   -- terisi bila MAHASISWA
  prodi  VARCHAR(50),
  nidn   VARCHAR(20) UNIQUE,                   -- terisi bila DOSEN
  unit   VARCHAR(50)
) ENGINE=InnoDB;

CREATE TABLE alat (
  kode  VARCHAR(10) PRIMARY KEY,
  nama  VARCHAR(100) NOT NULL,
  stok  INT NOT NULL DEFAULT 0,
  jenis ENUM('ELEKTRONIK','NONELEKTRONIK') NOT NULL,
  CONSTRAINT chk_stok CHECK (stok >= 0)
) ENGINE=InnoDB;

CREATE TABLE peminjaman (
  no         VARCHAR(20) PRIMARY KEY,
  tanggal    DATE NOT NULL,
  id_anggota INT NOT NULL,
  id_petugas INT NOT NULL,
  status     ENUM('DIPINJAM','KEMBALI') NOT NULL DEFAULT 'DIPINJAM',
  CONSTRAINT fk_pinjam_anggota FOREIGN KEY (id_anggota) REFERENCES anggota(id),
  CONSTRAINT fk_pinjam_petugas FOREIGN KEY (id_petugas) REFERENCES petugas(id)
) ENGINE=InnoDB;

CREATE TABLE detail_peminjaman (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  no_peminjaman VARCHAR(20) NOT NULL,
  kode_alat     VARCHAR(10) NOT NULL,
  jumlah        INT NOT NULL,
  tgl_kembali   DATE NULL,                     -- NULL selama belum dikembalikan
  denda         INT NOT NULL DEFAULT 0,
  CONSTRAINT chk_jumlah CHECK (jumlah > 0),
  CONSTRAINT fk_detail_pinjam FOREIGN KEY (no_peminjaman) REFERENCES peminjaman(no) ON DELETE CASCADE,
  CONSTRAINT fk_detail_alat   FOREIGN KEY (kode_alat)     REFERENCES alat(kode)
) ENGINE=InnoDB;

-- ---------- Data contoh ----------
-- Petugas (password: admin123 dan petugas123)
INSERT INTO petugas (username, password, nama) VALUES
  ('admin',    SHA2('admin123', 256),    'Petugas Lab'),
  ('petugas2', SHA2('petugas123', 256),  'Amalia Novita Sari');

-- Anggota: 4 mahasiswa + 2 dosen
INSERT INTO anggota (nama, no_hp, jenis, nim, prodi, nidn, unit) VALUES
  ('Budi Santoso',         '081234567890', 'MAHASISWA', '202553091', 'Sistem Informasi',   NULL, NULL),
  ('Citra Lestari',        '081355500112', 'MAHASISWA', '202553102', 'Sistem Informasi',   NULL, NULL),
  ('Dimas Prakoso',        '085712345678', 'MAHASISWA', '202551044', 'Teknik Informatika', NULL, NULL),
  ('Eka Putri',            '087788990011', 'MAHASISWA', '202552017', 'Teknik Elektro',     NULL, NULL),
  ('Dr. Ani Wijaya',       '081298765432', 'DOSEN',     NULL, NULL, '0612058801', 'Fakultas Teknik'),
  ('Rudi Hartono, M.Kom.', '081311223344', 'DOSEN',     NULL, NULL, '0620017502', 'Program Studi Sistem Informasi');

-- Alat: 3 elektronik + 3 non-elektronik (stok = stok tersedia saat ini, sudah dikurangi pinjaman aktif)
INSERT INTO alat (kode, nama, stok, jenis) VALUES
  ('E01', 'Multimeter Digital', 4,  'ELEKTRONIK'),
  ('E02', 'Osiloskop',          2,  'ELEKTRONIK'),
  ('E03', 'Power Supply DC',    3,  'ELEKTRONIK'),
  ('N01', 'Penggaris Siku',     10, 'NONELEKTRONIK'),
  ('N02', 'Obeng Set',          6,  'NONELEKTRONIK'),
  ('N03', 'Tang Kombinasi',     8,  'NONELEKTRONIK');

-- 3 transaksi peminjaman
-- PJM-0001: mahasiswa (lama pinjam 3 hari, jatuh tempo 2026-12-04), kembali 2026-12-06 = terlambat 2 hari
--           denda E01: 2 x 1 x 5000 = 10000 ; denda N01: 2 x 1 x 2000 = 4000
INSERT INTO peminjaman (no, tanggal, id_anggota, id_petugas, status) VALUES
  ('PJM-0001', '2026-12-01', 1, 1, 'KEMBALI'),
  ('PJM-0002', '2026-12-10', 5, 1, 'DIPINJAM'),
  ('PJM-0003', '2026-12-15', 2, 2, 'DIPINJAM');

INSERT INTO detail_peminjaman (no_peminjaman, kode_alat, jumlah, tgl_kembali, denda) VALUES
  ('PJM-0001', 'E01', 1, '2026-12-06', 10000),
  ('PJM-0001', 'N01', 1, '2026-12-06', 4000),
  ('PJM-0002', 'E02', 1, NULL, 0),
  ('PJM-0002', 'N02', 2, NULL, 0),
  ('PJM-0003', 'E01', 1, NULL, 0);
