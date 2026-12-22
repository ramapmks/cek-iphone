package id.cekiphone.app.data

import android.content.Context
import kotlinx.serialization.json.Json

class IPhoneSpecsRepository(private val context: Context) {
  private val json = Json { ignoreUnknownKeys = true }

  @Volatile
  private var cached: List<IPhoneSpec>? = null

  fun loadSpecs(): List<IPhoneSpec> {
    cached?.let { return it }
    val raw = context.assets.open("iphone_specs.json").bufferedReader().use { it.readText() }
    return json.decodeFromString<List<IPhoneSpec>>(raw).also { cached = it }
  }
}
