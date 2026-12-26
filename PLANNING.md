# Dokumen Planning Pengembangan Aplikasi Mobile — SakuRapi

**SakuRapi** adalah aplikasi pencatat keuangan pribadi berbasis Android yang berjalan **100% offline** (tanpa server, tanpa login, dan tanpa ketergantungan koneksi internet). Dokumen ini disusun berdasarkan analisis menyeluruh terhadap desain UI di folder `Screen/` (`beranda.html`, `catat_transaksi.html`, dan `laporan_ekspor.html`) dan mencakup analisis tech stack, arsitektur, desain database, pemetaan design system, hingga rincian task pengembangan kecil dari `Task-01` hingga rilis.

---

## 1. Ringkasan Produk & Analisis Desain UI

Berdasarkan tiga prototipe layar yang tersedia di `D:\SakuRapi\Screen`, berikut adalah ruang lingkup fitur dan temuan teknis yang harus diakomodasi:

### 1.1. Daftar Layar & Fitur Utama
1. **Beranda (`beranda.html`)**
   - **Top Header**: Ikon logo (`savings`), nama aplikasi `SakuRapi`, subtitle bulan aktif (mis. `Desember 2026`), dan tombol toggle **Dark / Light Mode** (tersimpan permanen).
   - **Hero Card — Batas Pengeluaran & Sisa Saldo**: Menampilkan sisa saldo dapat digunakan (`Rp ...`), badge persentase pemakaian (`58% terpakai`), progress bar, total terpakai, dan nominal batas bulanan + ikon edit.
   - **Modal Ubah Batas Pengeluaran**: Muncul saat Hero Card ditekan; berisi input nominal `Rp`, teks bantuan, tombol `Batal` dan `Simpan` yang langsung memperbarui sisa saldo dan persentase.
   - **Kartu Ringkasan Pemasukan & Pengeluaran**: Grid 2 kolom menampilkan total pemasukan (hijau/success, ikon `south_west`) dan total pengeluaran (merah/error, ikon `north_east`) untuk bulan berjalan.
   - **Kategori Bulan Ini**: Grid 3 kolom menampilkan 3 kategori pengeluaran terbesar/utama bulan ini (default: `F&B`, `Shopping`, `Healthy`) beserta total masing-masing, plus tautan `Lihat laporan`.
   - **Transaksi Terbaru**: Daftar transaksi dikelompokkan berdasarkan tanggal (mis. `Hari ini, 24 Des 2026`, `Kemarin`, dst.), menampilkan ikon kategori, keterangan/catatan, `Kategori • Jam`, dan nominal (`-Rp` / `+Rp`). Tap pada item membuka layar detail/edit transaksi.
   - **Bottom Navigation Bar**: 3 navigasi utama: `Beranda`, tombol CTA pill `+ Catat`, dan `Laporan`.

2. **Catat Transaksi (`catat_transaksi.html`)**
   - **Contextual Header**: Tombol kembali (`arrow_back`), judul `Catat Transaksi` (atau `Edit Transaksi` saat mode ubah), dan tombol toggle Dark / Light Mode.
   - **Segmented Switch**: Pilihan jenis transaksi `Pengeluaran` atau `Pemasukan`.
   - **Input Nominal & Quick Amount Chips**: Input nominal dengan prefix `Rp` dan format pemisah ribuan otomatis (`tabular-nums`), dilengkapi chip nominal cepat (`+25rb`, `+50rb`, `+100rb`, `+250rb`).
   - **Kategori Pengeluaran** (saat tab Pengeluaran aktif): Grid 4 kolom berisi kategori default (`F&B`, `Shopping`, `Healthy`), kategori kustom pengguna, dan tombol `+ Baru`.
   - **Inline Drawer Tambah Kategori Baru**: Input nama kategori baru dan tombol `Simpan` yang menyimpan kategori secara permanen ke database lokal dan langsung memilihnya.
   - **Sumber Pemasukan** (saat tab Pemasukan aktif): Grid 2 kolom kartu pilihan (`Gaji Bulanan` — Pemasukan utama, `Bekal` — Uang saku) dengan indikator centang aktif.
   - **Detail Tambahan**: Input `Tanggal` (date picker, default hari ini) dan `Catatan singkat` (opsional).
   - **Aksi Simpan & Feedback**: Tombol `Simpan Transaksi` (serta tombol `Hapus Transaksi` jika dalam mode edit) disertai toast/snackbar konfirmasi.

3. **Laporan & Ekspor (`laporan_ekspor.html`)**
   - **Top Header**: Ikon `bar_chart`, judul `Laporan`, subtitle dinamis sesuai filter aktif (`Bulanan • Des 2026`, `Harian • 24 Des 2026`, `Tahunan • 2026`, `Tanggal Kustom`, atau `Rentang Tanggal Kustom`), dan toggle Dark / Light Mode.
   - **Filter Periode**: Segmented bar 4 opsi (`Harian`, `Bulanan`, `Tahunan`, `Kustom`). Jika `Kustom` dipilih, muncul panel expandable untuk memilih `Custom Date` (1 tanggal) atau `Custom Range` (Dari tanggal – Sampai tanggal).
   - **Ringkasan Periode**: Kartu menampilkan `Total Pemasukan`, `Total Pengeluaran`, dan `Selisih Bersih`.
   - **Toggle Tampilan Tabel**: `Per Kategori` vs `Keseluruhan`.
     - **Tabel Per Kategori**: Sticky header (`Kategori`, `Total`) menampilkan agregasi per kategori pemasukan & pengeluaran.
     - **Tabel Keseluruhan**: Sticky header (`Keterangan` + tanggal, `Kategori` dalam badge pill berwarna, `Nominal`).
   - **Ekspor Offline (PDF & XLSX)**: 2 tombol (`Ekspor PDF` dan `Ekspor XLSX`) untuk menghasilkan file laporan langsung di perangkat tanpa internet, menyimpannya ke folder Unduhan / membagikan via Android Share Sheet, dan menampilkan toast konfirmasi.

