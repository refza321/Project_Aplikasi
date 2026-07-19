# Checklist Final Testing — Aplikasi Penjualan

Gunakan checklist ini untuk memastikan aplikasi siap dianggap selesai
(release candidate) sebelum dipindahkan/dipakai di komputer lain.

## A. Build & Startup

- [ ] `build.bat` berjalan tanpa error ("Compile BERHASIL")
- [ ] `run.bat` berhasil membuka LoginForm (atau
      `java -cp "bin;lib\*" com.penjualan.main.Main`)
- [ ] Jika MySQL belum jalan / kredensial salah, aplikasi tidak crash
      tanpa pesan (cek console untuk pesan error dari `Koneksi.java`)

## B. Login (LoginForm)

- [ ] Login dengan username/password benar → berhasil masuk ke MainMenu
- [ ] Login dengan username/password salah → muncul dialog
      "Username atau password salah." (field password ter-clear)
- [ ] Tombol Enter di field password memicu login (tidak perlu klik tombol)
- [ ] Menutup LoginForm (tombol X) → aplikasi keluar sepenuhnya
      (EXIT_ON_CLOSE)

## C. MainMenu

- [ ] Header menampilkan username & role user yang sedang login dengan benar
- [ ] Tombol "Data Barang" → membuka BarangFrame
- [ ] Tombol "Data Pelanggan" → membuka PelangganFrame
- [ ] Tombol "Transaksi - Penjualan" → membuka TransaksiFrame
- [ ] Tombol "Laporan - Laporan Penjualan" → membuka LaporanFrame
- [ ] Membuka beberapa Frame sekaligus (mis. BarangFrame +
      PelangganFrame bersamaan) tidak menyebabkan crash
- [ ] Menutup Frame anak (BarangFrame/PelangganFrame/dst) tidak ikut
      menutup MainMenu (karena DISPOSE_ON_CLOSE)
- [ ] Tombol "Logout" → kembali ke LoginForm, MainMenu tertutup, sesi
      user sebelumnya tidak lagi aktif

## D. BarangFrame (CRUD Barang)

- [ ] Data awal ter-load otomatis saat form dibuka
- [ ] Klik baris tabel → field terisi sesuai data barang tersebut
- [ ] Tambah barang baru dengan data valid → berhasil, tabel ter-refresh
- [ ] Tambah dengan Harga/Stok bukan angka → muncul dialog
      "Input Tidak Valid" (tidak crash)
- [ ] Update barang (pilih baris → ubah field → Update) → berhasil
- [ ] Update tanpa memilih baris dulu → muncul dialog "Belum Ada Pilihan"
- [ ] Hapus barang → muncul dialog konfirmasi Ya/Tidak sebelum benar-benar
      terhapus
- [ ] Cari barang dengan keyword → hasil sesuai; keyword kosong →
      kembali ke semua data (tergantung implementasi masing-masing form)
- [ ] Refresh mengosongkan pencarian & field, menampilkan semua data lagi
- [ ] Tombol Tutup menutup BarangFrame tanpa mematikan aplikasi

## E. PelangganFrame (CRUD Pelanggan)

- [ ] Data awal ter-load otomatis saat form dibuka
- [ ] Klik baris tabel → field terisi sesuai data pelanggan tersebut
- [ ] Tambah pelanggan baru → berhasil, tabel ter-refresh
- [ ] Update pelanggan → berhasil
- [ ] Update/Hapus tanpa pilih baris dulu → muncul dialog peringatan
- [ ] Hapus pelanggan → ada konfirmasi Ya/Tidak
- [ ] Cari pelanggan berdasarkan keyword → hasil sesuai
- [ ] Refresh & Tutup berfungsi seperti BarangFrame

## F. TransaksiFrame (Transaksi Penjualan)

- [ ] Kode transaksi otomatis ter-generate (`TRX-CTRL-<timestamp>`) saat
      form dibuka
- [ ] Nama kasir (user aktif) tampil benar sesuai yang login
- [ ] Daftar pelanggan muncul di combo box dengan format "Kode - Nama"
- [ ] Daftar barang ter-load di tabel kiri
- [ ] Cari barang berdasarkan keyword berfungsi; keyword kosong →
      kembali ke semua barang
- [ ] Pilih barang + isi Qty valid → "Tambah ke Keranjang" berhasil
      menambah baris ke tabel keranjang kanan dengan subtotal benar
- [ ] Qty bukan angka / Qty ≤ 0 → muncul dialog peringatan, tidak masuk
      keranjang
