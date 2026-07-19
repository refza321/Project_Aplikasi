package com.penjualan.view;

import com.penjualan.controller.PelangganController;
import com.penjualan.model.Pelanggan;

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
 * Form CRUD untuk entitas Pelanggan.
 *
 * Alur: PelangganFrame -> PelangganController -> PelangganService
 * (View -> Controller -> Service). Form ini tidak melakukan query
 * database maupun validasi bisnis secara langsung; seluruh aturan
 * tersebut sudah ditangani oleh PelangganController/PelangganService.
 * Form hanya menampilkan data lewat JTable dan mengoper input field ke
 * PelangganController untuk operasi tambah/update/hapus/cari.
 */
public class PelangganFrame extends JFrame {

    private final PelangganController pelangganController;

    private JTable tabelPelanggan;
    private DefaultTableModel modelTabel;

    private JTextField txtId;
    private JTextField txtKodePelanggan;
    private JTextField txtNamaPelanggan;
    private JTextField txtAlamat;
    private JTextField txtNoTelepon;
    private JTextField txtCari;

    private JButton btnTambah;
    private JButton btnUpdate;
    private JButton btnHapus;
    private JButton btnCari;
    private JButton btnRefresh;
    private JButton btnTutup;

    public PelangganFrame(PelangganController controller) {
        this.pelangganController = controller;
        initComponents();
        muatSemuaData();
    }

    /**
     * Menyiapkan seluruh komponen dan layout form: panel pencarian di
     * atas, tabel di tengah, panel field & tombol aksi di bawah.
     */
    private void initComponents() {
        setTitle("Data Pelanggan");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(750, 550);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        add(buatPanelCari(), BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);
        add(buatPanelForm(), BorderLayout.SOUTH);
    }

