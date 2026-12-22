package id.cekiphone.app.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import id.cekiphone.app.ChecklistFilter
import id.cekiphone.app.data.AppLanguage
import id.cekiphone.app.data.CheckCategory
import id.cekiphone.app.data.CheckStatus
import id.cekiphone.app.data.ThemeMode
import id.cekiphone.app.data.VerdictType

data class AppStrings(
  val lang: AppLanguage,
  // Navigation tabs
  val tabCheck: String,
  val tabData: String,
  val tabCompare: String,
  val tabHistory: String,
  val tabSettings: String,
  // Common
  val cancel: String,
  val close: String,
  val delete: String,
  val reset: String,
  val change: String,
  val safe: String,
  val issue: String,
  val issueShort: String,
  val unchecked: String,
  val uncheckedShort: String,
  val mandatoryBadge: String,
  val completeBadge: String,
  val differentBadge: String,
  val needsCheckBadge: String,
  val checkedSuffix: String,
  val issuesCountSuffix: String,
  val howToCheckPrefix: String,
  val addNote: String,
  val itemNoteLabel: String,
  val itemNotePlaceholder: String,
  // Checklist screen
  val appTitle: String,
  val mandatoryLabel: String,
  val offlineBanner: String,
  val selectedModelLabel: String,
  val pickModelPlaceholder: String,
  val hiddenItemsFmt: (Int) -> String,
  val unitFormTitle: String,
  val activeCategoriesFmt: (Int) -> String,
  val expandAll: String,
  val collapseAll: String,
  val viewResultCta: String,
  val resetDialogTitle: String,
  val resetDialogBody: String,
  // Unit form
  val unitLabelField: String,
  val storageLabel: String,
  val colorLabel: String,
  val priceLabel: String,
  val sellerLabel: String,
  val bhLabel: String,
  val cyclesLabel: String,
  val imeiLabel: String,
  val serialLabel: String,
  val generalNotesLabel: String,
  val maskedHint: String,
  // Result screen
  val resultTitle: String,
  val saveHistory: String,
  val newUnit: String,
  val pdfSectionTitle: String,
  val maskSensitiveTitle: String,
  val maskSensitiveSubtitle: String,
  val savePdf: String,
  val printLabel: String,
  val shareLabel: String,
  val securityGateTitle: String,
  val allItemsIssuesFirstTitle: String,
  val notePrefix: String,
  // Data / Specs screen
  val specsTitle: String,
  val specsSubtitleFmt: (Int, Int) -> String,
  val specsSearchPlaceholder: String,
  val allYears: String,
  val specsDisclaimer: String,
  val specsEmpty: String,
  val compareShort: String,
  val compareThisModel: String,
  val keyFeaturesTitle: String,
  val buyingTipTitle: String,
  val needsCheckBanner: String,
  val maxIosPrefix: String,
  val modelCodePrefix: String,
  // Compare screen
  val compareTitle: String,
  val compareSubtitle: String,
  val model1Label: String,
  val model2Label: String,
  val compareNote: String,
  // History screen
  val historyTitle: String,
  val historyCountFmt: (Int) -> String,
  val historyEmptyTitle: String,
  val historyEmptyBody: String,
  val startCheckBtn: String,
  val deleteHistoryTitle: String,
  val deleteHistoryBody: String,
  val loadToChecklist: String,
  val issuesFoundFmt: (Int) -> String,
  val scoreLabel: String,
  // Settings screen
  val settingsTitle: String,
  val settingsSubtitle: String,
  val languageSectionTitle: String,
  val languageSectionDesc: String,
  val themeSectionTitle: String,
  val themeSectionDesc: String,
  val privacySectionTitle: String,
  val backupSectionTitle: String,
  val backupSectionDesc: String,
  val backupNowBtn: String,
  val restoreBackupBtn: String,
  val restoreDialogTitle: String,
  val restoreDialogBodyFmt: (Int) -> String,
  val restoreMergeBtn: String,
  val restoreReplaceBtn: String,
  val aboutSectionTitle: String,
  val creatorLabel: String,
  val githubProfileBtn: String,
  val githubRepoBtn: String,
  val aboutOfflineStatsFmt: (Int, Int) -> String,
  val aboutDisclaimer: String,
  val aboutVerifyHint: String,
  // Model picker
  val pickModelTitle: String,
  val pickModelSearch: String,
) {
  fun verdictTitle(verdict: VerdictType): String = when (lang) {
    AppLanguage.INDONESIAN -> verdict.title
    AppLanguage.ENGLISH -> when (verdict) {
      VerdictType.BUY -> "Buy"
      VerdictType.NEGOTIATE -> "Negotiate"
      VerdictType.DONT_BUY -> "Don't Buy"
      VerdictType.INCOMPLETE -> "Incomplete"
    }
  }

  fun statusLabel(status: CheckStatus): String = when (lang) {
    AppLanguage.INDONESIAN -> status.label
    AppLanguage.ENGLISH -> when (status) {
      CheckStatus.SAFE -> "Safe"
      CheckStatus.ISSUE -> "Issue"
      CheckStatus.UNCHECKED -> "Unchecked"
    }
  }

  fun filterLabel(filter: ChecklistFilter): String = when (lang) {
    AppLanguage.INDONESIAN -> filter.label
    AppLanguage.ENGLISH -> when (filter) {
      ChecklistFilter.ALL -> "All"
      ChecklistFilter.UNCHECKED -> "Unchecked"
      ChecklistFilter.ISSUE -> "Issues"
      ChecklistFilter.SAFE -> "Safe"
    }
  }

  fun themeLabel(mode: ThemeMode): String = when (lang) {
    AppLanguage.INDONESIAN -> mode.label
    AppLanguage.ENGLISH -> when (mode) {
      ThemeMode.LIGHT -> "Light"
      ThemeMode.DARK -> "Dark"
      ThemeMode.SYSTEM -> "Follow System"
    }
  }

  fun themeDescription(mode: ThemeMode): String = when (lang) {
    AppLanguage.INDONESIAN -> mode.description
    AppLanguage.ENGLISH -> when (mode) {
      ThemeMode.LIGHT -> "Bright theme (default)"
      ThemeMode.DARK -> "Comfortable in low light"
      ThemeMode.SYSTEM -> "Matches device setting"
    }
  }

  fun categoryTitle(cat: CheckCategory): String = when (lang) {
    AppLanguage.INDONESIAN -> cat.title
    AppLanguage.ENGLISH -> when (cat) {
      CheckCategory.SECURITY -> "Security (Mandatory)"
      CheckCategory.UNIT_DATA -> "Unit Data"
      CheckCategory.BATTERY -> "Battery"
      CheckCategory.DISPLAY -> "Display"
      CheckCategory.CAMERA -> "Camera"
      CheckCategory.AUDIO -> "Audio"
      CheckCategory.BUTTONS_PORTS -> "Buttons & Ports"
      CheckCategory.CONNECTIVITY -> "Connectivity"
      CheckCategory.PHYSICAL -> "Physical"
    }
  }

  fun categorySubtitle(cat: CheckCategory): String = when (lang) {
    AppLanguage.INDONESIAN -> cat.subtitle
    AppLanguage.ENGLISH -> when (cat) {
      CheckCategory.SECURITY -> "Fail one = Don't Buy"
      CheckCategory.UNIT_DATA -> "Settings > General > About"
      CheckCategory.BATTERY -> "Health, cycle count & drain"
      CheckCategory.DISPLAY -> "Panel, touch & biometrics"
      CheckCategory.CAMERA -> "Lenses, flash & video"
      CheckCategory.AUDIO -> "Speakers, mic & vibration"
      CheckCategory.BUTTONS_PORTS -> "Buttons & charging"
      CheckCategory.CONNECTIVITY -> "WiFi, Bluetooth, GPS & NFC"
      CheckCategory.PHYSICAL -> "Body, screws & water damage"
    }
  }

  fun itemTitle(itemId: String, fallback: String): String =
    if (lang == AppLanguage.INDONESIAN) fallback else englishItemTitles[itemId] ?: fallback

  fun itemHowTo(itemId: String, fallback: String): String =
    if (lang == AppLanguage.INDONESIAN) fallback else englishItemHowTo[itemId] ?: fallback

  fun verdictReason(verdict: VerdictType, mandatoryIssues: Int, mandatoryUnchecked: Int, optionalIssues: Int, optionalUnchecked: Int, totalItems: Int, idFallback: String): String {
    if (lang == AppLanguage.INDONESIAN) return idFallback
    return when (verdict) {
      VerdictType.DONT_BUY -> "$mandatoryIssues mandatory Security item(s) failed. Do not proceed with purchase."
      VerdictType.INCOMPLETE -> if (mandatoryUnchecked > 0) {
        "$mandatoryUnchecked mandatory Security item(s) are still unchecked."
      } else {
        "Security passed, but $optionalUnchecked other item(s) are still unchecked."
      }
      VerdictType.NEGOTIATE -> {
        val extra = if (optionalUnchecked > 0) " ($optionalUnchecked other item(s) also unchecked.)" else ""
        "Security passed, but $optionalIssues other issue(s) found for price negotiation.$extra"
      }
      VerdictType.BUY -> "All $totalItems applicable items for this model passed safely."
    }
  }
}

