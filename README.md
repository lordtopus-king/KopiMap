# KopiMap — Aplikasi Direktori & Pencarian Kafe Berbasis Lokasi (LBS)

Aplikasi Android untuk mencari, memetakan, dan mengelola direktori kafe berbasis lokasi (Location-Based Service / LBS) menggunakan **Kotlin**, **XML + Material Design 3**, **MVVM (ViewModel + Repository)**, **Room Database (offline cache)**, **Firebase Auth & Cloud Firestore**, serta **GPS + OpenStreetMap (osmdroid)**.

## Fitur Utama (Sesuai Checklist UAS)
1. **Autentikasi Pengguna**: Registrasi, Login, sesi tersimpan (auto-login), Logout dengan konfirmasi, serta validasi & pesan error jelas. Mendukung **Firebase Auth** (otomatis aktif saat `google-services.json` dipasang) dengan fallback lokal **Room Database**.
2. **CRUD Data Kafe**: Tambah kafe, daftar kafe dengan `RecyclerView`, edit kafe, dan hapus kafe dengan dialog konfirmasi. Entitas `CafeEntity` memiliki **13 atribut** (`name`, `category`, `address`, `latitude`, `longitude`, `openHours`, `priceRange`, `rating`, `hasWifi`, `description`, `photoUri`, `createdBy`, `updatedAt`).
3. **Pencarian & Filter**: `SearchView` real-time, filter kategori (`ChipGroup`), serta pengurutan berdasarkan **Terdekat (GPS)**, **Rating Tertinggi**, dan **Terbaru**, lengkap dengan *empty state*.
4. **Navigasi & Detail**: `BottomNavigationView` (Direktori, Peta LBS, Profil), halaman Detail Kafe, Form Tambah/Edit, serta tahan rotasi layar (`ViewModel`).
5. **Integrasi Fitur Perangkat**:
   - **GPS (`FusedLocationProviderClient`) & Peta Interaktif (`osmdroid` OpenStreetMap)**: menghitung jarak real-time (formula Haversine), menampilkan pin lokasi kafe & pengguna, ambil koordinat GPS otomatis di form, dan membuka rute di Google Maps. Izin diminta saat runtime dan aplikasi tetap berjalan normal jika ditolak.
   - **Galeri Foto (`PickVisualMedia`)**: memilih foto kafe dari galeri perangkat.
   - **Dark Mode**: toggle tema gelap/terang tersimpan otomatis.

## Cara Mengaktifkan Firebase (Opsional, 3 Langkah)
Aplikasi ini **langsung bisa dijalankan** dengan penyimpanan lokal **Room Database**. Untuk mengaktifkan sinkronisasi cloud **Firebase Auth + Cloud Firestore**:
1. Buat project di [Firebase Console](https://console.firebase.google.com/) dan tambahkan aplikasi Android dengan package `com.kopimap.app`.
2. Aktifkan **Authentication (Email/Password)** dan **Cloud Firestore** (koleksi `cafes`).
3. Unduh file `google-services.json` lalu letakkan di folder `app/google-services.json` dan lakukan **Sync Project with Gradle Files** di Android Studio.

## Build Signed APK (Untuk Distribusi UAS)
Di Android Studio:
1. Pilih menu **Build → Generate Signed App Bundle / APK…** → pilih **APK**.
2. Buat keystore baru (`.jks`) atau gunakan yang sudah ada.
3. Pilih build variant **release** lalu klik **Create**.
4. Upload file `app-release.apk` ke **GitHub Releases** atau **Firebase App Distribution**.
