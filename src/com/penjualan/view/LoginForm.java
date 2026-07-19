package com.penjualan.view;

import com.penjualan.controller.AuthController;
import com.penjualan.model.User;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Form Login aplikasi Penjualan.
 * Berupa JFrame standalone yang menjadi titik masuk (entry point) UI,
 * sebelum user masuk ke MainMenu.
 *
 * Alur: LoginForm -> AuthController -> AuthService (View -> Controller
 * -> Service). Form ini tidak melakukan validasi bisnis maupun query
 * database secara langsung; seluruh proses login/otorisasi ditangani
 * oleh AuthController dan AuthService.
 */
public class LoginForm extends JFrame {

    private final AuthController authController;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginForm() {
        this.authController = new AuthController();
        initComponents();
    }

    /**
     * Menyiapkan seluruh komponen Swing dan layout form login.
     */
    private void initComponents() {
        setTitle("Login - Aplikasi Penjualan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 200);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel lblUsername = new JLabel("Username:");
        JLabel lblPassword = new JLabel("Password:");

        txtUsername = new JTextField(15);
        txtPassword = new JPasswordField(15);
        btnLogin = new JButton("Login");

        GridBagLayout layout = new GridBagLayout();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        setLayout(layout);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        add(lblUsername, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        add(lblPassword, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        add(txtPassword, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(btnLogin, gbc);

        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lakukanLogin();
            }
        });

        // Memungkinkan tombol Enter di field password langsung memicu login
        txtPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lakukanLogin();
            }
        });
    }

    /**
     * Mengambil input username & password dari form, lalu memprosesnya
     * lewat AuthController. Jika berhasil, user aktif tersimpan di
     * AuthController dan MainMenu dibuka. Jika gagal, ditampilkan pesan
     * error lewat JOptionPane.
     */
    private void lakukanLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        User user = authController.login(username, password);

        if (user != null) {
            bukaMainMenu();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Username atau password salah.",
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
            txtPassword.setText("");
        }
    }

    /**
     * Membuka MainMenu setelah login berhasil, sambil mengoper
     * AuthController yang sudah menyimpan user aktif, lalu menutup
     * LoginForm ini.
     */
    private void bukaMainMenu() {
        MainMenu mainMenu = new MainMenu(authController);
        mainMenu.setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginForm form = new LoginForm();
                form.setVisible(true);
            }
        });
    }
}