private val englishItemTitles = mapOf(
  "sec_icloud" to "Apple Account signed out & Find My off",
  "sec_mdm" to "No MDM / Remote Management",
  "sec_imei" to "IMEI matches box (*#06#) & registered",
  "sec_sim_signal" to "SIM / eSIM cellular signal normal",
  "unit_model_prefix" to "Model number prefix (M / F / N / P)",
  "unit_region_code" to "Region code (e.g. ID/A official Indonesia)",
  "unit_parts_history" to "Parts and Service History",
  "unit_storage_serial" to "Storage, color & serial number match",
  "bat_health" to "Battery Health percentage",
  "bat_cycles" to "Battery cycle count (iPhone 15+)",
  "bat_drain_temp" to "Normal temperature & no rapid drain",
  "disp_dead_pixel" to "No dead pixels, shadow, or tint",
  "disp_truetone" to "True Tone available & working",
  "disp_touch" to "Touch responsive across entire screen",
  "disp_biometric" to "Face ID / Touch ID working",
  "cam_rear" to "Rear cameras & lenses sharp",
  "cam_front" to "Front (selfie) camera clear",
  "cam_flash" to "Flash / flashlight working",
  "cam_video" to "Video recording & OIS stabilization",
  "aud_speakers" to "Top (earpiece) & bottom speakers",
  "aud_mic" to "Microphones (voice memo, video, call)",
  "aud_vibration" to "Vibration / Taptic Engine & ringer",
  "btn_physical" to "All physical buttons click firmly",
  "btn_charging_port" to "Charging port working firmly",
  "btn_wireless" to "Wireless charging / MagSafe",
  "conn_wifi" to "WiFi & Personal Hotspot",
  "conn_bt" to "Bluetooth pairing normal",
  "conn_gps" to "GPS & compass accurate",
  "conn_nfc" to "NFC reader working",
  "phys_body" to "Body, frame & back glass",
  "phys_screws" to "Bottom screws & opening marks",
  "phys_water" to "No liquid damage (LCI & fog)",
)

