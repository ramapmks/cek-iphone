package id.cekiphone.app.ui.result

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.cekiphone.app.ActiveUnitInfo
import id.cekiphone.app.data.CheckCategory
import id.cekiphone.app.data.CheckStatus
import id.cekiphone.app.data.ChecklistCatalog
import id.cekiphone.app.data.ScoreResult
import id.cekiphone.app.data.VerdictType
import id.cekiphone.app.ui.components.verdictPalette
import id.cekiphone.app.ui.theme.AppTheme

@Composable
fun ResultScreen(
  unitInfo: ActiveUnitInfo,
  statuses: Map<String, CheckStatus>,
  scoreResult: ScoreResult,
  onSaveToHistory: () -> Unit,
  onReset: () -> Unit,
  onGoToChecklist: () -> Unit,
) {
  val semantic = AppTheme.semantic
  val (verdictFg, verdictBg, verdictIcon) = verdictPalette(scoreResult.verdict)
  var showResetDialog by remember { mutableStateOf(false) }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text("Mulai cek unit baru?") },
      text = { Text("Seluruh pilihan saat ini akan direset ke Belum dicek.") },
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
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp),
      ) {
        Text(
          text = "Hasil & Skor Pemeriksaan",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = unitInfo.unitName.ifBlank { "Unit belum diberi nama" } +
            if (unitInfo.storage.isNotBlank()) " • ${unitInfo.storage}" else "",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
                text = scoreResult.verdict.title,
                style = MaterialTheme.typography.headlineSmall,
                color = verdictFg,
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = scoreResult.reason,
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
          StatTile(
            label = "Aman",
            value = scoreResult.safeCount.toString(),
            fg = semantic.safe,
            bg = semantic.safeContainer,
            modifier = Modifier.weight(1f),
          )
          StatTile(
            label = "Bermasalah",
            value = scoreResult.issueCount.toString(),
            fg = semantic.danger,
            bg = semantic.dangerContainer,
            modifier = Modifier.weight(1f),
          )
          StatTile(
            label = "Belum dicek",
            value = scoreResult.uncheckedCount.toString(),
            fg = semantic.neutral,
            bg = semantic.neutralContainer,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Actions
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
            Icon(
              imageVector = Icons.Rounded.BookmarkAdd,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Simpan Riwayat")
          }
          OutlinedButton(
            onClick = { showResetDialog = true },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.RestartAlt,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Unit Baru")
          }
        }
      }

      // Mandatory Security Gate Breakdown
      item(key = "mandatory_gate") {
        val mandatoryItems = remember { ChecklistCatalog.items.filter { it.isMandatory } }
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
              Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Gerbang Keamanan Wajib (${scoreResult.mandatorySafe}/${scoreResult.mandatoryTotal})",
                style = MaterialTheme.typography.titleSmall,
              )
            }
            Text(
              text = "Gagal satu = Jangan Beli. Belum dicek = tidak akan pernah berstatus Layak Beli.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                Text(
                  text = item.title,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                Text(
                  text = st.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = color,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      // Issues list (for negotiation!)
      if (scoreResult.issueTitles.isNotEmpty()) {
        item(key = "issues") {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, semantic.danger.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(14.dp),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.WarningAmber,
                  contentDescription = null,
                  tint = semantic.danger,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Catatan Bermasalah (${scoreResult.issueTitles.size})",
                  style = MaterialTheme.typography.titleSmall,
                  color = semantic.danger,
                )
              }
              scoreResult.issueTitles.forEach { title ->
                Row(
                  verticalAlignment = Alignment.Top,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .padding(top = 7.dp)
                      .size(6.dp)
                      .clip(CircleShape)
                      .background(semantic.danger),
                  )
                  Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      // Category breakdown
      item(key = "categories") {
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
            Text(
              text = "Rincian per Kategori",
              style = MaterialTheme.typography.titleSmall,
            )
            CheckCategory.entries.forEach { category ->
              val catItems = ChecklistCatalog.items.filter { it.category == category }
              val safe = catItems.count { statuses[it.id] == CheckStatus.SAFE }
              val issues = catItems.count { statuses[it.id] == CheckStatus.ISSUE }
              val ratio = if (catItems.isEmpty()) 0f else safe.toFloat() / catItems.size.toFloat()
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = category.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = buildString {
                      append("$safe/${catItems.size} aman")
                      if (issues > 0) append(" • $issues masalah")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (issues > 0) semantic.danger else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                LinearProgressIndicator(
                  progress = { ratio },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                  strokeCap = StrokeCap.Round,
                  color = when {
                    issues > 0 -> semantic.danger
                    safe == catItems.size -> semantic.safe
                    else -> MaterialTheme.colorScheme.primary
                  },
                  trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
              }
            }
          }
        }
      }

      if (scoreResult.verdict == VerdictType.INCOMPLETE) {
        item(key = "finish_cta") {
          OutlinedButton(
            onClick = onGoToChecklist,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
          ) {
            Text("Lanjutkan Checklist")
          }
        }
      }

      item(key = "scoring_note") {
        Text(
          text = "Skor dihitung dari persentase item berstatus Aman terhadap total ${scoreResult.totalItems} item. Hasil ini adalah panduan manual, bukan diagnosis otomatis.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
    }
  }
}

@Composable
private fun ScoreGauge(
  score: Int,
  color: Color,
  trackColor: Color,
) {
  val animatedSweep by animateFloatAsState(
    targetValue = (score / 100f) * 360f,
    animationSpec = tween(durationMillis = 550),
    label = "scoreSweep",
  )

  Box(
    modifier = Modifier.size(116.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val stroke = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        style = stroke,
      )
      drawArc(
        color = color,
        startAngle = -90f,
        sweepAngle = animatedSweep,
        useCenter = false,
        style = stroke,
      )
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "$score",
        fontSize = 34.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        lineHeight = 36.sp,
      )
      Text(
        text = "/ 100",
        style = MaterialTheme.typography.labelSmall,
        color = color.copy(alpha = 0.8f),
      )
    }
  }
}

@Composable
private fun StatTile(
  label: String,
  value: String,
  fg: Color,
  bg: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(bg)
      .padding(vertical = 12.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = value,
      style = MaterialTheme.typography.headlineSmall,
      color = fg,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.Medium,
    )
  }
}
