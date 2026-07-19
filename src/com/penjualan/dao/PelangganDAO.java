package com.penjualan.dao;

import com.penjualan.config.Koneksi;
import com.penjualan.model.Pelanggan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) untuk entitas Pelanggan.
 * Menangani seluruh operasi database terkait tabel `pelanggan` menggunakan
 * PreparedStatement (mencegah SQL Injection).
 *
 * Setiap method membuka koneksi sendiri lewat Koneksi.getConnection()
 * dan selalu menutupnya lewat Koneksi.closeConnection() di blok finally,
 * agar tidak terjadi connection leak meskipun terjadi exception.
 */
public class PelangganDAO {

    public PelangganDAO() {
    }

    /**
     * Mencari satu pelanggan berdasarkan id.
     *
     * @param id id pelanggan yang dicari
     * @return objek Pelanggan jika ditemukan, atau null jika tidak ada /
     *         terjadi error.
     */
    public Pelanggan findById(int id) {
        String sql = "SELECT id, kode_pelanggan, nama_pelanggan, alamat, no_telepon FROM pelanggan WHERE id = ?";
        Connection connection = Koneksi.getConnection();
        Pelanggan pelanggan = null;

        if (connection == null) {
            return null;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    pelanggan = mapResultSetToPelanggan(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil pelanggan dengan id: " + id);
            System.err.println("Pesan: " + e.getMessage());
        } finally {
            Koneksi.closeConnection(connection);
        }

        return pelanggan;
    }

    /**
     * Mengambil seluruh data pelanggan, diurutkan berdasarkan id.
     *
     * @return list Pelanggan (kosong jika tidak ada data atau terjadi error,
     *         tidak pernah null).
     */
    public List<Pelanggan> findAll() {
        String sql = "SELECT id, kode_pelanggan, nama_pelanggan, alamat, no_telepon FROM pelanggan ORDER BY id ASC";
        Connection connection = Koneksi.getConnection();
        List<Pelanggan> pelangganList = new ArrayList<>();

        if (connection == null) {
            return pelangganList;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                pelangganList.add(mapResultSetToPelanggan(rs));
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil seluruh data pelanggan.");
            System.err.println("Pesan: " + e.getMessage());
        } finally {
            Koneksi.closeConnection(connection);
        }

        return pelangganList;
    }

    /**
     * Mencari pelanggan berdasarkan keyword, mencocokkan pada kolom
     * kode_pelanggan, nama_pelanggan, atau no_telepon (LIKE).
     *
     * @param keyword kata kunci pencarian
     * @return list Pelanggan yang cocok (kosong jika tidak ada hasil atau
     *         terjadi error, tidak pernah null).
     */
    public List<Pelanggan> search(String keyword) {
        String sql = "SELECT id, kode_pelanggan, nama_pelanggan, alamat, no_telepon FROM pelanggan "
                + "WHERE kode_pelanggan LIKE ? OR nama_pelanggan LIKE ? OR no_telepon LIKE ? "
                + "ORDER BY id ASC";
        Connection connection = Koneksi.getConnection();
        List<Pelanggan> pelangganList = new ArrayList<>();

        if (connection == null) {
            return pelangganList;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String likeKeyword = "%" + keyword + "%";
            ps.setString(1, likeKeyword);
            ps.setString(2, likeKeyword);
            ps.setString(3, likeKeyword);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pelangganList.add(mapResultSetToPelanggan(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mencari pelanggan dengan keyword: " + keyword);
            System.err.println("Pesan: " + e.getMessage());
        } finally {
            Koneksi.closeConnection(connection);
        }

        return pelangganList;
    }

    /**
     * Menyimpan pelanggan baru ke database.
     * Kolom id tidak diisi manual karena AUTO_INCREMENT, dan created_at
     * mengikuti default CURRENT_TIMESTAMP dari database.
     *
     * @param pelanggan objek Pelanggan yang akan disimpan
     * @return true jika berhasil insert, false jika gagal
     */
    public boolean insert(Pelanggan pelanggan) {
        String sql = "INSERT INTO pelanggan (kode_pelanggan, nama_pelanggan, alamat, no_telepon) VALUES (?, ?, ?, ?)";
        Connection connection = Koneksi.getConnection();

        if (connection == null) {
            return false;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, pelanggan.getKodePelanggan());
            ps.setString(2, pelanggan.getNamaPelanggan());
            ps.setString(3, pelanggan.getAlamat());
            ps.setString(4, pelanggan.getNoTelepon());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menambahkan pelanggan baru: " + pelanggan.getNamaPelanggan());
            System.err.println("Pesan: " + e.getMessage());
            return false;
        } finally {
            Koneksi.closeConnection(connection);
        }
    }

    /**
     * Memperbarui data pelanggan yang sudah ada berdasarkan id.
     *
     * @param pelanggan objek Pelanggan dengan id yang valid beserta data terbaru
     * @return true jika berhasil update, false jika gagal / data tidak ditemukan
     */
    public boolean update(Pelanggan pelanggan) {
        String sql = "UPDATE pelanggan SET kode_pelanggan = ?, nama_pelanggan = ?, alamat = ?, no_telepon = ? WHERE id = ?";
        Connection connection = Koneksi.getConnection();

        if (connection == null) {
            return false;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, pelanggan.getKodePelanggan());
            ps.setString(2, pelanggan.getNamaPelanggan());
            ps.setString(3, pelanggan.getAlamat());
            ps.setString(4, pelanggan.getNoTelepon());
            ps.setInt(5, pelanggan.getId());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Gagal memperbarui pelanggan dengan id: " + pelanggan.getId());
            System.err.println("Pesan: " + e.getMessage());
            return false;
        } finally {
            Koneksi.closeConnection(connection);
        }
    }

    /**
     * Menghapus pelanggan berdasarkan id.
     * Catatan: jika pelanggan masih direferensikan oleh transaksi,
     * penghapusan tetap akan berhasil karena foreign key transaksi.id_pelanggan
     * menggunakan ON DELETE SET NULL (lihat database/penjualan.sql), sehingga
     * transaksi terkait akan otomatis menjadi pelanggan umum (id_pelanggan = NULL).
     *
     * @param id id pelanggan yang akan dihapus
     * @return true jika berhasil dihapus, false jika gagal / data tidak ditemukan
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM pelanggan WHERE id = ?";
        Connection connection = Koneksi.getConnection();

        if (connection == null) {
            return false;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menghapus pelanggan dengan id: " + id);
            System.err.println("Pesan: " + e.getMessage());
            return false;
        } finally {
            Koneksi.closeConnection(connection);
        }
    }

    /**
     * Helper method untuk memetakan satu baris ResultSet menjadi objek Pelanggan.
     * Dipakai bersama oleh findById(), findAll(), dan search() agar tidak
     * ada duplikasi kode mapping.
     *
     * @param rs ResultSet yang sedang menunjuk ke baris valid (sudah rs.next())
     * @return objek Pelanggan hasil mapping
     * @throws SQLException jika terjadi error saat membaca kolom
     */
    private Pelanggan mapResultSetToPelanggan(ResultSet rs) throws SQLException {
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setId(rs.getInt("id"));
        pelanggan.setKodePelanggan(rs.getString("kode_pelanggan"));
        pelanggan.setNamaPelanggan(rs.getString("nama_pelanggan"));
        pelanggan.setAlamat(rs.getString("alamat"));
        pelanggan.setNoTelepon(rs.getString("no_telepon"));
        return pelanggan;
    }
}
