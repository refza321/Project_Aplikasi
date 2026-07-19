package com.penjualan.view;

import com.penjualan.controller.AuthController;
import com.penjualan.controller.BarangController;
import com.penjualan.controller.PelangganController;
import com.penjualan.controller.TransaksiController;
import com.penjualan.model.Barang;
import com.penjualan.model.DetailTransaksi;
import com.penjualan.model.Pelanggan;
import com.penjualan.model.Transaksi;
import com.penjualan.model.User;

import javax.swing.JButton;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Form transaksi penjualan (kasir).
 *
 * Alur: TransaksiFrame -> TransaksiController -> TransaksiService
 * (View -> Controller -> Service), dibantu BarangController untuk
 * daftar/cari barang, PelangganController untuk daftar pelanggan, dan
 * AuthController untuk mengambil user aktif yang sedang login.
 *
 * Form ini tidak melakukan query database maupun validasi bisnis
 * secara langsung, dan TIDAK PERNAH melakukan update stok atau
 * total_harga secara manual - keduanya sepenuhnya ditangani oleh
 * trigger database lewat
 * TransaksiController.buatTransaksi() -> TransaksiService ->
 * TransaksiDAO.createWithDetail().
 */
public class TransaksiFrame extends JFrame {

    private final TransaksiController transaksiController;
    private final BarangController barangController;
    private final PelangganController pelangganController;
    private final AuthController authController;

    /** Keranjang detail transaksi yang belum disimpan. */
    private final List<DetailTransaksi> keranjang = new ArrayList<>();

    private JTextField txtKodeTransaksi;
    private JTextField txtUserAktif;
    private JComboBox<Pelanggan> comboPelanggan;

    private JTextField txtCariBarang;
    private JTable tabelBarang;
    private DefaultTableModel modelTabelBarang;
    private List<Barang> daftarBarangTampil = new ArrayList<>();

    private JTextField txtQty;
    private JButton btnCariBarang;
    private JButton btnTambahKeKeranjang;

    private JTable tabelKeranjang;
    private DefaultTableModel modelTabelKeranjang;

    private JLabel lblTotalHarga;

    private JButton btnHapusDariKeranjang;
    private JButton btnSimpan;
    private JButton btnTutup;

    public TransaksiFrame(TransaksiController transaksiController,
                           BarangController barangController,
                           PelangganController pelangganController,
                           AuthController authController) {
        this.transaksiController = transaksiController;
        this.barangController = barangController;
        this.pelangganController = pelangganController;
        this.authController = authController;
        initComponents();
        muatDaftarBarang();
        muatDaftarPelanggan();
    }

    /**
     * Menyiapkan seluruh komponen dan layout form: header di atas,
     * area pemilihan barang & keranjang di tengah (split pane), dan
     * total + tombol aksi di bawah.
     */
    private void initComponents() {
        setTitle("Transaksi Penjualan");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        add(buatPanelHeader(), BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                buatPanelPilihBarang(),
                buatPanelKeranjang()
        );
        splitPane.setResizeWeight(0.5);
        splitPane.setBorder(new EmptyBorder(0, 10, 0, 10));
        add(splitPane, BorderLayout.CENTER);

        add(buatPanelBawah(), BorderLayout.SOUTH);
    }

