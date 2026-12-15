# Laporan Proyek UAS Mobile Programming
## KopiMap: Aplikasi Direktori dan Pencarian Kafe Berbasis Lokasi (LBS) pada Platform Android

---

## 1. Identitas Mahasiswa

| Keterangan | Isi |
|---|---|
| **Nama** | Mhd Ichsan Faqih |
| **NIM** | `[Isi NIM Anda]` |
| **Mata Kuliah** | Mobile Programming |
| **Judul / Topik Aplikasi** | KopiMap: Aplikasi Direktori dan Pencarian Kafe Berbasis Lokasi (LBS) pada Platform Android |
| **Link Repository GitHub** | https://github.com/lordtopus-king/KopiMap |
| **Link Download APK** | `[Isi Link GitHub Releases / Google Drive APK Anda]` |

---

## 2. Deskripsi Aplikasi

**KopiMap** adalah aplikasi Android untuk mencari, memetakan, dan mengelola direktori kafe berbasis lokasi (*Location-Based Service / LBS*) di wilayah Medan, Lhokseumawe, dan Banda Aceh (serta kafe tambahan yang dimasukkan pengguna). Aplikasi dibangun menggunakan **Kotlin**, **XML + Material Design 3**, dan arsitektur **MVVM (ViewModel + Repository)**.

### Fitur Utama yang Diimplementasikan
1. **Autentikasi Pengguna:** Registrasi akun baru, Login, sesi tersimpan (*auto-login*), Logout dengan dialog konfirmasi, serta validasi input dan pesan error yang jelas menggunakan **Firebase Authentication** (dengan fallback penyimpanan lokal **Room**).
2. **CRUD Data Kafe Persisten:**
   - **Create:** Form tambah kafe baru lengkap dengan 13 atribut, pilih foto galeri, dan tombol ambil koordinat GPS otomatis.
   - **Read:** Daftar kafe ditampilkan dalam **Carousel Horizontal "Kafe Pilihan"** dan **Grid 2 Kolom (`RecyclerView`)** dengan 24 kafe awal (8 di Medan, 8 di Lhokseumawe, 8 di Banda Aceh).
   - **Update:** Edit seluruh atribut kafe dari halaman Detail.
   - **Delete:** Hapus kafe dengan dialog konfirmasi (`MaterialAlertDialogBuilder`).
3. **Pencarian, Filter, dan Pengurutan:** Pencarian real-time (`SearchView`) berdasarkan nama, alamat, kategori, atau deskripsi; filter kategori dengan ikon squircle (`Semua`, `Coffee Shop`, `Roastery`, `Co-Working`, `Bakery & Cafe`, `Dessert Cafe`); serta pengurutan berdasarkan **Terdekat (GPS)**, **Rating**, dan **Terbaru**, dilengkapi *empty state*.
4. **Navigasi dan Halaman Detail:** Menggunakan `BottomNavigationView` untuk berpindah antar 3 tab utama (**Direktori**, **Peta**, **Profil**), serta halaman **Login**, **Register**, **Detail Kafe**, dan **Form Tambah/Edit Kafe**. State tampilan dipertahankan saat rotasi layar melalui `CafeViewModel`.
5. **Integrasi Layanan dan Fitur Perangkat:**
   - **GPS (`FusedLocationProviderClient`) dan Peta Interaktif (`osmdroid` OpenStreetMap):** Menghitung jarak pengguna ke setiap kafe menggunakan formula **Haversine**, menampilkan marker kafe dan posisi pengguna pada peta, mengisi koordinat GPS otomatis di form, serta membuka rute navigasi di **Google Maps** via Intent `geo:`. Izin lokasi diminta saat runtime dan aplikasi tetap berjalan normal jika izin ditolak.
   - **Galeri Foto (`ActivityResultContracts.PickVisualMedia`):** Memilih foto kafe langsung dari galeri perangkat.
6. **Fitur Bonus:**
   - **Room Database Offline Cache:** Data tetap tersedia dan cepat diakses meskipun perangkat sedang offline, lalu disinkronkan dengan **Cloud Firestore** saat online.
   - **Mode Gelap (Dark Mode):** Toggle tema terang/gelap di halaman Profil yang tersimpan di `SharedPreferences`.
   - **Lebih dari 1 Integrasi Perangkat:** GPS + Peta OpenStreetMap + Intent Google Maps + Galeri Foto.

---

## 3. Arsitektur Sistem (MVVM)

```mermaid
flowchart TD
    UI["View (Activities & Fragments + XML ViewBinding)"] --> VM["ViewModel (AuthViewModel, CafeViewModel)"]
    VM --> REPO["Repository (AuthRepository, CafeRepository)"]
    REPO --> ROOM["Room Database (Offline Cache: cafes, users)"]
    REPO --> FB["Firebase (Authentication + Cloud Firestore)"]
    UI --> GPS["Device Services (FusedLocationProvider, osmdroid, Photo Picker)"]
```

- **View (`ui/`):** Menampilkan data dan menangkap aksi pengguna (`LoginActivity`, `RegisterActivity`, `MainActivity`, `DirectoryFragment`, `MapFragment`, `ProfileFragment`, `CafeDetailActivity`, `CafeFormActivity`).
- **ViewModel (`AuthViewModel`, `CafeViewModel`):** Mengelola state UI (`LiveData` dan `StateFlow`), menggabungkan filter/pencarian/lokasi GPS, dan menjaga data tetap aman saat rotasi layar.
- **Repository (`AuthRepository`, `CafeRepository`):** Menghubungkan aplikasi dengan **Room Database** (sumber data utama *offline-first*) serta **Firebase Authentication & Cloud Firestore**.

