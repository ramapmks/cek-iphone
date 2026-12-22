package id.cekiphone.app.data

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class HistoryRepository(private val context: Context) {
  private val json = Json {
    ignoreUnknownKeys = true
    prettyPrint = false
  }

  private val historyFile: File
    get() = File(context.filesDir, "inspection_history.json")

  suspend fun loadAll(): List<InspectionRecord> = withContext(Dispatchers.IO) {
    try {
      val file = historyFile
      if (!file.exists()) return@withContext emptyList()
      val content = file.readText()
      if (content.isBlank()) return@withContext emptyList()
      json.decodeFromString<List<InspectionRecord>>(content)
        .sortedByDescending { it.timestampMillis }
    } catch (_: Exception) {
      emptyList()
    }
  }

  suspend fun saveAll(records: List<InspectionRecord>) = withContext(Dispatchers.IO) {
    val target = historyFile
    val tmp = File(context.filesDir, "inspection_history.json.tmp")
    tmp.writeText(json.encodeToString(records))
    if (!tmp.renameTo(target)) {
      tmp.copyTo(target, overwrite = true)
      tmp.delete()
    }
  }
}
