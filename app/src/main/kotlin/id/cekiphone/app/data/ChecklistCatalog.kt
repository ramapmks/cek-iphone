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
      howToCheck = "Tekan *#06# di aplikasi Telepon. Cocokkan IMEI dengan dus dan Pengaturan > Umum > Mengenai. Cek pendaftaran di imei.kemenperin.go.id atau Bea Cukai.",
      tip = "IMEI tidak terdaftar berisiko kehilangan sinyal seluler di Indonesia.",
      isMandatory = true,
    ),
    CheckItem(
      id = "sec_sim_signal",
      category = CheckCategory.SECURITY,
      title = "Sinyal SIM/eSIM normal",
      howToCheck = "Masukkan kartu SIM aktif milik sendiri (atau uji eSIM). Matikan WiFi, coba telepon, SMS, dan buka data seluler. Pastikan tidak bertuliskan \"SIM Tidak Valid\".",
      tip = "Waspadai unit carrier lock atau WiFi-only yang dijual seharga unit normal.",
      isMandatory = true,
      dynamicTitle = { model ->
        if (model == null || model.hasEsim) "Sinyal SIM/eSIM normal" else "Sinyal SIM fisik normal"
      },
    ),

    // 2. Data Unit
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
      title = "Kode wilayah perangkat (ID/A = resmi Indonesia)",
      howToCheck = "Lihat kode wilayah sebelum & sesudah garis miring di Nomor Model (contoh: M.../ID/A).",
      tip = "ID/A = resmi Indonesia. Seri 14+ kode LL/A (AS) hanya mendukung eSIM tanpa slot SIM fisik.",
    ),
    CheckItem(
      id = "unit_parts_history",
      category = CheckCategory.UNIT_DATA,
      title = "Riwayat Komponen & Servis",
      howToCheck = "Buka Pengaturan > Umum > Mengenai. Periksa bagian \"Riwayat Komponen dan Servis\" apakah berstatus \"Komponen Asli Apple\" atau \"Tidak Dikenal\".",
      tip = "Muncul pada iPhone XR/XS ke atas (iOS 15.2+). \"Tidak Dikenal\" menandakan part aftermarket/tidak terkalibrasi.",
      isApplicable = { model -> model == null || model.hasPartsHistory },
    ),
    CheckItem(
      id = "unit_storage_serial",
      category = CheckCategory.UNIT_DATA,
      title = "Kapasitas, warna & nomor seri sesuai",
      howToCheck = "Cocokkan Kapasitas, warna bodi, dan Nomor Seri di Pengaturan > Umum > Mengenai dengan dus & situs checkcoverage.apple.com.",
      tip = "Pastikan kapasitas riil sesuai iklan (mis. 128 GB vs 256 GB).",
    ),

    // 3. Baterai
    CheckItem(
      id = "bat_health",
      category = CheckCategory.BATTERY,
      title = "Kesehatan baterai (Battery Health)",
      howToCheck = "Buka Pengaturan > Baterai > Kesehatan Baterai. Periksa persentase Kapasitas Maksimum dan status \"Performa Puncak\".",
      tip = "Idealnya ≥ 85%. Jika di bawah 80% atau tertulis \"Servis\", jadikan bahan nego biaya ganti baterai.",
    ),
    CheckItem(
      id = "bat_cycles",
      category = CheckCategory.BATTERY,
      title = "Jumlah siklus baterai (iPhone 15 ke atas)",
      howToCheck = "Buka Pengaturan > Umum > Mengenai atau Pengaturan > Baterai > Kesehatan Baterai untuk melihat Jumlah Siklus (Cycle Count).",
      tip = "Item ini hanya ditampilkan otomatis pada iPhone 15 ke atas.",
      isApplicable = { model -> model == null || model.hasCycleCount },
    ),
    CheckItem(
      id = "bat_drain_temp",
      category = CheckCategory.BATTERY,
      title = "Suhu normal & tidak cepat drop",
      howToCheck = "Gunakan kamera/video selama 3–5 menit. Amati apakah baterai turun drastis atau bagian belakang cepat panas berlebih.",
      tip = "Drop 5–10% dalam hitungan menit menandakan sel baterai lemah.",
    ),

    // 4. Layar & Biometrik
    CheckItem(
      id = "disp_dead_pixel",
      category = CheckCategory.DISPLAY,
      title = "Bebas dead pixel, bayangan & tint",
      howToCheck = "Tampilkan layar putih, hitam, dan abu-abu pada kecerahan penuh & rendah. Cek bercak kuning, garis hijau, burn-in, atau bayangan.",
      tip = "Periksa ekstra teliti pada iPhone 13 Pro / Pro Max (rentan layar hijau/putih).",
    ),
    CheckItem(
      id = "disp_truetone",
      category = CheckCategory.DISPLAY,
      title = "True Tone aktif & berfungsi",
      howToCheck = "Tarik Control Center, tekan lama bar kecerahan, pastikan tombol \"True Tone\" muncul dan bisa dinyalakan/dimatikan.",
      tip = "True Tone hilang sering menandakan layar pernah diganti tanpa pemindahan data sensor.",
      isApplicable = { model -> model == null || model.hasTrueTone },
    ),
    CheckItem(
      id = "disp_touch",
      category = CheckCategory.DISPLAY,
      title = "Sentuhan responsif di seluruh area",
      howToCheck = "Seret satu ikon aplikasi ke seluruh sudut, tepi, dan tengah layar tanpa terlepas. Uji mengetik cepat di keyboard.",
      tip = "Jika ikon terlepas di area tertentu, ada potensi dead touch.",
    ),
    CheckItem(
      id = "disp_biometric",
      category = CheckCategory.DISPLAY,
      title = "Face ID / Touch ID berfungsi",
      howToCheck = "Daftarkan wajah atau sidik jari Anda di Pengaturan lalu uji membuka kunci layar.",
      tip = "Kerusakan Face ID/Touch ID menurunkan nilai jual secara drastis.",
      isApplicable = { model ->
        model == null || model.biometric.contains("Face ID", ignoreCase = true) || model.biometric.contains("Touch ID", ignoreCase = true)
      },
      dynamicTitle = { model ->
        when {
          model == null -> "Face ID / Touch ID berfungsi"
          model.biometric.contains("Face ID", ignoreCase = true) -> "Face ID berfungsi"
          model.biometric.contains("Touch ID", ignoreCase = true) -> "Touch ID berfungsi"
          else -> "Biometrik berfungsi"
        }
      },
      dynamicHowToCheck = { model ->
        when {
          model != null && model.biometric.contains("Face ID", ignoreCase = true) ->
            "Buka Pengaturan > Face ID & Kode Sandi. Daftarkan wajah Anda lalu uji buka kunci layar."
          model != null && model.biometric.contains("Touch ID", ignoreCase = true) ->
            "Buka Pengaturan > Touch ID & Kode Sandi. Daftarkan sidik jari Anda di tombol Home lalu uji buka kunci."
          else -> "Daftarkan wajah atau sidik jari Anda di Pengaturan lalu uji membuka kunci layar."
        }
      },
    ),

    // 5. Kamera
    CheckItem(
      id = "cam_rear",
      category = CheckCategory.CAMERA,
      title = "Kamera belakang & semua lensa tajam",
      howToCheck = "Uji semua lensa belakang (0.5x, 1x, 2x/3x/5x jika tersedia) dan mode Portrait. Arahkan ke dinding putih untuk cek bintik debu/jamur.",
    ),
    CheckItem(
      id = "cam_front",
      category = CheckCategory.CAMERA,
      title = "Kamera depan (selfie) jernih",
      howToCheck = "Buka mode kamera depan, ambil foto & cek fokus serta kejernihan lensa.",
      isApplicable = { model -> model == null || model.hasFrontCamera },
    ),
    CheckItem(
      id = "cam_flash",
      category = CheckCategory.CAMERA,
      title = "Lampu flash / senter berfungsi",
      howToCheck = "Nyalakan senter dari Control Center dan ambil satu foto dengan flash aktif. Pastikan terang dan tidak berkedip.",
      isApplicable = { model -> model == null || model.hasFlash },
    ),
    CheckItem(
      id = "cam_video",
      category = CheckCategory.CAMERA,
      title = "Perekaman video & stabilisasi (OIS)",
      howToCheck = "Rekam video sambil sedikit bergerak. Periksa fokus, suara, dan stabilisasi gambar (tidak bergetar aneh).",
    ),

    // 6. Audio
    CheckItem(
      id = "aud_speakers",
      category = CheckCategory.AUDIO,
      title = "Speaker atas (earpiece) & bawah",
      howToCheck = "Putar audio/video dengan volume penuh, tutup speaker bawah sebentar lalu cek suara speaker atas. Pastikan tidak sember.",
    ),
    CheckItem(
      id = "aud_mic",
      category = CheckCategory.AUDIO,
      title = "Mikrofon (rekam suara, video & telepon)",
      howToCheck = "Rekam suara lewat Memo Suara serta video kamera depan & belakang. Putar ulang untuk memastikan suara jernih.",
    ),
    CheckItem(
      id = "aud_vibration",
      category = CheckCategory.AUDIO,
      title = "Getar / Taptic Engine & nada dering",
      howToCheck = "Ubah mode Senyap/Dering dan uji getaran di Pengaturan > Bunyi & Haptik. Rasakan getaran padat dan halus.",
    ),

    // 7. Tombol & Port
    CheckItem(
      id = "btn_physical",
      category = CheckCategory.BUTTONS_PORTS,
      title = "Semua tombol fisik empuk & responsif",
      howToCheck = "Tekan berulang tombol Power, Volume +/-, switch Mute/Action Button, dan Camera Control (jika tersedia).",
    ),
    CheckItem(
      id = "btn_charging_port",
      category = CheckCategory.BUTTONS_PORTS,
      title = "Port pengisian daya normal",
      howToCheck = "Colok kabel cas, goyangkan sedikit untuk memastikan tidak longgar dan arus masuk stabil.",
      dynamicTitle = { model ->
        when {
          model == null -> "Port pengisian daya (30-pin / Lightning / USB-C)"
          model.port.contains("USB-C", ignoreCase = true) -> "Port pengisian daya USB-C"
          model.port.contains("Lightning", ignoreCase = true) -> "Port pengisian daya Lightning"
          model.port.contains("30-pin", ignoreCase = true) -> "Port pengisian daya 30-pin"
          else -> "Port pengisian daya (${model.port})"
        }
      },
    ),
    CheckItem(
      id = "btn_wireless",
      category = CheckCategory.BUTTONS_PORTS,
      title = "Wireless charging / MagSafe",
      howToCheck = "Tempelkan charger Qi atau MagSafe ke belakang iPhone. Pastikan ikon pengisian muncul.",
      tip = "Hanya berlaku untuk iPhone 8 ke atas. Pada iPhone 16e/17e tidak ada magnet MagSafe bawaan.",
      isApplicable = { model -> model == null || model.hasWirelessCharging },
    ),

    // 8. Konektivitas
    CheckItem(
      id = "conn_wifi",
      category = CheckCategory.CONNECTIVITY,
      title = "WiFi & Hotspot normal",
      howToCheck = "Sambungkan ke WiFi/hotspot HP Android Anda dan uji akses internet. Pastikan tombol WiFi tidak abu-abu.",
    ),
    CheckItem(
      id = "conn_bt",
      category = CheckCategory.CONNECTIVITY,
      title = "Bluetooth normal",
      howToCheck = "Nyalakan Bluetooth dan pasangkan dengan TWS/earbuds atau perangkat Bluetooth terdekat.",
    ),
    CheckItem(
      id = "conn_gps",
      category = CheckCategory.CONNECTIVITY,
      title = "GPS & kompas akurat",
      howToCheck = "Buka Peta (Maps) atau Kompas. Pastikan titik biru lokasi cepat mengunci dengan akurat.",
    ),
    CheckItem(
      id = "conn_nfc",
      category = CheckCategory.CONNECTIVITY,
      title = "NFC berfungsi",
      howToCheck = "Gunakan aplikasi pembaca e-money atau Pintasan (Otomatisasi > NFC), lalu tempelkan kartu NFC ke bagian atas belakang iPhone.",
      tip = "Tersedia pada iPhone 6 ke atas.",
      isApplicable = { model -> model == null || model.hasNfc },
    ),

    // 9. Fisik
    CheckItem(
      id = "phys_body",
      category = CheckCategory.PHYSICAL,
      title = "Bodi, rangka & kaca belakang",
      howToCheck = "Periksa seluruh sisi rangka, sudut, kaca belakang, dan cincin kamera di bawah cahaya terang.",
      tip = "Untuk iPhone Duo (lipat), periksa engsel dan area lipatan layar dalam.",
    ),
    CheckItem(
      id = "phys_screws",
      category = CheckCategory.PHYSICAL,
      title = "Baut bawah & bekas buka",
      howToCheck = "Amati 2 baut bawah di samping port cas apakah aus/lecet bekas obeng. Cek kerapatan lem & celah layar.",
    ),
    CheckItem(
      id = "phys_water",
      category = CheckCategory.PHYSICAL,
      title = "Bebas tanda kena air (LCI & embun)",
      howToCheck = "Lepas laci SIM dan sorot senter ke dalam lubang SIM: indikator cairan (LCI) normalnya putih/perak, bukan merah. Cek embun di kaca kamera.",
    ),
  )

  val itemsById: Map<String, CheckItem> = items.associateBy { it.id }

  fun activeItemsFor(model: IPhoneSpec?): List<CheckItem> =
    items.filter { it.isApplicable(model) }

  fun groupedForModel(model: IPhoneSpec?): List<Pair<CheckCategory, List<CheckItem>>> {
    val active = activeItemsFor(model)
    return CheckCategory.entries.mapNotNull { category ->
      val catItems = active.filter { it.category == category }
      if (catItems.isEmpty()) null else category to catItems
    }
  }
}