---

## 4. Struktur Data (ERD Room & Koleksi Cloud Firestore)

### 4.1 Diagram Entitas (ERD Room Database)

```mermaid
erDiagram
    USERS {
        string uid PK
        string name
        string email UK
        string passwordHash
        long createdAt
    }

    CAFES {
        string id PK
        string name
        string category
        string address
        double latitude
        double longitude
        string openHours
        string priceRange
        float rating
        boolean hasWifi
        string description
        string photoUri
        string createdBy FK
        long updatedAt
    }

    USERS ||--o{ CAFES : "menambahkan"
```

### 4.2 Struktur Koleksi Cloud Firestore (`cafes`)

Koleksi: `cafes` (Document ID = `cafe.id`, UUID string)

| Field | Tipe Data | Keterangan |
|---|---|---|
| `id` | String | ID unik kafe (Primary Key / Document ID) |
| `name` | String | Nama kafe |
| `category` | String | Kategori (`Coffee Shop`, `Roastery`, `Co-Working`, `Bakery & Cafe`, `Dessert Cafe`) |
| `address` | String | Alamat lengkap kafe |
| `latitude` | Number (Double) | Koordinat lintang GPS (-90 sampai 90) |
| `longitude` | Number (Double) | Koordinat bujur GPS (-180 sampai 180) |
| `openHours` | String | Jam operasional (contoh: `08:00 - 22:00`) |
| `priceRange` | String | Kisaran harga (`$ (< 25rb)`, `$$ (25rb - 50rb)`, `$$$ (> 50rb)`) |
| `rating` | Number (Double/Float) | Rating kafe (1.0 sampai 5.0) |
| `hasWifi` | Boolean | Ketersediaan fasilitas Wi-Fi |
| `description` | String | Deskripsi singkat mengenai kafe |
| `photoUri` | String | URL foto atau URI gambar dari galeri perangkat |
| `createdBy` | String | Email pengguna yang menambahkan kafe |
| `updatedAt` | Number (Long) | Timestamp pembaruan terakhir (milidetik) |

---

## 5. Desain UI dan Screenshot Aplikasi

Seluruh antarmuka dibangun dengan **XML + Material Design 3**, `ConstraintLayout`, satuan `dp`/`sp`, seluruh teks tersimpan di `strings.xml`, mendukung **Light Mode** dan **Dark Mode**, serta memenuhi rasio kontras teks WCAG AA.

| No | Layar | Keterangan | Screenshot |
|---|---|---|---|
| 1 | **Login & Register** | Form autentikasi dengan validasi email/password, *loading state*, dan pesan error | `[Tempel Screenshot Login & Register]` |
| 2 | **Direktori (Home)** | Header personal + GPS, SearchView, Quick-Action Bar, ikon kategori, Carousel Kafe Pilihan, dan Grid 2 Kolom | `[Tempel Screenshot Direktori]` |
| 3 | **Peta LBS** | Peta OpenStreetMap menampilkan pin seluruh kafe, posisi GPS pengguna, dan kartu preview kafe | `[Tempel Screenshot Peta LBS]` |
| 4 | **Detail Kafe** | Foto hero *edge-to-edge*, info lengkap kafe, jarak GPS, tombol rute Google Maps, Edit, dan Hapus | `[Tempel Screenshot Detail Kafe]` |
| 5 | **Form Tambah / Edit** | Input validasi lengkap, tombol Pilih Foto Galeri, dan tombol Gunakan Lokasi Saat Ini (GPS) | `[Tempel Screenshot Form Kafe]` |
| 6 | **Profil & Dark Mode** | Info akun, total kafe, status Cloud Sync, toggle Mode Gelap, dan tombol Keluar | `[Tempel Screenshot Profil & Dark Mode]` |

---

## 6. Pengujian dan Checklist Penilaian Fitur

Pengujian dilakukan melalui unit test (`LocationUtilsTest` untuk verifikasi akurasi formula Haversine dan format jarak) serta pengujian fungsional langsung pada emulator/perangkat Android.

| No | Fitur Wajib | Status | Keterangan |
|---|---|---|---|
| 1 | Autentikasi (login, registrasi, sesi tersimpan, logout) | Terpenuhi | Firebase Authentication + `SessionManager` + validasi error |
| 2 | CRUD data utama dengan penyimpanan persisten | Terpenuhi | 13 atribut, Cloud Firestore + Room offline cache |
| 3 | Pencarian atau filter | Terpenuhi | `SearchView`, filter 6 kategori, urutkan Terdekat/Rating/Terbaru, *empty state* |
| 4 | Detail dan navigasi (minimal 3 layar) | Terpenuhi | 6 layar, `BottomNavigationView`, aman saat rotasi layar |
| 5 | Minimal 1 integrasi layanan/fitur perangkat | Terpenuhi | GPS + Peta OpenStreetMap + Intent Google Maps + Galeri Foto |
| 6 | UI/UX Material + loading/empty/error state | Terpenuhi | Material 3, `ConstraintLayout`, `dp`/`sp`, `strings.xml`, WCAG AA |
| 7 | Validasi input dan stabilitas | Terpenuhi | Semua form tervalidasi, izin GPS aman saat ditolak |
| 8 | Signed APK + link distribusi | Terpenuhi | Build `app-release.apk` dan diunggah ke GitHub Releases / Drive |
