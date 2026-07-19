package com.penjualan.dao;

import com.penjualan.config.Koneksi;
import com.penjualan.model.Barang;
import com.penjualan.model.DetailTransaksi;
import com.penjualan.model.Pelanggan;
import com.penjualan.model.Transaksi;
import com.penjualan.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) untuk entitas Transaksi beserta DetailTransaksi
 * terkait. Menggunakan PreparedStatement untuk seluruh query (mencegah
 * SQL Injection).
 *
 * PENTING - Trigger database:
 * Pengurangan stok barang dan perhitungan ulang total_harga transaksi
 * SUDAH ditangani otomatis oleh trigger MySQL (lihat database/trigger.sql)
 * setiap kali baris detail_transaksi di-INSERT/UPDATE/DELETE. Oleh karena
 * itu, DAO ini TIDAK melakukan UPDATE manual ke stok barang maupun
 * total_harga transaksi - cukup INSERT ke detail_transaksi, sisanya
 * otomatis dikerjakan oleh trigger di level database.
 */
public class TransaksiDAO {

    public TransaksiDAO() {
    }

    /**
     * Membuat baris transaksi baru (header transaksi) dan mengambil
     * id yang otomatis di-generate oleh AUTO_INCREMENT.
     *
     * total_harga tidak diisi manual di sini - nilai awal 0 diserahkan
     * ke database, dan akan otomatis ter-update oleh trigger begitu
     * detail_transaksi ditambahkan lewat addDetail().
     *
     * @param transaksi objek Transaksi berisi kodeTransaksi, user, dan
     *                  pelanggan (pelanggan boleh null untuk pelanggan umum)
     * @return id transaksi yang baru dibuat, atau -1 jika gagal
     */
    public int create(Transaksi transaksi) {
        Connection connection = Koneksi.getConnection();

        if (connection == null) {
            return -1;
        }

        try {
            int id = create(connection, transaksi);
            return id;
        } finally {
            Koneksi.closeConnection(connection);
        }
    }

    /**
     * Varian create() yang menerima Connection dari luar, agar bisa
     * digabung dalam satu transaction (commit/rollback bersama) dengan
     * pemanggilan addDetail() lainnya oleh pemanggil (mis. Service,
     * meskipun Service belum dibuat pada tahap ini).
     *
     * Method ini TIDAK menutup connection dan TIDAK melakukan
     * commit/rollback - itu menjadi tanggung jawab pemanggil yang
     * memegang Connection tersebut.
     *
     * @param connection koneksi aktif yang sudah dibuka oleh pemanggil
     * @param transaksi  objek Transaksi yang akan disimpan
     * @return id transaksi yang baru dibuat, atau -1 jika gagal
     */
    public int create(Connection connection, Transaksi transaksi) {
        String sql = "INSERT INTO transaksi (kode_transaksi, id_user, id_pelanggan, tanggal_transaksi, total_harga) "
                + "VALUES (?, ?, ?, ?, 0)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, transaksi.getKodeTransaksi());
            ps.setInt(2, transaksi.getUser().getId());

            if (transaksi.getPelanggan() != null) {
                ps.setInt(3, transaksi.getPelanggan().getId());
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }

            if (transaksi.getTanggalTransaksi() != null) {
                ps.setTimestamp(4, new Timestamp(transaksi.getTanggalTransaksi().getTime()));
            } else {
                ps.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            }

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                return -1;
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
            return -1;
        } catch (SQLException e) {
            System.err.println("Gagal membuat transaksi baru: " + transaksi.getKodeTransaksi());
            System.err.println("Pesan: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Menambahkan satu baris detail_transaksi.
     *
     * Method ini HANYA melakukan INSERT ke detail_transaksi. Pengurangan
     * stok barang dan pembaruan total_harga transaksi TIDAK dilakukan
     * secara manual di sini - keduanya otomatis ditangani oleh trigger
     * database (lihat database/trigger.sql).
     *
     * @param detail objek DetailTransaksi berisi transaksi, barang,
     *               jumlah, hargaSatuan, dan subTotal
     * @return true jika berhasil insert, false jika gagal
     */
    public boolean addDetail(DetailTransaksi detail) {
        Connection connection = Koneksi.getConnection();

        if (connection == null) {
            return false;
        }

        try {
            return addDetail(connection, detail);
        } finally {
            Koneksi.closeConnection(connection);
        }
    }

    /**
     * Varian addDetail() yang menerima Connection dari luar, agar bisa
     * digabung dalam satu transaction (commit/rollback bersama) dengan
     * pemanggilan create() lainnya oleh pemanggil.
     *
     * Method ini TIDAK menutup connection dan TIDAK melakukan
     * commit/rollback - itu menjadi tanggung jawab pemanggil.
     *
     * @param connection koneksi aktif yang sudah dibuka oleh pemanggil
     * @param detail     objek DetailTransaksi yang akan disimpan
     * @return true jika berhasil insert, false jika gagal
     */
    public boolean addDetail(Connection connection, DetailTransaksi detail) {
        String sql = "INSERT INTO detail_transaksi (id_transaksi, id_barang, qty, harga_satuan, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, detail.getTransaksi().getId());
            ps.setInt(2, detail.getBarang().getId());
            ps.setInt(3, detail.getJumlah());
            ps.setDouble(4, detail.getHargaSatuan());
            ps.setDouble(5, detail.getSubTotal());

            int affectedRows = ps.executeUpdate();
            // Stok barang & total_harga transaksi otomatis diperbarui
            // oleh trigger database setelah INSERT ini berhasil.
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menambahkan detail transaksi untuk id_transaksi: "
                    + detail.getTransaksi().getId());
            System.err.println("Pesan: " + e.getMessage());
            return false;
        }
    }

