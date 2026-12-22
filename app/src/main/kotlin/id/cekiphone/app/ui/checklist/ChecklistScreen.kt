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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PermDeviceInformation
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import id.cekiphone.app.ui.components.PillTag
import id.cekiphone.app.ui.components.VerdictBadge
import id.cekiphone.app.ui.theme.AppTheme

@Composable
fun ChecklistScreen(
  unitInfo: ActiveUnitInfo,
  statuses: Map<String, CheckStatus>,
  filter: ChecklistFilter,
  expandedCategories: Set<CheckCategory>,
  showOfflineBanner: Boolean,
  scoreResult: ScoreResult,
  specs: List<IPhoneSpec>,
  onDismissBanner: () -> Unit,
  onStatusChange: (String, CheckStatus) -> Unit,
  onFilterChange: (ChecklistFilter) -> Unit,
  onToggleCategory: (CheckCategory) -> Unit,
  onExpandAll: () -> Unit,
  onCollapseAll: () -> Unit,
  onUpdateUnitName: (String) -> Unit,
  onUpdateStorage: (String) -> Unit,
  onUpdateOfferPrice: (String) -> Unit,
  onUpdateNotes: (String) -> Unit,
  onReset: () -> Unit,
  onOpenResult: () -> Unit,
) {
  var showResetDialog by remember { mutableStateOf(false) }
  var showUnitForm by remember { mutableStateOf(false) }
  val grouped = remember { ChecklistCatalog.groupedByCategory() }
  val allExpanded = expandedCategories.size == CheckCategory.entries.size

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text("Reset checklist?") },
      text = { Text("Semua pilihan pemeriksaan dan catatan unit saat ini akan dikosongkan. Simpan dulu ke Riwayat jika diperlukan.") },
      confirmButton = {
        TextButton(
          onClick = {
            showResetDialog = false
            onReset()
          },
        ) {
          Text("Reset", color = AppTheme.semantic.danger)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) {
          Text("Batal")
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
          .padding(horizontal = 16.dp, vertical = 12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Checklist Cek iPhone",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${scoreResult.totalItems - scoreResult.uncheckedCount}/${scoreResult.totalItems} item dicek • Wajib ${scoreResult.mandatorySafe}/${scoreResult.mandatoryTotal}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            VerdictBadge(
              verdict = scoreResult.verdict,
              modifier = Modifier.clickable(onClick = onOpenResult),
            )
            IconButton(onClick = { showResetDialog = true }) {
              Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = "Reset checklist",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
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

      item(key = "unit_info") {
        UnitInfoCard(
          unitInfo = unitInfo,
          specs = specs,
          expanded = showUnitForm,
          onToggleExpand = { showUnitForm = !showUnitForm },
          onUpdateUnitName = onUpdateUnitName,
          onUpdateStorage = onUpdateStorage,
          onUpdateOfferPrice = onUpdateOfferPrice,
          onUpdateNotes = onUpdateNotes,
        )
      }

      item(key = "filters") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                label = { Text("${option.label} ($count)") },
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "9 kategori pemeriksaan",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(
              onClick = { if (allExpanded) onCollapseAll() else onExpandAll() },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
              Text(
                text = if (allExpanded) "Tutup semua" else "Buka semua",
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
            category = category,
            allItems = categoryItems,
            visibleItems = visibleItems,
            statuses = statuses,
            expanded = isExpanded,
            onToggleExpand = { onToggleCategory(category) },
            onStatusChange = onStatusChange,
          )
        }
      }

      item(key = "bottom_cta") {
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedButton(
          onClick = onOpenResult,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text("Lihat Hasil & Skor Lengkap (${scoreResult.score}/100)")
        }
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun OfflineReminderBanner(onDismiss: () -> Unit) {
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
        text = "100% offline. APK Android tidak bisa membaca data iPhone otomatis — periksa langsung di iPhone lalu tandai hasilnya di sini.",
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
  unitInfo: ActiveUnitInfo,
  specs: List<IPhoneSpec>,
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  onUpdateUnitName: (String) -> Unit,
  onUpdateStorage: (String) -> Unit,
  onUpdateOfferPrice: (String) -> Unit,
  onUpdateNotes: (String) -> Unit,
) {
  var showModelMenu by remember { mutableStateOf(false) }
  val storageOptions = listOf("64 GB", "128 GB", "256 GB", "512 GB", "1 TB")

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
            imageVector = Icons.Rounded.PhoneIphone,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(18.dp),
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = unitInfo.unitName.ifBlank { "Identitas Unit (opsional)" },
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = buildString {
              append(unitInfo.storage.ifBlank { "Kapasitas belum diisi" })
              if (unitInfo.offerPrice.isNotBlank()) {
                append(" • ${unitInfo.offerPrice}")
              } else {
                append(" • Ketuk untuk isi model, kode & catatan")
              }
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
          Box {
            OutlinedTextField(
              value = unitInfo.unitName,
              onValueChange = onUpdateUnitName,
              label = { Text("Model / Label Unit") },
              placeholder = { Text("Contoh: iPhone 15 Pro - Penjual A") },
              singleLine = true,
              trailingIcon = {
                TextButton(onClick = { showModelMenu = true }) {
                  Text("Pilih", style = MaterialTheme.typography.labelMedium)
                }
              },
              modifier = Modifier.fillMaxWidth(),
            )
            DropdownMenu(
              expanded = showModelMenu,
              onDismissRequest = { showModelMenu = false },
            ) {
              specs.forEach { spec ->
                DropdownMenuItem(
                  text = { Text(spec.name) },
                  onClick = {
                    onUpdateUnitName(spec.name)
                    showModelMenu = false
                  },
                )
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "Kapasitas Penyimpanan",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items(storageOptions) { size ->
                FilterChip(
                  selected = unitInfo.storage == size,
                  onClick = { onUpdateStorage(size) },
                  label = { Text(size) },
                )
              }
            }
          }

          OutlinedTextField(
            value = unitInfo.offerPrice,
            onValueChange = onUpdateOfferPrice,
            label = { Text("Harga Penawaran (opsional)") },
            placeholder = { Text("Contoh: Rp 9.500.000") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )

          OutlinedTextField(
            value = unitInfo.notes,
            onValueChange = onUpdateNotes,
            label = { Text("Catatan Unit (BH%, siklus, kode M/F/N, ID/A)") },
            placeholder = { Text("Contoh: M.../ID/A, BH 88%, siklus 240, mulus") },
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
  category: CheckCategory,
  allItems: List<CheckItem>,
  visibleItems: List<CheckItem>,
  statuses: Map<String, CheckStatus>,
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  onStatusChange: (String, CheckStatus) -> Unit,
) {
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
              text = category.title,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (issueCount > 0) {
              PillTag(
                text = "$issueCount masalah",
                containerColor = semantic.dangerContainer,
                contentColor = semantic.danger,
              )
            } else if (safeCount == allItems.size) {
              PillTag(
                text = "Lengkap",
                containerColor = semantic.safeContainer,
                contentColor = semantic.safe,
              )
            }
          }
          Text(
            text = "${category.subtitle} • $checkedCount/${allItems.size} dicek",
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
              item = item,
              status = statuses[item.id] ?: CheckStatus.UNCHECKED,
              onStatusChange = { newStatus -> onStatusChange(item.id, newStatus) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ChecklistItemCard(
  item: CheckItem,
  status: CheckStatus,
  onStatusChange: (CheckStatus) -> Unit,
) {
  val semantic = AppTheme.semantic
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
          text = item.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f),
        )
        if (item.isMandatory) {
          PillTag(
            text = "WAJIB",
            containerColor = semantic.dangerContainer,
            contentColor = semantic.danger,
          )
        }
      }

      Text(
        text = "Cara cek: ${item.howToCheck}",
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
          label = "Aman",
          selected = status == CheckStatus.SAFE,
          activeBg = semantic.safe,
          activeFg = MaterialTheme.colorScheme.surface,
          icon = Icons.Rounded.Check,
          onClick = { onStatusChange(CheckStatus.SAFE) },
          modifier = Modifier.weight(1f),
        )
        StatusOptionButton(
          label = "Bermasalah",
          selected = status == CheckStatus.ISSUE,
          activeBg = semantic.danger,
          activeFg = MaterialTheme.colorScheme.surface,
          icon = Icons.Rounded.Close,
          onClick = { onStatusChange(CheckStatus.ISSUE) },
          modifier = Modifier.weight(1.25f),
        )
        StatusOptionButton(
          label = "Belum",
          selected = status == CheckStatus.UNCHECKED,
          activeBg = semantic.neutral,
          activeFg = MaterialTheme.colorScheme.surface,
          icon = null,
          onClick = { onStatusChange(CheckStatus.UNCHECKED) },
          modifier = Modifier.weight(0.85f),
        )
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
  CheckCategory.AUDIO -> Icons.Rounded.VolumeUp
  CheckCategory.BUTTONS_PORTS -> Icons.Rounded.PowerSettingsNew
  CheckCategory.CONNECTIVITY -> Icons.Rounded.Wifi
  CheckCategory.PHYSICAL -> Icons.Rounded.PhoneIphone
}
