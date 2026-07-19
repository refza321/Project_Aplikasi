-- =====================================================================
-- FILE: procedure.sql
-- Database: db_penjualan
-- Tujuan: Stored procedure untuk operasi transaksi penjualan
--         (buat transaksi, tambah detail transaksi, laporan penjualan).
--
-- Catatan: Trigger di trigger.sql akan otomatis menangani pengurangan
--          stok barang dan perhitungan ulang total_harga setiap kali
--          sp_tambah_detail_transaksi melakukan INSERT ke
--          detail_transaksi. Procedure ini tidak menghitung stok/total
--          secara manual agar tidak duplikasi logic dengan trigger.
--
-- Cara pakai: jalankan file ini setelah penjualan.sql dan trigger.sql.
-- Import via phpMyAdmin/MySQL Workbench sebagai file .sql biasa.
-- =====================================================================

USE db_penjualan;

-- Hapus procedure lama jika sudah pernah dibuat (agar re-import aman)
DROP PROCEDURE IF EXISTS sp_buat_transaksi;
DROP PROCEDURE IF EXISTS sp_tambah_detail_transaksi;
DROP PROCEDURE IF EXISTS sp_laporan_penjualan;

-- Ganti delimiter karena isi procedure mengandung ';'
DELIMITER $$

-- =====================================================================
-- PROCEDURE 1: sp_buat_transaksi
-- Fungsi   : Membuat baris transaksi baru dengan total_harga awal 0.
--            total_harga akan otomatis ter-update oleh trigger begitu
--            detail_transaksi ditambahkan (lihat trigger.sql).
-- Parameter:
--   p_id_user        - id user/kasir yang membuat transaksi
--   p_id_pelanggan   - id pelanggan (boleh NULL untuk pelanggan umum)
--   p_kode_transaksi - kode transaksi unik (misal: TRX20260719001)
-- Output   :
--   Mengembalikan 1 baris hasil SELECT berisi id transaksi yang
--   baru saja dibuat (LAST_INSERT_ID()).
-- =====================================================================
CREATE PROCEDURE sp_buat_transaksi(
    IN p_id_user INT,
    IN p_id_pelanggan INT,
    IN p_kode_transaksi VARCHAR(50)
)
BEGIN
    -- Insert transaksi baru, total_harga default 0
    INSERT INTO transaksi (kode_transaksi, id_user, id_pelanggan, tanggal_transaksi, total_harga)
    VALUES (p_kode_transaksi, p_id_user, p_id_pelanggan, NOW(), 0);

    -- Kembalikan id transaksi yang baru dibuat ke pemanggil
    SELECT LAST_INSERT_ID() AS id_transaksi;
END$$

-- =====================================================================
-- PROCEDURE 2: sp_tambah_detail_transaksi
-- Fungsi   : Menambahkan satu baris detail_transaksi untuk transaksi
--            yang sudah ada. Harga satuan diambil otomatis dari tabel
--            barang (bukan dari input pengguna) agar konsisten dengan
--            harga terkini di database.
-- Parameter:
--   p_id_transaksi - id transaksi yang sedang berjalan
--   p_id_barang    - id barang yang dibeli
--   p_qty          - jumlah barang yang dibeli
-- Logic:
--   1. Ambil harga barang dari tabel barang -> v_harga
--   2. Hitung subtotal = v_harga * p_qty
--   3. Insert ke detail_transaksi
--   (Trigger trg_detail_after_insert_stok & trg_detail_after_insert_total
--    otomatis mengurangi stok barang dan memperbarui total_harga
--    transaksi setelah INSERT ini dijalankan)
-- =====================================================================
CREATE PROCEDURE sp_tambah_detail_transaksi(
    IN p_id_transaksi INT,
    IN p_id_barang INT,
    IN p_qty INT
)
BEGIN
    DECLARE v_harga DECIMAL(12,2);
    DECLARE v_subtotal DECIMAL(14,2);

    -- Ambil harga satuan terkini dari tabel barang
    SELECT harga INTO v_harga
    FROM barang
    WHERE id = p_id_barang
    LIMIT 1;

    -- Hitung subtotal
    SET v_subtotal = v_harga * p_qty;

    -- Insert detail transaksi
    -- (stok barang & total_harga transaksi otomatis ter-update oleh trigger)
    INSERT INTO detail_transaksi (id_transaksi, id_barang, qty, harga_satuan, subtotal)
    VALUES (p_id_transaksi, p_id_barang, p_qty, v_harga, v_subtotal);
END$$

-- =====================================================================
-- PROCEDURE 3: sp_laporan_penjualan
-- Fungsi   : Menampilkan laporan transaksi penjualan dalam rentang
--            tanggal tertentu, lengkap dengan nama pelanggan dan
--            nama user/kasir yang melayani.
-- Parameter:
--   p_tanggal_awal  - tanggal mulai (format: 'YYYY-MM-DD')
--   p_tanggal_akhir - tanggal akhir (format: 'YYYY-MM-DD')
-- Return kolom:
--   kode_transaksi, tanggal_transaksi, nama_pelanggan, nama_user, total_harga
-- Catatan:
--   - Menggunakan LEFT JOIN pada pelanggan karena id_pelanggan
--     boleh NULL (transaksi tanpa pelanggan terdaftar / pelanggan umum).
--   - Rentang tanggal akhir memakai '< tanggal_akhir + 1 hari' agar
--     transaksi pada tanggal akhir (jam berapapun) tetap ikut terhitung.
-- =====================================================================
CREATE PROCEDURE sp_laporan_penjualan(
    IN p_tanggal_awal DATE,
    IN p_tanggal_akhir DATE
)
BEGIN
    SELECT
        t.kode_transaksi                                   AS kode_transaksi,
        t.tanggal_transaksi                                AS tanggal_transaksi,
        COALESCE(p.nama_pelanggan, 'Umum')                 AS nama_pelanggan,
        u.username                                         AS nama_user,
        t.total_harga                                      AS total_harga
    FROM transaksi t
    LEFT JOIN pelanggan p ON p.id = t.id_pelanggan
    INNER JOIN users u ON u.id = t.id_user
    WHERE t.tanggal_transaksi >= p_tanggal_awal
      AND t.tanggal_transaksi < DATE_ADD(p_tanggal_akhir, INTERVAL 1 DAY)
    ORDER BY t.tanggal_transaksi ASC;
END$$

-- Kembalikan delimiter ke default
DELIMITER ;

-- =====================================================================
-- CONTOH PEMANGGILAN (referensi, tidak dieksekusi otomatis)
-- =====================================================================
-- CALL sp_buat_transaksi(1, 1, 'TRX20260719004');
-- CALL sp_tambah_detail_transaksi(4, 1, 3);
-- CALL sp_laporan_penjualan('2026-07-01', '2026-07-19');

-- =====================================================================
-- CATATAN PENTING
-- =====================================================================
-- 1. sp_tambah_detail_transaksi TIDAK memvalidasi apakah stok barang
--    mencukupi. Validasi stok sebaiknya dilakukan di layer Service
--    Java (mis. BarangService/TransaksiService) sebelum procedure
--    ini dipanggil, sesuai instruksi untuk tidak membuat business
--    logic Java di sini.
-- 2. total_harga pada transaksi TIDAK dihitung manual di procedure
--    ini karena sudah ditangani otomatis oleh trigger pada
--    trigger.sql setiap kali detail_transaksi berubah.
-- =====================================================================
