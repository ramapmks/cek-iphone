package id.cekiphone.app.ui.compare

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.cekiphone.app.data.IPhoneSpec
import id.cekiphone.app.ui.components.PillTag

private data class CompareRowData(
  val label: String,
  val leftValue: String,
  val rightValue: String,
) {
  val isDifferent: Boolean
    get() = !leftValue.trim().equals(rightValue.trim(), ignoreCase = true)
}

@Composable
fun CompareScreen(
  specs: List<IPhoneSpec>,
  leftId: String,
  rightId: String,
  onSelectLeft: (String) -> Unit,
  onSelectRight: (String) -> Unit,
  onSwap: () -> Unit,
) {
  val left = specs.firstOrNull { it.id == leftId } ?: specs.firstOrNull()
  val right = specs.firstOrNull { it.id == rightId } ?: specs.getOrNull(1) ?: left

  Column(modifier = Modifier.fillMaxSize()) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 1.dp,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Column {
          Text(
            text = "Bandingkan Dua Seri",
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = "Baris berbeda ditandai warna agar perubahan cepat terlihat.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        if (left != null && right != null) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            ModelPickerButton(
              label = "Seri 1",
              selected = left,
              specs = specs,
              onSelect = onSelectLeft,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = onSwap,
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            ) {
              Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = "Tukar posisi",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp),
              )
            }
            ModelPickerButton(
              label = "Seri 2",
              selected = right,
              specs = specs,
              onSelect = onSelectRight,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    if (left == null || right == null) return@Column

    val rows = remember(left, right) {
      listOf(
        CompareRowData("Tahun Rilis", left.year.toString(), right.year.toString()),
        CompareRowData("Kategori", left.category, right.category),
        CompareRowData("Chip", left.chip, right.chip),
        CompareRowData("RAM", left.ram, right.ram),
        CompareRowData("Tipe Layar", left.displayType, right.displayType),
        CompareRowData("Detail Layar", left.display, right.display),
        CompareRowData("Kamera", left.camera, right.camera),
        CompareRowData("Video", left.video, right.video),
        CompareRowData("Port", left.port, right.port),
        CompareRowData("Biometrik", left.biometric, right.biometric),
        CompareRowData("Pengisian Daya", left.charging, right.charging),
        CompareRowData("Jaringan", left.network, right.network),
        CompareRowData("Penyimpanan", left.storageOptions, right.storageOptions),
        CompareRowData(
          "Fitur Utama",
          left.keyFeatures.joinToString("\n• ", prefix = "• "),
          right.keyFeatures.joinToString("\n• ", prefix = "• "),
        ),
        CompareRowData("Tips Bekas", left.buyingTip, right.buyingTip),
      )
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(items = rows, key = { it.label }) { row ->
        val highlight = row.isDifferent
        Card(
          colors = CardDefaults.cardColors(
            containerColor = if (highlight) {
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            } else {
              MaterialTheme.colorScheme.surface
            },
          ),
          border = BorderStroke(
            width = 1.dp,
            color = if (highlight) {
              MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
              MaterialTheme.colorScheme.outlineVariant
            },
          ),
          shape = RoundedCornerShape(12.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = row.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              if (highlight) {
                PillTag(
                  text = "Berbeda",
                  containerColor = MaterialTheme.colorScheme.primaryContainer,
                  contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = row.leftValue,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
              Box(
                modifier = Modifier
                  .width(1.dp)
                  .height(20.dp)
                  .background(MaterialTheme.colorScheme.outlineVariant),
              )
              Text(
                text = row.rightValue,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item(key = "note") {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Catatan: Cocokkan spesifikasi dengan halaman resmi Apple sebelum mengambil keputusan.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        )
      }
    }
  }
}

@Composable
private fun ModelPickerButton(
  label: String,
  selected: IPhoneSpec,
  specs: List<IPhoneSpec>,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }

  Box(modifier = modifier) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .clickable { expanded = true },
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      shape = RoundedCornerShape(12.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = selected.name,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Icon(
          imageVector = Icons.Rounded.ArrowDropDown,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
    ) {
      specs.forEach { spec ->
        DropdownMenuItem(
          text = {
            Column {
              Text(spec.name, style = MaterialTheme.typography.bodyMedium)
              Text(
                "${spec.year} • ${spec.chip}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
          onClick = {
            onSelect(spec.id)
            expanded = false
          },
        )
      }
    }
  }
}
