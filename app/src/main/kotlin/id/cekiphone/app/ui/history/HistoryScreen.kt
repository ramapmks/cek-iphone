package id.cekiphone.app.ui.history

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.cekiphone.app.data.IPhoneSpec
import id.cekiphone.app.data.InspectionRecord
import id.cekiphone.app.data.ScoreCalculator
import id.cekiphone.app.data.VerdictType
import id.cekiphone.app.report.PdfReportGenerator
import id.cekiphone.app.report.PrivacyMasker
import id.cekiphone.app.ui.components.VerdictBadge
import id.cekiphone.app.ui.i18n.AppThemeStrings
import id.cekiphone.app.ui.theme.AppTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
  records: List<InspectionRecord>,
  maskSensitiveDefault: Boolean,
  findModel: (String) -> IPhoneSpec?,
  onLoadRecord: (InspectionRecord) -> Unit,
  onDeleteRecord: (String) -> Unit,
  onGoToChecklist: () -> Unit,
  onMessage: (String) -> Unit,
) {
  val s = AppThemeStrings.current
  val context = LocalContext.current
  var selectedRecord by remember { mutableStateOf<InspectionRecord?>(null) }
  var pendingDeleteId by remember { mutableStateOf<String?>(null) }
  var pendingPdfRecord by remember { mutableStateOf<InspectionRecord?>(null) }
  var maskSensitive by remember(maskSensitiveDefault) { mutableStateOf(maskSensitiveDefault) }

  val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")) }

  val savePdfLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf"),
  ) { uri ->
    val target = pendingPdfRecord
    if (uri != null && target != null) {
      try {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          PdfReportGenerator.writePdf(target, findModel(target.modelId), maskSensitive, out, s.lang)
        }
        onMessage(if (s.lang == id.cekiphone.app.data.AppLanguage.ENGLISH) "PDF report saved." else "Laporan PDF berhasil disimpan.")
      } catch (e: Exception) {
        onMessage("Gagal menyimpan PDF: ${e.message}")
      }
    }
    pendingPdfRecord = null
  }

  pendingDeleteId?.let { id ->
    AlertDialog(
      onDismissRequest = { pendingDeleteId = null },
      title = { Text("Hapus riwayat?") },
      text = { Text("Data pemeriksaan unit ini akan dihapus dari penyimpanan lokal perangkat.") },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteRecord(id)
            if (selectedRecord?.id == id) selectedRecord = null
            pendingDeleteId = null
          },
        ) {
          Text("Hapus", color = AppTheme.semantic.danger)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteId = null }) { Text("Batal") }
      },
    )
  }

  selectedRecord?.let { record ->
    val model = findModel(record.modelId)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { selectedRecord = null },
      sheetState = sheetState,
    ) {
      HistoryDetailSheet(
        record = record,
        model = model,
        dateLabel = dateFormatter.format(Date(record.timestampMillis)),
        maskSensitive = maskSensitive,
        onToggleMask = { maskSensitive = it },
        onSavePdf = {
          pendingPdfRecord = record
          savePdfLauncher.launch(PdfReportGenerator.buildFileName(record))
        },
        onPrint = {
          runCatching {
            PdfReportGenerator.printReport(context, record, model, maskSensitive, s.lang)
          }.onFailure { onMessage(it.message ?: "Error") }
        },
        onShare = {
          runCatching {
            PdfReportGenerator.shareReport(context, record, model, maskSensitive, s.lang)
          }.onFailure { onMessage(it.message ?: "Error") }
        },
        onLoad = {
          selectedRecord = null
          onLoadRecord(record)
        },
        onDelete = { pendingDeleteId = record.id },
      )
    }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp),
      ) {
        Text(text = s.historyTitle, style = MaterialTheme.typography.titleLarge)
        Text(
          text = s.historyCountFmt(records.size),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    if (records.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
          }
          Text(s.historyEmptyTitle, style = MaterialTheme.typography.titleMedium)
          Text(
            text = s.historyEmptyBody,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Button(onClick = onGoToChecklist, shape = RoundedCornerShape(12.dp)) {
            Text(s.startCheckBtn)
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(items = records, key = { it.id }) { record ->
          val verdict = runCatching { VerdictType.valueOf(record.verdictName) }.getOrDefault(VerdictType.INCOMPLETE)
          val result = remember(record) { ScoreCalculator.evaluate(record.statuses, model = findModel(record.modelId)) }

          Card(
            modifier = Modifier.fillMaxWidth().clickable { selectedRecord = record },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(14.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(record.unitName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(
                    text = buildString {
                      append(record.storage)
                      if (record.color.isNotBlank()) append(" • ${record.color}")
                      if (record.offerPrice.isNotBlank()) append(" • ${record.offerPrice}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                VerdictBadge(verdict = verdict)
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Skor ${record.score}/100 • ${result.safeCount} aman, ${result.issueCount} masalah",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Medium,
                )
                Text(
                  text = dateFormatter.format(Date(record.timestampMillis)),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HistoryDetailSheet(
  record: InspectionRecord,
  model: IPhoneSpec?,
  dateLabel: String,
  maskSensitive: Boolean,
  onToggleMask: (Boolean) -> Unit,
  onSavePdf: () -> Unit,
  onPrint: () -> Unit,
  onShare: () -> Unit,
  onLoad: () -> Unit,
  onDelete: () -> Unit,
) {
  val s = AppThemeStrings.current
  val semantic = AppTheme.semantic
  val result = remember(record, model) { ScoreCalculator.evaluate(record.statuses, model = model) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(record.unitName, style = MaterialTheme.typography.headlineSmall)
        Text(
          text = "$dateLabel • ${record.storage}" +
            if (record.offerPrice.isNotBlank()) " • ${record.offerPrice}" else "",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      VerdictBadge(verdict = result.verdict)
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    Text(
      text = "${s.scoreLabel} ${result.score}/100 • ${s.mandatoryLabel} ${result.mandatorySafe}/${result.mandatoryTotal}",
      style = MaterialTheme.typography.titleSmall,
    )
    if (record.sellerName.isNotBlank() || record.batteryHealth.isNotBlank()) {
      Text(
        text = buildString {
          if (record.sellerName.isNotBlank()) append("Penjual: ${record.sellerName}")
          if (record.sellerName.isNotBlank() && record.batteryHealth.isNotBlank()) append(" • ")
          if (record.batteryHealth.isNotBlank()) append("BH: ${record.batteryHealth}%")
          if (record.batteryCycles.isNotBlank()) append(" (${record.batteryCycles} siklus)")
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    // Export PDF, Print & Share
    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
      shape = RoundedCornerShape(12.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().clickable { onToggleMask(!maskSensitive) },
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Column {
              Text("Samarkan IMEI & SN di PDF", style = MaterialTheme.typography.labelLarge)
              if (record.imei.isNotBlank()) {
                Text(
                  "IMEI: ${PrivacyMasker.maskLast4(record.imei, maskSensitive)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
          Switch(checked = maskSensitive, onCheckedChange = onToggleMask)
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onSavePdf,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
          ) {
            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text("PDF", style = MaterialTheme.typography.labelMedium)
          }
          OutlinedButton(
            onClick = onPrint,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
          ) {
            Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(s.printLabel, style = MaterialTheme.typography.labelMedium)
          }
          Button(
            onClick = onShare,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
          ) {
            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(s.shareLabel, style = MaterialTheme.typography.labelMedium)
          }
        }
      }
    }

    if (result.issueTitles.isNotEmpty()) {
      Text(
        text = s.issuesFoundFmt(result.issueTitles.size),
        style = MaterialTheme.typography.titleSmall,
        color = semantic.danger,
      )
      result.issueTitles.forEach { title ->
        Text("• $title", style = MaterialTheme.typography.bodySmall)
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Button(onClick = onLoad, modifier = Modifier.weight(1.4f), shape = RoundedCornerShape(12.dp)) {
        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(s.loadToChecklist)
      }
      OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = semantic.danger, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(s.delete, color = semantic.danger)
      }
    }
  }
}
