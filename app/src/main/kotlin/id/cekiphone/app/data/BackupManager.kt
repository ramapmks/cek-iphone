package id.cekiphone.app.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(
  val schemaVersion: Int = 1,
  val appName: String = "Cek iPhone",
  val appVersion: String = "2.1",
  val exportedAtMillis: Long = System.currentTimeMillis(),
  val themeMode: ThemeMode = ThemeMode.LIGHT,
  val maskSensitiveByDefault: Boolean = true,
  val language: AppLanguage = AppLanguage.INDONESIAN,
  val history: List<InspectionRecord> = emptyList(),
)

object BackupManager {
  private val json = Json {
    ignoreUnknownKeys = true
    prettyPrint = true
    encodeDefaults = true
  }

  fun buildFileName(nowMillis: Long = System.currentTimeMillis()): String {
    val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date(nowMillis))
    return "cek-iphone-backup-$stamp.json"
  }

  fun encodeBackup(
    history: List<InspectionRecord>,
    themeMode: ThemeMode,
    maskSensitiveByDefault: Boolean,
    language: AppLanguage,
    nowMillis: Long = System.currentTimeMillis(),
  ): String = json.encodeToString(
    BackupPayload(
      exportedAtMillis = nowMillis,
      themeMode = themeMode,
      maskSensitiveByDefault = maskSensitiveByDefault,
      language = language,
      history = history,
    ),
  )

  fun decodeBackup(rawJson: String): Result<BackupPayload> = runCatching {
    val trimmed = rawJson.trim()
    require(trimmed.isNotEmpty()) { "Empty backup file" }
    val payload = json.decodeFromString<BackupPayload>(trimmed)
    require(payload.schemaVersion >= 1) { "Unsupported backup schema" }
    payload
  }

  fun mergeHistory(
    existing: List<InspectionRecord>,
    incoming: List<InspectionRecord>,
  ): List<InspectionRecord> {
    val byId = LinkedHashMap<String, InspectionRecord>()
    existing.forEach { byId[it.id] = it }
    incoming.forEach { byId[it.id] = it }
    return byId.values.sortedByDescending { it.timestampMillis }
  }
}
