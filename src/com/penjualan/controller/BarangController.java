package com.penjualan.controller;

import com.penjualan.model.Barang;
import com.penjualan.service.BarangService;

import java.util.List;

/**
 * Controller untuk entitas Barang.
 * Berada di antara View dan BarangService (View -> Controller -> Service).
 *
 * Tidak melakukan query database maupun validasi bisnis secara langsung;
 * seluruh aturan tersebut sudah ditangani oleh BarangService. Controller
 * ini hanya menjadi penghubung tipis antara View dan Service.
 */
public class BarangController {

    private final BarangService barangService;

    public BarangController() {
        this.barangService = new BarangService();
    }

    /**
     * Konstruktor dengan dependency injection, berguna untuk unit testing
     * (misalnya menyuntikkan mock/stub BarangService).
     *
     * @param barangService instance BarangService yang akan dipakai
     */
    public BarangController(BarangService barangService) {
        this.barangService = barangService;
    }

    /**
     * Mengambil seluruh data barang lewat BarangService.
     *
     * @return list Barang (kosong jika tidak ada data, tidak pernah null)
     */
    public List<Barang> getAllBarang() {
        return barangService.getAllBarang();
    }

    /**
     * Mencari satu barang berdasarkan id lewat BarangService.
     *
     * @param id id barang yang dicari
     * @return objek Barang jika ditemukan, atau null jika tidak ada /
     *         id tidak valid
     */
    public Barang getBarangById(int id) {
        return barangService.getBarangById(id);
    }

    /**
     * Mencari barang berdasarkan keyword lewat BarangService.
     *
     * @param keyword kata kunci pencarian
     * @return list Barang yang cocok (kosong jika tidak ada hasil,
     *         tidak pernah null)
     */
    public List<Barang> search(String keyword) {
        return barangService.search(keyword);
    }

    /**
     * Menambahkan barang baru lewat BarangService.
     * Validasi bisnis (kode/nama wajib ada, harga & stok tidak boleh
     * negatif) sudah ditangani oleh BarangService.
     *
     * @param barang objek Barang yang akan disimpan
     * @return true jika berhasil ditambahkan, false jika validasi gagal
     *         atau insert ke Service/DAO gagal
     */
    public boolean tambahBarang(Barang barang) {
        return barangService.tambahBarang(barang);
    }

    /**
     * Memperbarui data barang yang sudah ada lewat BarangService.
     *
     * @param barang objek Barang dengan id yang valid beserta data terbaru
     * @return true jika berhasil diperbarui, false jika validasi gagal
     *         atau update ke Service/DAO gagal
     */
    public boolean updateBarang(Barang barang) {
        return barangService.updateBarang(barang);
    }

    /**
     * Menghapus barang berdasarkan id lewat BarangService.
     *
     * @param id id barang yang akan dihapus
     * @return true jika berhasil dihapus, false jika id tidak valid
     *         atau delete ke Service/DAO gagal
     */
    public boolean hapusBarang(int id) {
        return barangService.hapusBarang(id);
    }
}
