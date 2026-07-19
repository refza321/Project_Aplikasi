package com.penjualan.view;

import com.penjualan.controller.BarangController;
import com.penjualan.model.Barang;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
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
import java.util.List;

/**
 * Form CRUD untuk entitas Barang.
 *
 * Alur: BarangFrame -> BarangController -> BarangService (View ->
 * Controller -> Service). Form ini tidak melakukan query database
 * maupun validasi bisnis secara langsung; seluruh aturan tersebut
 * sudah ditangani oleh BarangController/BarangService. Form hanya
 * menampilkan data lewat JTable dan mengoper input field ke
 * BarangController untuk operasi tambah/update/hapus/cari.
 */
public class BarangFrame extends JFrame {

    private final BarangController barangController;

    private JTable tabelBarang;
    private DefaultTableModel modelTabel;

    private JTextField txtId;
    private JTextField txtKodeBarang;
    private JTextField txtNamaBarang;
    private JTextField txtKategori;
    private JTextField txtHarga;
    private JTextField txtStok;
    private JTextField txtCari;

    private JButton btnTambah;
    private JButton btnUpdate;
    private JButton btnHapus;
    private JButton btnCari;
    private JButton btnRefresh;
    private JButton btnTutup;

    public BarangFrame(BarangController controller) {
        this.barangController = controller;
        initComponents();
        muatSemuaData();
    }

    /**
     * Menyiapkan seluruh komponen dan layout form: panel pencarian di
     * atas, tabel di tengah, panel field & tombol aksi di bawah.
     */
    private void initComponents() {
        setTitle("Data Barang");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(750, 550);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        add(buatPanelCari(), BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);
        add(buatPanelForm(), BorderLayout.SOUTH);
    }