private val englishItemHowTo = mapOf(
  "sec_icloud" to "Open Settings and confirm it shows \"Sign in to your iPhone\". After reset, ensure no Activation Lock appears.",
  "sec_mdm" to "Check Settings > General > VPN & Device Management. After factory reset, \"Remote Management\" must not appear.",
  "sec_imei" to "Dial *#06#, match IMEI with the box & Settings > General > About, and verify official registration.",
  "sec_sim_signal" to "Insert an active SIM (or test eSIM), turn off WiFi, and test calls, SMS, and mobile data.",
  "unit_model_prefix" to "Open Settings > General > About > Model Number. M = New, F = Refurbished, N = Replacement, P = Personalized.",
  "unit_region_code" to "Check the region suffix before/after slash (e.g. ID/A = Indonesia, LL/A on 14+ = eSIM-only).",
  "unit_parts_history" to "Check Settings > General > About > Parts and Service History for Genuine vs Unknown parts.",
  "unit_storage_serial" to "Match storage, color, and serial number against the box and checkcoverage.apple.com.",
  "bat_health" to "Check Settings > Battery > Battery Health for Maximum Capacity and Peak Performance.",
  "bat_cycles" to "On iPhone 15+, check Battery Cycle Count in Settings > Battery > Battery Health or About.",
  "bat_drain_temp" to "Use camera/video for 3–5 minutes and watch for overheating or sudden battery drops.",
  "disp_dead_pixel" to "View solid white, black, and gray screens at high & low brightness to spot spots, burn-in, or green lines.",
  "disp_truetone" to "Long-press brightness slider in Control Center and confirm True Tone toggle exists and works.",
  "disp_touch" to "Drag a home screen icon across every edge and corner without dropping it, and test typing.",
  "disp_biometric" to "Enroll your face or fingerprint in Settings and test unlocking the device.",
  "cam_rear" to "Test every rear lens (0.5x/1x/2x/3x/5x) and Portrait mode against a plain wall for dust or haze.",
  "cam_front" to "Switch to the selfie camera and capture a photo to verify focus and clarity.",
  "cam_flash" to "Toggle Flashlight in Control Center and take a photo with flash forced On.",
  "cam_video" to "Record a short moving video to verify focus, audio, and smooth stabilization.",
  "aud_speakers" to "Play audio at full volume, cover bottom speaker briefly, and verify clear stereo earpiece sound.",
  "aud_mic" to "Record a Voice Memo and videos on both front & rear cameras, then play back.",
  "aud_vibration" to "Toggle Silent/Ring and test haptics in Settings > Sounds & Haptics.",
  "btn_physical" to "Press Power, Volume +/-, Mute/Action Button, and Camera Control (if present).",
  "btn_charging_port" to "Plug in the cable and gently wiggle it to confirm stable charging without disconnects.",
  "btn_wireless" to "Place a Qi or MagSafe charger on the back and confirm charging icon appears.",
  "conn_wifi" to "Connect to WiFi or Android hotspot and confirm browsing works (toggle not grayed out).",
  "conn_bt" to "Turn on Bluetooth and pair with nearby earbuds or speaker.",
  "conn_gps" to "Open Maps or Compass and confirm fast, accurate location lock.",
  "conn_nfc" to "Use an NFC card reader app or Shortcuts NFC automation and tap a card on the upper back.",
  "phys_body" to "Inspect edges, corners, back glass, and camera rings under bright light (check hinge on Duo).",
  "phys_screws" to "Inspect the two bottom screws for stripping/scratches and check screen-to-frame seal.",
  "phys_water" to "Eject the SIM tray and shine a light inside: LCI should be white/silver (red = liquid contact).",
)