    /**
     * Membuat panel pencarian pelanggan berdasarkan keyword.
     *
     * @return JPanel pencarian yang siap ditambahkan ke PelangganFrame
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
                cariPelanggan();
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
     * Membuat panel berisi JTable daftar pelanggan.
     *
     * @return JPanel tabel yang siap ditambahkan ke PelangganFrame
     */
    private JPanel buatPanelTabel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] kolom = {"ID", "Kode Pelanggan", "Nama Pelanggan", "Alamat", "No Telepon"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelPelanggan = new JTable(modelTabel);
        tabelPelanggan.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    isiFieldDariBarisTerpilih();
                }
            }
        });

        panel.add(new JScrollPane(tabelPelanggan), BorderLayout.CENTER);
        return panel;
    }

    /**
     * Membuat panel berisi field input data pelanggan beserta tombol
     * aksi (Tambah, Update, Hapus, Tutup).
     *
     * @return JPanel form yang siap ditambahkan ke PelangganFrame
     */
    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(0, 10, 10, 10));

        panel.add(buatPanelField(), BorderLayout.CENTER);
        panel.add(buatPanelTombolAksi(), BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Membuat panel field input (ID, Kode Pelanggan, Nama Pelanggan,
     * Alamat, No Telepon) menggunakan GridBagLayout.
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
        txtKodePelanggan = new JTextField();
        txtNamaPelanggan = new JTextField();
        txtAlamat = new JTextField();
        txtNoTelepon = new JTextField();

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(txtId, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("Kode Pelanggan:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        panel.add(txtKodePelanggan, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(new JLabel("Nama Pelanggan:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        panel.add(txtNamaPelanggan, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("Alamat:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        panel.add(txtAlamat, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        panel.add(new JLabel("No Telepon:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(txtNoTelepon, gbc);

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
                tambahPelanggan();
            }
        });

        btnUpdate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updatePelanggan();
            }
        });

        btnHapus.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hapusPelanggan();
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
     * Memuat seluruh data pelanggan lewat
     * PelangganController.getAllPelanggan() dan menampilkannya ke tabel.
     */
    private void muatSemuaData() {
        List<Pelanggan> daftarPelanggan = pelangganController.getAllPelanggan();
        tampilkanKeTabel(daftarPelanggan);
        txtCari.setText("");
        kosongkanField();
    }

    /**
     * Mencari pelanggan berdasarkan keyword dari txtCari lewat
     * PelangganController.search(), lalu menampilkan hasilnya ke tabel.
     */
    private void cariPelanggan() {
        String keyword = txtCari.getText().trim();
        List<Pelanggan> hasil = pelangganController.search(keyword);
        tampilkanKeTabel(hasil);
        kosongkanField();
    }

    /**
     * Menampilkan list Pelanggan ke JTable dengan membangun ulang isi
     * modelTabel.
     *
     * @param daftarPelanggan list Pelanggan yang akan ditampilkan
     */
    private void tampilkanKeTabel(List<Pelanggan> daftarPelanggan) {
        modelTabel.setRowCount(0);
        for (Pelanggan pelanggan : daftarPelanggan) {
            Object[] baris = {
                    pelanggan.getId(),
                    pelanggan.getKodePelanggan(),
                    pelanggan.getNamaPelanggan(),
                    pelanggan.getAlamat(),
                    pelanggan.getNoTelepon()
            };
            modelTabel.addRow(baris);
        }
    }

    /**
     * Mengisi field input berdasarkan baris yang sedang dipilih pada
     * tabel, supaya siap dipakai untuk Update/Hapus.
     */
    private void isiFieldDariBarisTerpilih() {
        int baris = tabelPelanggan.getSelectedRow();
        if (baris < 0) {
            return;
        }

        txtId.setText(String.valueOf(modelTabel.getValueAt(baris, 0)));
        txtKodePelanggan.setText(String.valueOf(modelTabel.getValueAt(baris, 1)));
        txtNamaPelanggan.setText(String.valueOf(modelTabel.getValueAt(baris, 2)));
        txtAlamat.setText(String.valueOf(modelTabel.getValueAt(baris, 3)));
        txtNoTelepon.setText(String.valueOf(modelTabel.getValueAt(baris, 4)));
    }

    /**
     * Mengosongkan seluruh field input, termasuk ID.
     */
    private void kosongkanField() {
        txtId.setText("");
        txtKodePelanggan.setText("");
        txtNamaPelanggan.setText("");
        txtAlamat.setText("");
        txtNoTelepon.setText("");
    }

    /**
     * Membangun objek Pelanggan dari isi field input (tanpa ID,
     * dipakai untuk operasi Tambah).
     *
     * @return objek Pelanggan hasil input field
     */
    private Pelanggan ambilPelangganDariField() {
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setKodePelanggan(txtKodePelanggan.getText().trim());
        pelanggan.setNamaPelanggan(txtNamaPelanggan.getText().trim());
        pelanggan.setAlamat(txtAlamat.getText().trim());
        pelanggan.setNoTelepon(txtNoTelepon.getText().trim());
        return pelanggan;
    }

    /**
     * Menambahkan pelanggan baru berdasarkan isi field lewat
     * PelangganController.tambahPelanggan().
     */
    private void tambahPelanggan() {
        Pelanggan pelanggan = ambilPelangganDariField();

        boolean berhasil = pelangganController.tambahPelanggan(pelanggan);
        if (berhasil) {
            JOptionPane.showMessageDialog(this, "Pelanggan berhasil ditambahkan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muatSemuaData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan pelanggan. Periksa kembali data yang diinput.",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Memperbarui pelanggan yang sedang dipilih (berdasarkan txtId)
     * dengan isi field terbaru lewat
     * PelangganController.updatePelanggan().
     */
    private void updatePelanggan() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan pada tabel terlebih dahulu.",
                    "Belum Ada Pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pelanggan pelanggan = ambilPelangganDariField();
        pelanggan.setId(Integer.parseInt(txtId.getText().trim()));

        boolean berhasil = pelangganController.updatePelanggan(pelanggan);
        if (berhasil) {
            JOptionPane.showMessageDialog(this, "Pelanggan berhasil diperbarui.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muatSemuaData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal memperbarui pelanggan. Periksa kembali data yang diinput.",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Menghapus pelanggan yang sedang dipilih (berdasarkan txtId)
     * lewat PelangganController.hapusPelanggan(), setelah konfirmasi
     * dari user.
     */
    private void hapusPelanggan() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan pada tabel terlebih dahulu.",
                    "Belum Ada Pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus pelanggan \"" + txtNamaPelanggan.getText() + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        int id = Integer.parseInt(txtId.getText().trim());
        boolean berhasil = pelangganController.hapusPelanggan(id);
        if (berhasil) {
            JOptionPane.showMessageDialog(this, "Pelanggan berhasil dihapus.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muatSemuaData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menghapus pelanggan.",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                PelangganController controller = new PelangganController();
                PelangganFrame frame = new PelangganFrame(controller);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setVisible(true);
            }
        });
    }
}
