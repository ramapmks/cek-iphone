package id.cekiphone.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.cekiphone.app.data.AppLanguage
import id.cekiphone.app.data.BackupManager
import id.cekiphone.app.data.BackupPayload
import id.cekiphone.app.data.CheckCategory
import id.cekiphone.app.data.CheckStatus
import id.cekiphone.app.data.ChecklistCatalog
import id.cekiphone.app.data.HistoryRepository
import id.cekiphone.app.data.IPhoneSpec
import id.cekiphone.app.data.IPhoneSpecsRepository
import id.cekiphone.app.data.InspectionRecord
import id.cekiphone.app.data.ScoreCalculator
import id.cekiphone.app.data.ScoreResult
import id.cekiphone.app.data.SettingsRepository
import id.cekiphone.app.data.ThemeMode
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ChecklistFilter(val label: String) {
  ALL("Semua"),
  UNCHECKED("Belum Dicek"),
  ISSUE("Bermasalah"),
  SAFE("Aman"),
}

data class ActiveUnitInfo(
  val modelId: String = "",
  val unitName: String = "",
  val storage: String = "128 GB",
  val color: String = "",
  val offerPrice: String = "",
  val sellerName: String = "",
  val imei: String = "",
  val serialNumber: String = "",
  val batteryHealth: String = "",
  val batteryCycles: String = "",
  val notes: String = "",
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
  private val specsRepo = IPhoneSpecsRepository(application)
  private val historyRepo = HistoryRepository(application)
  private val settingsRepo = SettingsRepository(application)

  val specs: List<IPhoneSpec> = specsRepo.loadSpecs()
  private val specsById: Map<String, IPhoneSpec> = specs.associateBy { it.id }

  val themeMode: StateFlow<ThemeMode> = settingsRepo.themeMode.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = ThemeMode.LIGHT,
  )

  val maskSensitiveByDefault: StateFlow<Boolean> = settingsRepo.maskSensitiveByDefault.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = true,
  )

  val appLanguage: StateFlow<AppLanguage> = settingsRepo.appLanguage.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = AppLanguage.INDONESIAN,
  )

  private val defaultModel = specs.firstOrNull { it.id == "iphone-13" } ?: specs.lastOrNull()

  private val _unitInfo = MutableStateFlow(
    ActiveUnitInfo(
      modelId = defaultModel?.id.orEmpty(),
      unitName = defaultModel?.name.orEmpty(),
    ),
  )
  val unitInfo: StateFlow<ActiveUnitInfo> = _unitInfo.asStateFlow()

  private val _selectedModel = MutableStateFlow<IPhoneSpec?>(defaultModel)
  val selectedModel: StateFlow<IPhoneSpec?> = _selectedModel.asStateFlow()

  private val _statuses = MutableStateFlow<Map<String, CheckStatus>>(
    ChecklistCatalog.items.associate { it.id to CheckStatus.UNCHECKED },
  )
  val statuses: StateFlow<Map<String, CheckStatus>> = _statuses.asStateFlow()

  private val _itemNotes = MutableStateFlow<Map<String, String>>(emptyMap())
  val itemNotes: StateFlow<Map<String, String>> = _itemNotes.asStateFlow()

  private val _filter = MutableStateFlow(ChecklistFilter.ALL)
  val filter: StateFlow<ChecklistFilter> = _filter.asStateFlow()

  private val _expandedCategories = MutableStateFlow<Set<CheckCategory>>(
    setOf(CheckCategory.SECURITY, CheckCategory.UNIT_DATA),
  )
  val expandedCategories: StateFlow<Set<CheckCategory>> = _expandedCategories.asStateFlow()

  private val _showOfflineBanner = MutableStateFlow(true)
  val showOfflineBanner: StateFlow<Boolean> = _showOfflineBanner.asStateFlow()

  val scoreResult: StateFlow<ScoreResult> = combine(_statuses, _selectedModel) { statuses, model ->
    ScoreCalculator.evaluate(statuses, model = model)
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = ScoreCalculator.evaluate(_statuses.value, model = _selectedModel.value),
  )

  private val _history = MutableStateFlow<List<InspectionRecord>>(emptyList())
  val history: StateFlow<List<InspectionRecord>> = _history.asStateFlow()

  private val _compareLeftId = MutableStateFlow(
    specs.firstOrNull { it.id == "iphone-15" }?.id ?: specs.firstOrNull()?.id.orEmpty(),
  )
  val compareLeftId: StateFlow<String> = _compareLeftId.asStateFlow()

  private val _compareRightId = MutableStateFlow(
    specs.firstOrNull { it.id == "iphone-17" }?.id ?: specs.getOrNull(1)?.id ?: specs.firstOrNull()?.id.orEmpty(),
  )
  val compareRightId: StateFlow<String> = _compareRightId.asStateFlow()

  private val _message = MutableStateFlow<String?>(null)
  val message: StateFlow<String?> = _message.asStateFlow()

  init {
    viewModelScope.launch {
      _history.value = historyRepo.loadAll()
    }
  }

  fun findModelById(id: String): IPhoneSpec? = specsById[id]

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { settingsRepo.setThemeMode(mode) }
  }

  fun cycleThemeMode() {
    val next = when (themeMode.value) {
      ThemeMode.LIGHT -> ThemeMode.DARK
      ThemeMode.DARK -> ThemeMode.SYSTEM
      ThemeMode.SYSTEM -> ThemeMode.LIGHT
    }
    setThemeMode(next)
    _message.value = "Tema: ${next.label}"
  }

  fun setMaskSensitiveByDefault(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setMaskSensitiveByDefault(enabled) }
  }

  fun setAppLanguage(language: AppLanguage) {
    viewModelScope.launch { settingsRepo.setAppLanguage(language) }
    _message.value = if (language == AppLanguage.ENGLISH) "Language: English" else "Bahasa: Indonesia"
  }

  fun exportBackupJson(): String = BackupManager.encodeBackup(
    history = _history.value,
    themeMode = themeMode.value,
    maskSensitiveByDefault = maskSensitiveByDefault.value,
    language = appLanguage.value,
  )

  fun restoreFromBackup(payload: BackupPayload, replaceAll: Boolean) {
    val updated = if (replaceAll) {
      payload.history.sortedByDescending { it.timestampMillis }
    } else {
      BackupManager.mergeHistory(_history.value, payload.history)
    }
    _history.value = updated
    viewModelScope.launch {
      historyRepo.saveAll(updated)
      settingsRepo.setThemeMode(payload.themeMode)
      settingsRepo.setMaskSensitiveByDefault(payload.maskSensitiveByDefault)
      settingsRepo.setAppLanguage(payload.language)
    }
    _message.value = if (appLanguage.value == AppLanguage.ENGLISH) {
      "Restored ${payload.history.size} record(s) from backup."
    } else {
      "Berhasil memulihkan ${payload.history.size} riwayat dari backup."
    }
  }

  fun selectModel(spec: IPhoneSpec) {
    _selectedModel.value = spec
    _unitInfo.update { current ->
      val updatedCycles = if (spec.hasCycleCount) current.batteryCycles else ""
      current.copy(
        modelId = spec.id,
        unitName = spec.name,
        batteryCycles = updatedCycles,
      )
    }
    _message.value = "Model dipilih: ${spec.name} (item tidak relevan disembunyikan)"
  }

  fun dismissOfflineBanner() {
    _showOfflineBanner.value = false
  }

  fun setItemStatus(itemId: String, status: CheckStatus) {
    _statuses.update { current ->
      current.toMutableMap().apply { put(itemId, status) }
    }
  }

  fun setItemNote(itemId: String, note: String) {
    _itemNotes.update { current ->
      current.toMutableMap().apply {
        if (note.isEmpty()) remove(itemId) else put(itemId, note)
      }
    }
  }

  fun setFilter(filter: ChecklistFilter) {
    _filter.value = filter
  }

  fun toggleCategory(category: CheckCategory) {
    _expandedCategories.update { current ->
      if (category in current) current - category else current + category
    }
  }

  fun expandAllCategories() {
    _expandedCategories.value = CheckCategory.entries.toSet()
  }

  fun collapseAllCategories() {
    _expandedCategories.value = emptySet()
  }

  fun updateUnitInfo(transform: (ActiveUnitInfo) -> ActiveUnitInfo) {
    _unitInfo.update(transform)
  }

  fun resetChecklist() {
    val model = _selectedModel.value
    _statuses.value = ChecklistCatalog.items.associate { it.id to CheckStatus.UNCHECKED }
    _itemNotes.value = emptyMap()
    _unitInfo.value = ActiveUnitInfo(
      modelId = model?.id.orEmpty(),
      unitName = model?.name.orEmpty(),
    )
    _filter.value = ChecklistFilter.ALL
    _expandedCategories.value = setOf(CheckCategory.SECURITY, CheckCategory.UNIT_DATA)
    _message.value = "Checklist direset untuk unit baru."
  }

  fun buildActiveRecord(): InspectionRecord {
    val model = _selectedModel.value
    val result = ScoreCalculator.evaluate(_statuses.value, model = model)
    val info = _unitInfo.value
    val name = info.unitName.trim().ifBlank { model?.name ?: "iPhone Bekas #${_history.value.size + 1}" }
    return InspectionRecord(
      id = UUID.randomUUID().toString(),
      timestampMillis = System.currentTimeMillis(),
      modelId = model?.id ?: info.modelId,
      unitName = name,
      storage = info.storage.trim().ifBlank { "-" },
      color = info.color.trim(),
      offerPrice = info.offerPrice.trim(),
      sellerName = info.sellerName.trim(),
      imei = info.imei.trim(),
      serialNumber = info.serialNumber.trim(),
      batteryHealth = info.batteryHealth.trim(),
      batteryCycles = info.batteryCycles.trim(),
      notes = info.notes.trim(),
      score = result.score,
      verdictName = result.verdict.name,
      statuses = _statuses.value.toMap(),
      itemNotes = _itemNotes.value.toMap(),
    )
  }

  fun saveCurrentInspection() {
    val record = buildActiveRecord()
    val result = ScoreCalculator.evaluate(record.statuses, model = _selectedModel.value)
    val updated = listOf(record) + _history.value
    _history.value = updated
    viewModelScope.launch {
      historyRepo.saveAll(updated)
    }
    _message.value = "Disimpan ke Riwayat: ${record.unitName} (${result.verdict.title})"
  }

  fun loadInspection(record: InspectionRecord) {
    val merged = ChecklistCatalog.items.associate { item ->
      item.id to (record.statuses[item.id] ?: CheckStatus.UNCHECKED)
    }
    val model = specsById[record.modelId]
    if (model != null) {
      _selectedModel.value = model
    }
    _statuses.value = merged
    _itemNotes.value = record.itemNotes
    _unitInfo.value = ActiveUnitInfo(
      modelId = record.modelId,
      unitName = record.unitName,
      storage = record.storage,
      color = record.color,
      offerPrice = record.offerPrice,
      sellerName = record.sellerName,
      imei = record.imei,
      serialNumber = record.serialNumber,
      batteryHealth = record.batteryHealth,
      batteryCycles = record.batteryCycles,
      notes = record.notes,
    )
    _expandedCategories.value = setOf(CheckCategory.SECURITY, CheckCategory.UNIT_DATA)
    _message.value = "Hasil \"${record.unitName}\" dimuat ke Checklist."
  }

  fun deleteInspection(id: String) {
    val updated = _history.value.filterNot { it.id == id }
    _history.value = updated
    viewModelScope.launch {
      historyRepo.saveAll(updated)
    }
    _message.value = "Riwayat dihapus."
  }

  fun selectCompareLeft(id: String) {
    _compareLeftId.value = id
  }

  fun selectCompareRight(id: String) {
    _compareRightId.value = id
  }

  fun swapCompare() {
    val left = _compareLeftId.value
    _compareLeftId.value = _compareRightId.value
    _compareRightId.value = left
  }

  fun sendToCompare(specId: String) {
    if (_compareLeftId.value == specId) return
    _compareRightId.value = specId
    _message.value = "Ditambahkan ke tab Banding."
  }

  fun showMessage(text: String) {
    _message.value = text
  }

  fun clearMessage() {
    _message.value = null
  }
}
