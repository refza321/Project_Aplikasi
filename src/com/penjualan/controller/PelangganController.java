package com.penjualan.controller;

import com.penjualan.model.Pelanggan;
import com.penjualan.service.PelangganService;

import java.util.List;

/**
 * Controller untuk entitas Pelanggan.
 * Berada di antara View dan PelangganService (View -> Controller -> Service).
 *
 * Tidak melakukan query database maupun validasi bisnis secara langsung;
 * seluruh aturan tersebut sudah ditangani oleh PelangganService. Controller
 * ini hanya menjadi penghubung tipis antara View dan Service.
 */
public class PelangganController {

    private final PelangganService pelangganService;

    public PelangganController() {
        this.pelangganService = new PelangganService();
    }

    /**
     * Konstruktor dengan dependency injection, berguna untuk unit testing
     * (misalnya menyuntikkan mock/stub PelangganService).
     *
     * @param pelangganService instance PelangganService yang akan dipakai
     */
    public PelangganController(PelangganService pelangganService) {
        this.pelangganService = pelangganService;
    }

    /**
     * Mengambil seluruh data pelanggan lewat PelangganService.
     *
     * @return list Pelanggan (kosong jika tidak ada data, tidak pernah null)
     */
    public List<Pelanggan> getAllPelanggan() {
        return pelangganService.getAllPelanggan();
    }

    /**
     * Mencari satu pelanggan berdasarkan id lewat PelangganService.
     *
     * @param id id pelanggan yang dicari
     * @return objek Pelanggan jika ditemukan, atau null jika tidak ada /
     *         id tidak valid
     */
    public Pelanggan getPelangganById(int id) {
        return pelangganService.getPelangganById(id);
    }

    /**
     * Mencari pelanggan berdasarkan keyword lewat PelangganService.
     *
     * @param keyword kata kunci pencarian
     * @return list Pelanggan yang cocok (kosong jika tidak ada hasil,
     *         tidak pernah null)
     */
    public List<Pelanggan> search(String keyword) {
        return pelangganService.search(keyword);
    }

    /**
     * Menambahkan pelanggan baru lewat PelangganService.
     * Validasi bisnis (kode/nama wajib ada, no_telepon jika diisi tidak
     * boleh kosong/spasi) sudah ditangani oleh PelangganService.
     *
     * @param pelanggan objek Pelanggan yang akan disimpan
     * @return true jika berhasil ditambahkan, false jika validasi gagal
     *         atau insert ke Service/DAO gagal
     */
    public boolean tambahPelanggan(Pelanggan pelanggan) {
        return pelangganService.tambahPelanggan(pelanggan);
    }

    /**
     * Memperbarui data pelanggan yang sudah ada lewat PelangganService.
     *
     * @param pelanggan objek Pelanggan dengan id yang valid beserta data terbaru
     * @return true jika berhasil diperbarui, false jika validasi gagal
     *         atau update ke Service/DAO gagal
     */
    public boolean updatePelanggan(Pelanggan pelanggan) {
        return pelangganService.updatePelanggan(pelanggan);
    }

    /**
     * Menghapus pelanggan berdasarkan id lewat PelangganService.
     *
     * @param id id pelanggan yang akan dihapus
     * @return true jika berhasil dihapus, false jika id tidak valid
     *         atau delete ke Service/DAO gagal
     */
    public boolean hapusPelanggan(int id) {
        return pelangganService.hapusPelanggan(id);
    }
}
