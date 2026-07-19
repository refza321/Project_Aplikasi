package com.penjualan.service;

import com.penjualan.dao.BarangDAO;
import com.penjualan.model.Barang;

import java.util.List;

/**
 * Service layer untuk entitas Barang.
 * Berada di antara Controller dan BarangDAO (Controller -> Service -> DAO).
 *
 * Tidak melakukan query database secara langsung; seluruh akses data
 * didelegasikan ke BarangDAO yang sudah ada. Service ini hanya menambahkan
 * validasi input dan aturan bisnis sederhana sebelum memanggil DAO.
 */
public class BarangService {

    private final BarangDAO barangDAO;

    public BarangService() {
        this.barangDAO = new BarangDAO();
    }

    /**
     * Konstruktor dengan dependency injection, berguna untuk unit testing
     * (misalnya menyuntikkan mock/stub BarangDAO).
     *
     * @param barangDAO instance BarangDAO yang akan dipakai
     */
    public BarangService(BarangDAO barangDAO) {
        this.barangDAO = barangDAO;
    }

    /**
     * Mengambil seluruh data barang.
     *
     * @return list Barang (kosong jika tidak ada data, tidak pernah null)
     */
    public List<Barang> getAllBarang() {
        return barangDAO.findAll();
    }

    /**
     * Mencari satu barang berdasarkan id.
     *
     * @param id id barang yang dicari
     * @return objek Barang jika ditemukan, atau null jika tidak ada /
     *         id tidak valid
     */
    public Barang getBarangById(int id) {
        if (id <= 0) {
            return null;
        }
        return barangDAO.findById(id);
    }

    /**
     * Mencari barang berdasarkan keyword (kode_barang, nama_barang,
     * atau kategori).
     *
     * @param keyword kata kunci pencarian
     * @return list Barang yang cocok (kosong jika keyword kosong/null,
     *         tidak ada hasil, tidak pernah null)
     */
    public List<Barang> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new java.util.ArrayList<>();
        }
        return barangDAO.search(keyword.trim());
    }

    /**
     * Menambahkan barang baru setelah lolos validasi bisnis:
     * - kode barang wajib diisi
     * - nama barang wajib diisi
     * - harga tidak boleh negatif
     * - stok tidak boleh negatif
     *
     * @param barang objek Barang yang akan disimpan
     * @return true jika berhasil ditambahkan, false jika validasi gagal
     *         atau insert ke DAO gagal
     */
    public boolean tambahBarang(Barang barang) {
        if (!validasiBarang(barang)) {
            return false;
        }
        return barangDAO.insert(barang);
    }

    /**
     * Memperbarui data barang yang sudah ada, setelah lolos validasi
     * bisnis yang sama seperti tambahBarang(), ditambah pengecekan id
     * yang valid.
     *
     * @param barang objek Barang dengan id yang valid beserta data terbaru
     * @return true jika berhasil diperbarui, false jika validasi gagal
     *         atau update ke DAO gagal
     */
    public boolean updateBarang(Barang barang) {
        if (barang == null || barang.getId() <= 0) {
            return false;
        }
        if (!validasiBarang(barang)) {
            return false;
        }
        return barangDAO.update(barang);
    }

    /**
     * Menghapus barang berdasarkan id.
     * Catatan: penghapusan akan gagal (return false) jika barang sudah
     * pernah muncul di detail_transaksi, karena foreign key
     * ON DELETE RESTRICT di database (ditangani otomatis oleh
     * BarangDAO.delete()).
     *
     * @param id id barang yang akan dihapus
     * @return true jika berhasil dihapus, false jika id tidak valid
     *         atau delete ke DAO gagal
     */
    public boolean hapusBarang(int id) {
        if (id <= 0) {
            return false;
        }
        return barangDAO.delete(id);
    }

    /**
     * Validasi bisnis sederhana untuk data Barang, dipakai bersama oleh
     * tambahBarang() dan updateBarang() agar tidak ada duplikasi aturan.
     *
     * Aturan:
     * - objek barang tidak boleh null
     * - kode barang wajib ada (tidak null/kosong)
     * - nama barang wajib ada (tidak null/kosong)
     * - harga tidak boleh negatif
     * - stok tidak boleh negatif
     *
     * @param barang objek Barang yang akan divalidasi
     * @return true jika seluruh aturan terpenuhi, false jika salah satu
     *         aturan dilanggar
     */
    private boolean validasiBarang(Barang barang) {
        if (barang == null) {
            return false;
        }
        if (barang.getKodeBarang() == null || barang.getKodeBarang().trim().isEmpty()) {
            return false;
        }
        if (barang.getNamaBarang() == null || barang.getNamaBarang().trim().isEmpty()) {
            return false;
        }
        if (barang.getHarga() < 0) {
            return false;
        }
        if (barang.getStok() < 0) {
            return false;
        }
        return true;
    }
}
