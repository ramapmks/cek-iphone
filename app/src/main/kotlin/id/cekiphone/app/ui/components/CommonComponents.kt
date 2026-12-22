package id.cekiphone.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.cekiphone.app.data.IPhoneSpec
import id.cekiphone.app.data.VerdictType
import id.cekiphone.app.ui.i18n.AppThemeStrings
import id.cekiphone.app.ui.theme.AppTheme

@Composable
fun verdictPalette(verdict: VerdictType): Triple<Color, Color, ImageVector> {
  val semantic = AppTheme.semantic
  return when (verdict) {
    VerdictType.BUY -> Triple(semantic.safe, semantic.safeContainer, Icons.Rounded.CheckCircle)
    VerdictType.NEGOTIATE -> Triple(semantic.warning, semantic.warningContainer, Icons.Rounded.WarningAmber)
    VerdictType.DONT_BUY -> Triple(semantic.danger, semantic.dangerContainer, Icons.Rounded.Block)
    VerdictType.INCOMPLETE -> Triple(semantic.neutral, semantic.neutralContainer, Icons.Rounded.HourglassTop)
  }
}

@Composable
fun VerdictBadge(
  verdict: VerdictType,
  modifier: Modifier = Modifier,
) {
  val s = AppThemeStrings.current
  val (fg, bg, icon) = verdictPalette(verdict)
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(999.dp))
      .background(bg)
      .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = fg,
      modifier = Modifier.size(15.dp),
    )
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = s.verdictTitle(verdict),
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = fg,
    )
  }
}

@Composable
fun PillTag(
  text: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(999.dp))
      .background(containerColor)
      .padding(horizontal = 8.dp, vertical = 3.dp),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = contentColor,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
fun ModelPickerDialog(
  title: String,
  specs: List<IPhoneSpec>,
  selectedId: String?,
  onSelect: (IPhoneSpec) -> Unit,
  onDismiss: () -> Unit,
) {
  val s = AppThemeStrings.current
  var search by remember { mutableStateOf("") }
  val filtered = remember(specs, search) {
    val q = search.trim()
    val base = if (q.isEmpty()) specs else specs.filter {
      it.name.contains(q, ignoreCase = true) ||
        it.year.toString().contains(q) ||
        it.modelNumbers.contains(q, ignoreCase = true) ||
        it.chip.contains(q, ignoreCase = true)
    }
    base.sortedByDescending { it.year }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = search,
          onValueChange = { search = it },
          placeholder = { Text(s.pickModelSearch) },
          singleLine = true,
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (search.isNotEmpty()) {
              IconButton(onClick = { search = "" }) {
                Icon(Icons.Rounded.Close, contentDescription = "Hapus")
              }
            }
          },
          modifier = Modifier.fillMaxWidth(),
        )
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp),
        ) {
          items(items = filtered, key = { it.id }) { spec ->
            val isSelected = spec.id == selectedId
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelect(spec) }
                .padding(vertical = 10.dp, horizontal = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = spec.name,
                  style = MaterialTheme.typography.bodyLarge,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${spec.year} • ${spec.chip} • ${spec.port}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (isSelected) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(s.close) }
    },
  )
}