### 1.2. Temuan Penting dari Prototipe yang Harus Diperbaiki/Dilengkapi
- **Font & Ikon 100% Lokal**: Prototipe HTML memuat `Sora`, `Commissioner`, `Reddit Mono`, dan `Material Symbols Outlined` dari CDN Google Fonts. Pada aplikasi Android, seluruh file font (`.ttf`) dan aset ikon vector (`.xml`) **wajib dibundel di dalam APK** agar berjalan penuh secara offline.
- **Perbaikan Quick Amount `+250rb`**: Di `catat_transaksi.html`, atribut `data-quick-amount` pada tombol `+250rb` tertulis `12.500.000`. Pada implementasi produksi, nilai harus dikoreksi menjadi `250.000` (dan perilaku chip dibuat konsisten: menambahkan ke nominal saat ini atau menimpa secara jelas).
- **Mode Edit & Hapus Transaksi**: Di `beranda.html`, item transaksi mengarah ke halaman `CatatTransaksi`. Maka layar Catat Transaksi perlu mendukung parameter `transactionId` opsional untuk mode **Edit & Hapus**.
- **Edge Case Over-Budget**: Jika pengeluaran melebihi batas bulanan (`spent > limit`), sisa saldo tidak boleh hanya mentok di `Rp 0` tanpa indikasi — tampilkan status over-budget (mis. selisih negatif atau label `Melebihi batas` dengan warna `error` agar pengguna sadar).
- **Empty State**: Perlu tampilan keadaan kosong yang ramah saat belum ada transaksi pada hari/bulan/periode tertentu.

---

## 2. Analisis & Pemilihan Tech Stack

### 2.1. Perbandingan Kandidat Tech Stack

| Kriteria | Native Android (Kotlin + Jetpack Compose) | Flutter (Dart) | React Native (Expo / Bare) | Capacitor (HTML/Tailwind Wrapper) |
| :--- | :--- | :--- | :--- | :--- |
| **Target Platform** | Khusus Android (optimal) | Android & iOS | Android & iOS | Android & iOS (WebView) |
| **Kesesuaian Desain UI** | **Sangat Tinggi** — Desain SakuRapi menggunakan token Material 3 secara persis (`primary-container`, `surface-container-lowest`, dll.) | Tinggi (Material 3 didukung baik) | Sedang (perlu library pihak ketiga untuk M3) | Tinggi (pakai HTML langsung), tapi feel kurang native |
| **Performa & Ukuran APK** | **Terbaik** (~6–12 MB, 60/120fps native, startup instan) | Baik (~18–25 MB) | Sedang (~25–40 MB, JS bridge overhead) | Sedang (tergantung WebView sistem) |
| **Database Full Offline** | **Room (SQLite)** — sangat matang, compile-time query check, reaktif via Kotlin Flow | Drift / Sqflite — matang | WatermelonDB / Expo SQLite — butuh setup bridge | SQLite plugin — kurang ergonomis untuk query kompleks |
| **Ekspor PDF & XLSX Offline** | **Native `PdfDocument` API** (bawaan Android, 0 bloat) + library OOXML ringan untuk `.xlsx` | Package `pdf` & `excel` (cukup baik) | Butuh library HTML-to-PDF / native bridge yang rentan konflik | Sulit & terbatas di WebView untuk penyimpanan file Android modern |
| **Akses File & Storage Android (Scoped Storage / SAF)** | **Native langsung** tanpa plugin perantara | Via plugin (`path_provider`, `share_plus`, dll.) | Via modul native pihak ketiga | Via plugin Capacitor |
| **Maintainability Jangka Panjang** | Sangat tinggi (didukung langsung Google/Android) | Tinggi | Sedang (sering ada breaking changes antar versi RN) | Rendah untuk fitur native kompleks |

### 2.2. Rekomendasi Utama: **Native Android (Kotlin + Jetpack Compose)**
Karena kebutuhan secara spesifik adalah **aplikasi Android mobile full offline** dan desain UI-nya sudah mengikuti standar **Material Design 3**, maka **Kotlin + Jetpack Compose** adalah pilihan yang paling ideal, ringan, cepat, dan bebas risiko dependensi cross-platform.

> **Catatan Alternatif**: Jika di masa depan ada rencana kuat untuk merilis versi **iOS** dari satu basis kode, **Flutter + Drift (SQLite) + Riverpod** adalah alternatif terbaik kedua. Dokumen task di bawah ini disusun menggunakan rekomendasi utama (**Kotlin + Jetpack Compose**).

### 2.3. Rincian Tech Stack & Library Terpilih
- **Bahasa Pemrograman**: Kotlin (2.x)
- **UI Toolkit**: Jetpack Compose + Material 3 (`androidx.compose.material3`)
- **Navigasi**: Navigation Compose (`androidx.navigation:navigation-compose`)
- **Arsitektur & Async**: MVVM + Unidirectional Data Flow (UDF), Kotlin Coroutines & StateFlow
- **Dependency Injection**: Hilt (`com.google.dagger:hilt-android`)
- **Database Lokal**: Room Database (`androidx.room`) berbasis SQLite
- **Penyimpanan Preferensi**: Jetpack DataStore Preferences (`androidx.datastore:datastore-preferences`) untuk tema Dark/Light & preferensi ringan
- **Ekspor PDF Offline**: Android Native `android.graphics.pdf.PdfDocument` (tanpa dependensi berat, full kontrol layout tabel & tipografi)
- **Ekspor XLSX Offline**: Custom lightweight OOXML `.xlsx` generator berbasis `java.util.zip.ZipOutputStream` (menghasilkan file `.xlsx` valid 100% sesuai standar Excel dengan ukuran <50 KB tanpa bloat Apache POI yang mencapai >10 MB) atau library ringan `fastexcel`
- **Akses File & Share**: Android Storage Access Framework (SAF `CreateDocument`) + `FileProvider` + Android Share Sheet
- **Tanggal & Waktu**: `java.time` (`LocalDate`, `LocalTime`, `YearMonth`) dengan Core Library Desugaring (mendukung Android API 26+ / minSdk 26)
- **Testing**: JUnit 4/5, Kotlin Coroutines Test, Turbine (Flow testing), Room In-Memory Testing, Compose UI Testing

---

## 3. Arsitektur Aplikasi & Struktur Proyek

