-- =====================================================================
-- SIRental - Sistem Informasi Rental Kamera
-- UAS Praktek PBO (SOB213) - Varian digit NIM 6/7: Rental Kamera
-- MySQL 8 / MariaDB, engine InnoDB
-- Cara pakai:  mysql -u root -p < si_rental.sql
-- =====================================================================

DROP DATABASE IF EXISTS si_rental;
CREATE DATABASE si_rental CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE si_rental;

-- ---------------------------------------------------------------------
-- 1. petugas (pengguna aplikasi, diisi lewat script ini)
-- ---------------------------------------------------------------------
CREATE TABLE petugas (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(30)  NOT NULL UNIQUE,
    password  VARCHAR(64)  NOT NULL,          -- SHA-256 (hex)
    nama      VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2. penyewa (master 1) - kolom jenis: MAHASISWA / UMUM
-- ---------------------------------------------------------------------
CREATE TABLE penyewa (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    jenis     ENUM('MAHASISWA','UMUM') NOT NULL,
    nama      VARCHAR(100) NOT NULL,
    no_hp     VARCHAR(20)  NOT NULL,
    nim       VARCHAR(20)  NULL,              -- khusus mahasiswa
    prodi     VARCHAR(50)  NULL,              -- khusus mahasiswa
    no_ktp    VARCHAR(20)  NULL,              -- khusus umum
    instansi  VARCHAR(80)  NULL               -- khusus umum
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3. perlengkapan (master 2) - kolom jenis: KAMERA / AKSESORI
-- ---------------------------------------------------------------------
CREATE TABLE perlengkapan (
    kode        VARCHAR(10)  PRIMARY KEY,
    jenis       ENUM('KAMERA','AKSESORI') NOT NULL,
    nama        VARCHAR(100) NOT NULL,
    stok        INT          NOT NULL CHECK (stok >= 0),
    harga_sewa  INT          NOT NULL CHECK (harga_sewa >= 0)   -- per unit per hari
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 4. penyewaan (header transaksi)
-- ---------------------------------------------------------------------
CREATE TABLE penyewaan (
    no             VARCHAR(20) PRIMARY KEY,           -- contoh: RNT-20261220-001
    tanggal        DATE        NOT NULL,
    jatuh_tempo    DATE        NOT NULL,
    id_penyewa     INT         NOT NULL,
    id_petugas     INT         NOT NULL,
    total_sewa     INT         NOT NULL DEFAULT 0,
    status         ENUM('DISEWA','SELESAI') NOT NULL DEFAULT 'DISEWA',
    CONSTRAINT fk_sewa_penyewa FOREIGN KEY (id_penyewa) REFERENCES penyewa(id),
    CONSTRAINT fk_sewa_petugas FOREIGN KEY (id_petugas) REFERENCES petugas(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 5. detail_penyewaan (composition di dalam penyewaan)
-- ---------------------------------------------------------------------
CREATE TABLE detail_penyewaan (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    no_penyewaan   VARCHAR(20) NOT NULL,
    kode_alat      VARCHAR(10) NOT NULL,
    jumlah         INT         NOT NULL CHECK (jumlah > 0),
    tgl_kembali    DATE        NULL,
    denda          INT         NOT NULL DEFAULT 0,
    CONSTRAINT fk_det_sewa  FOREIGN KEY (no_penyewaan) REFERENCES penyewaan(no) ON DELETE CASCADE,
    CONSTRAINT fk_det_alat  FOREIGN KEY (kode_alat)    REFERENCES perlengkapan(kode)
) ENGINE=InnoDB;

-- =====================================================================
-- DATA CONTOH
-- =====================================================================

-- Petugas. Password 'admin123' dan 'petugas123' disimpan sebagai hash menggunakan enkripsi SHA-256.
INSERT INTO petugas (username, password, nama) VALUES
 ('admin',   SHA2('admin123', 256),   'Cindy Leryan Amaral'),
 ('petugas', SHA2('petugas123', 256), 'Petugas Rental');

-- Penyewa: 3 mahasiswa + 3 umum
INSERT INTO penyewa (jenis, nama, no_hp, nim, prodi, no_ktp, instansi) VALUES
 ('MAHASISWA','Andi Pratama',   '081234560001','202351001','Sistem Informasi', NULL, NULL),
 ('MAHASISWA','Siti Rahmawati', '081234560002','202351002','Teknik Informatika',NULL, NULL),
 ('MAHASISWA','Budi Santoso',   '081234560003','202351003','Teknik Elektro',    NULL, NULL),
 ('UMUM',     'Rina Wulandari', '081234560004', NULL, NULL,'3319010101900001','Studio Foto Kudus'),
 ('UMUM',     'Dedi Kurniawan', '081234560005', NULL, NULL,'3319010101850002','Event Organizer Muria'),
 ('UMUM',     'Maya Lestari',   '081234560006', NULL, NULL,'3319010101950003','Freelance');

-- Perlengkapan: 3 kamera + 3 aksesori
INSERT INTO perlengkapan (kode, jenis, nama, stok, harga_sewa) VALUES
 ('KMR001','KAMERA',  'Canon EOS 1500D',        5, 100000),
 ('KMR002','KAMERA',  'Sony A6000',             4, 150000),
 ('KMR003','KAMERA',  'Nikon D3500',            3, 120000),
 ('AKS001','AKSESORI','Tripod Manfrotto',       8,  20000),
 ('AKS002','AKSESORI','Lensa 50mm f/1.8',       5,  40000),
 ('AKS003','AKSESORI','Memory Card 64GB',      10,  10000);

-- Transaksi contoh (3 transaksi). Stok sudah disesuaikan dengan transaksi aktif.
--  Total sewa = SUM(harga_sewa x jumlah x lama hari) x (100 - diskon)/100
--  Mahasiswa: lama 3 hari, diskon 20%.  Umum: lama 7 hari, tanpa diskon.
--  Transaksi 1: SELESAI, tepat waktu (tanpa denda): (100.000+20.000) x 3 x 0,8 = 288.000
INSERT INTO penyewaan (no, tanggal, jatuh_tempo, id_penyewa, id_petugas, total_sewa, status) VALUES
 ('RNT-20261201-001','2026-12-01','2026-12-04',1,1, 288000,'SELESAI');
INSERT INTO detail_penyewaan (no_penyewaan, kode_alat, jumlah, tgl_kembali, denda) VALUES
 ('RNT-20261201-001','KMR001',1,'2026-12-04',0),
 ('RNT-20261201-001','AKS001',1,'2026-12-04',0);

--  Transaksi 2: SELESAI, terlambat 2 hari. (150.000+40.000) x 7 = 1.330.000
--  Denda: Kamera Rp25.000/unit/hari, Aksesori Rp5.000/unit/hari => 2 hari: 50.000 + 10.000
INSERT INTO penyewaan (no, tanggal, jatuh_tempo, id_penyewa, id_petugas, total_sewa, status) VALUES
 ('RNT-20261205-001','2026-12-05','2026-12-12',4,1, 1330000,'SELESAI');
INSERT INTO detail_penyewaan (no_penyewaan, kode_alat, jumlah, tgl_kembali, denda) VALUES
 ('RNT-20261205-001','KMR002',1,'2026-12-14',50000),
 ('RNT-20261205-001','AKS002',1,'2026-12-14',10000);

--  Transaksi 3: masih DISEWA (stok berkurang): (120.000+10.000) x 3 x 0,8 = 312.000
INSERT INTO penyewaan (no, tanggal, jatuh_tempo, id_penyewa, id_petugas, total_sewa, status) VALUES
 ('RNT-20261218-001','2026-12-18','2026-12-21',2,2, 312000,'DISEWA');
INSERT INTO detail_penyewaan (no_penyewaan, kode_alat, jumlah, tgl_kembali, denda) VALUES
 ('RNT-20261218-001','KMR003',1,NULL,0),
 ('RNT-20261218-001','AKS003',1,NULL,0);

-- stok KMR003 dan AKS003 berkurang 1 karena transaksi 3 masih berjalan
UPDATE perlengkapan SET stok = stok - 1 WHERE kode IN ('KMR003','AKS003');
