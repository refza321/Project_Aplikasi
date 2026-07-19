package com.penjualan.view;

import com.penjualan.controller.AuthController;
import com.penjualan.controller.BarangController;
import com.penjualan.controller.PelangganController;
import com.penjualan.controller.TransaksiController;
import com.penjualan.model.User;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Menu utama aplikasi Penjualan, ditampilkan setelah login berhasil.
 *
 * Menampilkan informasi user aktif (username & role) lewat
 * AuthController yang dioper dari LoginForm, serta menu navigasi ke
 * fitur-fitur utama aplikasi (Master Data, Transaksi, Laporan, Logout).
 *
 * Setiap menu membuka Frame terkait (BarangFrame, PelangganFrame,
 * TransaksiFrame, LaporanFrame) dengan controller yang sesuai.
 * Controller lain (selain AuthController yang dioper dari LoginForm)
 * dibuat di MainMenu memakai constructor default, lalu diteruskan ke
 * Frame terkait - MainMenu tidak memanggil Service/DAO secara
 * langsung.
 */
public class MainMenu extends JFrame {

    private final AuthController authController;

    private JButton btnDataBarang;
    private JButton btnDataPelanggan;
    private JButton btnPenjualan;
    private JButton btnLaporanPenjualan;
    private JButton btnLogout;

    public MainMenu(AuthController authController) {
        this.authController = authController;
        initComponents();
    }

    /**
     * Menyiapkan komponen dan layout MainMenu, meliputi header info
     * user aktif serta tombol-tombol menu navigasi.
     */
    private void initComponents() {
        setTitle("Menu Utama - Aplikasi Penjualan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 450);
        setLocationRelativeTo(null);

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 16, 8, 16);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0;
        add(buatPanelHeader(), gbc);

        gbc.gridy = 1;
        add(new JSeparator(), gbc);

        gbc.gridy = 2;
        add(buatPanelMenu(), gbc);
    }

    /**
     * Membuat panel header berisi judul aplikasi, username, dan role
     * user yang sedang login.
     *
     * @return JPanel header yang siap ditambahkan ke MainMenu
     */
    private JPanel buatPanelHeader() {
        User currentUser = authController.getCurrentUser();
        String username = (currentUser != null) ? currentUser.getUsername() : "-";
        String role = (currentUser != null) ? currentUser.getRole() : "-";

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(3, 1));
        panel.setBorder(new EmptyBorder(8, 0, 8, 0));

        JLabel lblJudul = new JLabel("Aplikasi Penjualan", SwingConstants.CENTER);
        JLabel lblUsername = new JLabel("User: " + username, SwingConstants.CENTER);
        JLabel lblRole = new JLabel("Role: " + role, SwingConstants.CENTER);

        panel.add(lblJudul);
        panel.add(lblUsername);
        panel.add(lblRole);

        return panel;
    }

    /**
     * Membuat panel berisi tombol-tombol menu navigasi: Master Data
     * (Data Barang, Data Pelanggan), Transaksi (Penjualan), Laporan
     * (Laporan Penjualan), dan Logout.
     *
     * @return JPanel menu yang siap ditambahkan ke MainMenu
     */
    private JPanel buatPanelMenu() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 1, 0, 10));
        panel.setBorder(new EmptyBorder(8, 0, 8, 0));

        btnDataBarang = new JButton("Master Data - Data Barang");
        btnDataPelanggan = new JButton("Master Data - Data Pelanggan");
        btnPenjualan = new JButton("Transaksi - Penjualan");
        btnLaporanPenjualan = new JButton("Laporan - Laporan Penjualan");
        btnLogout = new JButton("Logout");

        panel.add(btnDataBarang);
        panel.add(btnDataPelanggan);
        panel.add(btnPenjualan);
        panel.add(btnLaporanPenjualan);
        panel.add(btnLogout);

        btnDataBarang.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bukaBarangFrame();
            }
        });

        btnDataPelanggan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bukaPelangganFrame();
            }
        });

        btnPenjualan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bukaTransaksiFrame();
            }
        });

        btnLaporanPenjualan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bukaLaporanFrame();
            }
        });

        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lakukanLogout();
            }
        });

        return panel;
    }

    /**
     * Membuka BarangFrame memakai BarangController baru (constructor
     * default), untuk mengelola data barang.
     */
    private void bukaBarangFrame() {
        BarangController barangController = new BarangController();
        BarangFrame barangFrame = new BarangFrame(barangController);
        barangFrame.setVisible(true);
    }

    /**
     * Membuka PelangganFrame memakai PelangganController baru
     * (constructor default), untuk mengelola data pelanggan.
     */
    private void bukaPelangganFrame() {
        PelangganController pelangganController = new PelangganController();
        PelangganFrame pelangganFrame = new PelangganFrame(pelangganController);
        pelangganFrame.setVisible(true);
    }

    /**
     * Membuka TransaksiFrame memakai TransaksiController,
     * BarangController, dan PelangganController baru (constructor
     * default), serta AuthController yang sama dengan yang dipakai
     * MainMenu ini (agar sesi login/user aktif tetap konsisten).
     */
    private void bukaTransaksiFrame() {
        TransaksiController transaksiController = new TransaksiController();
        BarangController barangController = new BarangController();
        PelangganController pelangganController = new PelangganController();

        TransaksiFrame transaksiFrame = new TransaksiFrame(
                transaksiController, barangController, pelangganController, authController);
        transaksiFrame.setVisible(true);
    }

    /**
     * Membuka LaporanFrame memakai TransaksiController baru
     * (constructor default), untuk menampilkan laporan penjualan.
     */
    private void bukaLaporanFrame() {
        TransaksiController transaksiController = new TransaksiController();
        LaporanFrame laporanFrame = new LaporanFrame(transaksiController);
        laporanFrame.setVisible(true);
    }

    /**
     * Mengakhiri sesi login lewat AuthController, lalu kembali ke
     * LoginForm dan menutup MainMenu ini.
     */
    private void lakukanLogout() {
        authController.logout();

        LoginForm loginForm = new LoginForm();
        loginForm.setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                AuthController authController = new AuthController();
                authController.login("admin", "admin123");

                MainMenu mainMenu = new MainMenu(authController);
                mainMenu.setVisible(true);
            }
        });
    }
}
