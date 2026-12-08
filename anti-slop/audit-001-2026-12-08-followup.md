# Follow-up Report Audit #001 - KopiMap (2026-12-08)

Seluruh 8 temuan yang disetujui telah diperbaiki dan diverifikasi melalui `gradlew.bat testDebugUnitTest assembleDebug` (**BUILD SUCCESSFUL**).

## Ringkasan Perbaikan
1. **[HIGH | R-25] Kontras `kopi_secondary` Light Mode:** Diubah ke `#9E441E`. Rasio kontras terhitung: **6.36:1** (teks putih di CTA & di atas `#FFFFFF`) dan **5.76:1** (di atas `#F7F3EE`), lulus WCAG AA (>= 4.5:1).
2. **[HIGH | R-25] Kontras Border Non-Teks (`kopi_outline`):** Light Mode diubah ke `#85776D` (**4.32:1** di atas `#FFFFFF`, **3.91:1** di atas `#F7F3EE`), Dark Mode diubah ke `#7B6D63` (**3.55:1** di atas `#1D1714`, **3.85:1** di atas `#120E0C`), lulus WCAG 1.4.11 (>= 3:1). Garis pemisah dekoratif dipisahkan ke `kopi_divider`.
3. **[HIGH | R-27] Loading States:** `progressLoading` (`fragment_directory.xml`) serta `progressBar` (`activity_login.xml`, `activity_register.xml`) kini menampilkan teks keterangan (`@string/loading_cafes`, `@string/loading_auth`) dan `contentDescription`.
4. **[HIGH | R-03] Mobile Tap Target:** `cardLocationStatus` pada `fragment_directory.xml` dinaikkan menjadi `minHeight="48dp"` dengan padding yang nyaman disentuh.
5. **[HIGH | R-02] Em Dash:** Karakter `—` pada `README.md` baris 1 diganti dengan titik dua (`:`).
6. **[MEDIUM | R-31] Comment Hygiene:** Komentar redundan di `KopiMapApplication.kt`, `MapFragment.kt`, serta komentar label dekoratif di 5 file layout XML dihapus tanpa mengubah logika kode.
7. **[MEDIUM | R-12] Shadow Hierarchy:** Elevasi pada kartu statis (`cardForm`, `cardRegister`, `cardStats`, `cardSettings`, `cardInfo`, `item_cafe`, `cardSearch`) disetel ke `0dp` dengan hairline `kopi_divider`; elevasi dipertahankan hanya pada elemen mengambang (`cardMapHeader`, `cardSelectedCafe`, FAB).
8. **[LOW | R-11] Border Radius Scale:** Ditetapkan 4 token radius baku di `res/values/dimens.xml` (`radius_sm = 12dp`, `radius_md = 16dp`, `radius_lg = 20dp`, `radius_sheet = 28dp`) dan diterapkan pada drawable serta kartu utama.

## Verifikasi Build & Pengujian
- `gradlew.bat testDebugUnitTest assembleDebug`: **PASS** (exit code 0, APK debug berhasil dibangun).
- Pengujian klik langsung di emulator/perangkat belum dijalankan dari sesi CLI ini; seluruh kontrol interaktif diverifikasi melalui inspeksi kode (semua listener terhubung ke aksi nyata: Login/Register validasi + submit, SearchView + Chip filter/sort, FAB Tambah, Detail + Edit/Delete dialog + Intent Google Maps, Map marker + My Location, Dark Mode toggle, Sync, Logout dialog).
