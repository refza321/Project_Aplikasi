package com.penjualan.service;

import com.penjualan.dao.UserDAO;
import com.penjualan.model.User;

/**
 * Service layer untuk autentikasi dan otorisasi user.
 * Berada di antara Controller dan UserDAO (Controller -> Service -> DAO).
 *
 * Tidak melakukan query database secara langsung; seluruh akses data
 * didelegasikan ke UserDAO yang sudah ada. Service ini hanya menambahkan
 * validasi input dan aturan bisnis sederhana sebelum memanggil DAO.
 */
public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Konstruktor dengan dependency injection, berguna untuk unit testing
     * (misalnya menyuntikkan mock/stub UserDAO).
     *
     * @param userDAO instance UserDAO yang akan dipakai
     */
    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Melakukan proses login.
     * Validasi input dilakukan di layer ini sebelum diteruskan ke DAO,
     * agar UserDAO tetap murni sebagai data access layer.
     *
     * @param username username yang diinput user
     * @param password password yang diinput user (plain text, sesuai
     *                 struktur tabel users saat ini)
     * @return objek User jika login berhasil, atau null jika username/
     *         password kosong, kombinasi salah, atau terjadi error DAO
     */
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        if (password == null || password.isEmpty()) {
            return null;
        }

        return userDAO.login(username.trim(), password);
    }

    /**
     * Mengecek apakah user yang sedang login memiliki role tertentu.
     * Berguna untuk kontrol akses fitur di Controller/View
     * (mis. hanya "admin" yang boleh mengelola data user).
     *
     * @param user       user yang sedang login (hasil dari login())
     * @param expectedRole role yang diharapkan, mis. "admin" atau "kasir"
     * @return true jika user tidak null dan role-nya cocok
     *         (case-insensitive), false jika sebaliknya
     */
    public boolean hasRole(User user, String expectedRole) {
        if (user == null || expectedRole == null) {
            return false;
        }
        return expectedRole.equalsIgnoreCase(user.getRole());
    }

    /**
     * Mendaftarkan user baru.
     * Melakukan validasi dasar (username tidak boleh kosong, password
     * tidak boleh kosong, username belum dipakai) sebelum menyimpan
     * lewat UserDAO.insert().
     *
     * @param username username user baru
     * @param password password user baru (plain text)
     * @param role     role user baru, mis. "admin" atau "kasir"
     * @return true jika berhasil didaftarkan, false jika validasi gagal
     *         atau username sudah dipakai, atau insert ke DAO gagal
     */
    public boolean register(String username, String password, String role) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        if (password == null || password.isEmpty()) {
            return false;
        }
        if (role == null || role.trim().isEmpty()) {
            return false;
        }

        if (isUsernameTaken(username.trim())) {
            return false;
        }

        User userBaru = new User();
        userBaru.setUsername(username.trim());
        userBaru.setPassword(password);
        userBaru.setRole(role.trim());

        return userDAO.insert(userBaru);
    }

    /**
     * Mengecek apakah sebuah username sudah terdaftar di database.
     * Dipakai secara internal oleh register(), tapi dibuat public agar
     * bisa juga dipakai langsung oleh Controller/View (mis. validasi
     * real-time saat user mengisi form registrasi).
     *
     * @param username username yang ingin dicek
     * @return true jika username sudah ada di database, false jika belum
     *         atau username kosong/null
     */
    public boolean isUsernameTaken(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        for (User u : userDAO.findAll()) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                return true;
            }
        }
        return false;
    }
}