- [ ] Qty melebihi stok tersedia → muncul dialog "Stok Tidak Cukup"
- [ ] Total harga di bagian bawah ter-update otomatis setiap kali
      keranjang berubah
- [ ] Hapus salah satu item dari keranjang → baris hilang, total ter-update
- [ ] Simpan transaksi tanpa pilih pelanggan → muncul dialog peringatan
- [ ] Simpan transaksi dengan keranjang kosong → muncul dialog peringatan
- [ ] Simpan transaksi valid → berhasil, muncul dialog sukses dengan ID
      transaksi
- [ ] **Setelah simpan sukses**, cek langsung di database:
  - [ ] Baris baru muncul di tabel `transaksi` dengan `total_harga` benar
        (dihitung otomatis oleh trigger)
  - [ ] Baris baru muncul di tabel `detail_transaksi` sesuai isi keranjang
  - [ ] Stok barang yang dibeli di tabel `barang` berkurang sesuai qty
        (dikerjakan oleh trigger, bukan oleh aplikasi)
- [ ] Setelah simpan sukses, form ter-reset: keranjang kosong, kode
      transaksi baru ter-generate, daftar barang ter-refresh (stok
      terbaru langsung terlihat)
- [ ] Tombol Tutup menutup TransaksiFrame tanpa mematikan aplikasi

## G. LaporanFrame (Laporan Penjualan)

- [ ] Saat form dibuka, otomatis tampil laporan 30 hari terakhir
- [ ] Kolom yang tampil: Tanggal, Kode Transaksi, Nama Kasir,
      Nama Pelanggan, Total Harga (tanpa rincian per barang, karena
      memang tidak tersedia dari `v_laporan_penjualan`)
- [ ] Ubah tanggal awal/akhir dengan format benar (yyyy-MM-dd) →
      "Tampilkan Laporan" menampilkan data sesuai rentang
- [ ] Format tanggal salah (mis. `19-07-2026`) → muncul dialog
      "Format Tanggal Salah"
- [ ] Rentang tanggal tanpa transaksi → muncul dialog "Data Kosong"
- [ ] Transaksi yang baru disimpan lewat TransaksiFrame ikut muncul di
      laporan (cross-check antar Frame)
- [ ] Tombol Refresh mengembalikan ke rentang default 30 hari
- [ ] Tombol Tutup menutup LaporanFrame tanpa mematikan aplikasi

## H. Integrasi & Konsistensi Antar Frame

- [ ] Buka BarangFrame, tambah barang baru → buka TransaksiFrame baru
      (dari MainMenu) → barang baru tersebut muncul di daftar
- [ ] Buka PelangganFrame, tambah pelanggan baru → buka TransaksiFrame
      baru → pelanggan baru tersebut muncul di combo box
- [ ] Logout lalu login ulang dengan user berbeda (role berbeda jika
      ada) → MainMenu menampilkan username/role yang benar

## I. Kualitas Kode (Sudah Diverifikasi Otomatis)

- [x] Tidak ada `System.out.println` debug tersisa di kode aplikasi
      (hanya `System.err.println` untuk pesan error, yang memang wajar
      dipertahankan untuk production)
- [x] Tidak ada SQL langsung di layer View — seluruh akses data lewat
      Controller
- [x] Tidak ada placeholder/skeleton tersisa di View (`MainMenu` sudah
      terhubung penuh ke seluruh Frame, bukan lagi `JOptionPane`
      placeholder)
- [x] `Main.java` sudah menjadi entry point resmi (`SwingUtilities
      .invokeLater(() -> new LoginForm().setVisible(true))`), tidak
      ada `System.out.println("Skeleton Project")` lagi
- [x] Import tak terpakai sudah dibersihkan (`JOptionPane` di
      `MainMenu.java`)

## J. Catatan Sebelum Dipindahkan ke Komputer Lain

- [ ] **Kredensial database di-review**: `DatabaseConfig.java`
      saat ini hardcode `DB_USERNAME = "root"` dan `DB_PASSWORD = ""`
      (default XAMPP/Laragon). Sesuaikan jika komputer tujuan punya
      kredensial MySQL berbeda.
- [ ] Pastikan `lib/mysql-connector-j-9.7.0.jar` ikut disalin (tanpa
      ini, aplikasi tidak bisa konek ke database sama sekali)
- [ ] Pastikan seluruh file `database/*.sql` sudah dijalankan di
      database tujuan sebelum aplikasi pertama kali dipakai
