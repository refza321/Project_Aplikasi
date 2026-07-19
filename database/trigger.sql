-- =====================================================================
-- FILE: trigger.sql
-- Database: db_penjualan
-- Tujuan: Trigger otomatis untuk menjaga konsistensi stok barang
--         dan total_harga transaksi setiap kali detail_transaksi
--         di-INSERT, UPDATE, atau DELETE.
--
-- Cara pakai: jalankan file ini setelah penjualan.sql (tabel sudah ada).
-- Import via phpMyAdmin/MySQL Workbench sebagai file .sql biasa.
-- =====================================================================

USE db_penjualan;

-- Hapus trigger lama jika sudah pernah dibuat (agar re-import aman)
DROP TRIGGER IF EXISTS trg_detail_after_insert_stok;
DROP TRIGGER IF EXISTS trg_detail_after_insert_total;
DROP TRIGGER IF EXISTS trg_detail_after_update;
DROP TRIGGER IF EXISTS trg_detail_after_delete_stok;
DROP TRIGGER IF EXISTS trg_detail_after_delete_total;

-- Ganti delimiter karena isi trigger mengandung ';'
DELIMITER $$

-- =====================================================================
-- TRIGGER 1: AFTER INSERT detail_transaksi
-- Fungsi: Mengurangi stok barang sesuai qty yang baru ditambahkan
--         ke detail_transaksi.
-- =====================================================================
CREATE TRIGGER trg_detail_after_insert_stok
AFTER INSERT ON detail_transaksi
FOR EACH ROW
BEGIN
    UPDATE barang
    SET stok = stok - NEW.qty
    WHERE id = NEW.id_barang;
END$$

-- =====================================================================
-- TRIGGER 2: AFTER INSERT detail_transaksi
-- Fungsi: Menghitung ulang total_harga pada tabel transaksi
--         berdasarkan SUM(subtotal) seluruh detail_transaksi
--         yang terkait dengan id_transaksi tersebut.
-- =====================================================================
CREATE TRIGGER trg_detail_after_insert_total
AFTER INSERT ON detail_transaksi
FOR EACH ROW
BEGIN
    UPDATE transaksi
    SET total_harga = (
        SELECT COALESCE(SUM(subtotal), 0)
        FROM detail_transaksi
        WHERE id_transaksi = NEW.id_transaksi
    )
    WHERE id = NEW.id_transaksi;
END$$

-- =====================================================================
-- TRIGGER 3: AFTER UPDATE detail_transaksi
-- Fungsi: Menangani perubahan pada baris detail_transaksi yang sudah ada.
--   a. Mengembalikan stok lama (berdasarkan OLD.qty & OLD.id_barang)
--   b. Mengurangi stok baru (berdasarkan NEW.qty & NEW.id_barang)
--      -> Ini menangani kasus qty berubah ATAU barang diganti.
--   c. Menghitung ulang total_harga transaksi (baik transaksi lama
--      maupun transaksi baru jika id_transaksi ikut berubah).
-- =====================================================================
CREATE TRIGGER trg_detail_after_update
AFTER UPDATE ON detail_transaksi
FOR EACH ROW
BEGIN
    -- a. Kembalikan stok lama ke barang lama
    UPDATE barang
    SET stok = stok + OLD.qty
    WHERE id = OLD.id_barang;

    -- b. Kurangi stok baru dari barang baru
    UPDATE barang
    SET stok = stok - NEW.qty
    WHERE id = NEW.id_barang;

    -- c. Update total_harga transaksi lama (jika id_transaksi berubah,
    --    transaksi lama harus dihitung ulang tanpa baris ini)
    UPDATE transaksi
    SET total_harga = (
        SELECT COALESCE(SUM(subtotal), 0)
        FROM detail_transaksi
        WHERE id_transaksi = OLD.id_transaksi
    )
    WHERE id = OLD.id_transaksi;

    -- c. Update total_harga transaksi baru (jika id_transaksi berubah)
    UPDATE transaksi
    SET total_harga = (
        SELECT COALESCE(SUM(subtotal), 0)
        FROM detail_transaksi
        WHERE id_transaksi = NEW.id_transaksi
    )
    WHERE id = NEW.id_transaksi;
END$$

-- =====================================================================
-- TRIGGER 4: AFTER DELETE detail_transaksi
-- Fungsi: Mengembalikan stok barang sesuai qty dari baris yang dihapus.
-- =====================================================================
CREATE TRIGGER trg_detail_after_delete_stok
AFTER DELETE ON detail_transaksi
FOR EACH ROW
BEGIN
    UPDATE barang
    SET stok = stok + OLD.qty
    WHERE id = OLD.id_barang;
END$$

-- =====================================================================
-- TRIGGER 5: AFTER DELETE detail_transaksi
-- Fungsi: Menghitung ulang total_harga transaksi setelah salah satu
--         baris detail_transaksi dihapus.
-- Catatan: Jika seluruh detail_transaksi milik transaksi tersebut
--          dihapus (misal karena ON DELETE CASCADE dari transaksi),
--          maka total_harga akan dihitung ulang menjadi 0 sebelum
--          baris transaksi itu sendiri ikut terhapus.
-- =====================================================================
CREATE TRIGGER trg_detail_after_delete_total
AFTER DELETE ON detail_transaksi
FOR EACH ROW
BEGIN
    UPDATE transaksi
    SET total_harga = (
        SELECT COALESCE(SUM(subtotal), 0)
        FROM detail_transaksi
        WHERE id_transaksi = OLD.id_transaksi
    )
    WHERE id = OLD.id_transaksi;
END$$

-- Kembalikan delimiter ke default
DELIMITER ;

-- =====================================================================
-- CATATAN PENTING
-- =====================================================================
-- 1. Urutan eksekusi trigger dengan event & timing yang SAMA
--    (AFTER INSERT dengan AFTER INSERT lainnya) mengikuti urutan
--    CREATE TRIGGER, yaitu: stok dulu baru total_harga.
--    Ini tidak masalah karena kedua trigger independen satu sama lain.
--
-- 2. Trigger tidak melakukan validasi stok minus (stok bisa negatif
--    jika qty melebihi stok tersedia). Validasi stok sebaiknya
--    dilakukan di layer Service/DAO Java sebelum INSERT dieksekusi.
--
-- 3. Trigger ini murni menjaga konsistensi data di level database
--    (stok barang & total_harga transaksi). Tidak ada business logic
--    Java yang terlibat di file ini.
-- =====================================================================