Aplikasi menerapkan **Clean Architecture (3 Layer)** yang ringkas dan pragmatis untuk aplikasi offline-first:

```mermaid
flowchart TD
    UI["UI Layer (Jetpack Compose Screens & Components)"] --> VM["Presentation Layer (ViewModels + UiState + UiEvent)"]
    VM --> UC["Domain Layer (UseCases & Domain Models)"]
    UC --> REPO["Data Layer (Repositories)"]
    REPO --> ROOM["Room SQLite Database (Transactions, Categories, Budgets)"]
    REPO --> DS["DataStore Preferences (Theme Mode)"]
    UC --> EXP["Export Engine (PDF Generator & XLSX Generator)"]
    EXP --> FS["Android Storage (SAF / FileProvider / ShareSheet)"]
```

### Struktur Package (`com.sakurapi.app`)
```text
com.sakurapi.app
├── di/                         # Hilt Modules (DatabaseModule, RepositoryModule, ExportModule)
├── data/
│   ├── local/
│   │   ├── db/                 # SakuRapiDatabase, Converters, SeedCallback
│   │   ├── entity/             # TransactionEntity, CategoryEntity, MonthlyBudgetEntity
│   │   └── dao/                # TransactionDao, CategoryDao, MonthlyBudgetDao
│   ├── preferences/            # ThemePreferencesDataStore
│   └── repository/             # TransactionRepositoryImpl, CategoryRepositoryImpl, BudgetRepositoryImpl
├── domain/
│   ├── model/                  # Transaction, Category, MonthlyBudget, ReportSummary, PeriodFilter
│   ├── repository/             # Interfaces repository
│   └── usecase/                # UseCase (CalculateMonthlySummary, FilterReport, SaveTransaction, dll.)
├── export/
│   ├── PdfReportGenerator.kt   # Generator PDF offline
│   ├── XlsxReportGenerator.kt  # Generator XLSX offline
│   └── ExportFileManager.kt    # Simpan via SAF / MediaStore & Share Intent
├── ui/
│   ├── theme/                  # Color.kt, Type.kt, Shape.kt, Spacing.kt, Theme.kt
│   ├── components/             # Komponen reusable (BottomNavBar, CurrencyText, FilterPill, dll.)
│   ├── navigation/             # Screen routes & NavHost
│   └── screens/
│       ├── beranda/            # BerandaScreen, BerandaViewModel, BudgetEditDialog
│       ├── transaksi/          # CatatTransaksiScreen, CatatTransaksiViewModel
│       └── laporan/            # LaporanScreen, LaporanViewModel
└── util/                       # CurrencyFormatter, DateFormatter, ValidationUtils
```

---

## 4. Desain Database Lokal (Room SQLite)

### 4.1. Entity Relationship Diagram (ERD)
```mermaid
erDiagram
    CATEGORIES ||--o{ TRANSACTIONS : "memiliki"
    CATEGORIES {
        long id PK
        string name
        string type "EXPENSE | INCOME"
        string icon_key
        string color_role "PRIMARY | SECONDARY | TERTIARY | SUCCESS"
        boolean is_default
        int sort_order
        long created_at
    }
    TRANSACTIONS {
        long id PK
        string type "EXPENSE | INCOME"
        long amount "Dalam Rupiah bulat (Long)"
        long category_id FK
        string note
        string transaction_date "ISO YYYY-MM-DD"
        string transaction_time "HH:mm"
        long created_at
        long updated_at
    }
    MONTHLY_BUDGETS {
        string year_month PK "Format YYYY-MM, mis. 2026-12"
        long limit_amount "Dalam Rupiah bulat (Long)"
        long updated_at
    }
```

### 4.2. Catatan Skema & Integritas Data
- **Nominal menggunakan `Long`**: Menghindari ketidakakuratan floating-point (`Double`/`Float`) pada perhitungan uang Rupiah.
- **Format Tanggal `YYYY-MM-DD`**: Memudahkan sorting dan query range `BETWEEN :startDate AND :endDate` secara efisien di SQLite dengan index pada kolom `transaction_date`.
- **Seed Data Awal (Pre-populated saat DB pertama dibuat)**:
  - Kategori Pengeluaran: `F&B` (`restaurant`, `SECONDARY`), `Shopping` (`shopping_bag`, `PRIMARY`), `Healthy` (`favorite`, `TERTIARY`).
  - Sumber Pemasukan: `Gaji Bulanan` (`payments`, `SUCCESS`), `Bekal` (`account_balance_wallet`, `SECONDARY`).
  - Default Budget: Jika bulan berjalan belum punya entri di `monthly_budgets`, fallback mengambil batas bulan terakhir yang pernah diatur (atau `0` / prompt atur batas saat pertama pakai).
- **Preferensi DataStore**:
  - `is_dark_mode` (`Boolean`, default mengikuti sistem atau `false`/Light Mode sesuai desain).

---

## 5. Spesifikasi Design System (Mapping dari Prototipe)

### 5.1. Palet Warna (Exact Hex dari Tailwind Config)
| Token | Light Mode | Dark Mode | Penggunaan |
| :--- | :--- | :--- | :--- |
| `primary` | `#2F6B52` | `#84B59A` | Tombol utama, tab aktif, ikon aktif |
| `onPrimary` | `#FFFFFF` | `#0B2418` | Teks/ikon di atas `primary` |
| `primaryContainer` | `#3B775E` | `#1C3D2D` | Hero Card batas pengeluaran |
| `onPrimaryContainer` | `#FFFFFF` | `#DDE8E0` | Teks di dalam Hero Card |
| `primarySoft` | `#EBF2EE` | `#1A2B22` | Chip `+Baru`, tombol `Ekspor XLSX`, pilihan aktif |
| `secondary` / `secondaryContainer` | `#904D00` / `#FFEDE3` | `#FFB77C` / `#4A2B12` | Aksen kategori `F&B` & `Bekal` |
| `tertiary` / `tertiaryContainer` | `#793339` / `#FFEDEC` | `#FFB3B6` / `#4D2227` | Aksen kategori `Healthy` |
| `success` / `successContainer` | `#2F6B52` / `#EBF2EE` | `#84B59A` / `#1A2B22` | Nominal pemasukan & toast sukses |
| `error` / `errorContainer` | `#BA1A1A` / `#FFDAD6` | `#FFB4AB` / `#5C1919` | Nominal pengeluaran & status over-budget |
| `surface` / `background` | `#F7FAF5` | `#111613` | Latar belakang utama layar |
| `surfaceContainerLowest` | `#FFFFFF` | `#181E1A` | Kartu putih, tabel, bottom bar, input |
| `surfaceContainerLow` | `#F1F5EF` | `#1F2621` | Header tabel, input background, kartu kategori |
| `surfaceContainer` | `#EBEFE9` | `#262E28` | Track segmented switch |
| `onSurface` / `onSurfaceVariant` | `#181D19` / `#3F4942` | `#E3E8E3` / `#B9C4BB` | Teks utama & teks sekunder |
| `outlineVariant` | `#DBE5DC` | `#2E3730` | Border tipis (1dp) kartu & divider tabel |

