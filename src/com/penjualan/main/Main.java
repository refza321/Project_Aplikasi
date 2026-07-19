package com.penjualan.main;

import com.penjualan.view.LoginForm;

import javax.swing.SwingUtilities;

/**
 * Entry point resmi aplikasi Penjualan.
 *
 * Hanya bertugas sebagai launcher yang menjalankan LoginForm di Event
 * Dispatch Thread (EDT) lewat SwingUtilities.invokeLater(), sesuai
 * praktik standar Java Swing agar seluruh komponen GUI dibuat dan
 * dimodifikasi di thread yang benar.
 *
 * Alur aplikasi: Main -> LoginForm -> MainMenu -> Frame lainnya
 * (BarangFrame, PelangganFrame, TransaksiFrame, LaporanFrame).
 *
 * Main.java tidak membuka koneksi database, tidak menjalankan query
 * SQL, dan tidak membuat instance Controller/Service/DAO secara
 * langsung - seluruh inisialisasi tersebut sudah ditangani oleh
 * LoginForm (yang membuat AuthController sendiri) beserta Frame-Frame
 * berikutnya.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginForm loginForm = new LoginForm();
                loginForm.setVisible(true);
            }
        });
    }
}
