package id.cekiphone.app.ui.specs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.cekiphone.app.data.IPhoneSpec
import id.cekiphone.app.ui.components.PillTag
import id.cekiphone.app.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecsScreen(
  specs: List<IPhoneSpec>,
  onSendToCompare: (String) -> Unit,
) {
  var query by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("Semua") }
  var selectedSpec by remember { mutableStateOf<IPhoneSpec?>(null) }

  val categories = remember { listOf("Semua", "Reguler", "Pro", "Lipat", "Hemat") }

  val filtered = remember(specs, query, selectedCategory) {
    specs.filter { spec ->
      val matchCategory = selectedCategory == "Semua" || spec.category.equals(selectedCategory, ignoreCase = true)
      val q = query.trim()
      val matchQuery = q.isEmpty() ||
        spec.name.contains(q, ignoreCase = true) ||
        spec.chip.contains(q, ignoreCase = true) ||
        spec.series.contains(q, ignoreCase = true) ||
        spec.keyFeatures.any { it.contains(q, ignoreCase = true) }
      matchCategory && matchQuery
    }
  }

  selectedSpec?.let { spec ->
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { selectedSpec = null },
      sheetState = sheetState,
    ) {
      SpecDetailSheetContent(
        spec = spec,
        onCompare = {
          selectedSpec = null
          onSendToCompare(spec.id)
        },
      )
    }
  }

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
            text = "Data Seri iPhone",
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = "${specs.size} model dari iPhone 11 sampai terbaru (offline JSON)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          placeholder = { Text("Cari seri, chip (mis. A18), fitur...") },
          singleLine = true,
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (query.isNotEmpty()) {
              IconButton(onClick = { query = "" }) {
                Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
              }
            }
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(categories) { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(cat) },
            )
          }
        }
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      item(key = "disclaimer") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier
              .padding(top = 1.dp)
              .size(16.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Cocokkan isi spesifikasi dengan halaman spesifikasi resmi Apple sebelum membeli atau membagikan data ini.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
      }

      if (filtered.isEmpty()) {
        item(key = "empty") {
          Text(
            text = "Tidak ada seri yang cocok dengan pencarian.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 32.dp),
          )
        }
      } else {
        items(items = filtered, key = { it.id }) { spec ->
          SpecCard(
            spec = spec,
            onClick = { selectedSpec = spec },
            onCompareClick = { onSendToCompare(spec.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun SpecCard(
  spec: IPhoneSpec,
  onClick: () -> Unit,
  onCompareClick: () -> Unit,
) {
  val semantic = AppTheme.semantic
  val (catBg, catFg) = when (spec.category) {
    "Pro" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    "Lipat" -> semantic.warningContainer to semantic.warning
    "Hemat" -> semantic.safeContainer to semantic.safe
    else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
  }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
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
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          PillTag(text = spec.category, containerColor = catBg, contentColor = catFg)
          PillTag(
            text = spec.year.toString(),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          PillTag(
            text = spec.port.substringBefore(" "),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        TextButton(
          onClick = onCompareClick,
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.CompareArrows,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(3.dp))
          Text("Banding", style = MaterialTheme.typography.labelSmall)
        }
      }

      Text(
        text = spec.name,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SpecInlineRow(icon = Icons.Rounded.Memory, text = "${spec.chip} • RAM ${spec.ram}")
        SpecInlineRow(icon = Icons.Rounded.Smartphone, text = spec.display)
        SpecInlineRow(icon = Icons.Rounded.CameraAlt, text = spec.camera)
      }

      if (spec.keyFeatures.isNotEmpty()) {
        Text(
          text = "Unggulan: ${spec.keyFeatures.first()}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Medium,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun SpecInlineRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  text: String,
) {
  Row(verticalAlignment = Alignment.Top) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier
        .padding(top = 2.dp)
        .size(15.dp),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun SpecDetailSheetContent(
  spec: IPhoneSpec,
  onCompare: () -> Unit,
) {
  val semantic = AppTheme.semantic
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Column {
      Text(
        text = "${spec.series} • ${spec.year} • ${spec.category}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = spec.name,
        style = MaterialTheme.typography.headlineSmall,
      )
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    DetailRow("Chip", spec.chip)
    DetailRow("RAM", spec.ram)
    DetailRow("Layar", spec.display)
    DetailRow("Kamera", spec.camera)
    DetailRow("Video", spec.video)
    DetailRow("Port", spec.port)
    DetailRow("Biometrik", spec.biometric)
    DetailRow("Pengisian Daya", spec.charging)
    DetailRow("Jaringan", spec.network)
    DetailRow("Opsi Penyimpanan", spec.storageOptions)

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    Text(
      text = "Fitur Utama",
      style = MaterialTheme.typography.titleSmall,
    )
    spec.keyFeatures.forEach { feat ->
      Text(
        text = "• $feat",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }

    Surface(
      color = semantic.warningContainer.copy(alpha = 0.6f),
      shape = RoundedCornerShape(12.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp),
        verticalAlignment = Alignment.Top,
      ) {
        Icon(
          imageVector = Icons.Rounded.Lightbulb,
          contentDescription = null,
          tint = semantic.warning,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "Tips Cek Bekas",
            style = MaterialTheme.typography.labelLarge,
            color = semantic.warning,
          )
          Text(
            text = spec.buyingTip,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(2.dp))
    Button(
      onClick = onCompare,
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
    ) {
      Icon(Icons.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("Bandingkan Seri Ini")
    }
  }
}

@Composable
private fun DetailRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      fontWeight = FontWeight.Medium,
      modifier = Modifier.width(116.dp),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
  }
}
