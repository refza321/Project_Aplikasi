package com.penjualan.service;

import com.penjualan.dao.TransaksiDAO;
import com.penjualan.model.DetailTransaksi;
import com.penjualan.model.Transaksi;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service layer untuk entitas Transaksi.
 * Berada di antara Controller dan TransaksiDAO (Controller -> Service -> DAO).
 *
 * Tidak melakukan query database secara langsung; seluruh akses data
 * didelegasikan ke TransaksiDAO yang sudah ada. Service ini hanya
 * menambahkan validasi input dan aturan bisnis sederhana sebelum
 * memanggil DAO.
 *
 * PENTING - Stok & total_harga:
 * Pengurangan stok barang dan perhitungan total_harga transaksi SUDAH
 * ditangani otomatis oleh trigger database (lihat database/trigger.sql)
 * setiap kali detail_transaksi di-INSERT. Service ini TIDAK melakukan
 * update stok maupun total_harga secara manual - keduanya sepenuhnya
 * diserahkan ke trigger lewat TransaksiDAO.createWithDetail().
 */
public class TransaksiService {

    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final TransaksiDAO transaksiDAO;

    public TransaksiService() {
        this.transaksiDAO = new TransaksiDAO();
    }

    /**
     * Konstruktor dengan dependency injection, berguna untuk unit testing
     * (misalnya menyuntikkan mock/stub TransaksiDAO).
     *
     * @param transaksiDAO instance TransaksiDAO yang akan dipakai
     */
    public TransaksiService(TransaksiDAO transaksiDAO) {
        this.transaksiDAO = transaksiDAO;
    }

    /**
     * Membuat transaksi baru beserta seluruh detailnya, setelah lolos
     * validasi bisnis. Menggunakan TransaksiDAO.createWithDetail() yang
     * sudah menjalankan header + detail dalam satu database transaction
     * (commit/rollback bersama).
     *
     * Tidak ada update stok atau total_harga manual di sini - keduanya
     * otomatis ditangani oleh trigger database begitu detail_transaksi
     * berhasil di-insert oleh DAO.
     *
     * @param transaksi objek Transaksi (header) beserta
     *                  detailTransaksiList yang sudah diisi
     * @return id transaksi yang berhasil dibuat, atau -1 jika validasi
     *         gagal atau createWithDetail() ke DAO gagal
     */
    public int buatTransaksi(Transaksi transaksi) {
        if (!validasiTransaksi(transaksi)) {
            return -1;
        }
        return transaksiDAO.createWithDetail(transaksi);
    }

    /**
     * Mencari satu transaksi berdasarkan id, lengkap dengan detail
     * transaksi terkait.
     *
     * @param id id transaksi yang dicari
     * @return objek Transaksi jika ditemukan, atau null jika tidak ada /
     *         id tidak valid
     */
    public Transaksi getTransaksiById(int id) {
        if (id <= 0) {
            return null;
        }
        return transaksiDAO.findById(id);
    }

    /**
     * Mengambil seluruh data transaksi (header saja, tanpa detail),
     * diurutkan dari transaksi terbaru.
     *
     * @return list Transaksi (kosong jika tidak ada data, tidak pernah null)
     */
    public List<Transaksi> getAllTransaksi() {
        return transaksiDAO.findAll();
    }

    /**
     * Mengambil laporan penjualan dalam rentang tanggal tertentu.
     * Menerima parameter LocalDate agar lebih aman dan mudah dipakai
     * oleh Controller/View dibanding String mentah, lalu mengonversinya
     * ke format yyyy-MM-dd yang dibutuhkan oleh
     * TransaksiDAO.findByTanggal() (tanpa mengubah signature DAO).
     *
     * @param tanggalAwal  tanggal mulai laporan (inklusif)
     * @param tanggalAkhir tanggal akhir laporan (inklusif)
     * @return list Transaksi hasil laporan (kosong jika tidak ada data,
     *         parameter tidak valid, atau tanggalAwal setelah
     *         tanggalAkhir; tidak pernah null)
     */
    public List<Transaksi> getLaporanPenjualan(LocalDate tanggalAwal, LocalDate tanggalAkhir) {
        if (tanggalAwal == null || tanggalAkhir == null) {
            return new java.util.ArrayList<>();
        }
        if (tanggalAwal.isAfter(tanggalAkhir)) {
            return new java.util.ArrayList<>();
        }

        String awal = tanggalAwal.format(FORMAT_TANGGAL);
        String akhir = tanggalAkhir.format(FORMAT_TANGGAL);

        return transaksiDAO.findByTanggal(awal, akhir);
    }

    /**
     * Validasi bisnis sederhana untuk data Transaksi sebelum disimpan
     * lewat buatTransaksi().
     *
     * Aturan:
     * - objek transaksi tidak boleh null
     * - user/kasir wajib ada (tidak null, id valid)
     * - detail transaksi tidak boleh kosong (null atau list kosong)
     * - setiap detail:
     *   - barang wajib ada (tidak null, id valid)
     *   - qty harus lebih dari 0
     *   - hargaSatuan tidak boleh negatif
     *   - subtotal tidak boleh negatif
     *
     * @param transaksi objek Transaksi yang akan divalidasi
     * @return true jika seluruh aturan terpenuhi, false jika salah satu
     *         aturan dilanggar
     */
    private boolean validasiTransaksi(Transaksi transaksi) {
        if (transaksi == null) {
            return false;
        }
        if (transaksi.getUser() == null || transaksi.getUser().getId() <= 0) {
            return false;
        }

        List<DetailTransaksi> detailList = transaksi.getDetailTransaksiList();
        if (detailList == null || detailList.isEmpty()) {
            return false;
        }

        for (DetailTransaksi detail : detailList) {
            if (!validasiDetailTransaksi(detail)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Validasi bisnis sederhana untuk satu baris DetailTransaksi,
     * dipakai oleh validasiTransaksi() untuk memeriksa setiap detail
     * dalam transaksi.
     *
     * @param detail objek DetailTransaksi yang akan divalidasi
     * @return true jika seluruh aturan terpenuhi, false jika salah satu
     *         aturan dilanggar
     */
    private boolean validasiDetailTransaksi(DetailTransaksi detail) {
        if (detail == null) {
            return false;
        }
        if (detail.getBarang() == null || detail.getBarang().getId() <= 0) {
            return false;
        }
        if (detail.getJumlah() <= 0) {
            return false;
        }
        if (detail.getHargaSatuan() < 0) {
            return false;
        }
        if (detail.getSubTotal() < 0) {
            return false;
        }
        return true;
    }
}
