package id.cekiphone.app.data

import kotlinx.serialization.Serializable

@Serializable
enum class AppLanguage(val code: String, val label: String) {
  INDONESIAN("id", "Bahasa Indonesia"),
  ENGLISH("en", "English"),
}

@Serializable
enum class ThemeMode(val label: String, val description: String) {
  LIGHT("Terang", "Tampilan terang (default)"),
  DARK("Gelap", "Nyaman di ruangan redup"),
  SYSTEM("Ikuti Sistem", "Menyesuaikan pengaturan HP"),
}

@Serializable
enum class CheckStatus(val label: String) {
  SAFE("Aman"),
  ISSUE("Bermasalah"),
  UNCHECKED("Belum Dicek"),
}

@Serializable
enum class CheckCategory(
  val title: String,
  val subtitle: String,
  val isMandatoryCategory: Boolean = false,
) {
  SECURITY(
    title = "Keamanan (Wajib)",
    subtitle = "Gagal satu = Jangan Beli",
    isMandatoryCategory = true,
  ),
  UNIT_DATA(
    title = "Data Unit",
    subtitle = "Pengaturan > Umum > Mengenai",
  ),
  BATTERY(
    title = "Baterai",
    subtitle = "Kesehatan, siklus & daya tahan",
  ),
  DISPLAY(
    title = "Layar",
    subtitle = "Panel, sentuhan & biometrik",
  ),
  CAMERA(
    title = "Kamera",
    subtitle = "Lensa, flash & video",
  ),
  AUDIO(
    title = "Audio",
    subtitle = "Speaker, mikrofon & getar",
  ),
  BUTTONS_PORTS(
    title = "Tombol & Port",
    subtitle = "Tombol fisik & pengisian daya",
  ),
  CONNECTIVITY(
    title = "Konektivitas",
    subtitle = "WiFi, Bluetooth, GPS & NFC",
  ),
  PHYSICAL(
    title = "Fisik",
    subtitle = "Bodi, baut & tanda kena air",
  ),
}

data class CheckItem(
  val id: String,
  val category: CheckCategory,
  val title: String,
  val howToCheck: String,
  val tip: String? = null,
  val isMandatory: Boolean = false,
  val isApplicable: (IPhoneSpec?) -> Boolean = { true },
  val dynamicTitle: ((IPhoneSpec?) -> String)? = null,
  val dynamicHowToCheck: ((IPhoneSpec?) -> String)? = null,
) {
  fun resolvedTitle(model: IPhoneSpec?): String = dynamicTitle?.invoke(model) ?: title
  fun resolvedHowToCheck(model: IPhoneSpec?): String = dynamicHowToCheck?.invoke(model) ?: howToCheck
}

enum class VerdictType(
  val title: String,
  val summary: String,
) {
  BUY(
    title = "Layak Beli",
    summary = "Semua item keamanan wajib dan pemeriksaan yang berlaku dinyatakan aman.",
  ),
  NEGOTIATE(
    title = "Nego",
    summary = "Keamanan wajib aman, namun ada item lain yang bermasalah untuk bahan negosiasi harga.",
  ),
  DONT_BUY(
    title = "Jangan Beli",
    summary = "Ada item Keamanan (Wajib) yang bermasalah. Risiko tinggi terkunci atau bermasalah secara hukum/sinyal.",
  ),
  INCOMPLETE(
    title = "Belum Lengkap",
    summary = "Masih ada item pemeriksaan yang belum dicek. Lengkapi seluruh checklist sebelum memutuskan.",
  ),
}

data class ScoreResult(
  val score: Int,
  val verdict: VerdictType,
  val reason: String,
  val totalItems: Int,
  val safeCount: Int,
  val issueCount: Int,
  val uncheckedCount: Int,
  val mandatoryTotal: Int,
  val mandatorySafe: Int,
  val mandatoryIssues: Int,
  val mandatoryUnchecked: Int,
  val failedMandatoryTitles: List<String>,
  val uncheckedMandatoryTitles: List<String>,
  val issueTitles: List<String>,
)

@Serializable
data class IPhoneSpec(
  val id: String,
  val series: String,
  val name: String,
  val category: String,
  val year: Int,
  val chip: String,
  val ram: String = "-",
  val display: String,
  val displayType: String = "",
  val camera: String,
  val video: String = "-",
  val port: String,
  val biometric: String,
  val charging: String = "-",
  val network: String = "-",
  val storageOptions: String,
  val colors: String = "Perlu dicek",
  val maxIos: String = "Perlu dicek",
  val modelNumbers: String = "Perlu dicek",
  val keyFeatures: List<String>,
  val buyingTip: String,
  val hasWirelessCharging: Boolean = true,
  val hasNfc: Boolean = true,
  val hasTrueTone: Boolean = true,
  val hasCycleCount: Boolean = false,
  val hasPartsHistory: Boolean = true,
  val hasEsim: Boolean = true,
  val hasFlash: Boolean = true,
  val hasFrontCamera: Boolean = true,
  val needsVerification: Boolean = false,
  val legacyWarning: String? = null,
)

@Serializable
data class InspectionRecord(
  val id: String,
  val timestampMillis: Long,
  val modelId: String = "",
  val unitName: String,
  val storage: String,
  val color: String = "",
  val offerPrice: String,
  val sellerName: String = "",
  val imei: String = "",
  val serialNumber: String = "",
  val batteryHealth: String = "",
  val batteryCycles: String = "",
  val notes: String,
  val score: Int,
  val verdictName: String,
  val statuses: Map<String, CheckStatus>,
  val itemNotes: Map<String, String> = emptyMap(),
)
