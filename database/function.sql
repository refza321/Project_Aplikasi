-- =====================================================================
-- FILE: function.sql
-- Database: db_penjualan
-- Tujuan: Stored function MySQL untuk perhitungan total transaksi
--         dan status stok barang, agar bisa dipakai langsung di
--         query SELECT/laporan tanpa logic tambahan di Java.
--
-- Cara pakai: jalankan file ini setelah penjualan.sql.
-- Import via phpMyAdmin/MySQL Workbench sebagai file .sql biasa.
-- =====================================================================

USE db_penjualan;

-- Hapus function lama jika sudah pernah dibuat (agar re-import aman)
DROP FUNCTION IF EXISTS fn_total_transaksi;
DROP FUNCTION IF EXISTS fn_status_stok;

-- Ganti delimiter karena isi function mengandung ';'
DELIMITER $$

-- =====================================================================
-- FUNCTION 1: fn_total_transaksi
-- Fungsi   : Menghitung total nilai suatu transaksi dengan menjumlahkan
--            kolom subtotal dari seluruh detail_transaksi yang memiliki
--            id_transaksi yang sama.
-- Parameter:
--   p_id_transaksi - id transaksi yang ingin dihitung totalnya
-- Return   : DECIMAL(12,2)
-- Catatan  :
--   - Function ini berguna sebagai cross-check terhadap kolom
--     total_harga pada tabel transaksi (yang sudah di-maintain
--     otomatis oleh trigger di trigger.sql). Bisa dipakai untuk
--     validasi/audit data, atau di query laporan.
--   - Jika transaksi belum memiliki detail_transaksi sama sekali,
--     function akan mengembalikan 0.00 (bukan NULL).
-- =====================================================================
CREATE FUNCTION fn_total_transaksi(p_id_transaksi INT)
RETURNS DECIMAL(12,2)
DETERMINISTIC
READS SQL DATA
BEGIN
    DECLARE v_total DECIMAL(12,2);

    SELECT COALESCE(SUM(subtotal), 0)
    INTO v_total
    FROM detail_transaksi
    WHERE id_transaksi = p_id_transaksi;

    RETURN v_total;
END$$

-- =====================================================================
-- FUNCTION 2: fn_status_stok
-- Fungsi   : Menentukan status ketersediaan stok suatu barang
--            berdasarkan jumlah stok saat ini.
-- Parameter:
--   p_id_barang - id barang yang ingin dicek statusnya
-- Return   : VARCHAR(20)
-- Aturan   :
--   - stok = 0        -> 'Habis'
--   - stok <= 5        -> 'Menipis'
--   - stok > 5 (lainnya) -> 'Aman'
-- Catatan  :
--   - Jika id_barang tidak ditemukan, function mengembalikan
--     'Tidak Ditemukan' agar pemanggil tidak salah menafsirkan
--     NULL sebagai status stok yang valid.
-- =====================================================================
CREATE FUNCTION fn_status_stok(p_id_barang INT)
RETURNS VARCHAR(20)
DETERMINISTIC
READS SQL DATA
BEGIN
    DECLARE v_stok INT;
    DECLARE v_status VARCHAR(20);

    SELECT stok INTO v_stok
    FROM barang
    WHERE id = p_id_barang
    LIMIT 1;

    IF v_stok IS NULL THEN
        SET v_status = 'Tidak Ditemukan';
    ELSEIF v_stok = 0 THEN
        SET v_status = 'Habis';
    ELSEIF v_stok <= 5 THEN
        SET v_status = 'Menipis';
    ELSE
        SET v_status = 'Aman';
    END IF;

    RETURN v_status;
END$$

-- Kembalikan delimiter ke default
DELIMITER ;

-- =====================================================================
-- CONTOH PEMAKAIAN (referensi, tidak dieksekusi otomatis)
-- =====================================================================
-- SELECT fn_total_transaksi(1) AS total_transaksi;
-- SELECT fn_status_stok(3) AS status_stok;
--
-- Contoh dipakai langsung dalam SELECT laporan:
-- SELECT id, nama_barang, stok, fn_status_stok(id) AS status_stok
-- FROM barang;
--
-- SELECT id, kode_transaksi, total_harga, fn_total_transaksi(id) AS hasil_hitung_ulang
-- FROM transaksi;

-- =====================================================================
-- CATATAN PENTING
-- =====================================================================
-- 1. Kedua function bersifat DETERMINISTIC dan READS SQL DATA saja
--    (tidak mengubah data), sehingga aman dipanggil berulang kali
--    dalam satu query tanpa efek samping.
-- 2. fn_total_transaksi tidak menggantikan kolom total_harga pada
--    tabel transaksi; kolom tersebut tetap di-maintain otomatis oleh
--    trigger di trigger.sql. Function ini murni alat bantu query/audit.
-- 3. Tidak ada logic Java yang terlibat di file ini.
-- =====================================================================
