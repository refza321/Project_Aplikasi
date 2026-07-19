package com.penjualan.dao;

import com.penjualan.config.Koneksi;
import com.penjualan.model.Barang;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) untuk entitas Barang.
 * Menangani seluruh operasi database terkait tabel `barang` menggunakan
 * PreparedStatement (mencegah SQL Injection).
 *
 * Setiap method membuka koneksi sendiri lewat Koneksi.getConnection()
 * dan selalu menutupnya lewat Koneksi.closeConnection() di blok finally,
 * agar tidak terjadi connection leak meskipun terjadi exception.
 *
 * Catatan: stok barang di database dikelola otomatis oleh trigger
 * (lihat database/trigger.sql) setiap kali detail_transaksi berubah.
 * DAO ini hanya menyediakan operasi CRUD dasar terhadap tabel barang.
 */
public class BarangDAO {

    public BarangDAO() {
    }

    /**
     * Mencari satu barang berdasarkan id.
     *
     * @param id id barang yang dicari
     * @return objek Barang jika ditemukan, atau null jika tidak ada /
     *         terjadi error.
     */
    public Barang findById(int id) {
        String sql = "SELECT id, kode_barang, nama_barang, kategori, harga, stok FROM barang WHERE id = ?";
        Connection connection = Koneksi.getConnection();
        Barang barang = null;

        if (connection == null) {
            return null;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    barang = mapResultSetToBarang(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil barang dengan id: " + id);
            System.err.println("Pesan: " + e.getMessage());
        } finally {
            Koneksi.closeConnection(connection);
        }

        return barang;
    }

    /**
     * Mengambil seluruh data barang, diurutkan berdasarkan id.
     *
     * @return list Barang (kosong jika tidak ada data atau terjadi error,
     *         tidak pernah null).
     */
    public List<Barang> findAll() {
        String sql = "SELECT id, kode_barang, nama_barang, kategori, harga, stok FROM barang ORDER BY id ASC";
        Connection connection = Koneksi.getConnection();
        List<Barang> barangList = new ArrayList<>();

        if (connection == null) {
            return barangList;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                barangList.add(mapResultSetToBarang(rs));
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil seluruh data barang.");
            System.err.println("Pesan: " + e.getMessage());
        } finally {
            Koneksi.closeConnection(connection);
        }

        return barangList;
    }

    /**
     * Mencari barang berdasarkan keyword, mencocokkan pada kolom
     * kode_barang, nama_barang, atau kategori (LIKE, case-insensitive
     * secara default tergantung collation database).
     *
     * @param keyword kata kunci pencarian
     * @return list Barang yang cocok (kosong jika tidak ada hasil atau
     *         terjadi error, tidak pernah null).
     */
    public List<Barang> search(String keyword) {
        String sql = "SELECT id, kode_barang, nama_barang, kategori, harga, stok FROM barang "
                + "WHERE kode_barang LIKE ? OR nama_barang LIKE ? OR kategori LIKE ? "
                + "ORDER BY id ASC";
        Connection connection = Koneksi.getConnection();
        List<Barang> barangList = new ArrayList<>();

        if (connection == null) {
            return barangList;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String likeKeyword = "%" + keyword + "%";
            ps.setString(1, likeKeyword);
            ps.setString(2, likeKeyword);
            ps.setString(3, likeKeyword);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    barangList.add(mapResultSetToBarang(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mencari barang dengan keyword: " + keyword);
            System.err.println("Pesan: " + e.getMessage());
        } finally {
            Koneksi.closeConnection(connection);
        }

        return barangList;
    }

    /**
     * Menyimpan barang baru ke database.
     * Kolom id tidak diisi manual karena AUTO_INCREMENT, dan created_at
     * mengikuti default CURRENT_TIMESTAMP dari database.
     *
     * @param barang objek Barang yang akan disimpan
     * @return true jika berhasil insert, false jika gagal
     */
    public boolean insert(Barang barang) {
        String sql = "INSERT INTO barang (kode_barang, nama_barang, kategori, harga, stok) VALUES (?, ?, ?, ?, ?)";
        Connection connection = Koneksi.getConnection();

        if (connection == null) {
            return false;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, barang.getKodeBarang());
            ps.setString(2, barang.getNamaBarang());
            ps.setString(3, barang.getKategori());
            ps.setDouble(4, barang.getHarga());
            ps.setInt(5, barang.getStok());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menambahkan barang baru: " + barang.getNamaBarang());
            System.err.println("Pesan: " + e.getMessage());
            return false;
        } finally {
            Koneksi.closeConnection(connection);
        }
    }

    /**
     * Memperbarui data barang yang sudah ada berdasarkan id.
     *
     * @param barang objek Barang dengan id yang valid beserta data terbaru
     * @return true jika berhasil update, false jika gagal / data tidak ditemukan
     */
    public boolean update(Barang barang) {
        String sql = "UPDATE barang SET kode_barang = ?, nama_barang = ?, kategori = ?, harga = ?, stok = ? WHERE id = ?";
        Connection connection = Koneksi.getConnection();

        if (connection == null) {
            return false;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, barang.getKodeBarang());
            ps.setString(2, barang.getNamaBarang());
            ps.setString(3, barang.getKategori());
            ps.setDouble(4, barang.getHarga());
            ps.setInt(5, barang.getStok());
            ps.setInt(6, barang.getId());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Gagal memperbarui barang dengan id: " + barang.getId());
            System.err.println("Pesan: " + e.getMessage());
            return false;
        } finally {
            Koneksi.closeConnection(connection);
        }
    }

    /**
     * Menghapus barang berdasarkan id.
     * Catatan: jika barang sudah pernah muncul di detail_transaksi,
     * penghapusan akan gagal karena foreign key ON DELETE RESTRICT
     * (lihat database/penjualan.sql), dan method ini akan mengembalikan
     * false.
     *
     * @param id id barang yang akan dihapus
     * @return true jika berhasil dihapus, false jika gagal / data tidak ditemukan
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM barang WHERE id = ?";
        Connection connection = Koneksi.getConnection();

        if (connection == null) {
            return false;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menghapus barang dengan id: " + id);
            System.err.println("Pesan: " + e.getMessage());
            return false;
        } finally {
            Koneksi.closeConnection(connection);
        }
    }

    /**
     * Helper method untuk memetakan satu baris ResultSet menjadi objek Barang.
     * Dipakai bersama oleh findById(), findAll(), dan search() agar tidak
     * ada duplikasi kode mapping.
     *
     * @param rs ResultSet yang sedang menunjuk ke baris valid (sudah rs.next())
     * @return objek Barang hasil mapping
     * @throws SQLException jika terjadi error saat membaca kolom
     */
    private Barang mapResultSetToBarang(ResultSet rs) throws SQLException {
        Barang barang = new Barang();
        barang.setId(rs.getInt("id"));
        barang.setKodeBarang(rs.getString("kode_barang"));
        barang.setNamaBarang(rs.getString("nama_barang"));
        barang.setKategori(rs.getString("kategori"));
        barang.setHarga(rs.getDouble("harga"));
        barang.setStok(rs.getInt("stok"));
        return barang;
    }
}