### 5.2. Tipografi & Dimensi
- **Font Lokal (`res/font/`)**:
  - `Sora` (SemiBold 600, Bold 700) → Display, Headline, Title.
  - `Commissioner` (Regular 400, Medium 500, SemiBold 600) → Body, Label.
  - `Reddit Mono` (Medium 500, SemiBold 600) dengan `fontFeatureSettings = "tnum"` → Semua angka nominal & persentase.
- **Corner Radius**: `sm = 8.dp`, `md = 12.dp`, `lg = 16.dp`, `xl = 24.dp`, `full = CircleShape`.
- **Spacing**: `gutterXs = 4.dp`, `gutterSm = 8.dp`, `gutterMd = 12.dp`, `gutterLg = 16.dp`, `gutterXl = 24.dp`, `section = 24.dp`, `pageMargin = 16.dp`.

---

## 6. Rencana Pengerjaan Detail (Task Breakdown)

Penomoran task menggunakan format berurutan `Task-01` hingga `Task-48`, dipecah menjadi unit pekerjaan kecil yang dapat dikerjakan, diuji, dan di-commit secara independen.

---

### Fase 1: Inisiasi & Konfigurasi Proyek

- **Task-01: Inisialisasi Proyek Android & Konfigurasi Gradle**
  - **Deskripsi**: Buat proyek Android baru (`com.sakurapi.app`, `minSdk = 26`, `targetSdk = 35`) dengan Kotlin DSL (`build.gradle.kts`) dan Version Catalog (`libs.versions.toml`). Aktifkan Jetpack Compose, Kotlin Coroutines, dan Java 8+ Core Library Desugaring.
  - **Kriteria Selesai**: Proyek berhasil di-build (`assembleDebug`) tanpa error dan berjalan di emulator/perangkat Android.

- **Task-02: Setup Dependency Injection (Hilt) & Struktur Package**
  - **Deskripsi**: Tambahkan dependensi Hilt + KSP, buat class `SakuRapiApplication` dengan `@HiltAndroidApp`, daftarkan di `AndroidManifest.xml`, dan buat kerangka direktori package (`di`, `data`, `domain`, `export`, `ui`, `util`).
  - **Kriteria Selesai**: `MainActivity` teranotasi `@AndroidEntryPoint` dan build Gradle dengan KSP berhasil bersih.

- **Task-03: Bundling Aset Font & Ikon Lokal (100% Offline)**
  - **Deskripsi**: Unduh dan masukkan file `.ttf` font **Sora** (600, 700), **Commissioner** (400, 500, 600), dan **Reddit Mono** (500, 600) ke `res/font/`. Siapkan Vector Drawables (`res/drawable/`) untuk seluruh ikon Material Symbols yang dipakai (`savings`, `dark_mode`, `light_mode`, `edit`, `south_west`, `north_east`, `restaurant`, `shopping_bag`, `favorite`, `local_cafe`, `home`, `add`, `bar_chart`, `arrow_back`, `payments`, `account_balance_wallet`, `check_circle`, `radio_button_unchecked`, `calendar_month`, `picture_as_pdf`, `table_view`, `download_done`, `close`, `label`, `delete`).
  - **Kriteria Selesai**: Semua font dan ikon tersedia secara lokal tanpa referensi internet apa pun.

- **Task-04: Konfigurasi Utilitas Format Mata Uang & Tanggal Indonesia**
  - **Deskripsi**: Buat `CurrencyFormatter.kt` (format `Rp 3.150.000`, `-Rp 42.000`, `+Rp 12.500.000`, serta parser input nominal ribuan) dan `DateFormatter.kt` dengan locale `id-ID` (`Desember 2026`, `Hari ini, 24 Des 2026`, `Kemarin, 23 Des 2026`, `24 Des 2026`).
  - **Kriteria Selesai**: Unit test untuk berbagai kasus nominal (0, ribuan, jutaan, negatif) dan tanggal lulus 100%.

---

### Fase 2: Design System & Komponen UI Inti

- **Task-05: Implementasi Color Scheme Light & Dark Mode**
  - **Deskripsi**: Buat `Color.kt` dan extended color palette (`SakuRapiExtendedColors` via `CompositionLocalProvider`) yang memetakan seluruh token warna Light dan Dark dari desain (`primarySoft`, `success`, `successContainer`, `surfaceContainerLowest`, dll.).
  - **Kriteria Selesai**: Tema Light dan Dark memiliki warna identik dengan hex code pada desain HTML.

- **Task-06: Implementasi Typography, Shape, dan Spacing Tokens**
  - **Deskripsi**: Buat `Type.kt` (Sora, Commissioner, Reddit Mono lengkap dengan ukuran, line-height, letter-spacing, dan `fontFeatureSettings = "tnum"` untuk mono), `Shape.kt`, dan `Spacing.kt`, lalu gabungkan di `SakuRapiTheme`.
  - **Kriteria Selesai**: Preview Compose menampilkan seluruh skala tipografi dan spacing sesuai spesifikasi desain.

