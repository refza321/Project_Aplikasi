package com.penjualan.view;

import com.penjualan.controller.TransaksiController;
import com.penjualan.model.Transaksi;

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
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Form Laporan Penjualan.
 *
 * Alur: LaporanFrame -> TransaksiController -> TransaksiService (View
 * -> Controller -> Service). Form ini tidak melakukan query database
 * maupun business logic secara langsung; seluruh aturan tersebut
 * sudah ditangani oleh TransaksiController/TransaksiService.
 *
 * Catatan: TransaksiController.getLaporanPenjualan() mengembalikan
 * data dari view database v_laporan_penjualan, yang hanya menyediakan
 * data header transaksi (tanggal, kode transaksi, nama kasir, nama
 * pelanggan, total harga) - tanpa rincian per barang/qty/harga satuan,
 * karena view tersebut memang tidak melakukan join ke detail_transaksi.
 * Form ini hanya menampilkan kolom yang benar-benar tersedia dari hasil
 * tersebut, tanpa mengubah Model/Service/DAO.
 */
public class LaporanFrame extends JFrame {

    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final TransaksiController transaksiController;

    private JTextField txtTanggalAwal;
    private JTextField txtTanggalAkhir;

    private JTable tabelLaporan;
    private DefaultTableModel modelTabel;

    private JButton btnTampilkan;
    private JButton btnRefresh;
    private JButton btnTutup;

    public LaporanFrame(TransaksiController controller) {
        this.transaksiController = controller;
        initComponents();
        setDefaultTanggalDanTampilkan();
    }

    /**
     * Menyiapkan seluruh komponen dan layout form: panel filter
     * tanggal di atas, tabel laporan di tengah, tombol Tutup di bawah.
     */
    private void initComponents() {
        setTitle("Laporan Penjualan");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(750, 500);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        add(buatPanelFilter(), BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);
        add(buatPanelTutup(), BorderLayout.SOUTH);
    }

    /**
     * Membuat panel filter tanggal (awal & akhir, format yyyy-MM-dd)
     * beserta tombol Tampilkan Laporan dan Refresh.
     *
     * @return JPanel filter yang siap ditambahkan ke LaporanFrame
     */
    private JPanel buatPanelFilter() {
        JPanel panel = new JPanel();
        panel.setBorder(new EmptyBorder(10, 10, 0, 10));

        JLabel lblTanggalAwal = new JLabel("Tanggal Awal (yyyy-MM-dd):");
        txtTanggalAwal = new JTextField(10);

        JLabel lblTanggalAkhir = new JLabel("Tanggal Akhir (yyyy-MM-dd):");
        txtTanggalAkhir = new JTextField(10);

        btnTampilkan = new JButton("Tampilkan Laporan");
        btnRefresh = new JButton("Refresh");

        panel.add(lblTanggalAwal);
        panel.add(txtTanggalAwal);
        panel.add(lblTanggalAkhir);
        panel.add(txtTanggalAkhir);
        panel.add(btnTampilkan);
        panel.add(btnRefresh);

        btnTampilkan.addActionListener(e -> tampilkanLaporan());
        btnRefresh.addActionListener(e -> setDefaultTanggalDanTampilkan());

        return panel;
    }

    /**
     * Membuat panel berisi JTable laporan penjualan.
     *
     * @return JPanel tabel yang siap ditambahkan ke LaporanFrame
     */
    private JPanel buatPanelTabel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] kolom = {"Tanggal", "Kode Transaksi", "Nama Kasir", "Nama Pelanggan", "Total Harga"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelLaporan = new JTable(modelTabel);
        panel.add(new JScrollPane(tabelLaporan), BorderLayout.CENTER);

        return panel;
    }

    /**
     * Membuat panel bawah berisi tombol Tutup.
     *
     * @return JPanel tombol tutup yang siap ditambahkan ke LaporanFrame
     */
    private JPanel buatPanelTutup() {
        JPanel panel = new JPanel(new GridLayout(1, 1));
        panel.setBorder(new EmptyBorder(0, 10, 10, 10));

        btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dispose());

        panel.add(btnTutup);
        return panel;
    }

    /**
     * Mengisi field tanggal awal & akhir dengan rentang default
     * (hari ini - 30 hari s/d hari ini), lalu langsung menampilkan
     * laporan untuk rentang tersebut.
     */
    private void setDefaultTanggalDanTampilkan() {
        LocalDate hariIni = LocalDate.now();
        LocalDate tigaPuluhHariLalu = hariIni.minusDays(30);

        txtTanggalAwal.setText(tigaPuluhHariLalu.format(FORMAT_TANGGAL));
        txtTanggalAkhir.setText(hariIni.format(FORMAT_TANGGAL));

        tampilkanLaporan();
    }

    /**
     * Mem-parsing input tanggal awal & akhir dari field, memanggil
     * TransaksiController.getLaporanPenjualan(), lalu menampilkan
     * hasilnya ke tabel. Menampilkan JOptionPane jika format tanggal
     * tidak valid atau hasil laporan kosong.
     */
    private void tampilkanLaporan() {
        LocalDate tanggalAwal;
        LocalDate tanggalAkhir;

        try {
            tanggalAwal = LocalDate.parse(txtTanggalAwal.getText().trim(), FORMAT_TANGGAL);
            tanggalAkhir = LocalDate.parse(txtTanggalAkhir.getText().trim(), FORMAT_TANGGAL);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal tidak valid. Gunakan format yyyy-MM-dd.",
                    "Format Tanggal Salah",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        List<Transaksi> daftarLaporan = transaksiController.getLaporanPenjualan(tanggalAwal, tanggalAkhir);
        tampilkanKeTabel(daftarLaporan);

        if (daftarLaporan.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada data transaksi pada rentang tanggal tersebut.",
                    "Data Kosong",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    /**
     * Menampilkan list Transaksi hasil laporan ke JTable dengan
     * membangun ulang isi modelTabel. Hanya menampilkan kolom yang
     * tersedia dari TransaksiController.getLaporanPenjualan()
     * (tanggal, kode transaksi, nama kasir, nama pelanggan, total
     * harga), tanpa rincian per barang karena data tersebut tidak
     * disediakan oleh hasil method ini.
     *
     * @param daftarLaporan list Transaksi hasil laporan yang akan
     *                      ditampilkan
     */
    private void tampilkanKeTabel(List<Transaksi> daftarLaporan) {
        modelTabel.setRowCount(0);
        for (Transaksi transaksi : daftarLaporan) {
            String namaKasir = (transaksi.getUser() != null) ? transaksi.getUser().getUsername() : "-";
            String namaPelanggan = (transaksi.getPelanggan() != null)
                    ? transaksi.getPelanggan().getNamaPelanggan() : "-";

            Object[] baris = {
                    transaksi.getTanggalTransaksi(),
                    transaksi.getKodeTransaksi(),
                    namaKasir,
                    namaPelanggan,
                    transaksi.getTotalHarga()
            };
            modelTabel.addRow(baris);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TransaksiController controller = new TransaksiController();
            LaporanFrame frame = new LaporanFrame(controller);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
