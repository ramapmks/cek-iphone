package id.cekiphone.app.ui.result

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.cekiphone.app.ActiveUnitInfo
import id.cekiphone.app.data.CheckStatus
import id.cekiphone.app.data.ChecklistCatalog
import id.cekiphone.app.data.IPhoneSpec
import id.cekiphone.app.data.InspectionRecord
import id.cekiphone.app.data.ScoreResult
import id.cekiphone.app.report.PdfReportGenerator
import id.cekiphone.app.report.PrivacyMasker
import id.cekiphone.app.ui.components.verdictPalette
import id.cekiphone.app.ui.i18n.AppThemeStrings
import id.cekiphone.app.ui.theme.AppTheme

@Composable
fun ResultScreen(
  selectedModel: IPhoneSpec?,
  unitInfo: ActiveUnitInfo,
  statuses: Map<String, CheckStatus>,
  itemNotes: Map<String, String>,
  scoreResult: ScoreResult,
  maskSensitiveDefault: Boolean,
  buildRecord: () -> InspectionRecord,
  onSaveToHistory: () -> Unit,
  onReset: () -> Unit,
  onBack: () -> Unit,
  onMessage: (String) -> Unit,
) {
  val s = AppThemeStrings.current
  val context = LocalContext.current
  val semantic = AppTheme.semantic
  val (verdictFg, verdictBg, verdictIcon) = verdictPalette(scoreResult.verdict)
  var showResetDialog by remember { mutableStateOf(false) }
  var maskSensitive by remember(maskSensitiveDefault) { mutableStateOf(maskSensitiveDefault) }

  val activeItems = remember(selectedModel) { ChecklistCatalog.activeItemsFor(selectedModel) }
  val sortedItems = remember(activeItems, statuses) {
    activeItems.sortedBy { item ->
      when (statuses[item.id] ?: CheckStatus.UNCHECKED) {
        CheckStatus.ISSUE -> 0
        CheckStatus.UNCHECKED -> 1
        CheckStatus.SAFE -> 2
      }
    }
  }

  val savePdfLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf"),
  ) { uri ->
    if (uri != null) {
      try {
        val record = buildRecord()
        context.contentResolver.openOutputStream(uri)?.use { out ->
          PdfReportGenerator.writePdf(record, selectedModel, maskSensitive, out, s.lang)
        }
        onMessage(if (s.lang == id.cekiphone.app.data.AppLanguage.ENGLISH) "PDF report saved." else "Laporan PDF berhasil disimpan.")
      } catch (e: Exception) {
        onMessage(if (s.lang == id.cekiphone.app.data.AppLanguage.ENGLISH) "Failed to save PDF: ${e.message}" else "Gagal menyimpan PDF: ${e.message}")
      }
    }
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text("Mulai cek unit baru?") },
      text = { Text("Seluruh pilihan dan catatan saat ini akan direset ke Belum Dicek.") },
      confirmButton = {
        TextButton(
          onClick = {
            showResetDialog = false
            onReset()
          },
        ) {
          Text("Reset", color = semantic.danger)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) { Text("Batal") }
      },
    )
  }

  Column(modifier = Modifier.fillMaxSize()) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 1.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali ke Checklist")
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = s.resultTitle,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = (unitInfo.unitName.ifBlank { selectedModel?.name ?: "Unit" }) +
              if (unitInfo.storage.isNotBlank()) " • ${unitInfo.storage}" else "",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Hero Verdict Card
      item(key = "hero") {
        Card(
          colors = CardDefaults.cardColors(containerColor = verdictBg),
          border = BorderStroke(1.5.dp, verdictFg.copy(alpha = 0.45f)),
          shape = RoundedCornerShape(18.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            ScoreGauge(
              score = scoreResult.score,
              color = verdictFg,
              trackColor = verdictFg.copy(alpha = 0.16f),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = verdictIcon,
                contentDescription = null,
                tint = verdictFg,
                modifier = Modifier.size(26.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = s.verdictTitle(scoreResult.verdict),
                style = MaterialTheme.typography.headlineSmall,
                color = verdictFg,
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = s.verdictReason(
                verdict = scoreResult.verdict,
                mandatoryIssues = scoreResult.mandatoryIssues,
                mandatoryUnchecked = scoreResult.mandatoryUnchecked,
                optionalIssues = scoreResult.issueCount - scoreResult.mandatoryIssues,
                optionalUnchecked = scoreResult.uncheckedCount - scoreResult.mandatoryUnchecked,
                totalItems = scoreResult.totalItems,
                idFallback = scoreResult.reason,
              ),
              style = MaterialTheme.typography.bodyMedium,
              color = verdictFg.copy(alpha = 0.92f),
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // Counts row
      item(key = "counts") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StatTile(s.safe, scoreResult.safeCount.toString(), semantic.safe, semantic.safeContainer, Modifier.weight(1f))
          StatTile(s.issue, scoreResult.issueCount.toString(), semantic.danger, semantic.dangerContainer, Modifier.weight(1f))
          StatTile(s.unchecked, scoreResult.uncheckedCount.toString(), semantic.neutral, semantic.neutralContainer, Modifier.weight(1f))
        }
      }

      // Save & Reset actions
      item(key = "actions") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = onSaveToHistory,
            modifier = Modifier.weight(1.3f),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(s.saveHistory)
          }
          OutlinedButton(
            onClick = { showResetDialog = true },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(s.newUnit)
          }
        }
      }

      // PDF, Cetak & Bagikan
      item(key = "export") {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          shape = RoundedCornerShape(14.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(s.pdfSectionTitle, style = MaterialTheme.typography.titleSmall)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { maskSensitive = !maskSensitive },
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PrivacyTip,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(s.maskSensitiveTitle, style = MaterialTheme.typography.bodyMedium)
                  val preview = if (unitInfo.imei.isNotBlank()) {
                    "IMEI: ${PrivacyMasker.maskLast4(unitInfo.imei, maskSensitive)}"
                  } else {
                    s.maskSensitiveSubtitle
                  }
                  Text(
                    text = preview,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(checked = maskSensitive, onCheckedChange = { maskSensitive = it })
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = { savePdfLauncher.launch(PdfReportGenerator.buildFileName(buildRecord())) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
              ) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(s.savePdf, style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }
              OutlinedButton(
                onClick = {
                  runCatching {
                    PdfReportGenerator.printReport(context, buildRecord(), selectedModel, maskSensitive, s.lang)
                  }.onFailure { onMessage(it.message ?: "Error") }
                },
                modifier = Modifier.weight(0.9f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
              ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(s.printLabel, style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }
              Button(
                onClick = {
                  runCatching {
                    PdfReportGenerator.shareReport(context, buildRecord(), selectedModel, maskSensitive, s.lang)
                  }.onFailure { onMessage(it.message ?: "Error") }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
              ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(s.shareLabel, style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }
            }
          }
        }
      }

      // Mandatory Security Gate Breakdown
      item(key = "mandatory_gate") {
        val mandatoryItems = activeItems.filter { it.isMandatory }
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          shape = RoundedCornerShape(14.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "${s.securityGateTitle} (${scoreResult.mandatorySafe}/${scoreResult.mandatoryTotal})",
                style = MaterialTheme.typography.titleSmall,
              )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            mandatoryItems.forEach { item ->
              val st = statuses[item.id] ?: CheckStatus.UNCHECKED
              val (icon, color) = when (st) {
                CheckStatus.SAFE -> Icons.Rounded.CheckCircle to semantic.safe
                CheckStatus.ISSUE -> Icons.Rounded.Cancel to semantic.danger
                CheckStatus.UNCHECKED -> Icons.Rounded.HourglassEmpty to semantic.neutral
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                Text(s.itemTitle(item.id, item.resolvedTitle(selectedModel)), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(s.statusLabel(st), style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }

      // All items (issues on top)
      item(key = "all_items") {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          shape = RoundedCornerShape(14.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(s.allItemsIssuesFirstTitle, style = MaterialTheme.typography.titleSmall)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            sortedItems.forEach { item ->
              val st = statuses[item.id] ?: CheckStatus.UNCHECKED
              val note = itemNotes[item.id].orEmpty().trim()
              val color = when (st) {
                CheckStatus.SAFE -> semantic.safe
                CheckStatus.ISSUE -> semantic.danger
                CheckStatus.UNCHECKED -> semantic.neutral
              }
              Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.Top,
                ) {
                  Text(
                    text = s.itemTitle(item.id, item.resolvedTitle(selectedModel)),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (st == CheckStatus.ISSUE) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(s.statusLabel(st), style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
                }
                if (note.isNotBlank()) {
                  Text(
                    text = "${s.notePrefix} $note",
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
}

@Composable
private fun ScoreGauge(score: Int, color: Color, trackColor: Color) {
  val animatedSweep by animateFloatAsState(
    targetValue = (score / 100f) * 360f,
    animationSpec = tween(durationMillis = 550),
    label = "scoreSweep",
  )

  Box(modifier = Modifier.size(116.dp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val stroke = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
      drawArc(color = trackColor, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = stroke)
      drawArc(color = color, startAngle = -90f, sweepAngle = animatedSweep, useCenter = false, style = stroke)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(text = "$score", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = color, lineHeight = 36.sp)
      Text(text = "/ 100", style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.8f))
    }
  }
}

@Composable
private fun StatTile(label: String, value: String, fg: Color, bg: Color, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(bg)
      .padding(vertical = 12.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(text = value, style = MaterialTheme.typography.headlineSmall, color = fg)
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Medium)
  }
}