val IndonesianStrings = AppStrings(
  lang = AppLanguage.INDONESIAN,
  tabCheck = "Cek",
  tabData = "Data",
  tabCompare = "Banding",
  tabHistory = "Riwayat",
  tabSettings = "Setelan",
  cancel = "Batal",
  close = "Tutup",
  delete = "Hapus",
  reset = "Reset",
  change = "Ganti",
  safe = "Aman",
  issue = "Bermasalah",
  issueShort = "Bermasalah",
  unchecked = "Belum Dicek",
  uncheckedShort = "Belum",
  mandatoryBadge = "WAJIB",
  completeBadge = "Lengkap",
  differentBadge = "Berbeda",
  needsCheckBadge = "Perlu dicek",
  checkedSuffix = "dicek",
  issuesCountSuffix = "masalah",
  howToCheckPrefix = "Cara cek:",
  addNote = "Tambah catatan",
  itemNoteLabel = "Catatan item",
  itemNotePlaceholder = "Misal: lecet kecil di sudut kanan atas",
  appTitle = "Cek iPhone",
  mandatoryLabel = "Wajib",
  offlineBanner = "100% offline. Aplikasi Android tidak membaca data iPhone otomatis — periksa langsung di iPhone lalu isi hasilnya di sini.",
  selectedModelLabel = "Model yang Dicek",
  pickModelPlaceholder = "Pilih model iPhone...",
  hiddenItemsFmt = { n -> "$n item tidak relevan disembunyikan" },
  unitFormTitle = "Data Unit, Penjual & Baterai",
  activeCategoriesFmt = { n -> "$n kategori aktif" },
  expandAll = "Buka semua",
  collapseAll = "Tutup semua",
  viewResultCta = "Lihat Hasil & Ekspor PDF",
  resetDialogTitle = "Reset checklist?",
  resetDialogBody = "Semua pilihan pemeriksaan, catatan per item, dan data unit saat ini akan dikosongkan.",
  unitLabelField = "Label Unit (opsional)",
  storageLabel = "Kapasitas Penyimpanan",
  colorLabel = "Warna",
  priceLabel = "Harga",
  sellerLabel = "Nama Penjual (untuk laporan PDF)",
  bhLabel = "BH (%)",
  cyclesLabel = "Siklus (15+)",
  imeiLabel = "IMEI",
  serialLabel = "Nomor Seri",
  generalNotesLabel = "Catatan Umum (kode M/F/N, ID/A, kelengkapan)",
  maskedHint = "Disamarkan di PDF",
  resultTitle = "Hasil & Skor Pemeriksaan",
  saveHistory = "Simpan Riwayat",
  newUnit = "Unit Baru",
  pdfSectionTitle = "Laporan PDF (A4)",
  maskSensitiveTitle = "Samarkan IMEI & Nomor Seri",
  maskSensitiveSubtitle = "Hanya 4 digit terakhir terlihat",
  savePdf = "Simpan PDF",
  printLabel = "Cetak",
  shareLabel = "Bagikan",
  securityGateTitle = "Keamanan Wajib",
  allItemsIssuesFirstTitle = "Semua Item (Bermasalah Paling Atas)",
  notePrefix = "Catatan:",
  specsTitle = "Data iPhone",
  specsSubtitleFmt = { shown, total -> "$shown/$total model (iPhone 2007 – Duo, offline JSON)" },
  specsSearchPlaceholder = "Cari model, chip, kode Axxxx, warna...",
  allYears = "Semua Tahun",
  specsDisclaimer = "Data yang belum pasti ditandai \"Perlu dicek\". Cocokkan dengan halaman spesifikasi resmi Apple sebelum membeli.",
  specsEmpty = "Tidak ada model yang cocok dengan pencarian atau filter tahun.",
  compareShort = "Banding",
  compareThisModel = "Bandingkan Model Ini",
  keyFeaturesTitle = "Fitur Utama",
  buyingTipTitle = "Tips Cek Bekas",
  needsCheckBanner = "Sebagian data perlu dicek di situs Apple",
  maxIosPrefix = "iOS maks:",
  modelCodePrefix = "Model:",
  compareTitle = "Bandingkan Dua Model",
  compareSubtitle = "Baris berbeda ditandai warna agar perubahan cepat terlihat.",
  model1Label = "Model 1",
  model2Label = "Model 2",
  compareNote = "Catatan: Cocokkan spesifikasi bertanda \"perlu dicek\" dengan halaman resmi Apple.",
  historyTitle = "Riwayat Pengecekan",
  historyCountFmt = { n -> "$n unit tersimpan lokal (offline)" },
  historyEmptyTitle = "Belum ada riwayat",
  historyEmptyBody = "Periksa unit di tab Cek, buka Hasil & Skor, lalu ketuk \"Simpan Riwayat\" untuk menyimpan dan mengekspor PDF kapan saja.",
  startCheckBtn = "Mulai Cek Unit",
  deleteHistoryTitle = "Hapus riwayat?",
  deleteHistoryBody = "Data pemeriksaan unit ini akan dihapus dari penyimpanan lokal perangkat.",
  loadToChecklist = "Muat ke Checklist",
  issuesFoundFmt = { n -> "Masalah Ditemukan ($n)" },
  scoreLabel = "Skor",
  settingsTitle = "Pengaturan",
  settingsSubtitle = "Bahasa, tema, backup/restore, privasi PDF, dan info pembuat",
  languageSectionTitle = "Bahasa / Language",
  languageSectionDesc = "Pilih bahasa tampilan aplikasi dan laporan PDF.",
  themeSectionTitle = "Tema Aplikasi",
  themeSectionDesc = "Pilihan tema disimpan otomatis menggunakan DataStore.",
  privacySectionTitle = "Privasi Laporan PDF",
  backupSectionTitle = "Backup & Restore Data",
  backupSectionDesc = "Cadangkan seluruh riwayat pengecekan & pengaturan ke file JSON lokal, atau pulihkan dari backup.",
  backupNowBtn = "Backup JSON",
  restoreBackupBtn = "Restore JSON",
  restoreDialogTitle = "Pulihkan dari Backup?",
  restoreDialogBodyFmt = { n -> "Ditemukan $n data riwayat di file backup. Pilih cara memulihkan:" },
  restoreMergeBtn = "Gabungkan",
  restoreReplaceBtn = "Ganti Semua",
  aboutSectionTitle = "Tentang Aplikasi",
  creatorLabel = "Pembuat: ramapmks",
  githubProfileBtn = "Profil GitHub @ramapmks",
  githubRepoBtn = "Repository GitHub",
  aboutOfflineStatsFmt = { specs, hist -> "Data offline: $specs model iPhone • $hist riwayat tersimpan lokal." },
  aboutDisclaimer = "Penting: Aplikasi Android tidak membaca data internal iPhone secara otomatis. Pengguna memeriksa langsung di iPhone lalu mengisi hasilnya secara manual.",
  aboutVerifyHint = "Cocokkan spesifikasi bertanda \"perlu dicek\" dengan halaman spesifikasi resmi Apple sebelum mengambil keputusan atau membagikan data.",
  pickModelTitle = "Pilih Model iPhone",
  pickModelSearch = "Cari model / tahun / Axxxx...",
)

