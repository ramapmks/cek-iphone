package id.cekiphone.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "cek_iphone_settings")

class SettingsRepository(private val context: Context) {
  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val MASK_SENSITIVE = booleanPreferencesKey("mask_sensitive_default")
    val APP_LANGUAGE = stringPreferencesKey("app_language")
  }

  // Default tema: Terang (LIGHT)
  val themeMode: Flow<ThemeMode> = context.settingsDataStore.data.map { prefs ->
    val raw = prefs[Keys.THEME_MODE]
    runCatching { if (raw != null) ThemeMode.valueOf(raw) else ThemeMode.LIGHT }
      .getOrDefault(ThemeMode.LIGHT)
  }

  // Default privasi: samarkan IMEI dan nomor seri (hanya 4 digit terakhir terlihat)
  val maskSensitiveByDefault: Flow<Boolean> = context.settingsDataStore.data.map { prefs ->
    prefs[Keys.MASK_SENSITIVE] ?: true
  }

  // Default bahasa: Bahasa Indonesia
  val appLanguage: Flow<AppLanguage> = context.settingsDataStore.data.map { prefs ->
    val raw = prefs[Keys.APP_LANGUAGE]
    runCatching { if (raw != null) AppLanguage.valueOf(raw) else AppLanguage.INDONESIAN }
      .getOrDefault(AppLanguage.INDONESIAN)
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.settingsDataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = mode.name
    }
  }

  suspend fun setMaskSensitiveByDefault(enabled: Boolean) {
    context.settingsDataStore.edit { prefs ->
      prefs[Keys.MASK_SENSITIVE] = enabled
    }
  }

  suspend fun setAppLanguage(language: AppLanguage) {
    context.settingsDataStore.edit { prefs ->
      prefs[Keys.APP_LANGUAGE] = language.name
    }
  }
}