- **Task-07: Implementasi Penyimpanan Preferensi Tema (DataStore)**
  - **Deskripsi**: Buat `ThemePreferencesDataStore` untuk membaca dan menyimpan status Dark/Light mode secara lokal, serta `ThemeViewModel` agar perubahan tema langsung diterapkan ke seluruh layar dan status bar (edge-to-edge).
  - **Kriteria Selesai**: Toggle tema langsung mengubah tampilan dan tetap bertahan setelah aplikasi ditutup dan dibuka kembali.

- **Task-08: Buat Komponen Reusable Header & Theme Toggle Button**
  - **Deskripsi**: Buat `SakuRapiTopBar` (untuk Beranda & Laporan dengan ikon bulat, judul, subtitle) dan `ContextualTopBar` (untuk Catat Transaksi dengan tombol back), keduanya dilengkapi tombol `ThemeToggleButton`.
  - **Kriteria Selesai**: Komponen dapat dipakai ulang di ketiga layar dengan tampilan konsisten di mode terang dan gelap.

- **Task-09: Buat Komponen Reusable Bottom Navigation Bar**
  - **Deskripsi**: Buat `SakuRapiBottomBar` dengan 3 slot (`Beranda`, pill button `+ Catat`, `Laporan`), menandai tab aktif dengan ikon filled & warna `primary`, serta menghormati `navigationBarsPadding()`.
  - **Kriteria Selesai**: Navigasi antar layar berjalan mulus dan tombol `+ Catat` menonjol sesuai desain.

- **Task-10: Buat Komponen Reusable Segmented Control, Empty State, & Toast Banner**
  - **Deskripsi**: Buat komponen `SegmentedTabBar` (mendukung 2 hingga 4 opsi dengan animasi transisi `120ms`), `EmptyStateCard` untuk kondisi data kosong, dan `StatusToastBanner` untuk umpan balik simpan/ekspor.
  - **Kriteria Selesai**: Komponen siap digunakan ulang di layar Catat Transaksi dan Laporan.

- **Task-11: Setup Navigation Graph Aplikasi**
  - **Deskripsi**: Buat `Screen` sealed routes (`Beranda`, `CatatTransaksi?txId={txId}`, `Laporan`) dan `SakuRapiNavHost` dengan transisi layar yang halus (`220ms` enter, `150ms` exit).
  - **Kriteria Selesai**: Perpindahan antar layar, passing argumen `txId`, dan back stack berfungsi benar tanpa duplikasi layar.

---

### Fase 3: Database Lokal (Room) & Layer Data

- **Task-12: Definisi Room Entities (`CategoryEntity`, `TransactionEntity`, `MonthlyBudgetEntity`)**
  - **Deskripsi**: Buat tiga kelas `@Entity` lengkap dengan primary key, foreign key (`category_id` dengan `onDelete = RESTRICT`), dan index pada `transaction_date` serta `category_id`.
  - **Kriteria Selesai**: Skema entity terkompilasi dengan baik dan export schema Room aktif (`exportSchema = true`).

- **Task-13: Implementasi `CategoryDao`**
  - **Deskripsi**: Buat query DAO untuk mengamati daftar kategori berdasarkan tipe (`EXPENSE` / `INCOME`) via `Flow`, insert kategori baru, cek duplikasi nama kategori (case-insensitive), dan get kategori by ID.
  - **Kriteria Selesai**: Seluruh query terverifikasi saat kompilasi Room.

- **Task-14: Implementasi `TransactionDao`**
  - **Deskripsi**: Buat query DAO untuk insert, update, delete transaksi; query transaksi + join kategori (`TransactionWithCategory`) berdasarkan rentang tanggal (`startDate`..`endDate`); query transaksi terbaru dengan limit; query agregasi total pemasukan, total pengeluaran, dan total per kategori dalam rentang tanggal.
  - **Kriteria Selesai**: Query agregasi dan join mengembalikan data akurat dalam bentuk `Flow`.

- **Task-15: Implementasi `MonthlyBudgetDao`**
  - **Deskripsi**: Buat query DAO untuk mengambil batas pengeluaran berdasarkan `yearMonth` (`YYYY-MM`), fallback mengambil batas terakhir sebelum bulan tersebut jika bulan aktif belum diatur, serta `upsert` batas pengeluaran.
  - **Kriteria Selesai**: Operasi baca/tulis batas bulanan berjalan reaktif via `Flow`.

- **Task-16: Konfigurasi `SakuRapiDatabase`, Seed Data Awal, & Hilt `DatabaseModule`**
  - **Deskripsi**: Buat `SakuRapiDatabase` dengan `RoomDatabase.Callback` (`onCreate`) untuk menyisipkan kategori default (`F&B`, `Shopping`, `Healthy`, `Gaji Bulanan`, `Bekal`) saat aplikasi pertama kali dijalankan. Sediakan instance DB dan DAO melalui Hilt `DatabaseModule`.
  - **Kriteria Selesai**: Saat aplikasi diinstal baru, kategori default langsung tersedia di database lokal.

- **Task-17: Implementasi Repository Interfaces & Implementations**
  - **Deskripsi**: Buat domain models (`Transaction`, `Category`, `MonthlyBudget`, `CategoryTotal`), repository interfaces di layer domain, serta implementasi (`TransactionRepositoryImpl`, `CategoryRepositoryImpl`, `BudgetRepositoryImpl`) beserta mapper Entity ↔ Domain.
  - **Kriteria Selesai**: Layer UI/Domain sepenuhnya terpisah dari detail entitas Room.

- **Task-18: Unit Test DAO & Repository dengan In-Memory Database**
  - **Deskripsi**: Tulis instrumentation/unit test menggunakan `Room.inMemoryDatabaseBuilder` untuk menguji seed data, CRUD transaksi, filter rentang tanggal, agregasi per kategori, dan fallback batas bulanan.
  - **Kriteria Selesai**: Seluruh test database lulus 100%.

---

### Fase 4: Domain Layer & Logika Bisnis

- **Task-19: Implementasi UseCase Ringkasan Beranda (`GetBerandaSummaryUseCase`)**
  - **Deskripsi**: Gabungkan `Flow` batas bulanan, total pemasukan bulan ini, total pengeluaran bulan ini, top 3 kategori pengeluaran, dan daftar transaksi terbaru yang sudah dikelompokkan per tanggal (`Hari ini`, `Kemarin`, tanggal). Hitung sisa saldo, persentase terpakai (0–100%+), dan flag `isOverBudget`.
  - **Kriteria Selesai**: Perubahan transaksi atau batas pengeluaran otomatis memicu pembaruan state secara reaktif.

