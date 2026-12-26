# SakuRapi — Aplikasi Pencatat Keuangan Pribadi (100% Offline Android)

**SakuRapi** adalah aplikasi mobile Android pencatat keuangan pribadi yang berjalan **sepenuhnya offline** tanpa server, tanpa akun/login, dan tanpa izin internet. Seluruh data transaksi, kategori kustom, batas pengeluaran bulanan, serta proses ekspor laporan **PDF** dan **XLSX** berjalan langsung di perangkat.

---

## Fitur Utama
- **Beranda & Batas Pengeluaran Bulanan**:
  - Hero Card sisa saldo bulanan, progress bar persentase pemakaian, penanganan status *over-budget*, serta modal ubah batas pengeluaran secara instan.
  - Ringkasan Pemasukan & Pengeluaran bulan berjalan, Top 3 Kategori Pengeluaran, dan daftar Transaksi Terbaru yang dikelompokkan per tanggal (`Hari ini`, `Kemarin`, dst.).
- **Catat, Edit, & Hapus Transaksi**:
  - Switch `Pengeluaran` / `Pemasukan`, input nominal dengan format ribuan Indonesia otomatis (`tabular-nums`), dan chip nominal cepat (`+25rb`, `+50rb`, `+100rb`, `+250rb`).
  - Kategori default (`F&B`, `Shopping`, `Healthy`, `Gaji Bulanan`, `Bekal`) + tambah kategori pengeluaran kustom secara inline yang tersimpan permanen.
  - Material 3 Date Picker, catatan opsional, serta dukungan edit & hapus transaksi dengan dialog konfirmasi.
- **Laporan & Ekspor Offline (PDF & XLSX)**:
  - Filter periode: `Harian`, `Bulanan`, `Tahunan`, dan `Kustom` (`Custom Date` & `Custom Range`).
  - Toggle tampilan tabel `Per Kategori` dan `Keseluruhan` dengan sticky header.
  - Ekspor offline ke **PDF** (Android native `PdfDocument` A4 multi-halaman) dan **XLSX** (OOXML 2 sheet valid tanpa bloat library eksternal) melalui Android Storage Access Framework (SAF).
- **Light & Dark Mode Persisten**:
  - Palet Material 3 khusus SakuRapi dengan font lokal terbundel (**Sora**, **Commissioner**, **Reddit Mono**) dan ikon Material Symbols lokal.

---

## Tech Stack & Arsitektur
- **Bahasa & UI**: Kotlin 2.1, Jetpack Compose, Material 3, Navigation Compose
- **Arsitektur**: Clean Architecture (Data / Domain / UI) + MVVM + Unidirectional Data Flow (StateFlow)
- **Dependency Injection**: Hilt + KSP
- **Database & Preferensi Lokal**: Room SQLite (`exportSchema = true`) + Jetpack DataStore Preferences
- **Ekspor Offline**: Android `PdfDocument` API & Custom Lightweight OOXML `.xlsx` Writer (`ZipOutputStream`)

---

## Cara Build & Menjalankan Test

> **Prasyarat**: JDK 17 atau JDK 21 dan Android SDK (API 35).

### 1. Build Debug APK
```powershell
.\gradlew.bat assembleDebug
```
Hasil APK: `app/build/outputs/apk/debug/app-debug.apk`

### 2. Build Release APK (R8 Minified & Resource Shrinking)
```powershell
.\gradlew.bat assembleRelease
```
Hasil APK: `app/build/outputs/apk/release/app-release-unsigned.apk` *(tambahkan konfigurasi signing keystore lokal sebelum distribusi)*.

### 3. Menjalankan Unit Test
```powershell
.\gradlew.bat testDebugUnitTest
```

### 4. Menjalankan Instrumentation / Room & Compose UI Test (di Emulator/Perangkat)
```powershell
.\gradlew.bat connectedDebugAndroidTest
```

---

## QA Checklist Pengujian Manual (Full Offline)
- [ ] Aktifkan **Airplane Mode** di perangkat Android dan buka aplikasi.
- [ ] Verifikasi font (Sora, Commissioner, Reddit Mono) dan semua ikon tampil sempurna tanpa internet.
- [ ] Atur batas pengeluaran bulanan dari Hero Card → pastikan persentase & progress bar langsung berubah.
- [ ] Tambah transaksi Pengeluaran & Pemasukan, coba chip cepat (`+25rb`..`+250rb`), dan buat 1 kategori kustom baru.
- [ ] Buka kembali transaksi dari Beranda/Laporan → ubah nominal/catatan → simpan, lalu uji hapus transaksi.
- [ ] Buka tab Laporan → uji filter `Harian`, `Bulanan`, `Tahunan`, `Custom Date`, dan `Custom Range`, serta toggle `Per Kategori` / `Keseluruhan`.
- [ ] Klik `Ekspor PDF` dan `Ekspor XLSX` → simpan ke folder perangkat → buka kedua file di PDF Viewer & Excel/Sheets untuk memastikan isi rapi dan tidak korup.
- [ ] Toggle **Dark / Light Mode**, tutup aplikasi sepenuhnya, lalu buka kembali untuk memastikan preferensi tema bertahan.
