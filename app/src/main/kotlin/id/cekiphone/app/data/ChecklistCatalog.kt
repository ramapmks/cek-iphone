package id.cekiphone.app.data

object ChecklistCatalog {
  val items: List<CheckItem> = listOf(
    // 1. Keamanan (Wajib) — gagal satu = Jangan Beli
    CheckItem(
      id = "sec_icloud",
      category = CheckCategory.SECURITY,
      title = "Apple Account logout & Find My mati",
      howToCheck = "Buka Pengaturan. Pastikan paling atas tertulis \"Masuk ke iPhone\". Cek juga setelah reset tidak meminta Activation Lock akun lama.",
      tip = "Jika masih terhubung akun penjual atau Find My aktif, unit bisa terkunci permanen.",
      isMandatory = true,
    ),
    CheckItem(
      id = "sec_mdm",
      category = CheckCategory.SECURITY,
      title = "Tidak ada MDM / Remote Management",
      howToCheck = "Buka Pengaturan > Umum > VPN & Manajemen Perangkat. Pastikan tidak ada profil kantor/sekolah. Setelah reset pabrik, tidak boleh muncul layar \"Remote Management\".",
      tip = "Unit MDM biasanya bekas perusahaan dan bisa dikunci jarak jauh sewaktu-waktu.",
      isMandatory = true,
    ),
    CheckItem(
      id = "sec_imei",
      category = CheckCategory.SECURITY,
      title = "IMEI cocok (*#06#) & terdaftar resmi",
      howToCheck = "Tekan *#06# di aplikasi Telepon. Cocokkan IMEI 1/2 dengan dus dan Pengaturan > Umum > Mengenai. Cek pendaftaran di imei.kemenperin.go.id atau Bea Cukai.",
      tip = "IMEI tidak terdaftar berisiko kehilangan sinyal seluler di Indonesia.",
      isMandatory = true,
    ),
    CheckItem(
      id = "sec_sim_signal",
      category = CheckCategory.SECURITY,
      title = "Sinyal SIM normal (bukan WiFi-only)",
      howToCheck = "Masukkan kartu SIM aktif milik sendiri (atau uji eSIM). Matikan WiFi, coba telepon, SMS, dan buka data seluler. Pastikan tidak bertuliskan \"SIM Tidak Valid\".",
      tip = "Waspadai unit carrier lock atau WiFi-only yang dijual seharga unit normal.",
      isMandatory = true,
    ),

    // 2. Data Unit (Pengaturan > Umum > Mengenai)
    CheckItem(
      id = "unit_model_prefix",
      category = CheckCategory.UNIT_DATA,
      title = "Huruf awal nomor model (M / F / N / P)",
      howToCheck = "Buka Pengaturan > Umum > Mengenai > Nomor Model. Lihat huruf paling depan kode model.",
      tip = "M = Baru, F = Refurbished resmi Apple, N = Unit pengganti servis, P = Personalisasi (ukiran).",
    ),
    CheckItem(
      id = "unit_region_code",
      category = CheckCategory.UNIT_DATA,
      title = "Kode wilayah perangkat (ID/A, dll.)",
      howToCheck = "Lihat 2–3 huruf sebelum garis miring & sesudahnya di Nomor Model (contoh: M.../ID/A).",
      tip = "ID/A = resmi Indonesia (iBox/Digimap/dll.). Seri 14+ kode LL/A (AS) hanya mendukung eSIM tanpa slot SIM fisik.",
    ),
    CheckItem(
      id = "unit_parts_history",
      category = CheckCategory.UNIT_DATA,
      title = "Riwayat Komponen & Servis",
      howToCheck = "Buka Pengaturan > Umum > Mengenai. Jika ada bagian \"Riwayat Komponen dan Servis\", periksa apakah berstatus \"Komponen Asli Apple\" atau \"Tidak Dikenal\".",
      tip = "Peringatan \"Tidak Dikenal\" menandakan part aftermarket atau pemasangan tidak terkalibrasi.",
    ),
    CheckItem(
      id = "unit_storage_serial",
      category = CheckCategory.UNIT_DATA,
      title = "Kapasitas penyimpanan & nomor seri cocok",
      howToCheck = "Cocokkan Kapasitas dan Nomor Seri di Mengenai dengan dus & label bodi/tray SIM (jika ada). Bisa dicek juga di checkcoverage.apple.com.",
      tip = "Pastikan kapasitas riil sesuai iklan (mis. 128 GB vs 256 GB).",
    ),

    // 3. Baterai
    CheckItem(
      id = "bat_health",
      category = CheckCategory.BATTERY,
      title = "Kesehatan baterai (Battery Health)",
      howToCheck = "Buka Pengaturan > Baterai > Kesehatan Baterai & Pengisian Daya. Periksa persentase Kapasitas Maksimum dan status \"Performa Puncak\".",
      tip = "Idealnya ≥ 85%. Jika di bawah 80% atau tertulis \"Servis\", jadikan bahan nego biaya ganti baterai.",
    ),
    CheckItem(
      id = "bat_cycles",
      category = CheckCategory.BATTERY,
      title = "Jumlah siklus baterai (iPhone 15 ke atas)",
      howToCheck = "Untuk iPhone 15 ke atas, buka Pengaturan > Umum > Mengenai atau Pengaturan > Baterai > Kesehatan Baterai untuk melihat Jumlah Siklus (Cycle Count).",
      tip = "Baterai iPhone dirancang bertahan sekitar 500–1.000 siklus (tergantung seri). Untuk seri 14 ke bawah, tandai sesuai hasil cek fisik/estimasi.",
    ),
    CheckItem(
      id = "bat_drain_temp",
      category = CheckCategory.BATTERY,
      title = "Suhu normal & tidak cepat drop",
      howToCheck = "Gunakan kamera/video selama 3–5 menit. Amati apakah persentase baterai turun drastis atau bagian belakang cepat panas berlebih.",
      tip = "Lonjakan drop 5–10% dalam hitungan menit menandakan sel baterai melemah atau ada kebocoran daya.",
    ),

    // 4. Layar & Biometrik
    CheckItem(
      id = "disp_dead_pixel",
      category = CheckCategory.DISPLAY,
      title = "Bebas dead pixel, bayangan & tint",
      howToCheck = "Tampilkan warna putih polos, hitam pekat, dan abu-abu pada kecerahan penuh dan rendah. Amati bercak kuning, garis hijau, burn-in, atau sudut gelap.",
      tip = "Periksa ekstra teliti pada iPhone 13 Pro / Pro Max (rentan layar hijau/putih).",
    ),
    CheckItem(
      id = "disp_truetone",
      category = CheckCategory.DISPLAY,
      title = "True Tone & auto-brightness aktif",
      howToCheck = "Tarik Pusat Kontrol (Control Center), tekan lama bar kecerahan, pastikan tombol \"True Tone\" muncul dan bisa dinyalakan/dimatikan.",
      tip = "True Tone hilang sering menandakan layar pernah diganti tanpa pemindahan data sensor.",
    ),
    CheckItem(
      id = "disp_touch",
      category = CheckCategory.DISPLAY,
      title = "Respons sentuhan di seluruh area layar",
      howToCheck = "Tahan satu ikon aplikasi di layar utama lalu seret ke seluruh sudut, tepi, atas, bawah, dan tengah layar tanpa terlepas. Coba mengetik cepat di keyboard.",
      tip = "Jika ikon lepas sendiri di area tertentu, ada potensi dead touch / digitizer rusak.",
    ),
    CheckItem(
      id = "disp_biometric",
      category = CheckCategory.DISPLAY,
      title = "Face ID atau Touch ID berfungsi",
      howToCheck = "Buka Pengaturan > Face ID & Kode Sandi (atau Touch ID untuk seri SE). Coba daftarkan wajah/sidik jari Anda lalu kunci dan buka layar.",
      tip = "Face ID mati biasanya biaya perbaikannya mahal dan bisa menurunkan nilai jual drastis.",
    ),

    // 5. Kamera
    CheckItem(
      id = "cam_lenses",
      category = CheckCategory.CAMERA,
      title = "Semua lensa belakang & kamera depan",
      howToCheck = "Uji mode Foto pada 0.5x (Ultra Wide), 1x (Utama), 2x/3x/5x (Telephoto jika ada), Portrait, dan kamera depan. Cek ketajaman fokus & bintik debu di hasil foto.",
      tip = "Arahkan ke dinding putih untuk mendeteksi bercak hitam/ungu di sensor kamera.",
    ),
    CheckItem(
      id = "cam_flash",
      category = CheckCategory.CAMERA,
      title = "Lampu flash / senter berfungsi",
      howToCheck = "Nyalakan senter dari Control Center dan ambil satu foto dengan flash dipaksa aktif (On). Pastikan cahaya terang dan tidak berkedip.",
    ),
    CheckItem(
      id = "cam_video",
      category = CheckCategory.CAMERA,
      title = "Perekaman video & stabilisasi (OIS)",
      howToCheck = "Rekam video 4K selama beberapa detik sambil sedikit bergerak. Periksa apakah fokus bergetar aneh, suara terekam jernih, dan OIS mulus.",
      tip = "Jika lensa berbunyi klik/gemetar terus saat merekam, OIS bisa bermasalah.",
    ),

    // 6. Audio
    CheckItem(
      id = "aud_speakers",
      category = CheckCategory.AUDIO,
      title = "Speaker atas (earpiece) & bawah (stereo)",
      howToCheck = "Putar musik atau video dengan volume penuh, tutup speaker bawah sebentar dengan jari lalu cek suara dari speaker atas. Pastikan tidak sember/kecil sebelah.",
    ),
    CheckItem(
      id = "aud_mic",
      category = CheckCategory.AUDIO,
      title = "Mikrofon (rekam suara, video & telepon)",
      howToCheck = "Rekam suara lewat aplikasi Memo Suara, lalu rekam video kamera depan dan belakang. Putar ulang untuk memastikan semua mikrofon menangkap suara jernih.",
      tip = "iPhone memakai lebih dari satu mic; suara telepon bisu bisa berarti mic bawah rusak.",
    ),
    CheckItem(
      id = "aud_vibration",
      category = CheckCategory.AUDIO,
      title = "Getar (Taptic Engine) & nada dering",
      howToCheck = "Ubah mode Senyap/Dering dan atur getaran di Pengaturan > Bunyi & Haptik. Rasakan apakah getaran terasa padat dan halus (bukan bunyi kletek).",
    ),

    // 7. Tombol & Port
    CheckItem(
      id = "btn_physical",
      category = CheckCategory.BUTTONS_PORTS,
      title = "Semua tombol fisik empuk & responsif",
      howToCheck = "Tekan berulang tombol Samping (Power), Volume Naik/Turun, switch Mute atau Action Button, dan tombol Camera Control (seri 16+ jika ada).",
    ),
    CheckItem(
      id = "btn_charging_port",
      category = CheckCategory.BUTTONS_PORTS,
      title = "Port pengisian daya (Lightning / USB-C)",
      howToCheck = "Colok kabel cas ke kedua sisi (reversible). Goyangkan sedikit kabel untuk memastikan tidak longgar dan pengisian daya berjalan stabil tanpa putus-nyambung.",
    ),
    CheckItem(
      id = "btn_wireless",
      category = CheckCategory.BUTTONS_PORTS,
      title = "Wireless charging / MagSafe",
      howToCheck = "Jika membawa powerbank/pad Qi atau MagSafe, tempelkan ke bagian belakang iPhone. Pastikan ikon petir pengisian muncul dan magnet menempel kuat (seri 12+, kecuali 16e/17e).",
      tip = "Kooperatif jika tidak ada charger wireless di lokasi — boleh dicatat di bagian catatan.",
    ),

    // 8. Konektivitas
    CheckItem(
      id = "conn_wifi",
      category = CheckCategory.CONNECTIVITY,
      title = "WiFi & Hotspot Pribadi",
      howToCheck = "Sambungkan ke WiFi atau hotspot HP Android Anda, cek kekuatan sinyal dan kecepatan muat. Pastikan tombol WiFi tidak abu-abu.",
    ),
    CheckItem(
      id = "conn_bt",
      category = CheckCategory.CONNECTIVITY,
      title = "Bluetooth normal",
      howToCheck = "Nyalakan Bluetooth, hubungkan ke TWS/earbuds atau speaker Bluetooth terdekat, lalu coba putar suara singkat.",
    ),
    CheckItem(
      id = "conn_gps",
      category = CheckCategory.CONNECTIVITY,
      title = "GPS & kompas akurat",
      howToCheck = "Buka aplikasi Peta (Maps) atau Kompas. Pastikan titik biru lokasi cepat mengunci posisi dengan akurat dan arah kompas tidak melenceng.",
    ),
    CheckItem(
      id = "conn_nfc",
      category = CheckCategory.CONNECTIVITY,
      title = "NFC berfungsi",
      howToCheck = "Gunakan aplikasi pengecek e-money/kartu NFC atau Pintasan (Shortcuts > Otomatisasi > NFC) dan tempelkan kartu ber-NFC ke bagian atas belakang iPhone.",
    ),

    // 9. Fisik
    CheckItem(
      id = "phys_body",
      category = CheckCategory.PHYSICAL,
      title = "Bodi, rangka & kaca belakang",
      howToCheck = "Periksa seluruh sisi rangka, sudut, kaca belakang, dan cincin kamera di bawah cahaya terang. Pastikan tidak penyok, retak, atau rangka melengkung.",
      tip = "Untuk iPhone Duo (lipat), periksa kelancaran engsel dan kerataan lipatan layar dalam.",
    ),
    CheckItem(
      id = "phys_screws",
      category = CheckCategory.PHYSICAL,
      title = "Baut bawah & celah bekas buka",
      howToCheck = "Amati 2 baut pentalobe di samping port cas apakah aus/lecet bekas obeng. Cek juga kerapatan sambungan layar ke frame (tidak menganga atau ada sisa lem).",
    ),
    CheckItem(
      id = "phys_water",
      category = CheckCategory.PHYSICAL,
      title = "Bebas tanda kena air (LCI & embun)",
      howToCheck = "Lepas laci kartu SIM dan sorot dengan senter ke dalam lubang SIM: indikator cairan (LCI) normalnya berwarna putih/perak. Jika merah, pernah terkena air. Cek juga embun di kaca kamera.",
      tip = "Unit bekas terkena air berisiko korosi jangka panjang meski saat dicek masih menyala.",
    ),
  )

  val itemsById: Map<String, CheckItem> = items.associateBy { it.id }

  fun groupedByCategory(): List<Pair<CheckCategory, List<CheckItem>>> =
    CheckCategory.entries.map { category ->
      category to items.filter { it.category == category }
    }
}
