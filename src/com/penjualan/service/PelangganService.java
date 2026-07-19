package com.penjualan.service;

import com.penjualan.dao.PelangganDAO;
import com.penjualan.model.Pelanggan;

import java.util.ArrayList;
import java.util.List;

/**
 * Service layer untuk entitas Pelanggan.
 * Berada di antara Controller dan PelangganDAO (Controller -> Service -> DAO).
 *
 * Tidak melakukan query database secara langsung; seluruh akses data
 * didelegasikan ke PelangganDAO yang sudah ada. Service ini hanya menambahkan
 * validasi input dan aturan bisnis sederhana sebelum memanggil DAO.
 */
public class PelangganService {

    private final PelangganDAO pelangganDAO;

    public PelangganService() {
        this.pelangganDAO = new PelangganDAO();
    }

    /**
     * Konstruktor dengan dependency injection, berguna untuk unit testing
     * (misalnya menyuntikkan mock/stub PelangganDAO).
     *
     * @param pelangganDAO instance PelangganDAO yang akan dipakai
     */
    public PelangganService(PelangganDAO pelangganDAO) {
        this.pelangganDAO = pelangganDAO;
    }

    /**
     * Mengambil seluruh data pelanggan.
     *
     * @return list Pelanggan (kosong jika tidak ada data, tidak pernah null)
     */
    public List<Pelanggan> getAllPelanggan() {
        return pelangganDAO.findAll();
    }

    /**
     * Mencari satu pelanggan berdasarkan id.
     *
     * @param id id pelanggan yang dicari
     * @return objek Pelanggan jika ditemukan, atau null jika tidak ada /
     *         id tidak valid
     */
    public Pelanggan getPelangganById(int id) {
        if (id <= 0) {
            return null;
        }
        return pelangganDAO.findById(id);
    }

    /**
     * Mencari pelanggan berdasarkan keyword (kode_pelanggan,
     * nama_pelanggan, atau no_telepon).
     *
     * @param keyword kata kunci pencarian
     * @return list Pelanggan yang cocok (kosong jika keyword kosong/null,
     *         tidak ada hasil, tidak pernah null)
     */
    public List<Pelanggan> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return pelangganDAO.search(keyword.trim());
    }

    /**
     * Menambahkan pelanggan baru setelah lolos validasi bisnis:
     * - kode pelanggan wajib diisi
     * - nama pelanggan wajib diisi
     * - nomor telepon, jika diisi, tidak boleh kosong/hanya spasi
     *
     * @param pelanggan objek Pelanggan yang akan disimpan
     * @return true jika berhasil ditambahkan, false jika validasi gagal
     *         atau insert ke DAO gagal
     */
    public boolean tambahPelanggan(Pelanggan pelanggan) {
        if (!validasiPelanggan(pelanggan)) {
            return false;
        }
        return pelangganDAO.insert(pelanggan);
    }

    /**
     * Memperbarui data pelanggan yang sudah ada, setelah lolos validasi
     * bisnis yang sama seperti tambahPelanggan(), ditambah pengecekan id
     * yang valid.
     *
     * @param pelanggan objek Pelanggan dengan id yang valid beserta data terbaru
     * @return true jika berhasil diperbarui, false jika validasi gagal
     *         atau update ke DAO gagal
     */
    public boolean updatePelanggan(Pelanggan pelanggan) {
        if (pelanggan == null || pelanggan.getId() <= 0) {
            return false;
        }
        if (!validasiPelanggan(pelanggan)) {
            return false;
        }
        return pelangganDAO.update(pelanggan);
    }

    /**
     * Menghapus pelanggan berdasarkan id.
     * Catatan: transaksi yang masih mereferensikan pelanggan ini akan
     * otomatis menjadi pelanggan umum (id_pelanggan = NULL), sesuai
     * ON DELETE SET NULL di database (ditangani otomatis oleh
     * PelangganDAO.delete()).
     *
     * @param id id pelanggan yang akan dihapus
     * @return true jika berhasil dihapus, false jika id tidak valid
     *         atau delete ke DAO gagal
     */
    public boolean hapusPelanggan(int id) {
        if (id <= 0) {
            return false;
        }
        return pelangganDAO.delete(id);
    }

    /**
     * Validasi bisnis sederhana untuk data Pelanggan, dipakai bersama
     * oleh tambahPelanggan() dan updatePelanggan() agar tidak ada
     * duplikasi aturan.
     *
     * Aturan:
     * - objek pelanggan tidak boleh null
     * - kode pelanggan wajib ada (tidak null/kosong)
     * - nama pelanggan wajib ada (tidak null/kosong)
     * - nomor telepon boleh tidak diisi (null), tapi jika diisi tidak
     *   boleh berupa string kosong atau hanya spasi
     *
     * @param pelanggan objek Pelanggan yang akan divalidasi
     * @return true jika seluruh aturan terpenuhi, false jika salah satu
     *         aturan dilanggar
     */
    private boolean validasiPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            return false;
        }
        if (pelanggan.getKodePelanggan() == null || pelanggan.getKodePelanggan().trim().isEmpty()) {
            return false;
        }
        if (pelanggan.getNamaPelanggan() == null || pelanggan.getNamaPelanggan().trim().isEmpty()) {
            return false;
        }
        // Nomor telepon bersifat opsional (boleh null), tapi jika diisi
        // tidak boleh kosong/hanya spasi.
        if (pelanggan.getNoTelepon() != null && pelanggan.getNoTelepon().trim().isEmpty()) {
            return false;
        }
        return true;
    }
}
