package com.penjualan.config;

/**
 * Menyimpan konfigurasi koneksi database secara terpusat.
 * Semua nilai konfigurasi (host, port, nama database, username, password)
 * didefinisikan di sini agar mudah diubah tanpa menyentuh kode koneksi.
 *
 * Catatan: class ini tidak boleh diinstansiasi (constructor private),
 * karena hanya berfungsi sebagai kumpulan konstanta konfigurasi.
 */
public class DatabaseConfig {

    // Alamat host MySQL server (localhost untuk development)
    public static final String DB_HOST = "localhost";

    // Port default MySQL
    public static final String DB_PORT = "3306";

    // Nama database yang digunakan (dibuat di penjualan.sql)
    public static final String DB_NAME = "db_penjualan";

    // Username MySQL
    public static final String DB_USERNAME = "root";

    // Password MySQL (kosong untuk default XAMPP/Laragon, sesuaikan jika perlu)
    public static final String DB_PASSWORD = "";

    // JDBC URL lengkap, disusun dari konstanta di atas.
    // useSSL=false & allowPublicKeyRetrieval=true agar tidak error di MySQL 8+
    // serverTimezone=Asia/Jakarta agar timestamp sesuai zona waktu lokal.
    public static final String DB_URL =
            "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
                    + "?useSSL=false"
                    + "&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=Asia/Jakarta"
                    + "&characterEncoding=utf8";

    private DatabaseConfig() {
        // Mencegah instansiasi, class ini hanya kumpulan konstanta
    }
}