- **Task-20: Implementasi UseCase Validasi & Simpan Transaksi (`SaveTransactionUseCase`, `DeleteTransactionUseCase`)**
  - **Deskripsi**: Validasi nominal (`> 0`), kategori wajib dipilih, tanggal valid, dan sanitasi teks catatan. Tangani mode tambah baru dan mode edit berdasarkan `id`.
  - **Kriteria Selesai**: Input tidak valid menghasilkan pesan error yang jelas; input valid tersimpan ke DB.

- **Task-21: Implementasi UseCase Tambah Kategori Kustom (`AddCustomCategoryUseCase`)**
  - **Deskripsi**: Validasi nama kategori tidak kosong, panjang maksimal wajar (mis. 24 karakter), dan tidak duplikat (case-insensitive) sebelum menyimpan ke `CategoryRepository`.
  - **Kriteria Selesai**: Kategori baru tersimpan permanen dan duplikasi ditolak dengan pesan ramah.

- **Task-22: Implementasi UseCase Filter & Agregasi Laporan (`GetReportDataUseCase`)**
  - **Deskripsi**: Konversi `PeriodFilter` (`Harian`, `Bulanan`, `Tahunan`, `CustomDate`, `CustomRange`) menjadi pasangan `(startDate, endDate)` dan subtitle tampilan, lalu hitung `Total Pemasukan`, `Total Pengeluaran`, `Selisih Bersih`, daftar agregasi `Per Kategori`, dan daftar transaksi `Keseluruhan`.
  - **Kriteria Selesai**: Unit test untuk semua 5 mode filter (termasuk tahun kabisat & rentang terbalik) lulus.

---

### Fase 5: Implementasi Layar Beranda & Modal Batas Pengeluaran

- **Task-23: Buat `BerandaUiState` & `BerandaViewModel`**
  - **Deskripsi**: Hubungkan `GetBerandaSummaryUseCase` dan `UpsertMonthlyBudgetUseCase` ke `BerandaViewModel` dengan `StateFlow<BerandaUiState>`, termasuk state buka/tutup modal batas pengeluaran dan navigasi bulan (opsional jika pengguna ingin cek bulan lain).
  - **Kriteria Selesai**: ViewModel menyediakan seluruh data Beranda tanpa logika UI di Composable.

- **Task-24: Implementasi Hero Card Batas Pengeluaran & Sisa Saldo**
  - **Deskripsi**: Bangun komponen `BudgetHeroCard` dengan warna `primaryContainer`, teks `Sisa saldo dapat digunakan`, nominal besar `display-lg-mobile`, badge `XX% terpakai`, progress bar beranimasi, serta teks `Terpakai` dan `Batas` + ikon edit. Tangani tampilan visual saat over-budget (>100%) atau saat batas belum diatur (`Rp 0`).
  - **Kriteria Selesai**: Kartu tampil presisi sesuai `beranda.html` dan merespons tap untuk membuka modal.

- **Task-25: Implementasi Modal Dialog Ubah Batas Pengeluaran**
  - **Deskripsi**: Bangun `BudgetEditDialog` (rounded-xl, judul `Ubah batas pengeluaran`, tombol tutup `X`, input angka `Rp` dengan keyboard numerik & auto-format ribuan, teks keterangan, tombol `Batal` & `Simpan`).
  - **Kriteria Selesai**: Menyimpan batas baru langsung menutup dialog dan memperbarui Hero Card secara real-time.

- **Task-26: Implementasi Kartu Ringkasan Pemasukan/Pengeluaran & Grid Kategori Bulan Ini**
  - **Deskripsi**: Bangun 2 kartu sejajar (`Pemasukan` & `Pengeluaran`) dan section `Kategori bulan ini` (grid 3 kolom + tautan `Lihat laporan` yang menavigasi ke tab Laporan).
  - **Kriteria Selesai**: Layout simetris dengan tinggi kartu sama (`IntrinsicSize` / fixed grid) pada berbagai ukuran layar Android.

- **Task-27: Implementasi Daftar Transaksi Terbaru (Grouped by Date)**
  - **Deskripsi**: Bangun section `Transaksi terbaru` dengan tautan `Semua`, header tanggal per grup (`Hari ini, ...`, `Kemarin, ...`), dan item kartu interaktif (ikon kategori berlatar warna container, judul catatan/nama kategori, `Kategori • HH:mm`, nominal berwarna `error`/`success`). Tap item mengarah ke `CatatTransaksi(txId)`. Sertakan empty state jika belum ada transaksi.
  - **Kriteria Selesai**: Daftar tampil rapi, scrollable lancar bersama seluruh konten Beranda (`LazyColumn`), dan tap item membuka mode edit.

---

### Fase 6: Implementasi Layar Catat & Edit Transaksi

- **Task-28: Buat `CatatTransaksiUiState` & `CatatTransaksiViewModel`**
  - **Deskripsi**: Kelola state form (jenis transaksi, nominal raw & formatted, kategori terpilih, sumber pemasukan terpilih, tanggal, catatan, state inline drawer tambah kategori, mode Edit jika `txId != null`, dan one-time event toast/navigate back).
  - **Kriteria Selesai**: State form tetap terjaga saat konfigurasi berubah (mis. rotasi layar / ganti Dark Mode).

- **Task-29: Implementasi Segmented Switch, Input Nominal, & Quick Amount Chips**
  - **Deskripsi**: Bangun switch `Pengeluaran` / `Pemasukan`, input nominal besar dengan prefix `Rp` dan `VisualTransformation` format ribuan Indonesia secara live saat mengetik, serta 4 chip cepat (`+25rb`, `+50rb`, `+100rb`, `+250rb` — nilai sudah dikoreksi).
  - **Kriteria Selesai**: Mengetik angka otomatis memformat ribuan (mis. `45000` → `45.000`), dan menekan chip cepat memperbarui nominal dengan benar.

