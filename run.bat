@echo off
REM =====================================================================
REM run.bat
REM Menjalankan Aplikasi Penjualan (com.penjualan.main.Main) - LoginForm
REM sebagai titik masuk resmi aplikasi.
REM
REM Pastikan sudah menjalankan build.bat terlebih dahulu (folder bin\
REM harus sudah berisi hasil compile), dan file MySQL Connector/J sudah
REM ada di folder lib\.
REM
REM Cara pakai: jalankan file ini dari root folder AplikasiPenjualan
REM (double click, atau lewat command prompt: run.bat)
REM =====================================================================

setlocal

if not exist "bin\com\penjualan\main\Main.class" (
    echo.
    echo File bin\com\penjualan\main\Main.class tidak ditemukan.
    echo Jalankan build.bat terlebih dahulu sebelum menjalankan aplikasi.
    echo.
    pause
    exit /b 1
)

java -cp "bin;lib\*" com.penjualan.main.Main

if %errorlevel% neq 0 (
    echo.
    echo Aplikasi berhenti dengan error. Periksa pesan di atas.
    echo Pastikan MySQL sudah berjalan dan konfigurasi database di
    echo com\penjualan\config\DatabaseConfig.java sudah benar.
    pause
)

endlocal