    /**
     * Membuat panel pencarian barang berdasarkan keyword.
     *
     * @return JPanel pencarian yang siap ditambahkan ke BarangFrame
     */
    private JPanel buatPanelCari() {
        JPanel panel = new JPanel();
        panel.setBorder(new EmptyBorder(10, 10, 0, 10));

        JLabel lblCari = new JLabel("Cari:");
        txtCari = new JTextField(20);
        btnCari = new JButton("Cari");
        btnRefresh = new JButton("Refresh");

        panel.add(lblCari);
        panel.add(txtCari);
        panel.add(btnCari);
        panel.add(btnRefresh);

        btnCari.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cariBarang();
            }
        });

        btnRefresh.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                muatSemuaData();
            }
        });

        return panel;
    }

    /**
     * Membuat panel berisi JTable daftar barang.
     *
     * @return JPanel tabel yang siap ditambahkan ke BarangFrame
     */
    private JPanel buatPanelTabel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] kolom = {"ID", "Kode Barang", "Nama Barang", "Kategori", "Harga", "Stok"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelBarang = new JTable(modelTabel);
        tabelBarang.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    isiFieldDariBarisTerpilih();
                }
            }
        });

        panel.add(new JScrollPane(tabelBarang), BorderLayout.CENTER);
        return panel;
    }

    /**
     * Membuat panel berisi field input data barang beserta tombol
     * aksi (Tambah, Update, Hapus, Tutup).
     *
     * @return JPanel form yang siap ditambahkan ke BarangFrame
     */
    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(0, 10, 10, 10));

        panel.add(buatPanelField(), BorderLayout.CENTER);
        panel.add(buatPanelTombolAksi(), BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Membuat panel field input (ID, Kode Barang, Nama Barang,
     * Kategori, Harga, Stok) menggunakan GridBagLayout.
     *
     * @return JPanel field yang siap ditambahkan ke panel form
     */
    private JPanel buatPanelField() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField();
        txtId.setEditable(false);
        txtKodeBarang = new JTextField();
        txtNamaBarang = new JTextField();
        txtKategori = new JTextField();
        txtHarga = new JTextField();
        txtStok = new JTextField();

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(txtId, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("Kode Barang:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        panel.add(txtKodeBarang, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(new JLabel("Nama Barang:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        panel.add(txtNamaBarang, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("Kategori:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(txtKategori, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("Harga:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        panel.add(txtHarga, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        panel.add(new JLabel("Stok:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(txtStok, gbc);

        return panel;
    }

    /**
     * Membuat panel tombol aksi: Tambah, Update, Hapus, Tutup.
     *
     * @return JPanel tombol aksi yang siap ditambahkan ke panel form
     */
    private JPanel buatPanelTombolAksi() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 0));

        btnTambah = new JButton("Tambah");
        btnUpdate = new JButton("Update");
        btnHapus = new JButton("Hapus");
        btnTutup = new JButton("Tutup");

        panel.add(btnTambah);
        panel.add(btnUpdate);
        panel.add(btnHapus);
        panel.add(btnTutup);

        btnTambah.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tambahBarang();
            }
        });

        btnUpdate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateBarang();
            }
        });

        btnHapus.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hapusBarang();
            }
        });

        btnTutup.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        return panel;
    }

    /**
     * Memuat seluruh data barang lewat BarangController.getAllBarang()
     * dan menampilkannya ke tabel.
     */
    private void muatSemuaData() {
        List<Barang> daftarBarang = barangController.getAllBarang();
        tampilkanKeTabel(daftarBarang);
        txtCari.setText("");
        kosongkanField();
    }

    /**
     * Mencari barang berdasarkan keyword dari txtCari lewat
     * BarangController.search(), lalu menampilkan hasilnya ke tabel.
     */
    private void cariBarang() {
        String keyword = txtCari.getText().trim();
        List<Barang> hasil = barangController.search(keyword);
        tampilkanKeTabel(hasil);
        kosongkanField();
    }

    /**
     * Menampilkan list Barang ke JTable dengan membangun ulang isi
     * modelTabel.
     *
     * @param daftarBarang list Barang yang akan ditampilkan
     */
    private void tampilkanKeTabel(List<Barang> daftarBarang) {
        modelTabel.setRowCount(0);
        for (Barang barang : daftarBarang) {
            Object[] baris = {
                    barang.getId(),
                    barang.getKodeBarang(),
                    barang.getNamaBarang(),
                    barang.getKategori(),
                    barang.getHarga(),
                    barang.getStok()
            };
            modelTabel.addRow(baris);
        }
    }

    /**
     * Mengisi field input berdasarkan baris yang sedang dipilih pada
     * tabel, supaya siap dipakai untuk Update/Hapus.
     */
    private void isiFieldDariBarisTerpilih() {
        int baris = tabelBarang.getSelectedRow();
        if (baris < 0) {
            return;
        }

        txtId.setText(String.valueOf(modelTabel.getValueAt(baris, 0)));
        txtKodeBarang.setText(String.valueOf(modelTabel.getValueAt(baris, 1)));
        txtNamaBarang.setText(String.valueOf(modelTabel.getValueAt(baris, 2)));
        txtKategori.setText(String.valueOf(modelTabel.getValueAt(baris, 3)));
        txtHarga.setText(String.valueOf(modelTabel.getValueAt(baris, 4)));
        txtStok.setText(String.valueOf(modelTabel.getValueAt(baris, 5)));
    }

    /**
     * Mengosongkan seluruh field input, termasuk ID.
     */
    private void kosongkanField() {
        txtId.setText("");
        txtKodeBarang.setText("");
        txtNamaBarang.setText("");
        txtKategori.setText("");
        txtHarga.setText("");
        txtStok.setText("");
    }

    /**
     * Membangun objek Barang dari isi field input (tanpa ID, dipakai
     * untuk operasi Tambah).
     *
     * @return objek Barang hasil input field, atau null jika ada input
     *         yang tidak valid (harga/stok bukan angka)
     */
    private Barang ambilBarangDariField() {
        try {
            Barang barang = new Barang();
            barang.setKodeBarang(txtKodeBarang.getText().trim());
            barang.setNamaBarang(txtNamaBarang.getText().trim());
            barang.setKategori(txtKategori.getText().trim());
            barang.setHarga(Double.parseDouble(txtHarga.getText().trim()));
            barang.setStok(Integer.parseInt(txtStok.getText().trim()));
            return barang;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Harga harus berupa angka desimal dan Stok harus berupa angka bulat.",
                    "Input Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }
    }

    /**
     * Menambahkan barang baru berdasarkan isi field lewat
     * BarangController.tambahBarang().
     */
    private void tambahBarang() {
        Barang barang = ambilBarangDariField();
        if (barang == null) {
            return;
        }

        boolean berhasil = barangController.tambahBarang(barang);
        if (berhasil) {
            JOptionPane.showMessageDialog(this, "Barang berhasil ditambahkan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muatSemuaData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan barang. Periksa kembali data yang diinput.",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Memperbarui barang yang sedang dipilih (berdasarkan txtId)
     * dengan isi field terbaru lewat BarangController.updateBarang().
     */
    private void updateBarang() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih barang pada tabel terlebih dahulu.",
                    "Belum Ada Pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Barang barang = ambilBarangDariField();
        if (barang == null) {
            return;
        }
        barang.setId(Integer.parseInt(txtId.getText().trim()));

        boolean berhasil = barangController.updateBarang(barang);
        if (berhasil) {
            JOptionPane.showMessageDialog(this, "Barang berhasil diperbarui.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muatSemuaData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal memperbarui barang. Periksa kembali data yang diinput.",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Menghapus barang yang sedang dipilih (berdasarkan txtId) lewat
     * BarangController.hapusBarang(), setelah konfirmasi dari user.
     */
    private void hapusBarang() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih barang pada tabel terlebih dahulu.",
                    "Belum Ada Pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus barang \"" + txtNamaBarang.getText() + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        int id = Integer.parseInt(txtId.getText().trim());
        boolean berhasil = barangController.hapusBarang(id);
        if (berhasil) {
            JOptionPane.showMessageDialog(this, "Barang berhasil dihapus.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muatSemuaData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menghapus barang.",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                BarangController controller = new BarangController();
                BarangFrame frame = new BarangFrame(controller);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setVisible(true);
            }
        });
    }
}
