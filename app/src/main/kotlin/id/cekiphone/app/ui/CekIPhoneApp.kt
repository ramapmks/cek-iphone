package id.cekiphone.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhoneIphone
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
import androidx.lifecycle.viewmodel.compose.viewModel
import id.cekiphone.app.AppViewModel
import id.cekiphone.app.ui.checklist.ChecklistScreen
import id.cekiphone.app.ui.compare.CompareScreen
import id.cekiphone.app.ui.history.HistoryScreen
import id.cekiphone.app.ui.result.ResultScreen
import id.cekiphone.app.ui.specs.SpecsScreen

enum class AppTab(
  val label: String,
  val icon: ImageVector,
) {
  CHECKLIST("Cek", Icons.Rounded.Checklist),
  RESULT("Hasil", Icons.Rounded.Assessment),
  SPECS("Seri", Icons.Rounded.PhoneIphone),
  COMPARE("Banding", Icons.Rounded.CompareArrows),
  HISTORY("Riwayat", Icons.Rounded.History),
}

@Composable
fun CekIPhoneApp(
  viewModel: AppViewModel = viewModel(),
) {
  var currentTab by rememberSaveable { mutableStateOf(AppTab.CHECKLIST) }
  val snackbarHostState = remember { SnackbarHostState() }

  val unitInfo by viewModel.unitInfo.collectAsStateWithLifecycle()
  val statuses by viewModel.statuses.collectAsStateWithLifecycle()
  val filter by viewModel.filter.collectAsStateWithLifecycle()
  val expandedCategories by viewModel.expandedCategories.collectAsStateWithLifecycle()
  val showOfflineBanner by viewModel.showOfflineBanner.collectAsStateWithLifecycle()
  val scoreResult by viewModel.scoreResult.collectAsStateWithLifecycle()
  val history by viewModel.history.collectAsStateWithLifecycle()
  val compareLeftId by viewModel.compareLeftId.collectAsStateWithLifecycle()
  val compareRightId by viewModel.compareRightId.collectAsStateWithLifecycle()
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
            onClick = { currentTab = tab },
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
        AppTab.CHECKLIST -> ChecklistScreen(
          unitInfo = unitInfo,
          statuses = statuses,
          filter = filter,
          expandedCategories = expandedCategories,
          showOfflineBanner = showOfflineBanner,
          scoreResult = scoreResult,
          specs = viewModel.specs,
          onDismissBanner = viewModel::dismissOfflineBanner,
          onStatusChange = viewModel::setItemStatus,
          onFilterChange = viewModel::setFilter,
          onToggleCategory = viewModel::toggleCategory,
          onExpandAll = viewModel::expandAllCategories,
          onCollapseAll = viewModel::collapseAllCategories,
          onUpdateUnitName = viewModel::updateUnitName,
          onUpdateStorage = viewModel::updateStorage,
          onUpdateOfferPrice = viewModel::updateOfferPrice,
          onUpdateNotes = viewModel::updateNotes,
          onReset = viewModel::resetChecklist,
          onOpenResult = { currentTab = AppTab.RESULT },
        )

        AppTab.RESULT -> ResultScreen(
          unitInfo = unitInfo,
          statuses = statuses,
          scoreResult = scoreResult,
          onSaveToHistory = viewModel::saveCurrentInspection,
          onReset = {
            viewModel.resetChecklist()
            currentTab = AppTab.CHECKLIST
          },
          onGoToChecklist = { currentTab = AppTab.CHECKLIST },
        )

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
          onLoadRecord = { record ->
            viewModel.loadInspection(record)
            currentTab = AppTab.CHECKLIST
          },
          onDeleteRecord = viewModel::deleteInspection,
          onGoToChecklist = { currentTab = AppTab.CHECKLIST },
        )
      }
    }
  }
}
