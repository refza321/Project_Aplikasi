package com.penjualan.controller;

import com.penjualan.model.User;
import com.penjualan.service.AuthService;

/**
 * Controller untuk autentikasi dan otorisasi user.
 * Berada di antara View dan AuthService (View -> Controller -> Service).
 *
 * Tidak melakukan query database maupun validasi bisnis secara langsung;
 * seluruh aturan tersebut sudah ditangani oleh AuthService. Controller
 * ini hanya menjadi penghubung tipis antara View dan Service, ditambah
 * menyimpan state currentUser (siapa yang sedang login di sesi aplikasi
 * saat ini).
 */
public class AuthController {

    private final AuthService authService;
    private User currentUser;

    public AuthController() {
        this.authService = new AuthService();
        this.currentUser = null;
    }

    /**
     * Konstruktor dengan dependency injection, berguna untuk unit testing
     * (misalnya menyuntikkan mock/stub AuthService).
     *
     * @param authService instance AuthService yang akan dipakai
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
        this.currentUser = null;
    }

    /**
     * Melakukan proses login lewat AuthService, dan jika berhasil
     * menyimpan hasilnya sebagai currentUser (state sesi login).
     *
     * @param username username yang diinput dari View
     * @param password password yang diinput dari View
     * @return objek User jika login berhasil, atau null jika gagal
     *         (username/password kosong, kombinasi salah, dsb - sesuai
     *         aturan AuthService.login())
     */
    public User login(String username, String password) {
        User user = authService.login(username, password);
        this.currentUser = user;
        return user;
    }

    /**
     * Mengakhiri sesi login dengan menghapus currentUser.
     * Tidak melakukan apa pun ke database - murni membersihkan state
     * di sisi Controller/aplikasi.
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * Mengambil user yang sedang login di sesi aplikasi saat ini.
     *
     * @return objek User yang sedang login, atau null jika belum ada
     *         yang login / sudah logout
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Mengecek apakah user yang sedang login memiliki role tertentu.
     * Delegasi langsung ke AuthService.hasRole() memakai currentUser
     * yang tersimpan di Controller ini.
     *
     * @param role role yang diharapkan, mis. "admin" atau "kasir"
     * @return true jika ada user yang sedang login dan role-nya cocok
     *         (case-insensitive), false jika belum login atau role
     *         tidak cocok
     */
    public boolean hasRole(String role) {
        return authService.hasRole(currentUser, role);
    }
}
