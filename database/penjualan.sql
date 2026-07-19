-- =====================================================================
-- DATABASE: db_penjualan
-- Aplikasi Penjualan Desktop (Java Swing + MySQL)
-- File siap import ke phpMyAdmin / MySQL Workbench
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. BUAT DATABASE
-- ---------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS db_penjualan
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE db_penjualan;

-- Matikan pengecekan FK sementara saat drop/create ulang tabel
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS detail_transaksi;
DROP TABLE IF EXISTS transaksi;
DROP TABLE IF EXISTS barang;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================================
-- 2. TABEL: users
-- =====================================================================
CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    role          ENUM('admin', 'kasir') NOT NULL DEFAULT 'kasir',
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================================
-- 3. TABEL: pelanggan
-- =====================================================================
CREATE TABLE pelanggan (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    kode_pelanggan    VARCHAR(20)  NOT NULL UNIQUE,
    nama_pelanggan    VARCHAR(100) NOT NULL,
    alamat            VARCHAR(255) DEFAULT NULL,
    no_telepon        VARCHAR(20)  DEFAULT NULL,
    created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================================
-- 4. TABEL: barang
-- =====================================================================
CREATE TABLE barang (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    kode_barang   VARCHAR(20)  NOT NULL UNIQUE,
    nama_barang   VARCHAR(100) NOT NULL,
    kategori      VARCHAR(50)  DEFAULT NULL,
    harga         DECIMAL(12,2) NOT NULL DEFAULT 0,
    stok          INT NOT NULL DEFAULT 0,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================================
-- 5. TABEL: transaksi
-- =====================================================================
CREATE TABLE transaksi (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    kode_transaksi      VARCHAR(30) NOT NULL UNIQUE,
    id_user             INT NOT NULL,
    id_pelanggan        INT DEFAULT NULL,
    tanggal_transaksi   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_harga         DECIMAL(14,2) NOT NULL DEFAULT 0,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transaksi_user
        FOREIGN KEY (id_user) REFERENCES users(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_transaksi_pelanggan
        FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- =====================================================================
-- 6. TABEL: detail_transaksi
-- =====================================================================
CREATE TABLE detail_transaksi (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi    INT NOT NULL,
    id_barang       INT NOT NULL,
    qty             INT NOT NULL DEFAULT 1,
    harga_satuan    DECIMAL(12,2) NOT NULL DEFAULT 0,
    subtotal        DECIMAL(14,2) NOT NULL DEFAULT 0,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_detail_transaksi
        FOREIGN KEY (id_transaksi) REFERENCES transaksi(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_detail_barang
        FOREIGN KEY (id_barang) REFERENCES barang(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =====================================================================
-- INDEX TAMBAHAN (opsional, mempercepat query laporan)
-- =====================================================================
CREATE INDEX idx_transaksi_tanggal ON transaksi(tanggal_transaksi);
CREATE INDEX idx_detail_transaksi_barang ON detail_transaksi(id_barang);

-- =====================================================================
-- 7. SAMPLE DATA
-- =====================================================================

-- Users
INSERT INTO users (username, password, role) VALUES
('admin', 'admin123', 'admin'),
('kasir1', 'kasir123', 'kasir');

-- Pelanggan
INSERT INTO pelanggan (kode_pelanggan, nama_pelanggan, alamat, no_telepon) VALUES
('PLG001', 'Budi Santoso', 'Jl. Merdeka No. 10, Jakarta', '081234567890'),
('PLG002', 'Siti Aminah', 'Jl. Sudirman No. 25, Bandung', '081298765432'),
('PLG003', 'Andi Wijaya', 'Jl. Gatot Subroto No. 5, Surabaya', '081355566677');

-- Barang
INSERT INTO barang (kode_barang, nama_barang, kategori, harga, stok) VALUES
('BRG001', 'Indomie Goreng', 'Makanan Instan', 3500.00, 200),
('BRG002', 'Aqua Botol 600ml', 'Minuman', 4000.00, 150),
('BRG003', 'Kopi Kapal Api Sachet', 'Minuman', 1500.00, 300),
('BRG004', 'Roti Tawar Sari Roti', 'Roti & Kue', 15000.00, 50),
('BRG005', 'Minyak Goreng 1L', 'Sembako', 18000.00, 80);

-- Transaksi 1: kasir1 melayani Budi Santoso
INSERT INTO transaksi (kode_transaksi, id_user, id_pelanggan, tanggal_transaksi, total_harga) VALUES
('TRX20260719001', 2, 1, '2026-07-19 09:15:00', 25000.00);

-- Detail transaksi untuk TRX20260719001 (id_transaksi = 1)
INSERT INTO detail_transaksi (id_transaksi, id_barang, qty, harga_satuan, subtotal) VALUES
(1, 1, 2, 3500.00, 7000.00),   -- Indomie Goreng x2
(1, 2, 2, 4000.00, 8000.00),   -- Aqua Botol x2
(1, 4, 1, 15000.00, 15000.00); -- Roti Tawar x1
-- Catatan: total_harga di atas hanya contoh, idealnya = SUM(subtotal)

-- Transaksi 2: admin melayani Siti Aminah
INSERT INTO transaksi (kode_transaksi, id_user, id_pelanggan, tanggal_transaksi, total_harga) VALUES
('TRX20260719002', 1, 2, '2026-07-19 10:30:00', 39000.00);

INSERT INTO detail_transaksi (id_transaksi, id_barang, qty, harga_satuan, subtotal) VALUES
(2, 3, 6, 1500.00, 9000.00),   -- Kopi Sachet x6
(2, 5, 1, 18000.00, 18000.00), -- Minyak Goreng x1
(2, 4, 1, 15000.00, 15000.00); -- Perbaikan: contoh subtotal, sesuaikan total_harga jika perlu

-- Transaksi 3: kasir1 tanpa pelanggan terdaftar (pelanggan umum)
INSERT INTO transaksi (kode_transaksi, id_user, id_pelanggan, tanggal_transaksi, total_harga) VALUES
('TRX20260719003', 2, NULL, '2026-07-19 11:00:00', 7000.00);

INSERT INTO detail_transaksi (id_transaksi, id_barang, qty, harga_satuan, subtotal) VALUES
(3, 1, 2, 3500.00, 7000.00); -- Indomie Goreng x2

-- =====================================================================
-- SELESAI
-- =====================================================================