    /**
     * Membuat transaksi beserta seluruh detailnya sekaligus dalam SATU
     * database transaction (commit/rollback bersama), menggunakan
     * connection.setAutoCommit(false).
     *
     * Jika salah satu addDetail() gagal di tengah proses, seluruh
     * perubahan (termasuk header transaksi yang sudah ter-insert)
     * akan di-rollback, sehingga tidak ada data transaksi yang
     * setengah jadi tersimpan di database.
     *
     * @param transaksi objek Transaksi (header) beserta detailTransaksiList
     *                  yang sudah diisi
     * @return id transaksi yang berhasil dibuat, atau -1 jika gagal
     *         (dan seluruh perubahan sudah di-rollback)
     */
    public int createWithDetail(Transaksi transaksi) {
        Connection connection = Koneksi.getConnection();

        if (connection == null) {
            return -1;
        }

        int idTransaksi = -1;

        try {
            connection.setAutoCommit(false);

            idTransaksi = create(connection, transaksi);
            if (idTransaksi == -1) {
                connection.rollback();
                return -1;
            }

            List<DetailTransaksi> detailList = transaksi.getDetailTransaksiList();
            if (detailList != null) {
                for (DetailTransaksi detail : detailList) {
                    // Pastikan setiap detail merujuk ke transaksi yang baru dibuat
                    detail.getTransaksi().setId(idTransaksi);

                    boolean success = addDetail(connection, detail);
                    if (!success) {
                        connection.rollback();
                        return -1;
                    }
                }
            }

            connection.commit();
            return idTransaksi;
        } catch (SQLException e) {
            System.err.println("Gagal membuat transaksi beserta detail, melakukan rollback.");
            System.err.println("Pesan: " + e.getMessage());
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Gagal melakukan rollback: " + rollbackEx.getMessage());
            }
            return -1;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Gagal mengembalikan auto-commit: " + e.getMessage());
            }
            Koneksi.closeConnection(connection);
        }
    }

    /**
     * Mencari satu transaksi berdasarkan id, lengkap dengan header
     * transaksi dan seluruh detail_transaksi terkait.
     *
     * @param id id transaksi yang dicari
     * @return objek Transaksi (beserta detailTransaksiList terisi) jika
     *         ditemukan, atau null jika tidak ada / terjadi error.
     */
    public Transaksi findById(int id) {
        String sqlHeader = "SELECT t.id, t.kode_transaksi, t.tanggal_transaksi, t.total_harga, "
                + "t.id_user, u.username, u.role, "
                + "t.id_pelanggan, p.kode_pelanggan, p.nama_pelanggan, p.alamat, p.no_telepon "
                + "FROM transaksi t "
                + "INNER JOIN users u ON u.id = t.id_user "
                + "LEFT JOIN pelanggan p ON p.id = t.id_pelanggan "
                + "WHERE t.id = ?";

        String sqlDetail = "SELECT dt.id, dt.id_transaksi, dt.id_barang, dt.qty, dt.harga_satuan, dt.subtotal, "
                + "b.kode_barang, b.nama_barang, b.kategori, b.harga, b.stok "
                + "FROM detail_transaksi dt "
                + "INNER JOIN barang b ON b.id = dt.id_barang "
                + "WHERE dt.id_transaksi = ? "
                + "ORDER BY dt.id ASC";

        Connection connection = Koneksi.getConnection();
        Transaksi transaksi = null;

        if (connection == null) {
            return null;
        }

        try (PreparedStatement psHeader = connection.prepareStatement(sqlHeader)) {
            psHeader.setInt(1, id);

            try (ResultSet rsHeader = psHeader.executeQuery()) {
                if (rsHeader.next()) {
                    transaksi = mapResultSetToTransaksi(rsHeader);
                }
            }

            if (transaksi == null) {
                return null;
            }

            List<DetailTransaksi> detailList = new ArrayList<>();
            try (PreparedStatement psDetail = connection.prepareStatement(sqlDetail)) {
                psDetail.setInt(1, id);

                try (ResultSet rsDetail = psDetail.executeQuery()) {
                    while (rsDetail.next()) {
                        DetailTransaksi detail = mapResultSetToDetailTransaksi(rsDetail, transaksi);
                        detailList.add(detail);
                    }
                }
            }

            transaksi.setDetailTransaksiList(detailList);
        } catch (SQLException e) {
            System.err.println("Gagal mengambil transaksi dengan id: " + id);
            System.err.println("Pesan: " + e.getMessage());
            return null;
        } finally {
            Koneksi.closeConnection(connection);
        }

        return transaksi;
    }

    /**
     * Mengambil seluruh data transaksi (header saja, tanpa detail),
     * diurutkan dari transaksi terbaru.
     *
     * Untuk mengambil detail_transaksi sekaligus, gunakan findById()
     * per transaksi, agar tidak melakukan query N+1 yang tidak perlu
     * ketika hanya butuh daftar ringkas transaksi.
     *
     * @return list Transaksi (kosong jika tidak ada data atau terjadi
     *         error, tidak pernah null).
     */
    public List<Transaksi> findAll() {
        String sql = "SELECT t.id, t.kode_transaksi, t.tanggal_transaksi, t.total_harga, "
                + "t.id_user, u.username, u.role, "
                + "t.id_pelanggan, p.kode_pelanggan, p.nama_pelanggan, p.alamat, p.no_telepon "
                + "FROM transaksi t "
                + "INNER JOIN users u ON u.id = t.id_user "
                + "LEFT JOIN pelanggan p ON p.id = t.id_pelanggan "
                + "ORDER BY t.tanggal_transaksi DESC";

        Connection connection = Koneksi.getConnection();
        List<Transaksi> transaksiList = new ArrayList<>();

        if (connection == null) {
            return transaksiList;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                transaksiList.add(mapResultSetToTransaksi(rs));
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil seluruh data transaksi.");
            System.err.println("Pesan: " + e.getMessage());
        } finally {
            Koneksi.closeConnection(connection);
        }

        return transaksiList;
    }

    /**
     * Mengambil laporan transaksi dalam rentang tanggal tertentu,
     * dengan memanfaatkan view v_laporan_penjualan yang sudah tersedia
     * di database/view.sql (kode_transaksi, tanggal_transaksi, nama_kasir,
     * nama_pelanggan, total_harga).
     *
     * Method ini mengembalikan header transaksi saja (tanpa detail),
     * sesuai kolom yang tersedia pada view laporan.
     *
     * @param tanggalAwal  tanggal mulai (format: yyyy-MM-dd)
     * @param tanggalAkhir tanggal akhir (format: yyyy-MM-dd)
     * @return list Transaksi (kosong jika tidak ada data atau terjadi
     *         error, tidak pernah null).
     */
    public List<Transaksi> findByTanggal(String tanggalAwal, String tanggalAkhir) {
        String sql = "SELECT kode_transaksi, tanggal_transaksi, nama_kasir, nama_pelanggan, total_harga "
                + "FROM v_laporan_penjualan "
                + "WHERE tanggal_transaksi >= ? AND tanggal_transaksi < DATE_ADD(?, INTERVAL 1 DAY) "
                + "ORDER BY tanggal_transaksi ASC";

        Connection connection = Koneksi.getConnection();
        List<Transaksi> transaksiList = new ArrayList<>();

        if (connection == null) {
            return transaksiList;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, tanggalAwal);
            ps.setString(2, tanggalAkhir);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaksi transaksi = new Transaksi();
                    transaksi.setKodeTransaksi(rs.getString("kode_transaksi"));
                    transaksi.setTanggalTransaksi(rs.getTimestamp("tanggal_transaksi"));
                    transaksi.setTotalHarga(rs.getDouble("total_harga"));

                    // View hanya menyediakan nama_kasir (String) dan
                    // nama_pelanggan (String), bukan objek User/Pelanggan
                    // lengkap, karena view memang dirancang ringkas untuk
                    // laporan. Nilai ini dititipkan lewat objek User dan
                    // Pelanggan minimal agar tetap bisa diakses lewat
                    // getter yang sama.
                    User user = new User();
                    user.setUsername(rs.getString("nama_kasir"));
                    transaksi.setUser(user);

                    Pelanggan pelanggan = new Pelanggan();
                    pelanggan.setNamaPelanggan(rs.getString("nama_pelanggan"));
                    transaksi.setPelanggan(pelanggan);

                    transaksiList.add(transaksi);
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil laporan transaksi antara "
                    + tanggalAwal + " s/d " + tanggalAkhir);
            System.err.println("Pesan: " + e.getMessage());
        } finally {
            Koneksi.closeConnection(connection);
        }

        return transaksiList;
    }

    /**
     * Helper method untuk memetakan satu baris ResultSet (hasil join
     * transaksi + users + pelanggan) menjadi objek Transaksi.
     * Dipakai bersama oleh findById() dan findAll().
     *
     * @param rs ResultSet yang sedang menunjuk ke baris valid
     * @return objek Transaksi hasil mapping (tanpa detailTransaksiList diisi)
     * @throws SQLException jika terjadi error saat membaca kolom
     */
    private Transaksi mapResultSetToTransaksi(ResultSet rs) throws SQLException {
        Transaksi transaksi = new Transaksi();
        transaksi.setId(rs.getInt("id"));
        transaksi.setKodeTransaksi(rs.getString("kode_transaksi"));
        transaksi.setTanggalTransaksi(rs.getTimestamp("tanggal_transaksi"));
        transaksi.setTotalHarga(rs.getDouble("total_harga"));

        User user = new User();
        user.setId(rs.getInt("id_user"));
        user.setUsername(rs.getString("username"));
        user.setRole(rs.getString("role"));
        transaksi.setUser(user);

        int idPelanggan = rs.getInt("id_pelanggan");
        if (!rs.wasNull()) {
            Pelanggan pelanggan = new Pelanggan();
            pelanggan.setId(idPelanggan);
            pelanggan.setKodePelanggan(rs.getString("kode_pelanggan"));
            pelanggan.setNamaPelanggan(rs.getString("nama_pelanggan"));
            pelanggan.setAlamat(rs.getString("alamat"));
            pelanggan.setNoTelepon(rs.getString("no_telepon"));
            transaksi.setPelanggan(pelanggan);
        } else {
            transaksi.setPelanggan(null);
        }

        return transaksi;
    }

    /**
     * Helper method untuk memetakan satu baris ResultSet (hasil join
     * detail_transaksi + barang) menjadi objek DetailTransaksi.
     * Dipakai oleh findById().
     *
     * @param rs        ResultSet yang sedang menunjuk ke baris valid
     * @param transaksi objek Transaksi induk yang akan direferensikan
     *                  oleh setiap DetailTransaksi
     * @return objek DetailTransaksi hasil mapping
     * @throws SQLException jika terjadi error saat membaca kolom
     */
    private DetailTransaksi mapResultSetToDetailTransaksi(ResultSet rs, Transaksi transaksi) throws SQLException {
        DetailTransaksi detail = new DetailTransaksi();
        detail.setId(rs.getInt("id"));
        detail.setTransaksi(transaksi);
        detail.setJumlah(rs.getInt("qty"));
        detail.setHargaSatuan(rs.getDouble("harga_satuan"));
        detail.setSubTotal(rs.getDouble("subtotal"));

        Barang barang = new Barang();
        barang.setId(rs.getInt("id_barang"));
        barang.setKodeBarang(rs.getString("kode_barang"));
        barang.setNamaBarang(rs.getString("nama_barang"));
        barang.setKategori(rs.getString("kategori"));
        barang.setHarga(rs.getDouble("harga"));
        barang.setStok(rs.getInt("stok"));
        detail.setBarang(barang);

        return detail;
    }
}
