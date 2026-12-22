# Cek iPhone

Aplikasi Android panduan cek iPhone bekas berbasis **Kotlin** dan **Jetpack Compose**, berbahasa Indonesia, dan bekerja **100% offline**.

> **Catatan:** Aplikasi Android tidak dapat membaca data internal iPhone (seperti Battery Health, IMEI, atau riwayat komponen) secara otomatis. Aplikasi ini dirancang sebagai panduan interaktif: pembeli memeriksa iPhone secara langsung, menandai hasilnya di HP Android, lalu aplikasi menghitung skor dan rekomendasi.

## Fitur Utama

1. **Checklist Cek iPhone (9 Kategori)**
   - **Keamanan (Wajib):** Apple Account logout & Find My mati, bebas MDM / Remote Management, IMEI cocok & terdaftar, sinyal SIM normal.
   - **Data Unit:** huruf awal nomor model (`M` / `F` / `N` / `P`), kode wilayah (`ID/A`, `LL/A`, dll.), riwayat komponen & servis, kapasitas & nomor seri.
   - **Fisik & Fungsi:** Baterai (termasuk jumlah siklus untuk iPhone 15+), Layar & biometrik, Kamera, Audio, Tombol & Port, Konektivitas, dan Fisik.
   - Setiap item dilengkapi panduan cara cek, tips praktis, serta pilihan **Aman / Bermasalah / Belum dicek**.
2. **Hasil & Skor**
   - Jika ada **1 item Keamanan (Wajib) bermasalah** → **Jangan Beli**.
   - Jika ada **item Keamanan (Wajib) atau item lain yang belum dicek** → **Wajib Belum Lengkap** (tidak pernah berstatus *Layak Beli*).
   - Rekomendasi: **Layak Beli**, **Nego**, **Jangan Beli**, atau **Wajib Belum Lengkap**.
3. **Data Seri iPhone (Offline JSON)**
   - Daftar spesifikasi dari **iPhone 11** sampai terbaru (**iPhone 16e, 17, iPhone Air, 17e, 18 Pro/Pro Max, dan iPhone Duo**) di `app/src/main/assets/iphone_specs.json`.
   - Dilengkapi pencarian, filter kategori (`Reguler`, `Pro`, `Lipat`, `Hemat`), dan tips cek bekas per seri.
4. **Bandingkan Dua Seri**
   - Perbandingan berdampingan dengan penanda otomatis pada baris spesifikasi yang berbeda.
5. **Riwayat Lokal**
   - Simpan hasil pengecekan beberapa unit di penyimpanan internal perangkat (`inspection_history.json`), lihat daftar masalah, muat ulang ke checklist, atau hapus.

## Struktur Proyek

```text
app/src/main/
├── assets/
│   └── iphone_specs.json
└── kotlin/id/cekiphone/app/
    ├── MainActivity.kt
    ├── AppViewModel.kt
    ├── data/
    │   ├── Models.kt
    │   ├── ChecklistCatalog.kt
    │   ├── ScoreCalculator.kt
    │   ├── IPhoneSpecsRepository.kt
    │   └── HistoryRepository.kt
    └── ui/
        ├── CekIPhoneApp.kt
        ├── components/CommonComponents.kt
        ├── theme/{Color,Theme,Type}.kt
        ├── checklist/ChecklistScreen.kt
        ├── result/ResultScreen.kt
        ├── specs/SpecsScreen.kt
        ├── compare/CompareScreen.kt
        └── history/HistoryScreen.kt
```

## Menjalankan & Build

```bash
./gradlew testDebugUnitTest assembleDebug
```

Hasil APK debug berada di:
`app/build/outputs/apk/debug/app-debug.apk`

## Catatan Penting

Cocokkan isi [iphone_specs.json](app/src/main/assets/iphone_specs.json) dengan halaman spesifikasi resmi Apple sebelum aplikasi digunakan untuk keputusan pembelian penting atau dibagikan secara luas.