- **Task-30: Implementasi Grid Kategori Pengeluaran & Inline Drawer Kategori Baru**
  - **Deskripsi**: Bangun grid 4 kolom chip kategori pengeluaran dengan state aktif (`primary`) dan tidak aktif (`surfaceContainerLowest` + border), tombol `+ Baru`, serta panel expandable `Nama kategori baru` + tombol `Simpan` yang langsung menambahkan chip baru dan memilihnya.
  - **Kriteria Selesai**: Pengguna dapat membuat kategori kustom baru tanpa meninggalkan form, dan kategori tetap tersedia di sesi berikutnya.

- **Task-31: Implementasi Pilihan Sumber Pemasukan**
  - **Deskripsi**: Bangun section `Sumber pemasukan` (tampil saat tab `Pemasukan` aktif) dengan 2 kartu pilihan (`Gaji Bulanan` dan `Bekal`) lengkap dengan ikon container dan indikator `check_circle` / `radio_button_unchecked`.
  - **Kriteria Selesai**: Berpindah antara tab Pengeluaran dan Pemasukan menukar section kategori/sumber dengan mulus.

- **Task-32: Implementasi Date Picker, Input Catatan, Tombol Simpan, & Mode Edit/Hapus**
  - **Deskripsi**: Integrasikan Material 3 `DatePickerDialog` untuk field `Tanggal`, input `Catatan singkat` + helper text, tombol CTA `Simpan Transaksi` (atau `Perbarui Transaksi` + tombol `Hapus` dengan dialog konfirmasi saat mode edit), dan toast konfirmasi.
  - **Kriteria Selesai**: Transaksi baru/edit/hapus berhasil tersimpan ke Room dan langsung tercermin di Beranda & Laporan.

---

### Fase 7: Implementasi Layar Laporan & Filter Periode

- **Task-33: Buat `LaporanUiState` & `LaporanViewModel`**
  - **Deskripsi**: Kelola state filter periode aktif (`Harian`, `Bulanan`, `Tahunan`, `Kustom`), sub-mode kustom (`Custom Date` vs `Custom Range`), tanggal terpilih, mode tampilan tabel (`Per Kategori` vs `Keseluruhan`), data hasil query, serta status proses ekspor.
  - **Kriteria Selesai**: Setiap perubahan filter langsung memperbarui ringkasan dan tabel secara reaktif.

- **Task-34: Implementasi Bar Filter Periode & Panel Kustom Expandable**
  - **Deskripsi**: Bangun segmented bar 4 kolom (`Harian`, `Bulanan`, `Tahunan`, `Kustom`). Saat `Kustom` aktif, tampilkan panel animasi dengan switch `Custom Date` / `Custom Range` serta tombol pemilih tanggal yang membuka `DatePickerDialog`. Validasi agar `Dari tanggal <= Sampai tanggal`.
  - **Kriteria Selesai**: Subtitle header (`Bulanan • Des 2026`, dll.) dan rentang query berubah otomatis sesuai pilihan.

- **Task-35: Implementasi Kartu Ringkasan Periode**
  - **Deskripsi**: Bangun kartu ringkasan berisi `Total Pemasukan` (hijau), `Total Pengeluaran` (merah), dan baris `Selisih Bersih` di bawah garis pemisah (`+Rp ...` hijau atau `-Rp ...` merah).
  - **Kriteria Selesai**: Angka selalu sinkron dengan filter periode yang aktif.

- **Task-36: Implementasi Toggle & Tabel Laporan "Per Kategori"**
  - **Deskripsi**: Bangun switch `Per Kategori` / `Keseluruhan` dan komponen tabel scrollable dengan sticky header (`Kategori`, `Total`), menampilkan baris pemasukan (tanda `+`, warna `success`) dan kategori pengeluaran beserta totalnya.
  - **Kriteria Selesai**: Header tabel tetap menempel saat di-scroll dan tampilan cocok dengan `laporan_ekspor.html`.

- **Task-37: Implementasi Tabel Laporan "Keseluruhan"**
  - **Deskripsi**: Bangun tabel scrollable dengan sticky header (`Keterangan`, `Kategori`, `Nominal`), menampilkan judul transaksi + tanggal di kolom kiri, badge pill kategori berwarna di kolom tengah, dan nominal rata kanan dengan `tabular-nums`. Tap pada baris dapat membuka detail/edit transaksi.
  - **Kriteria Selesai**: Teks panjang pada keterangan terpotong rapi (`ellipsis`), nominal tidak terpotong (`maxLines = 1`), dan empty state tampil jika tidak ada data pada periode tersebut.

---

### Fase 8: Fitur Ekspor Laporan Offline (PDF & XLSX)

- **Task-38: Buat Model Data Ekspor (`ExportReportPayload`)**
  - **Deskripsi**: Definisikan struktur data terstandar berisi judul laporan, label periode, tanggal cetak, ringkasan (pemasukan, pengeluaran, selisih bersih), tabel per kategori, dan tabel keseluruhan transaksi, serta penamaan file otomatis (mis. `SakuRapi_Laporan_Bulanan_2026-12.pdf`).
  - **Kriteria Selesai**: Payload siap dikonsumsi oleh generator PDF maupun XLSX secara seragam.

- **Task-39: Implementasi Generator PDF Offline (`PdfReportGenerator`)**
  - **Deskripsi**: Gunakan Android native `PdfDocument` (ukuran A4) untuk merender header SakuRapi, info periode, kotak ringkasan, tabel ringkasan per kategori, dan tabel seluruh transaksi dengan dukungan **multi-halaman otomatis** (pagination) jika transaksi banyak.
  - **Kriteria Selesai**: File `.pdf` yang dihasilkan dapat dibuka dengan jelas di PDF viewer Android tanpa teks terpotong atau menumpuk.

- **Task-40: Implementasi Generator XLSX Offline (`XlsxReportGenerator`)**
  - **Deskripsi**: Buat generator file `.xlsx` (OOXML valid dengan `ZipOutputStream`) yang menghasilkan workbook Excel berisi 2 sheet: `Ringkasan & Kategori` dan `Detail Transaksi` (lengkap dengan header kolom, format angka, dan escaping karakter khusus XML seperti `&` pada `F&B`).
  - **Kriteria Selesai**: File `.xlsx` valid dan dapat dibuka tanpa warning error di Microsoft Excel, Google Sheets, maupun LibreOffice.

