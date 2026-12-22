package id.cekiphone.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.cekiphone.app.data.CheckCategory
import id.cekiphone.app.data.CheckStatus
import id.cekiphone.app.data.ChecklistCatalog
import id.cekiphone.app.data.HistoryRepository
import id.cekiphone.app.data.IPhoneSpec
import id.cekiphone.app.data.IPhoneSpecsRepository
import id.cekiphone.app.data.InspectionRecord
import id.cekiphone.app.data.ScoreCalculator
import id.cekiphone.app.data.ScoreResult
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ChecklistFilter(val label: String) {
  ALL("Semua"),
  UNCHECKED("Belum dicek"),
  ISSUE("Bermasalah"),
  SAFE("Aman"),
}

data class ActiveUnitInfo(
  val unitName: String = "",
  val storage: String = "128 GB",
  val offerPrice: String = "",
  val notes: String = "",
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
  private val specsRepo = IPhoneSpecsRepository(application)
  private val historyRepo = HistoryRepository(application)

  val specs: List<IPhoneSpec> = specsRepo.loadSpecs()

  private val _unitInfo = MutableStateFlow(ActiveUnitInfo())
  val unitInfo: StateFlow<ActiveUnitInfo> = _unitInfo.asStateFlow()

  private val _statuses = MutableStateFlow<Map<String, CheckStatus>>(
    ChecklistCatalog.items.associate { it.id to CheckStatus.UNCHECKED },
  )
  val statuses: StateFlow<Map<String, CheckStatus>> = _statuses.asStateFlow()

  private val _filter = MutableStateFlow(ChecklistFilter.ALL)
  val filter: StateFlow<ChecklistFilter> = _filter.asStateFlow()

  private val _expandedCategories = MutableStateFlow<Set<CheckCategory>>(
    setOf(CheckCategory.SECURITY, CheckCategory.UNIT_DATA),
  )
  val expandedCategories: StateFlow<Set<CheckCategory>> = _expandedCategories.asStateFlow()

  private val _showOfflineBanner = MutableStateFlow(true)
  val showOfflineBanner: StateFlow<Boolean> = _showOfflineBanner.asStateFlow()

  val scoreResult: StateFlow<ScoreResult> = _statuses
    .map { ScoreCalculator.evaluate(it) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = ScoreCalculator.evaluate(_statuses.value),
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

  fun dismissOfflineBanner() {
    _showOfflineBanner.value = false
  }

  fun setItemStatus(itemId: String, status: CheckStatus) {
    _statuses.update { current ->
      current.toMutableMap().apply { put(itemId, status) }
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

  fun updateUnitName(value: String) {
    _unitInfo.update { it.copy(unitName = value) }
  }

  fun updateStorage(value: String) {
    _unitInfo.update { it.copy(storage = value) }
  }

  fun updateOfferPrice(value: String) {
    _unitInfo.update { it.copy(offerPrice = value) }
  }

  fun updateNotes(value: String) {
    _unitInfo.update { it.copy(notes = value) }
  }

  fun resetChecklist() {
    _statuses.value = ChecklistCatalog.items.associate { it.id to CheckStatus.UNCHECKED }
    _unitInfo.value = ActiveUnitInfo()
    _filter.value = ChecklistFilter.ALL
    _expandedCategories.value = setOf(CheckCategory.SECURITY, CheckCategory.UNIT_DATA)
    _message.value = "Checklist direset untuk unit baru."
  }

  fun saveCurrentInspection() {
    val result = ScoreCalculator.evaluate(_statuses.value)
    val info = _unitInfo.value
    val name = info.unitName.trim().ifBlank { "iPhone Bekas #${_history.value.size + 1}" }
    val record = InspectionRecord(
      id = UUID.randomUUID().toString(),
      timestampMillis = System.currentTimeMillis(),
      unitName = name,
      storage = info.storage.trim().ifBlank { "-" },
      offerPrice = info.offerPrice.trim(),
      notes = info.notes.trim(),
      score = result.score,
      verdictName = result.verdict.name,
      statuses = _statuses.value.toMap(),
    )
    val updated = listOf(record) + _history.value
    _history.value = updated
    viewModelScope.launch {
      historyRepo.saveAll(updated)
    }
    _message.value = "Disimpan ke Riwayat: $name (${result.verdict.title})"
  }

  fun loadInspection(record: InspectionRecord) {
    val merged = ChecklistCatalog.items.associate { item ->
      item.id to (record.statuses[item.id] ?: CheckStatus.UNCHECKED)
    }
    _statuses.value = merged
    _unitInfo.value = ActiveUnitInfo(
      unitName = record.unitName,
      storage = record.storage,
      offerPrice = record.offerPrice,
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

  fun clearMessage() {
    _message.value = null
  }
}
