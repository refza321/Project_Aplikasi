@echo off
REM =====================================================================
REM build.bat
REM Script sederhana untuk compile seluruh source Java project ini
REM (Plain Java Project, tanpa Maven/Gradle) beserta MySQL Connector/J
REM dari folder lib/.
REM
REM Cara pakai: jalankan file ini dari root folder AplikasiPenjualan
REM (double click, atau lewat command prompt: build.bat)
REM =====================================================================

setlocal enabledelayedexpansion

REM Buat folder output "bin" jika belum ada
if not exist "bin" mkdir bin

REM Kumpulkan seluruh file .java secara rekursif ke sources.txt.
REM Pendekatan ini AMAN meskipun ada package yang masih kosong
REM (mis. service, controller, view, utils belum punya file .java),
REM karena "dir /s /b" hanya menuliskan file yang benar-benar ada.
REM Wildcard langsung seperti "src\com\penjualan\service\*.java" akan
REM GAGAL di cmd.exe jika folder tersebut kosong, karena cmd.exe tidak
REM meng-expand pattern yang tidak match menjadi string kosong sehingga
REM javac menerima literal "*.java" dan gagal dengan "file not found".
dir /s /b src\*.java > sources.txt

REM Pastikan sources.txt tidak kosong (setidaknya ada 1 file .java)
for /f %%A in ('type sources.txt ^| find /c /v ""') do set FILE_COUNT=%%A
if "!FILE_COUNT!"=="0" (
    echo.
    echo Tidak ada file .java ditemukan di src\. Compile dibatalkan.
    del sources.txt
    exit /b 1
)

REM Compile menggunakan daftar file dari sources.txt (opsi @file javac),
REM classpath diarahkan ke seluruh .jar di folder lib\ (termasuk
REM mysql-connector-j-9.7.0.jar).
javac -encoding UTF-8 -cp "lib\*" -d bin @sources.txt

set BUILD_RESULT=%errorlevel%
del sources.txt

if %BUILD_RESULT% neq 0 (
    echo.
    echo Compile GAGAL. Periksa error di atas.
    exit /b %BUILD_RESULT%
)

echo.
echo Compile BERHASIL. Class file ada di folder bin\
endlocal
