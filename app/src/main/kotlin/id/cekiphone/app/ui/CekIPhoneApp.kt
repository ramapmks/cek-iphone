package id.cekiphone.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.cekiphone.app.AppViewModel
import id.cekiphone.app.ui.checklist.ChecklistScreen
import id.cekiphone.app.ui.compare.CompareScreen
import id.cekiphone.app.ui.history.HistoryScreen
import id.cekiphone.app.ui.result.ResultScreen
import id.cekiphone.app.ui.settings.SettingsScreen
import id.cekiphone.app.ui.specs.SpecsScreen

enum class AppTab(
  val label: String,
  val icon: ImageVector,
) {
  CHECKLIST("Cek", Icons.Rounded.Checklist),
  SPECS("Data", Icons.Rounded.PhoneIphone),
  COMPARE("Banding", Icons.AutoMirrored.Rounded.CompareArrows),
  HISTORY("Riwayat", Icons.Rounded.History),
  SETTINGS("Setelan", Icons.Rounded.Settings),
}

@Composable
fun CekIPhoneApp(
  viewModel: AppViewModel,
) {
  var currentTab by rememberSaveable { mutableStateOf(AppTab.CHECKLIST) }
  var showResultView by rememberSaveable { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }

  val selectedModel by viewModel.selectedModel.collectAsStateWithLifecycle()
  val unitInfo by viewModel.unitInfo.collectAsStateWithLifecycle()
  val statuses by viewModel.statuses.collectAsStateWithLifecycle()
  val itemNotes by viewModel.itemNotes.collectAsStateWithLifecycle()
  val filter by viewModel.filter.collectAsStateWithLifecycle()
  val expandedCategories by viewModel.expandedCategories.collectAsStateWithLifecycle()
  val showOfflineBanner by viewModel.showOfflineBanner.collectAsStateWithLifecycle()
  val scoreResult by viewModel.scoreResult.collectAsStateWithLifecycle()
  val history by viewModel.history.collectAsStateWithLifecycle()
  val compareLeftId by viewModel.compareLeftId.collectAsStateWithLifecycle()
  val compareRightId by viewModel.compareRightId.collectAsStateWithLifecycle()
  val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
  val maskSensitiveDefault by viewModel.maskSensitiveByDefault.collectAsStateWithLifecycle()
  val message by viewModel.message.collectAsStateWithLifecycle()

  LaunchedEffect(message) {
    val msg = message ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.clearMessage()
  }

  Scaffold(
    snackbarHost = { SnackbarHost(snackbarHostState) },
    bottomBar = {
      NavigationBar {
        AppTab.entries.forEach { tab ->
          NavigationBarItem(
            selected = currentTab == tab,
            onClick = {
              currentTab = tab
              if (tab != AppTab.CHECKLIST) showResultView = false
            },
            icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
            label = { Text(tab.label, maxLines = 1) },
          )
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      when (currentTab) {
        AppTab.CHECKLIST -> {
          if (showResultView) {
            ResultScreen(
              selectedModel = selectedModel,
              unitInfo = unitInfo,
              statuses = statuses,
              itemNotes = itemNotes,
              scoreResult = scoreResult,
              maskSensitiveDefault = maskSensitiveDefault,
              buildRecord = viewModel::buildActiveRecord,
              onSaveToHistory = viewModel::saveCurrentInspection,
              onReset = {
                viewModel.resetChecklist()
                showResultView = false
              },
              onBack = { showResultView = false },
              onMessage = viewModel::showMessage,
            )
          } else {
            ChecklistScreen(
              selectedModel = selectedModel,
              unitInfo = unitInfo,
              statuses = statuses,
              itemNotes = itemNotes,
              filter = filter,
              expandedCategories = expandedCategories,
              showOfflineBanner = showOfflineBanner,
              scoreResult = scoreResult,
              specs = viewModel.specs,
              themeMode = themeMode,
              onCycleTheme = viewModel::cycleThemeMode,
              onSelectModel = viewModel::selectModel,
              onDismissBanner = viewModel::dismissOfflineBanner,
              onStatusChange = viewModel::setItemStatus,
              onItemNoteChange = viewModel::setItemNote,
              onFilterChange = viewModel::setFilter,
              onToggleCategory = viewModel::toggleCategory,
              onExpandAll = viewModel::expandAllCategories,
              onCollapseAll = viewModel::collapseAllCategories,
              onUpdateUnitInfo = viewModel::updateUnitInfo,
              onReset = viewModel::resetChecklist,
              onOpenResult = { showResultView = true },
            )
          }
        }

        AppTab.SPECS -> SpecsScreen(
          specs = viewModel.specs,
          onSendToCompare = { specId ->
            viewModel.sendToCompare(specId)
            currentTab = AppTab.COMPARE
          },
        )

        AppTab.COMPARE -> CompareScreen(
          specs = viewModel.specs,
          leftId = compareLeftId,
          rightId = compareRightId,
          onSelectLeft = viewModel::selectCompareLeft,
          onSelectRight = viewModel::selectCompareRight,
          onSwap = viewModel::swapCompare,
        )

        AppTab.HISTORY -> HistoryScreen(
          records = history,
          maskSensitiveDefault = maskSensitiveDefault,
          findModel = viewModel::findModelById,
          onLoadRecord = { record ->
            viewModel.loadInspection(record)
            showResultView = false
            currentTab = AppTab.CHECKLIST
          },
          onDeleteRecord = viewModel::deleteInspection,
          onGoToChecklist = {
            showResultView = false
            currentTab = AppTab.CHECKLIST
          },
          onMessage = viewModel::showMessage,
        )

        AppTab.SETTINGS -> SettingsScreen(
          themeMode = themeMode,
          maskSensitiveByDefault = maskSensitiveDefault,
          specsCount = viewModel.specs.size,
          historyCount = history.size,
          onSelectTheme = viewModel::setThemeMode,
          onToggleMaskSensitive = viewModel::setMaskSensitiveByDefault,
        )
      }
    }
  }
}
