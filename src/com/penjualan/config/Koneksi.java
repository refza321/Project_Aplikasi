package com.penjualan.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Class utilitas untuk mengelola koneksi ke database MySQL.
 *
 * Aturan penting:
 * - Class ini TIDAK boleh diinstansiasi (constructor private).
 * - Koneksi TIDAK dibuat di constructor maupun saat class di-load,
 *   melainkan hanya saat method getConnection() dipanggil.
 * - Setiap kali getConnection() dipanggil, akan menghasilkan koneksi
 *   baru (bukan singleton), agar aman digunakan pada aplikasi Swing
 *   yang mungkin membutuhkan beberapa koneksi/thread berbeda.
 */
public class Koneksi {

    // Nama class driver JDBC MySQL Connector/J
    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";

    // Blok static untuk memuat driver JDBC MySQL satu kali saat class
    // pertama kali digunakan (class loading), bukan di constructor.
    static {
        try {
            Class.forName(JDBC_DRIVER);
        } catch (ClassNotFoundException e) {
            // Jika driver JDBC MySQL tidak ditemukan di classpath,
            // aplikasi tidak akan bisa konek sama sekali sehingga
            // error ini perlu diketahui sejak awal (fail fast).
            System.err.println("Driver JDBC MySQL tidak ditemukan di classpath: " + e.getMessage());
            throw new ExceptionInInitializerError(e);
        }
    }

    private Koneksi() {
        // Constructor private: mencegah instansiasi.
        // Koneksi sengaja TIDAK dibuat di sini, sesuai requirement.
    }

    /**
     * Membuat dan mengembalikan koneksi baru ke database MySQL
     * menggunakan konfigurasi dari DatabaseConfig.
     *
     * @return Connection aktif ke database, atau null jika gagal
     *         (error sudah ditangani/di-log di dalam method ini).
     */
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(
                    DatabaseConfig.DB_URL,
                    DatabaseConfig.DB_USERNAME,
                    DatabaseConfig.DB_PASSWORD
            );
        } catch (SQLException e) {
            // Tangani SQLException dengan mencetak detail error yang berguna
            // untuk debugging (pesan, SQL state, dan error code dari MySQL).
            System.err.println("Gagal melakukan koneksi ke database.");
            System.err.println("Pesan   : " + e.getMessage());
            System.err.println("SQLState: " + e.getSQLState());
            System.err.println("ErrorCode: " + e.getErrorCode());
            return null;
        }
    }

    /**
     * Menutup koneksi database dengan aman.
     * Method ini memeriksa null dan status koneksi sebelum menutup,
     * agar tidak melempar NullPointerException atau error lain
     * ketika dipanggil pada koneksi yang sudah tertutup/tidak valid.
     *
     * @param connection koneksi yang ingin ditutup, boleh null.
     */
    public static void closeConnection(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            if (!connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Gagal menutup koneksi database.");
            System.err.println("Pesan   : " + e.getMessage());
            System.err.println("SQLState: " + e.getSQLState());
            System.err.println("ErrorCode: " + e.getErrorCode());
        }
    }
}
