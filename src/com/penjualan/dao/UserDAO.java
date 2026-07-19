package com.penjualan.dao;

import com.penjualan.config.Koneksi;
import com.penjualan.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) untuk entitas User.
 * Menangani seluruh operasi database terkait tabel `users` menggunakan
 * PreparedStatement (mencegah SQL Injection).
 *
 * Setiap method membuka koneksi sendiri lewat Koneksi.getConnection()
 * dan selalu menutupnya di blok finally, agar tidak terjadi connection
 * leak meskipun terjadi exception di tengah jalan.
 */
public class UserDAO {

    public UserDAO() {
    }

    /**
     * Melakukan autentikasi login berdasarkan username dan password.
     *
     * @param username username yang diinput
     * @param password password yang diinput (plain text, sesuai kolom
     *                 password pada tabel users saat ini)
     * @return objek User jika kombinasi username & password cocok,
     *         atau null jika tidak ditemukan / terjadi error.
     */
    public User login(String username, String password) {
        String sql = "SELECT id, username, password, role FROM users WHERE username = ? AND password = ?";
        Connection connection = Koneksi.getConnection();
        User user = null;

        if (connection == null) {
            return null;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    user = mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal melakukan login untuk username: " + username);
            System.err.println("Pesan: " + e.getMessage());
        } finally {
            Koneksi.closeConnection(connection);
        }

        return user;
    }

    /**
     * Mencari satu user berdasarkan id.
     *
     * @param id id user yang dicari
     * @return objek User jika ditemukan, atau null jika tidak ada /
     *         terjadi error.
     */
    public User findById(int id) {
        String sql = "SELECT id, username, password, role FROM users WHERE id = ?";
        Connection connection = Koneksi.getConnection();
        User user = null;

        if (connection == null) {
            return null;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    user = mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil user dengan id: " + id);
            System.err.println("Pesan: " + e.getMessage());
        } finally {
            Koneksi.closeConnection(connection);
        }

        return user;
    }

    /**
     * Mengambil seluruh data user, diurutkan berdasarkan id.
     *
     * @return list User (kosong jika tidak ada data atau terjadi error,
     *         tidak pernah null).
     */
    public List<User> findAll() {
        String sql = "SELECT id, username, password, role FROM users ORDER BY id ASC";
        Connection connection = Koneksi.getConnection();
        List<User> userList = new ArrayList<>();

        if (connection == null) {
            return userList;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                userList.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil seluruh data user.");
            System.err.println("Pesan: " + e.getMessage());
        } finally {
            Koneksi.closeConnection(connection);
        }

        return userList;
    }

    /**
     * Menyimpan user baru ke database.
     * Kolom id tidak diisi manual karena AUTO_INCREMENT, dan created_at
     * mengikuti default CURRENT_TIMESTAMP dari database.
     *
     * @param user objek User yang akan disimpan (username, password, role)
     * @return true jika berhasil insert, false jika gagal
     */
    public boolean insert(User user) {
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        Connection connection = Koneksi.getConnection();

        if (connection == null) {
            return false;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getRole());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menambahkan user baru: " + user.getUsername());
            System.err.println("Pesan: " + e.getMessage());
            return false;
        } finally {
            Koneksi.closeConnection(connection);
        }
    }

    /**
     * Memperbarui data user yang sudah ada berdasarkan id.
     *
     * @param user objek User dengan id yang valid beserta data terbaru
     * @return true jika berhasil update, false jika gagal / data tidak ditemukan
     */
    public boolean update(User user) {
        String sql = "UPDATE users SET username = ?, password = ?, role = ? WHERE id = ?";
        Connection connection = Koneksi.getConnection();

        if (connection == null) {
            return false;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getRole());
            ps.setInt(4, user.getId());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Gagal memperbarui user dengan id: " + user.getId());
            System.err.println("Pesan: " + e.getMessage());
            return false;
        } finally {
            Koneksi.closeConnection(connection);
        }
    }

    /**
     * Menghapus user berdasarkan id.
     *
     * @param id id user yang akan dihapus
     * @return true jika berhasil dihapus, false jika gagal / data tidak ditemukan
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        Connection connection = Koneksi.getConnection();

        if (connection == null) {
            return false;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menghapus user dengan id: " + id);
            System.err.println("Pesan: " + e.getMessage());
            return false;
        } finally {
            Koneksi.closeConnection(connection);
        }
    }

    /**
     * Helper method untuk memetakan satu baris ResultSet menjadi objek User.
     * Dipakai bersama oleh login(), findById(), dan findAll() agar tidak
     * ada duplikasi kode mapping.
     *
     * @param rs ResultSet yang sedang menunjuk ke baris valid (sudah rs.next())
     * @return objek User hasil mapping
     * @throws SQLException jika terjadi error saat membaca kolom
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        return user;
    }
}
