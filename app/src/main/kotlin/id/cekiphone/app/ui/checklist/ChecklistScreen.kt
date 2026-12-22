package id.cekiphone.app.ui.checklist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PermDeviceInformation
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.cekiphone.app.ActiveUnitInfo
import id.cekiphone.app.ChecklistFilter
import id.cekiphone.app.data.CheckCategory
import id.cekiphone.app.data.CheckItem
import id.cekiphone.app.data.CheckStatus
import id.cekiphone.app.data.ChecklistCatalog
import id.cekiphone.app.data.IPhoneSpec
import id.cekiphone.app.data.ScoreResult
import id.cekiphone.app.data.ThemeMode
import id.cekiphone.app.ui.components.ModelPickerDialog
import id.cekiphone.app.ui.components.PillTag
import id.cekiphone.app.ui.components.VerdictBadge
import id.cekiphone.app.ui.i18n.AppThemeStrings
import id.cekiphone.app.ui.theme.AppTheme

@Composable
fun ChecklistScreen(
  selectedModel: IPhoneSpec?,
  unitInfo: ActiveUnitInfo,
  statuses: Map<String, CheckStatus>,
  itemNotes: Map<String, String>,
  filter: ChecklistFilter,
  expandedCategories: Set<CheckCategory>,
  showOfflineBanner: Boolean,
  scoreResult: ScoreResult,
  specs: List<IPhoneSpec>,
  themeMode: ThemeMode,
  onCycleTheme: () -> Unit,
  onSelectModel: (IPhoneSpec) -> Unit,
  onDismissBanner: () -> Unit,
  onStatusChange: (String, CheckStatus) -> Unit,
  onItemNoteChange: (String, String) -> Unit,
  onFilterChange: (ChecklistFilter) -> Unit,
  onToggleCategory: (CheckCategory) -> Unit,
  onExpandAll: () -> Unit,
  onCollapseAll: () -> Unit,
  onUpdateUnitInfo: ((ActiveUnitInfo) -> ActiveUnitInfo) -> Unit,
  onReset: () -> Unit,
  onOpenResult: () -> Unit,
) {
  val s = AppThemeStrings.current
  var showResetDialog by remember { mutableStateOf(false) }
  var showUnitForm by remember { mutableStateOf(false) }
  var showModelPicker by remember { mutableStateOf(false) }

  val grouped = remember(selectedModel) { ChecklistCatalog.groupedForModel(selectedModel) }
  val allExpanded = grouped.isNotEmpty() && grouped.all { (cat, _) -> cat in expandedCategories }
  val hiddenCount = remember(selectedModel) {
    ChecklistCatalog.items.size - ChecklistCatalog.activeItemsFor(selectedModel).size
  }

  if (showModelPicker) {
    ModelPickerDialog(
      title = s.pickModelTitle,
      specs = specs,
      selectedId = selectedModel?.id,
      onSelect = {
        showModelPicker = false
        onSelectModel(it)
      },
      onDismiss = { showModelPicker = false },
    )
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text(s.resetDialogTitle) },
      text = { Text(s.resetDialogBody) },
      confirmButton = {
        TextButton(
          onClick = {
            showResetDialog = false
            onReset()
          },
        ) {
          Text(s.reset, color = AppTheme.semantic.danger)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) {
          Text(s.cancel)
        }
      },
    )
  }

  Column(modifier = Modifier.fillMaxSize()) {
    // Top Header
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 1.dp,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Cek iPhone",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${scoreResult.totalItems - scoreResult.uncheckedCount}/${scoreResult.totalItems} ${s.checkedSuffix} • ${s.mandatoryLabel} ${scoreResult.mandatorySafe}/${scoreResult.mandatoryTotal}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            VerdictBadge(
              verdict = scoreResult.verdict,
              modifier = Modifier.clickable(onClick = onOpenResult),
            )
            IconButton(onClick = onCycleTheme) {
              val themeIcon = when (themeMode) {
                ThemeMode.LIGHT -> Icons.Rounded.LightMode
                ThemeMode.DARK -> Icons.Rounded.DarkMode
                ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
              }
              Icon(
                imageVector = themeIcon,
                contentDescription = "Ganti tema (${themeMode.label})",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(onClick = { showResetDialog = true }) {
              Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = "Reset checklist",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        val checkedProgress = if (scoreResult.totalItems == 0) 0f
        else (scoreResult.totalItems - scoreResult.uncheckedCount).toFloat() / scoreResult.totalItems.toFloat()
        LinearProgressIndicator(
          progress = { checkedProgress },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(999.dp)),
          strokeCap = StrokeCap.Round,
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (showOfflineBanner) {
        item(key = "offline_banner") {
          OfflineReminderBanner(onDismiss = onDismissBanner)
        }
      }

      // Step 1: Select iPhone model
      item(key = "model_selector") {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { showModelPicker = true },
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
          shape = RoundedCornerShape(14.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.PhoneIphone,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp),
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = s.selectedModelLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = selectedModel?.name ?: s.pickModelPlaceholder,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (selectedModel != null) {
                  Text(
                    text = "${selectedModel.year} • ${selectedModel.port} • ${selectedModel.biometric}" +
                      if (hiddenCount > 0) " • ${s.hiddenItemsFmt(hiddenCount)}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Text(
                text = s.change,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }

            if (selectedModel?.legacyWarning != null) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(AppTheme.semantic.warningContainer.copy(alpha = 0.7f))
                  .padding(8.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(
                  imageVector = Icons.Rounded.WarningAmber,
                  contentDescription = null,
                  tint = AppTheme.semantic.warning,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = selectedModel.legacyWarning,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      // Unit Details form (for PDF & History)
      item(key = "unit_info") {
        UnitInfoCard(
          selectedModel = selectedModel,
          unitInfo = unitInfo,
          expanded = showUnitForm,
          onToggleExpand = { showUnitForm = !showUnitForm },
          onUpdateUnitInfo = onUpdateUnitInfo,
        )
      }

      // Filters
      item(key = "filters") {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            items(ChecklistFilter.entries) { option ->
              val count = when (option) {
                ChecklistFilter.ALL -> scoreResult.totalItems
                ChecklistFilter.UNCHECKED -> scoreResult.uncheckedCount
                ChecklistFilter.ISSUE -> scoreResult.issueCount
                ChecklistFilter.SAFE -> scoreResult.safeCount
              }
              FilterChip(
                selected = filter == option,
                onClick = { onFilterChange(option) },
                label = { Text("${s.filterLabel(option)} ($count)") },
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = s.activeCategoriesFmt(grouped.size),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(
              onClick = { if (allExpanded) onCollapseAll() else onExpandAll() },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
              Text(
                text = if (allExpanded) s.collapseAll else s.expandAll,
                style = MaterialTheme.typography.labelMedium,
              )
            }
          }
        }
      }

      items(
        items = grouped,
        key = { (category, _) -> category.name },
      ) { (category, categoryItems) ->
        val visibleItems = categoryItems.filter { item ->
          val status = statuses[item.id] ?: CheckStatus.UNCHECKED
          when (filter) {
            ChecklistFilter.ALL -> true
            ChecklistFilter.UNCHECKED -> status == CheckStatus.UNCHECKED
            ChecklistFilter.ISSUE -> status == CheckStatus.ISSUE
            ChecklistFilter.SAFE -> status == CheckStatus.SAFE
          }
        }
        if (visibleItems.isNotEmpty() || filter == ChecklistFilter.ALL) {
          val isExpanded = filter != ChecklistFilter.ALL || category in expandedCategories
          CategorySectionCard(
            model = selectedModel,
            category = category,
            allItems = categoryItems,
            visibleItems = visibleItems,
            statuses = statuses,
            itemNotes = itemNotes,
            expanded = isExpanded,
            onToggleExpand = { onToggleCategory(category) },
            onStatusChange = onStatusChange,
            onItemNoteChange = onItemNoteChange,
          )
        }
      }

      item(key = "bottom_cta") {
        Spacer(modifier = Modifier.height(6.dp))
        Button(
          onClick = onOpenResult,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text("${s.viewResultCta} (${s.verdictTitle(scoreResult.verdict)} • ${scoreResult.score}/100)")
        }
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun OfflineReminderBanner(onDismiss: () -> Unit) {
  val s = AppThemeStrings.current
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    shape = RoundedCornerShape(14.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = Icons.Rounded.Info,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
          .padding(top = 2.dp)
          .size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = s.offlineBanner,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.weight(1f),
      )
      IconButton(
        onClick = onDismiss,
        modifier = Modifier.size(28.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = "Tutup info",
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
private fun UnitInfoCard(
  selectedModel: IPhoneSpec?,
  unitInfo: ActiveUnitInfo,
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  onUpdateUnitInfo: ((ActiveUnitInfo) -> ActiveUnitInfo) -> Unit,
) {
  val s = AppThemeStrings.current
  val storageOptions = listOf("64 GB", "128 GB", "256 GB", "512 GB", "1 TB", "2 TB")

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shape = RoundedCornerShape(14.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onToggleExpand)
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.PermDeviceInformation,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(18.dp),
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = s.unitFormTitle,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = buildString {
              append(unitInfo.storage.ifBlank { "-" })
              if (unitInfo.color.isNotBlank()) append(" • ${unitInfo.color}")
              if (unitInfo.batteryHealth.isNotBlank()) append(" • BH ${unitInfo.batteryHealth}%")
              if (unitInfo.sellerName.isNotBlank()) append(" • ${unitInfo.sellerName}")
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          OutlinedTextField(
            value = unitInfo.unitName,
            onValueChange = { v -> onUpdateUnitInfo { it.copy(unitName = v) } },
            label = { Text(s.unitLabelField) },
            placeholder = { Text("iPhone 13 - Unit A") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = s.storageLabel,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items(storageOptions) { size ->
                FilterChip(
                  selected = unitInfo.storage == size,
                  onClick = { onUpdateUnitInfo { it.copy(storage = size) } },
                  label = { Text(size) },
                )
              }
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = unitInfo.color,
              onValueChange = { v -> onUpdateUnitInfo { it.copy(color = v) } },
              label = { Text(s.colorLabel) },
              placeholder = { Text("Midnight") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = unitInfo.offerPrice,
              onValueChange = { v -> onUpdateUnitInfo { it.copy(offerPrice = v) } },
              label = { Text(s.priceLabel) },
              placeholder = { Text("Rp 6.500.000") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }

          OutlinedTextField(
            value = unitInfo.sellerName,
            onValueChange = { v -> onUpdateUnitInfo { it.copy(sellerName = v) } },
            label = { Text(s.sellerLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = unitInfo.batteryHealth,
              onValueChange = { v -> onUpdateUnitInfo { it.copy(batteryHealth = v) } },
              label = { Text(s.bhLabel) },
              placeholder = { Text("88") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            if (selectedModel == null || selectedModel.hasCycleCount) {
              OutlinedTextField(
                value = unitInfo.batteryCycles,
                onValueChange = { v -> onUpdateUnitInfo { it.copy(batteryCycles = v) } },
                label = { Text(s.cyclesLabel) },
                placeholder = { Text("210") },
                singleLine = true,
                modifier = Modifier.weight(1f),
              )
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = unitInfo.imei,
              onValueChange = { v -> onUpdateUnitInfo { it.copy(imei = v) } },
              label = { Text(s.imeiLabel) },
              placeholder = { Text(s.maskedHint) },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = unitInfo.serialNumber,
              onValueChange = { v -> onUpdateUnitInfo { it.copy(serialNumber = v) } },
              label = { Text(s.serialLabel) },
              placeholder = { Text(s.maskedHint) },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }

          OutlinedTextField(
            value = unitInfo.notes,
            onValueChange = { v -> onUpdateUnitInfo { it.copy(notes = v) } },
            label = { Text(s.generalNotesLabel) },
            placeholder = { Text("M.../ID/A") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

@Composable
private fun CategorySectionCard(
  model: IPhoneSpec?,
  category: CheckCategory,
  allItems: List<CheckItem>,
  visibleItems: List<CheckItem>,
  statuses: Map<String, CheckStatus>,
  itemNotes: Map<String, String>,
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  onStatusChange: (String, CheckStatus) -> Unit,
  onItemNoteChange: (String, String) -> Unit,
) {
  val s = AppThemeStrings.current
  val semantic = AppTheme.semantic
  val safeCount = allItems.count { statuses[it.id] == CheckStatus.SAFE }
  val issueCount = allItems.count { statuses[it.id] == CheckStatus.ISSUE }
  val checkedCount = allItems.count { (statuses[it.id] ?: CheckStatus.UNCHECKED) != CheckStatus.UNCHECKED }

  val accentBorder = when {
    category.isMandatoryCategory && issueCount > 0 -> BorderStroke(1.5.dp, semantic.danger)
    category.isMandatoryCategory -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  }

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = accentBorder,
    shape = RoundedCornerShape(14.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onToggleExpand)
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val iconBg = if (category.isMandatoryCategory) {
          if (issueCount > 0) semantic.dangerContainer else MaterialTheme.colorScheme.primaryContainer
        } else {
          MaterialTheme.colorScheme.surfaceVariant
        }
        val iconTint = if (category.isMandatoryCategory) {
          if (issueCount > 0) semantic.danger else MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        }
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(iconBg),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = categoryIcon(category),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = s.categoryTitle(category),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (issueCount > 0) {
              PillTag(
                text = "$issueCount ${s.issuesCountSuffix}",
                containerColor = semantic.dangerContainer,
                contentColor = semantic.danger,
              )
            } else if (safeCount == allItems.size) {
              PillTag(
                text = s.completeBadge,
                containerColor = semantic.safeContainer,
                contentColor = semantic.safe,
              )
            }
          }
          Text(
            text = "${s.categorySubtitle(category)} • $checkedCount/${allItems.size} ${s.checkedSuffix}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          visibleItems.forEach { item ->
            ChecklistItemCard(
              model = model,
              item = item,
              status = statuses[item.id] ?: CheckStatus.UNCHECKED,
              note = itemNotes[item.id].orEmpty(),
              onStatusChange = { newStatus -> onStatusChange(item.id, newStatus) },
              onNoteChange = { newNote -> onItemNoteChange(item.id, newNote) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ChecklistItemCard(
  model: IPhoneSpec?,
  item: CheckItem,
  status: CheckStatus,
  note: String,
  onStatusChange: (CheckStatus) -> Unit,
  onNoteChange: (String) -> Unit,
) {
  val s = AppThemeStrings.current
  val semantic = AppTheme.semantic
  var showNoteInput by remember(item.id) { mutableStateOf(note.isNotBlank()) }
  val containerColor = when (status) {
    CheckStatus.SAFE -> semantic.safeContainer.copy(alpha = 0.25f)
    CheckStatus.ISSUE -> semantic.dangerContainer.copy(alpha = 0.30f)
    CheckStatus.UNCHECKED -> MaterialTheme.colorScheme.background
  }

  Surface(
    color = containerColor,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(
      width = 1.dp,
      color = when (status) {
        CheckStatus.SAFE -> semantic.safe.copy(alpha = 0.35f)
        CheckStatus.ISSUE -> semantic.danger.copy(alpha = 0.45f)
        CheckStatus.UNCHECKED -> MaterialTheme.colorScheme.outlineVariant
      },
    ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = s.itemTitle(item.id, item.resolvedTitle(model)),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f),
        )
        if (item.isMandatory) {
          PillTag(
            text = s.mandatoryBadge,
            containerColor = semantic.dangerContainer,
            contentColor = semantic.danger,
          )
        }
      }

      Text(
        text = "${s.howToCheckPrefix} ${s.itemHowTo(item.id, item.resolvedHowToCheck(model))}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (!item.tip.isNullOrBlank()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .padding(horizontal = 8.dp, vertical = 6.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.Lightbulb,
            contentDescription = null,
            tint = semantic.warning,
            modifier = Modifier
              .padding(top = 1.dp)
              .size(14.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = item.tip,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // 3 crisp status buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        StatusOptionButton(
          label = s.safe,
          selected = status == CheckStatus.SAFE,
          activeBg = semantic.safe,
          activeFg = MaterialTheme.colorScheme.surface,
          icon = Icons.Rounded.Check,
          onClick = { onStatusChange(CheckStatus.SAFE) },
          modifier = Modifier.weight(1f),
        )
        StatusOptionButton(
          label = s.issueShort,
          selected = status == CheckStatus.ISSUE,
          activeBg = semantic.danger,
          activeFg = MaterialTheme.colorScheme.surface,
          icon = Icons.Rounded.Close,
          onClick = {
            onStatusChange(CheckStatus.ISSUE)
            showNoteInput = true
          },
          modifier = Modifier.weight(1.25f),
        )
        StatusOptionButton(
          label = s.uncheckedShort,
          selected = status == CheckStatus.UNCHECKED,
          activeBg = semantic.neutral,
          activeFg = MaterialTheme.colorScheme.surface,
          icon = null,
          onClick = { onStatusChange(CheckStatus.UNCHECKED) },
          modifier = Modifier.weight(0.85f),
        )
      }

      // Per-item note toggle / field
      if (showNoteInput || note.isNotBlank()) {
        OutlinedTextField(
          value = note,
          onValueChange = onNoteChange,
          label = { Text(s.itemNoteLabel) },
          placeholder = { Text(s.itemNotePlaceholder) },
          minLines = 1,
          maxLines = 3,
          textStyle = MaterialTheme.typography.bodySmall,
          modifier = Modifier.fillMaxWidth(),
        )
      } else {
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { showNoteInput = true }
            .padding(vertical = 2.dp, horizontal = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.EditNote,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = s.addNote,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

@Composable
private fun StatusOptionButton(
  label: String,
  selected: Boolean,
  activeBg: androidx.compose.ui.graphics.Color,
  activeFg: androidx.compose.ui.graphics.Color,
  icon: ImageVector?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .height(36.dp)
      .clip(RoundedCornerShape(9.dp))
      .clickable(onClick = onClick),
    color = if (selected) activeBg else MaterialTheme.colorScheme.surface,
    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shape = RoundedCornerShape(9.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (selected && icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = activeFg,
          modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(3.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) activeFg else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}

private fun categoryIcon(category: CheckCategory): ImageVector = when (category) {
  CheckCategory.SECURITY -> Icons.Rounded.Security
  CheckCategory.UNIT_DATA -> Icons.Rounded.PermDeviceInformation
  CheckCategory.BATTERY -> Icons.Rounded.BatteryChargingFull
  CheckCategory.DISPLAY -> Icons.Rounded.Smartphone
  CheckCategory.CAMERA -> Icons.Rounded.CameraAlt
  CheckCategory.AUDIO -> Icons.AutoMirrored.Rounded.VolumeUp
  CheckCategory.BUTTONS_PORTS -> Icons.Rounded.PowerSettingsNew
  CheckCategory.CONNECTIVITY -> Icons.Rounded.Wifi
  CheckCategory.PHYSICAL -> Icons.Rounded.PhoneIphone
}
