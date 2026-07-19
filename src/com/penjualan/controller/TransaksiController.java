package com.penjualan.controller;

import com.penjualan.model.Transaksi;
import com.penjualan.service.TransaksiService;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller untuk entitas Transaksi.
 * Berada di antara View dan TransaksiService (View -> Controller -> Service).
 *
 * Tidak melakukan query database maupun validasi bisnis secara langsung;
 * seluruh aturan tersebut sudah ditangani oleh TransaksiService. Controller
 * ini hanya menjadi penghubung tipis antara View dan Service.
 *
 * Catatan: pengurangan stok barang dan perhitungan total_harga transaksi
 * sepenuhnya ditangani oleh trigger database lewat
 * TransaksiService.buatTransaksi() -> TransaksiDAO.createWithDetail().
 * Controller ini tidak melakukan update stok/total_harga secara manual.
 */
public class TransaksiController {

    private final TransaksiService transaksiService;

    public TransaksiController() {
        this.transaksiService = new TransaksiService();
    }

    /**
     * Konstruktor dengan dependency injection, berguna untuk unit testing
     * (misalnya menyuntikkan mock/stub TransaksiService).
     *
     * @param transaksiService instance TransaksiService yang akan dipakai
     */
    public TransaksiController(TransaksiService transaksiService) {
        this.transaksiService = transaksiService;
    }

    /**
     * Membuat transaksi baru beserta seluruh detailnya lewat
     * TransaksiService. Validasi bisnis (user wajib ada, detail tidak
     * boleh kosong, qty/harga/subtotal valid) sudah ditangani oleh
     * TransaksiService.
     *
     * @param transaksi objek Transaksi (header) beserta
     *                  detailTransaksiList yang sudah diisi
     * @return id transaksi yang berhasil dibuat, atau -1 jika validasi
     *         gagal atau penyimpanan ke Service/DAO gagal
     */
    public int buatTransaksi(Transaksi transaksi) {
        return transaksiService.buatTransaksi(transaksi);
    }

    /**
     * Mencari satu transaksi berdasarkan id lewat TransaksiService,
     * lengkap dengan detail transaksi terkait.
     *
     * @param id id transaksi yang dicari
     * @return objek Transaksi jika ditemukan, atau null jika tidak ada /
     *         id tidak valid
     */
    public Transaksi getTransaksiById(int id) {
        return transaksiService.getTransaksiById(id);
    }

    /**
     * Mengambil seluruh data transaksi (header saja, tanpa detail)
     * lewat TransaksiService.
     *
     * @return list Transaksi (kosong jika tidak ada data, tidak pernah null)
     */
    public List<Transaksi> getAllTransaksi() {
        return transaksiService.getAllTransaksi();
    }

    /**
     * Mengambil laporan penjualan dalam rentang tanggal tertentu lewat
     * TransaksiService.
     *
     * @param tanggalAwal  tanggal mulai laporan (inklusif)
     * @param tanggalAkhir tanggal akhir laporan (inklusif)
     * @return list Transaksi hasil laporan (kosong jika tidak ada data
     *         atau parameter tidak valid, tidak pernah null)
     */
    public List<Transaksi> getLaporanPenjualan(LocalDate tanggalAwal, LocalDate tanggalAkhir) {
        return transaksiService.getLaporanPenjualan(tanggalAwal, tanggalAkhir);
    }
}
