package id.cekiphone.app.data

import kotlinx.serialization.Serializable

@Serializable
enum class CheckStatus(val label: String) {
  SAFE("Aman"),
  ISSUE("Bermasalah"),
  UNCHECKED("Belum dicek"),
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
)

enum class VerdictType(
  val title: String,
  val summary: String,
) {
  BUY(
    title = "Layak Beli",
    summary = "Semua item keamanan wajib dan pemeriksaan fisik/fungsi dinyatakan aman.",
  ),
  NEGOTIATE(
    title = "Nego",
    summary = "Semua item keamanan wajib aman, namun ada beberapa catatan minus untuk bahan negosiasi harga.",
  ),
  DONT_BUY(
    title = "Jangan Beli",
    summary = "Ditemukan masalah kritis pada keamanan wajib atau terlalu banyak kerusakan pada unit.",
  ),
  INCOMPLETE(
    title = "Wajib Belum Lengkap",
    summary = "Jangan putuskan membeli sebelum seluruh item pemeriksaan (terutama Keamanan Wajib) selesai dicek.",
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
  val ram: String,
  val display: String,
  val displayType: String,
  val camera: String,
  val video: String,
  val port: String,
  val biometric: String,
  val charging: String,
  val network: String,
  val storageOptions: String,
  val keyFeatures: List<String>,
  val buyingTip: String,
)

@Serializable
data class InspectionRecord(
  val id: String,
  val timestampMillis: Long,
  val unitName: String,
  val storage: String,
  val offerPrice: String,
  val notes: String,
  val score: Int,
  val verdictName: String,
  val statuses: Map<String, CheckStatus>,
)