- **Task-41: Implementasi Penyimpanan File & Share Sheet (`ExportFileManager`)**
  - **Deskripsi**: Implementasikan mekanisme simpan file offline menggunakan Android Storage Access Framework (`ActivityResultContracts.CreateDocument`) atau penyimpanan ke `Downloads/SakuRapi` (MediaStore API untuk Android 10+) serta opsi langsung membagikan file melalui `FileProvider` + `Intent.ACTION_SEND`.
  - **Kriteria Selesai**: Ekspor berfungsi tanpa perlu izin storage legacy (`WRITE_EXTERNAL_STORAGE`) dan aman di Android 8–15.

- **Task-42: Integrasi Tombol Ekspor PDF & XLSX di Layar Laporan**
  - **Deskripsi**: Hubungkan tombol `Ekspor PDF` dan `Ekspor XLSX` ke `LaporanViewModel` (jalankan proses generate di `Dispatchers.IO`), tampilkan loading indicator ringan pada tombol saat memproses, nonaktifkan/beri pesan jika data periode kosong, dan tampilkan toast konfirmasi (`Laporan tabel (...) berhasil diekspor ke PDF/XLSX`).
  - **Kriteria Selesai**: Kedua tombol menghasilkan file nyata secara offline dan tidak memblokir UI thread.

---

### Fase 9: Pengujian, Optimasi, & Persiapan Rilis APK

- **Task-43: Penanganan Edge Cases & Validasi UI Menyeluruh**
  - **Deskripsi**: Uji dan tangani kasus batas: nominal sangat besar (ratusan juta/miliaran tanpa overflow teks), batas pengeluaran `0` atau terlampaui (>100%), catatan kosong (fallback tampilkan nama kategori), rotasi layar, font scaling aksesibilitas sistem, dan mode Airplane (offline total).
  - **Kriteria Selesai**: Tidak ada crash, overlap teks, atau perhitungan salah pada seluruh skenario edge case.

- **Task-44: Tulis Unit Test ViewModel & UseCase**
  - **Deskripsi**: Tulis unit test menggunakan JUnit, Coroutines Test, dan Turbine untuk `BerandaViewModel`, `CatatTransaksiViewModel`, `LaporanViewModel`, serta semua UseCase inti.
  - **Kriteria Selesai**: Seluruh unit test lulus (`./gradlew testDebugUnitTest`).

- **Task-45: Tulis UI Instrumentation Test (End-to-End Flow)**
  - **Deskripsi**: Buat Compose UI Test untuk alur utama: buka Beranda → ubah batas pengeluaran → klik `+ Catat` → tambah kategori baru → simpan pengeluaran & pemasukan → buka Laporan → ganti filter & toggle tabel → verifikasi angka sinkron.
  - **Kriteria Selesai**: UI test lulus di emulator/perangkat.

- **Task-46: Desain App Icon, Adaptive Icon, & Splash Screen**
  - **Deskripsi**: Buat Adaptive Launcher Icon SakuRapi (ikon `savings` dengan latar `#2F6B52` dan monochrome icon untuk Android 13+) serta konfigurasi Android 12+ `SplashScreen` API yang selaras dengan Light/Dark mode.
  - **Kriteria Selesai**: Ikon aplikasi dan splash screen tampil tajam di launcher Android.

- **Task-47: Konfigurasi ProGuard/R8 & Optimasi Ukuran APK Release**
  - **Deskripsi**: Aktifkan `isMinifyEnabled = true` dan `isShrinkResources = true` pada build type `release`, tambahkan aturan ProGuard yang diperlukan (Room, Hilt, Desugaring), dan siapkan konfigurasi signing keystore lokal.
  - **Kriteria Selesai**: Build `./gradlew assembleRelease` berhasil menghasilkan APK yang ringan, teroptimasi, dan tidak crash akibat obfuscation.

- **Task-48: Uji Manual Final (QA Checklist) & Dokumentasi Rilis**
  - **Deskripsi**: Lakukan uji instalasi APK release pada perangkat Android nyata dalam kondisi **Airplane Mode (Full Offline)**, verifikasi seluruh fitur dari Beranda, Catat/Edit/Hapus, Laporan, hingga buka hasil ekspor PDF & XLSX di aplikasi eksternal. Perbarui `README.md` dengan panduan build & fitur aplikasi.
  - **Kriteria Selesai**: Seluruh checklist QA lulus tanpa bug kritikal dan APK siap digunakan sehari-hari.

---

## 7. Risiko Teknis & Mitigasi

| Risiko | Dampak | Mitigasi |
| :--- | :--- | :--- |
| **Library XLSX (seperti Apache POI) membuat APK sangat besar atau gagal build di Android** | APK membengkak >15 MB atau error method limit / `javax` API tidak ada di Android | Gunakan custom lightweight OOXML `.xlsx` writer berbasis `ZipOutputStream` (pure Kotlin/Java standard library, ukuran sangat kecil & 100% kompatibel Android). |
| **Escaping karakter XML pada ekspor XLSX** | File `.xlsx` korup saat kategori mengandung `&` (seperti `F&B`) | Wajib escape karakter `&`, `<`, `>`, `"`, `'` pada setiap sel string saat menulis XML sheet. |
| **Scoped Storage di Android 10–15** | File ekspor gagal tersimpan di folder Downloads | Gunakan Storage Access Framework (`CreateDocument`) atau `MediaStore.Downloads` + `FileProvider` untuk Share Sheet. |
| **Angka nominal besar terpotong di layar kecil** | UI pecah pada HP berlayar sempit (360dp) | Gunakan `maxLines = 1`, `softWrap = false`, dan auto-sizing text atau layout responsif pada kartu ringkasan. |
| **Data hilang jika aplikasi di-uninstall** | Karena 100% offline tanpa cloud, data lokal ikut terhapus saat uninstall | (Opsional untuk fase pengembangan v1.1) Tambahkan fitur **Backup & Restore Database Lokal** (ekspor/impor file `.json` atau `.db`) di masa depan. |
