# Cek iPhone

Aplikasi Android (APK) panduan memeriksa iPhone bekas sebelum membeli, dibangun dengan **Kotlin**, **Jetpack Compose**, dan **Material 3**. Berbahasa Indonesia dan bekerja **100% offline**.

> **Penting:** Aplikasi Android tidak membaca data iPhone secara otomatis. Aplikasi ini berupa panduan cek interaktif: pengguna memeriksa iPhone secara langsung, lalu mengisi hasilnya di aplikasi.

## Fitur (v2.1)

### A. Pembuat, Bahasa & Backup/Restore
- **Pembuat:** [`ramapmks`](https://github.com/ramapmks) (link profil GitHub & repository tersedia langsung di menu **Setelan > Tentang Aplikasi**).
- **Bahasa Indonesia & English:** pindah bahasa instan di menu **Setelan**, tersimpan di **DataStore**, berlaku ke seluruh layar dan laporan PDF.
- **Backup & Restore JSON:** ekspor seluruh riwayat pengecekan & pengaturan ke file JSON lokal, lalu pulihkan dengan opsi **Gabungkan (Merge)** atau **Ganti Semua (Replace)**.

### B. 5 Menu Utama
1. **Cek iPhone** — pilih model terlebih dahulu, isi data unit/penjual/baterai, lalu isi checklist interaktif + tombol **Lihat Hasil & Ekspor PDF**.
2. **Data iPhone** — database **55 model** (`iPhone` 2007 sampai `iPhone Duo`) dari file JSON offline dengan pencarian & filter tahun.
3. **Bandingkan** — bandingkan dua model berdampingan (baris berbeda otomatis disorot).
4. **Riwayat** — hasil pengecekan tersimpan lokal beserta fitur muat ulang, hapus, **Simpan PDF**, **Cetak**, dan **Bagikan**.
5. **Pengaturan** — ganti tema (**Terang** default / **Gelap** / **Ikuti Sistem** via DataStore) dan preferensi privasi laporan PDF.

### B. Checklist Adaptif & Catatan Per Item
- Setiap item memiliki panduan cara cek, pilihan **Aman / Bermasalah / Belum Dicek**, dan **kolom catatan per item**.
- Kategori: **Keamanan (Wajib)**, Data Unit, Baterai, Layar & Biometrik, Kamera, Audio, Tombol & Port, Konektivitas, dan Fisik.
- **Otomatis menyembunyikan item yang tidak ada pada model terpilih** (mis. Wireless Charging pada pra-iPhone 8, NFC pada pra-iPhone 6, jumlah siklus pada pra-iPhone 15, True Tone, Face ID/Touch ID, flash, kamera depan).

### C. Aturan Penilaian Eksak
- Ada item Keamanan bermasalah → **Jangan Beli**
- Ada item Keamanan belum dicek → **Belum Lengkap**
- Keamanan aman, ada item lain bermasalah → **Nego**
- Keamanan aman, ada item lain belum dicek → **Belum Lengkap**
- Semua item berlaku aman → **Layak Beli**

### D. Laporan PDF A4, Cetak & Bagikan
- Tersedia di halaman **Hasil** dan **Riwayat**.
- **Simpan PDF** (Storage Access Framework), **Cetak** (`PrintManager`), dan **Bagikan** (Share Sheet via `FileProvider`).
- Format A4 berlatar putih dengan **pindah halaman otomatis**: judul, tanggal & jam, data unit, kesehatan baterai, kesimpulan, semua item beserta status & catatan (**item bermasalah paling atas**), nama penjual, harga, dan kolom tanda tangan.
- **IMEI & Nomor Seri disamarkan secara default** (hanya 4 digit terakhir terlihat).

### E. Data 55 Model iPhone (`app/src/main/assets/iphone_specs.json`)
Mencakup: `iPhone`, `3G`, `3GS`, `4`, `4s`, `5`, `5c`, `5s`, `6`, `6 Plus`, `6s`, `6s Plus`, `SE 1`, `7`, `7 Plus`, `8`, `8 Plus`, `X`, `XR`, `XS`, `XS Max`, `11`, `11 Pro`, `11 Pro Max`, `SE 2`, `12 mini`, `12`, `12 Pro`, `12 Pro Max`, `13 mini`, `13`, `13 Pro`, `13 Pro Max`, `SE 3`, `14`, `14 Plus`, `14 Pro`, `14 Pro Max`, `15`, `15 Plus`, `15 Pro`, `15 Pro Max`, `16`, `16 Plus`, `16 Pro`, `16 Pro Max`, `16e`, `17`, `Air`, `17 Pro`, `17 Pro Max`, `17e`, `18 Pro`, `18 Pro Max`, `Duo`.

Data yang belum pasti diberi tanda **"perlu dicek"**, dan model lama dilengkapi peringatan dukungan aplikasi.

## Build & Pengujian

```bash
./gradlew testDebugUnitTest assembleDebug
```

Lokasi APK debug: `app/build/outputs/apk/debug/app-debug.apk`
