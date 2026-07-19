# Panduan Release & Deployment — Aplikasi Penjualan

Dokumen ini menjelaskan struktur folder yang perlu dipindahkan ke
komputer lain agar Aplikasi Penjualan bisa langsung di-build dan
dijalankan, tanpa perlu source project development (test file, docs
internal, dll).

## 1. Struktur Folder Release

Salin folder-folder berikut ke komputer tujuan (root folder boleh
diberi nama bebas, misal `AplikasiPenjualan`):

```
AplikasiPenjualan/
├── src/
│   └── com/penjualan/
│       ├── config/         (DatabaseConfig.java, Koneksi.java)
│       ├── controller/
│       ├── dao/
│       ├── model/
│       ├── service/
│       ├── utils/          (kosong, boleh diikutkan atau dihapus)
│       ├── view/
│       └── main/
│           └── Main.java   (WAJIB — entry point resmi)
├── lib/
│   ├── mysql-connector-j-9.7.0.jar
│   └── README.txt
├── database/
│   ├── penjualan.sql       (struktur tabel)
│   ├── function.sql
│   ├── procedure.sql
│   ├── trigger.sql
│   └── view.sql
├── build.bat
└── run.bat
```

### Opsional (boleh tidak diikutkan ke release)
- `src/com/penjualan/main/*Test.java` — file test manual (main()
  saja), tidak dibutuhkan aplikasi untuk berjalan, hanya untuk
  keperluan development/debugging.
- `docs/` — dokumentasi internal.
- `README.md` — opsional, boleh diikutkan sebagai referensi.

**Catatan:** Karena `build.bat` melakukan `dir /s /b src\*.java` secara
rekursif, file-file Test tadi (jika ikut disalin) akan ikut ter-compile
juga — ini tidak masalah karena tidak mengganggu Main.java, tapi bisa
dihapus dulu dari folder release jika ingin build lebih ringkas.

## 2. Langkah Setup di Komputer Tujuan

1. **Install Java (JDK)** — pastikan `javac` dan `java` tersedia di PATH.
   Cek dengan `java -version` dan `javac -version` di Command Prompt.
2. **Install & jalankan MySQL** (XAMPP/Laragon/MySQL Server standalone).
3. **Import database:**
   - Buat database `db_penjualan` (atau sesuai nama di `DatabaseConfig.java`).
   - Jalankan `database/penjualan.sql` terlebih dahulu (struktur tabel).
   - Lalu jalankan `database/trigger.sql`, `database/function.sql`,
     `database/procedure.sql`, `database/view.sql` (urutan ini penting
     karena trigger/function/procedure/view bergantung pada tabel yang
     sudah ada).
4. **Sesuaikan kredensial database** di
   `src/com/penjualan/config/DatabaseConfig.java` jika berbeda dari
   default (`root` / password kosong / `localhost:3306`).
5. **Build:**
   ```
   build.bat
   ```
6. **Jalankan aplikasi:**
   ```
   run.bat
   ```
   atau langsung:
   ```
   java -cp "bin;lib\*" com.penjualan.main.Main
   ```

## 3. File Baru pada Tahap Finalisasi Ini

- **`run.bat`** (baru) — launcher resmi aplikasi, mengecek dulu apakah
  `bin\com\penjualan\main\Main.class` sudah ada (mengingatkan untuk
  build.bat dulu jika belum), lalu menjalankan
  `java -cp "bin;lib\*" com.penjualan.main.Main`.
- **`docs/RELEASE.md`** (baru, dokumen ini) — panduan struktur folder
  release dan langkah deployment.

Tidak ada perubahan pada DAO, Service, Controller, Model, atau file
SQL di folder `database/`.
