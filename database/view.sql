-- =====================================================================
-- FILE: view.sql
-- Database: db_penjualan
-- Tujuan: View siap pakai untuk laporan penjualan, barang terlaris,
--         dan status stok barang. View ini mempermudah query dari
--         layer DAO Java (tinggal SELECT dari view, tanpa perlu
--         menulis ulang JOIN/GROUP BY setiap kali).
--
-- Catatan: v_status_stok_barang bergantung pada function
--          fn_status_stok, jadi pastikan function.sql sudah
--          dijalankan terlebih dahulu sebelum file ini.
--
-- Cara pakai: jalankan file ini setelah penjualan.sql dan
--             function.sql. Import via phpMyAdmin/MySQL Workbench
--             sebagai file .sql biasa.
-- =====================================================================

USE db_penjualan;

-- Hapus view lama jika sudah pernah dibuat (agar re-import aman)
DROP VIEW IF EXISTS v_laporan_penjualan;
DROP VIEW IF EXISTS v_barang_terlaris;
DROP VIEW IF EXISTS v_status_stok_barang;

-- =====================================================================
-- VIEW 1: v_laporan_penjualan
-- Fungsi : Menampilkan rekap transaksi penjualan lengkap dengan nama
--          kasir dan nama pelanggan, siap dipakai untuk laporan.
-- Kolom  :
--   kode_transaksi   - kode unik transaksi
--   tanggal_transaksi - waktu transaksi terjadi
--   nama_kasir        - username user/kasir yang melayani (dari tabel users)
--   nama_pelanggan    - nama pelanggan (dari tabel pelanggan)
-- Catatan:
--   - Menggunakan LEFT JOIN ke pelanggan karena id_pelanggan boleh
--     NULL (transaksi tanpa pelanggan terdaftar / pelanggan umum).
--   - Menggunakan INNER JOIN ke users karena setiap transaksi wajib
--     memiliki kasir (id_user NOT NULL).
-- =====================================================================
CREATE VIEW v_laporan_penjualan AS
SELECT
    t.kode_transaksi                         AS kode_transaksi,
    t.tanggal_transaksi                      AS tanggal_transaksi,
    u.username                               AS nama_kasir,
    COALESCE(p.nama_pelanggan, 'Umum')       AS nama_pelanggan,
    t.total_harga                            AS total_harga
FROM transaksi t
INNER JOIN users u ON u.id = t.id_user
LEFT JOIN pelanggan p ON p.id = t.id_pelanggan;

-- =====================================================================
-- VIEW 2: v_barang_terlaris
-- Fungsi : Merekap total qty terjual dan total pendapatan per barang,
--          berguna untuk laporan barang terlaris.
-- Kolom  :
--   kode_barang        - kode unik barang
--   nama_barang        - nama barang
--   total_qty_terjual  - SUM(qty) dari seluruh detail_transaksi barang ini
--   total_pendapatan   - SUM(subtotal) dari seluruh detail_transaksi barang ini
-- Catatan:
--   - Menggunakan INNER JOIN karena hanya barang yang pernah muncul
--     di detail_transaksi yang relevan untuk laporan ini (barang yang
--     belum pernah terjual tidak akan tampil).
--   - Untuk mengurutkan barang terlaris, gunakan:
--     SELECT * FROM v_barang_terlaris ORDER BY total_qty_terjual DESC;
-- =====================================================================
CREATE VIEW v_barang_terlaris AS
SELECT
    b.kode_barang                    AS kode_barang,
    b.nama_barang                    AS nama_barang,
    SUM(dt.qty)                      AS total_qty_terjual,
    SUM(dt.subtotal)                 AS total_pendapatan
FROM barang b
INNER JOIN detail_transaksi dt ON dt.id_barang = b.id
GROUP BY b.id, b.kode_barang, b.nama_barang;

-- =====================================================================
-- VIEW 3: v_status_stok_barang
-- Fungsi : Menampilkan status ketersediaan stok setiap barang dengan
--          memanfaatkan function fn_status_stok (didefinisikan di
--          function.sql).
-- Kolom  :
--   kode_barang - kode unik barang
--   nama_barang - nama barang
--   stok        - jumlah stok saat ini
--   status_stok - hasil dari fn_status_stok(id):
--                 'Habis' (stok = 0), 'Menipis' (stok <= 5),
--                 'Aman' (stok > 5)
-- Catatan:
--   - View ini mencakup SEMUA barang (bukan hanya yang pernah
--     terjual), berbeda dengan v_barang_terlaris.
-- =====================================================================
CREATE VIEW v_status_stok_barang AS
SELECT
    b.kode_barang               AS kode_barang,
    b.nama_barang                AS nama_barang,
    b.stok                       AS stok,
    fn_status_stok(b.id)         AS status_stok
FROM barang b;

-- =====================================================================
-- CONTOH PEMAKAIAN (referensi, tidak dieksekusi otomatis)
-- =====================================================================
-- SELECT * FROM v_laporan_penjualan ORDER BY tanggal_transaksi DESC;
-- SELECT * FROM v_barang_terlaris ORDER BY total_qty_terjual DESC LIMIT 5;
-- SELECT * FROM v_status_stok_barang WHERE status_stok IN ('Habis', 'Menipis');

-- =====================================================================
-- CATATAN PENTING
-- =====================================================================
-- 1. View bersifat read-only untuk kebutuhan laporan; INSERT/UPDATE/
--    DELETE tetap dilakukan langsung ke tabel aslinya (transaksi,
--    detail_transaksi, barang), bukan lewat view ini.
-- 2. v_status_stok_barang bergantung pada function fn_status_stok,
--    pastikan function.sql sudah di-import lebih dulu, jika tidak
--    view ini akan gagal dibuat (ERROR: FUNCTION tidak ditemukan).
-- 3. Tidak ada logic Java yang terlibat di file ini.
-- =====================================================================