    /**
     * Membuat panel header berisi kode transaksi otomatis, user aktif
     * (readonly, dari AuthController), dan combo pilihan pelanggan.
     *
     * @return JPanel header yang siap ditambahkan ke TransaksiFrame
     */
    private JPanel buatPanelHeader() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(10, 10, 0, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtKodeTransaksi = new JTextField(generateKodeTransaksi());
        txtKodeTransaksi.setEditable(false);

        User currentUser = authController.getCurrentUser();
        String namaUser = (currentUser != null) ? currentUser.getUsername() : "-";
        txtUserAktif = new JTextField(namaUser);
        txtUserAktif.setEditable(false);

        comboPelanggan = new JComboBox<>();
        comboPelanggan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Pelanggan) {
                    Pelanggan pelanggan = (Pelanggan) value;
                    setText(pelanggan.getKodePelanggan() + " - " + pelanggan.getNamaPelanggan());
                }
                return this;
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Kode Transaksi:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(txtKodeTransaksi, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("Kasir:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        panel.add(txtUserAktif, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(new JLabel("Pelanggan:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        panel.add(comboPelanggan, gbc);
        gbc.gridwidth = 1;

        return panel;
    }

    /**
     * Membuat panel kiri berisi pencarian barang, tabel daftar barang,
     * input qty, dan tombol tambah ke keranjang.
     *
     * @return JPanel pilih barang yang siap ditambahkan ke split pane
     */
    private JPanel buatPanelPilihBarang() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JPanel panelCari = new JPanel();
        JLabel lblCari = new JLabel("Cari Barang:");
        txtCariBarang = new JTextField(15);
        btnCariBarang = new JButton("Cari");
        panelCari.add(lblCari);
        panelCari.add(txtCariBarang);
        panelCari.add(btnCariBarang);

        btnCariBarang.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cariBarang();
            }
        });

        String[] kolomBarang = {"ID", "Kode", "Nama Barang", "Harga", "Stok"};
        modelTabelBarang = new DefaultTableModel(kolomBarang, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelBarang = new JTable(modelTabelBarang);

        JPanel panelBawahBarang = new JPanel(new BorderLayout(5, 5));
        JPanel panelQty = new JPanel();
        panelQty.add(new JLabel("Qty:"));
        txtQty = new JTextField(5);
        txtQty.setText("1");
        panelQty.add(txtQty);

        btnTambahKeKeranjang = new JButton("Tambah ke Keranjang");
        panelBawahBarang.add(panelQty, BorderLayout.WEST);
        panelBawahBarang.add(btnTambahKeKeranjang, BorderLayout.CENTER);

        btnTambahKeKeranjang.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tambahKeKeranjang();
            }
        });

        panel.add(panelCari, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelBarang), BorderLayout.CENTER);
        panel.add(panelBawahBarang, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Membuat panel kanan berisi JTable keranjang (detail transaksi
     * yang belum disimpan) beserta tombol hapus dari keranjang.
     *
     * @return JPanel keranjang yang siap ditambahkan ke split pane
     */
    private JPanel buatPanelKeranjang() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel lblJudul = new JLabel("Keranjang", javax.swing.SwingConstants.CENTER);

        String[] kolomKeranjang = {"Nama Barang", "Harga", "Qty", "Subtotal"};
        modelTabelKeranjang = new DefaultTableModel(kolomKeranjang, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelKeranjang = new JTable(modelTabelKeranjang);

        btnHapusDariKeranjang = new JButton("Hapus dari Keranjang");
        btnHapusDariKeranjang.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hapusDariKeranjang();
            }
        });

        panel.add(lblJudul, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        panel.add(btnHapusDariKeranjang, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Membuat panel bawah berisi total harga keranjang serta tombol
     * Simpan dan Tutup.
     *
     * @return JPanel bawah yang siap ditambahkan ke TransaksiFrame
     */
    private JPanel buatPanelBawah() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(0, 10, 10, 10));

        lblTotalHarga = new JLabel("Total: 0", javax.swing.SwingConstants.RIGHT);
        panel.add(lblTotalHarga, BorderLayout.NORTH);

        JPanel panelTombol = new JPanel(new GridLayout(1, 2, 10, 0));
        btnSimpan = new JButton("Simpan Transaksi");
        btnTutup = new JButton("Tutup");
        panelTombol.add(btnSimpan);
        panelTombol.add(btnTutup);

        btnSimpan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                simpanTransaksi();
            }
        });

        btnTutup.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        panel.add(panelTombol, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Menghasilkan kode transaksi otomatis dengan format
     * TRX-CTRL-&lt;timestamp&gt;, dibuat di sisi View sesuai kebutuhan
     * form ini (tidak mengubah DAO/Service).
     *
     * @return kode transaksi baru yang unik berdasarkan waktu saat ini
     */
    private String generateKodeTransaksi() {
        return "TRX-CTRL-" + System.currentTimeMillis();
    }

    /**
     * Memuat seluruh data barang lewat BarangController.getAllBarang()
     * dan menampilkannya ke tabel pilih barang.
     */
    private void muatDaftarBarang() {
        daftarBarangTampil = barangController.getAllBarang();
        tampilkanBarangKeTabel(daftarBarangTampil);
        txtCariBarang.setText("");
    }

    /**
     * Mencari barang berdasarkan keyword dari txtCariBarang lewat
     * BarangController.search(), lalu menampilkan hasilnya ke tabel
     * pilih barang.
     */
    private void cariBarang() {
        String keyword = txtCariBarang.getText().trim();
        if (keyword.isEmpty()) {
            muatDaftarBarang();
            return;
        }
        daftarBarangTampil = barangController.search(keyword);
        tampilkanBarangKeTabel(daftarBarangTampil);
    }

    /**
     * Menampilkan list Barang ke tabel pilih barang dengan membangun
     * ulang isi modelTabelBarang.
     *
     * @param daftarBarang list Barang yang akan ditampilkan
     */
    private void tampilkanBarangKeTabel(List<Barang> daftarBarang) {
        modelTabelBarang.setRowCount(0);
        for (Barang barang : daftarBarang) {
            Object[] baris = {
                    barang.getId(),
                    barang.getKodeBarang(),
                    barang.getNamaBarang(),
                    barang.getHarga(),
                    barang.getStok()
            };
            modelTabelBarang.addRow(baris);
        }
    }

    /**
     * Memuat seluruh data pelanggan lewat
     * PelangganController.getAllPelanggan() dan menampilkannya ke
     * comboPelanggan.
     */
    private void muatDaftarPelanggan() {
        comboPelanggan.removeAllItems();
        List<Pelanggan> daftarPelanggan = pelangganController.getAllPelanggan();
        for (Pelanggan pelanggan : daftarPelanggan) {
            comboPelanggan.addItem(pelanggan);
        }
    }

    /**
     * Mengambil barang yang sedang dipilih pada tabelBarang, membuat
     * satu baris DetailTransaksi (barang, qty, hargaSatuan, subTotal),
     * lalu menambahkannya ke keranjang dan menampilkan ulang tabel
     * keranjang beserta total harga.
     *
     * Tidak melakukan pengurangan stok di sini - stok baru berkurang
     * setelah transaksi disimpan lewat trigger database.
     */
    private void tambahKeKeranjang() {
        int baris = tabelBarang.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang pada tabel terlebih dahulu.",
                    "Belum Ada Pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(txtQty.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Qty harus berupa angka bulat.",
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Qty harus lebih dari 0.",
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Barang barang = daftarBarangTampil.get(baris);

        if (qty > barang.getStok()) {
            JOptionPane.showMessageDialog(this,
                    "Qty melebihi stok tersedia (" + barang.getStok() + ").",
                    "Stok Tidak Cukup", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DetailTransaksi detail = new DetailTransaksi();
        detail.setBarang(barang);
        detail.setJumlah(qty);
        detail.setHargaSatuan(barang.getHarga());
        detail.setSubTotal(barang.getHarga() * qty);

        keranjang.add(detail);
        tampilkanKeranjangKeTabel();
        txtQty.setText("1");
    }

    /**
     * Menghapus baris yang sedang dipilih pada tabelKeranjang dari
     * keranjang, lalu menampilkan ulang tabel keranjang beserta total
     * harga.
     */
    private void hapusDariKeranjang() {
        int baris = tabelKeranjang.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item keranjang yang ingin dihapus terlebih dahulu.",
                    "Belum Ada Pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        keranjang.remove(baris);
        tampilkanKeranjangKeTabel();
    }

    /**
     * Menampilkan isi keranjang ke tabelKeranjang dengan membangun
     * ulang isi modelTabelKeranjang, sekaligus memperbarui label total
     * harga.
     */
    private void tampilkanKeranjangKeTabel() {
        modelTabelKeranjang.setRowCount(0);
        double total = 0;

        for (DetailTransaksi detail : keranjang) {
            Object[] baris = {
                    detail.getBarang().getNamaBarang(),
                    detail.getHargaSatuan(),
                    detail.getJumlah(),
                    detail.getSubTotal()
            };
            modelTabelKeranjang.addRow(baris);
            total += detail.getSubTotal();
        }

        lblTotalHarga.setText("Total: " + total);
    }

    /**
     * Membangun objek Transaksi (header + detailTransaksiList dari
     * keranjang) dan menyimpannya lewat
     * TransaksiController.buatTransaksi(). Tidak melakukan update stok
     * maupun total_harga secara manual - keduanya ditangani trigger
     * database setelah detail_transaksi berhasil di-insert oleh DAO.
     */
    private void simpanTransaksi() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong. Tambahkan barang terlebih dahulu.",
                    "Keranjang Kosong", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pelanggan pelangganTerpilih = (Pelanggan) comboPelanggan.getSelectedItem();
        if (pelangganTerpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan terlebih dahulu.",
                    "Pelanggan Belum Dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User currentUser = authController.getCurrentUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "Sesi login tidak valid. Silakan login ulang.",
                    "Sesi Tidak Valid", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Transaksi transaksi = new Transaksi();
        transaksi.setKodeTransaksi(txtKodeTransaksi.getText());
        transaksi.setTanggalTransaksi(new Date());
        transaksi.setPelanggan(pelangganTerpilih);
        transaksi.setUser(currentUser);

        List<DetailTransaksi> detailUntukDisimpan = new ArrayList<>(keranjang);
        // TransaksiDAO.createWithDetail() memanggil
        // detail.getTransaksi().setId(idTransaksi) untuk setiap detail,
        // sehingga setiap DetailTransaksi wajib sudah merujuk ke objek
        // Transaksi ini (tidak boleh null) sebelum dikirim ke Controller.
        for (DetailTransaksi detail : detailUntukDisimpan) {
            detail.setTransaksi(transaksi);
        }
        transaksi.setDetailTransaksiList(detailUntukDisimpan);

        int idTransaksi = transaksiController.buatTransaksi(transaksi);

        if (idTransaksi > 0) {
            JOptionPane.showMessageDialog(this,
                    "Transaksi berhasil disimpan dengan ID " + idTransaksi + ".",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            resetForm();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan transaksi. Periksa kembali data yang diinput.",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Mengosongkan keranjang, membuat kode transaksi baru, dan memuat
     * ulang daftar barang setelah transaksi berhasil disimpan (stok
     * yang ditampilkan perlu diperbarui karena trigger sudah
     * menguranginya di database).
     */
    private void resetForm() {
        keranjang.clear();
        tampilkanKeranjangKeTabel();
        txtKodeTransaksi.setText(generateKodeTransaksi());
        muatDaftarBarang();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                AuthController authController = new AuthController();
                authController.login("admin", "admin123");

                TransaksiController transaksiController = new TransaksiController();
                BarangController barangController = new BarangController();
                PelangganController pelangganController = new PelangganController();

                TransaksiFrame frame = new TransaksiFrame(
                        transaksiController, barangController, pelangganController, authController);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setVisible(true);
            }
        });
    }
}