val EnglishStrings = AppStrings(
  lang = AppLanguage.ENGLISH,
  tabCheck = "Check",
  tabData = "Specs",
  tabCompare = "Compare",
  tabHistory = "History",
  tabSettings = "Settings",
  cancel = "Cancel",
  close = "Close",
  delete = "Delete",
  reset = "Reset",
  change = "Change",
  safe = "Safe",
  issue = "Issue",
  issueShort = "Issue",
  unchecked = "Unchecked",
  uncheckedShort = "Pending",
  mandatoryBadge = "REQUIRED",
  completeBadge = "Complete",
  differentBadge = "Different",
  needsCheckBadge = "Verify",
  checkedSuffix = "checked",
  issuesCountSuffix = "issue(s)",
  howToCheckPrefix = "How to check:",
  addNote = "Add note",
  itemNoteLabel = "Item note",
  itemNotePlaceholder = "e.g. small scuff on top right corner",
  appTitle = "Cek iPhone",
  mandatoryLabel = "Required",
  offlineBanner = "100% offline. Android apps cannot read iPhone internals automatically — inspect the iPhone directly and record results here.",
  selectedModelLabel = "Selected Model",
  pickModelPlaceholder = "Select an iPhone model...",
  hiddenItemsFmt = { n -> "$n irrelevant item(s) hidden" },
  unitFormTitle = "Unit, Seller & Battery Details",
  activeCategoriesFmt = { n -> "$n active categories" },
  expandAll = "Expand all",
  collapseAll = "Collapse all",
  viewResultCta = "View Result & Export PDF",
  resetDialogTitle = "Reset checklist?",
  resetDialogBody = "All check selections, item notes, and current unit details will be cleared.",
  unitLabelField = "Unit Label (optional)",
  storageLabel = "Storage Capacity",
  colorLabel = "Color",
  priceLabel = "Price",
  sellerLabel = "Seller Name (for PDF report)",
  bhLabel = "BH (%)",
  cyclesLabel = "Cycles (15+)",
  imeiLabel = "IMEI",
  serialLabel = "Serial Number",
  generalNotesLabel = "General Notes (M/F/N code, region, box)",
  maskedHint = "Masked in PDF",
  resultTitle = "Inspection Result & Score",
  saveHistory = "Save History",
  newUnit = "New Unit",
  pdfSectionTitle = "PDF Report (A4)",
  maskSensitiveTitle = "Mask IMEI & Serial Number",
  maskSensitiveSubtitle = "Only last 4 characters visible",
  savePdf = "Save PDF",
  printLabel = "Print",
  shareLabel = "Share",
  securityGateTitle = "Mandatory Security",
  allItemsIssuesFirstTitle = "All Items (Issues First)",
  notePrefix = "Note:",
  specsTitle = "iPhone Specs",
  specsSubtitleFmt = { shown, total -> "$shown/$total models (iPhone 2007 – Duo, offline JSON)" },
  specsSearchPlaceholder = "Search model, chip, Axxxx code, color...",
  allYears = "All Years",
  specsDisclaimer = "Uncertain specs are marked \"Verify\". Always double-check on Apple's official spec pages before buying.",
  specsEmpty = "No models match your search or year filter.",
  compareShort = "Compare",
  compareThisModel = "Compare This Model",
  keyFeaturesTitle = "Key Features",
  buyingTipTitle = "Used Buying Tips",
  needsCheckBanner = "Some details need verification on Apple's site",
  maxIosPrefix = "Max iOS:",
  modelCodePrefix = "Model:",
  compareTitle = "Compare Two Models",
  compareSubtitle = "Differing rows are highlighted for quick scanning.",
  model1Label = "Model 1",
  model2Label = "Model 2",
  compareNote = "Note: Verify specs marked \"Verify\" against Apple's official pages.",
  historyTitle = "Inspection History",
  historyCountFmt = { n -> "$n unit(s) saved locally (offline)" },
  historyEmptyTitle = "No history yet",
  historyEmptyBody = "Inspect a unit in Check, open Result & Score, and tap \"Save History\" to store and export PDF anytime.",
  startCheckBtn = "Start Inspection",
  deleteHistoryTitle = "Delete history?",
  deleteHistoryBody = "This inspection record will be permanently removed from local storage.",
  loadToChecklist = "Load to Checklist",
  issuesFoundFmt = { n -> "Issues Found ($n)" },
  scoreLabel = "Score",
  settingsTitle = "Settings",
  settingsSubtitle = "Language, theme, backup/restore, PDF privacy & about",
  languageSectionTitle = "Language / Bahasa",
  languageSectionDesc = "Choose the app display and PDF report language.",
  themeSectionTitle = "App Theme",
  themeSectionDesc = "Saved automatically with DataStore.",
  privacySectionTitle = "PDF Report Privacy",
  backupSectionTitle = "Backup & Restore Data",
  backupSectionDesc = "Export all inspection history & settings to a local JSON file, or restore from a backup.",
  backupNowBtn = "Backup JSON",
  restoreBackupBtn = "Restore JSON",
  restoreDialogTitle = "Restore from Backup?",
  restoreDialogBodyFmt = { n -> "Found $n history record(s) in the backup file. Choose how to restore:" },
  restoreMergeBtn = "Merge",
  restoreReplaceBtn = "Replace All",
  aboutSectionTitle = "About App",
  creatorLabel = "Creator: ramapmks",
  githubProfileBtn = "GitHub Profile @ramapmks",
  githubRepoBtn = "GitHub Repository",
  aboutOfflineStatsFmt = { specs, hist -> "Offline data: $specs iPhone models • $hist local history records." },
  aboutDisclaimer = "Note: Android apps cannot read iPhone internals automatically. Users inspect the iPhone directly and record findings manually.",
  aboutVerifyHint = "Verify specs marked \"perlu dicek / Verify\" against Apple's official pages before buying or sharing.",
  pickModelTitle = "Select iPhone Model",
  pickModelSearch = "Search model / year / Axxxx...",
)

fun stringsFor(lang: AppLanguage): AppStrings = when (lang) {
  AppLanguage.INDONESIAN -> IndonesianStrings
  AppLanguage.ENGLISH -> EnglishStrings
}

val LocalAppStrings = staticCompositionLocalOf { IndonesianStrings }

object AppThemeStrings {
  val current: AppStrings
    @Composable get() = LocalAppStrings.current
}
