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
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.WarningAmber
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
  var selectedYear by remember { mutableStateOf<Int?>(null) }
  var selectedSpec by remember { mutableStateOf<IPhoneSpec?>(null) }

  val years = remember(specs) { specs.map { it.year }.distinct().sortedDescending() }

  val filtered = remember(specs, query, selectedYear) {
    specs.filter { spec ->
      val matchYear = selectedYear == null || spec.year == selectedYear
      val q = query.trim()
      val matchQuery = q.isEmpty() ||
        spec.name.contains(q, ignoreCase = true) ||
        spec.chip.contains(q, ignoreCase = true) ||
        spec.modelNumbers.contains(q, ignoreCase = true) ||
        spec.series.contains(q, ignoreCase = true) ||
        spec.colors.contains(q, ignoreCase = true) ||
        spec.keyFeatures.any { it.contains(q, ignoreCase = true) }
      matchYear && matchQuery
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Column {
          Text(text = "Data iPhone", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "${filtered.size}/${specs.size} model (iPhone 2007 – Duo, offline JSON)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          placeholder = { Text("Cari model, chip, kode Axxxx, warna...") },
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
        // Filter tahun
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          item {
            FilterChip(
              selected = selectedYear == null,
              onClick = { selectedYear = null },
              label = { Text("Semua Tahun") },
            )
          }
          items(years) { year ->
            FilterChip(
              selected = selectedYear == year,
              onClick = { selectedYear = if (selectedYear == year) null else year },
              label = { Text(year.toString()) },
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
            modifier = Modifier.padding(top = 1.dp).size(16.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Data yang belum pasti ditandai \"Perlu dicek\". Cocokkan dengan halaman spesifikasi resmi Apple sebelum membeli.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
      }

      if (filtered.isEmpty()) {
        item(key = "empty") {
          Text(
            text = "Tidak ada model yang cocok dengan pencarian atau filter tahun.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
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
    "Klasik" -> semantic.neutralContainer to semantic.neutral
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
      verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          PillTag(text = spec.category, containerColor = catBg, contentColor = catFg)
          PillTag(
            text = spec.year.toString(),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (spec.needsVerification) {
            PillTag(
              text = "Perlu dicek",
              containerColor = semantic.warningContainer,
              contentColor = semantic.warning,
            )
          }
        }
        TextButton(
          onClick = onCompareClick,
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
        ) {
          Icon(Icons.AutoMirrored.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(3.dp))
          Text("Banding", style = MaterialTheme.typography.labelSmall)
        }
      }

      Text(text = spec.name, style = MaterialTheme.typography.titleMedium)

      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        SpecInlineRow(Icons.Rounded.Memory, "${spec.chip} • ${spec.port}")
        SpecInlineRow(Icons.Rounded.Smartphone, spec.display)
        SpecInlineRow(Icons.Rounded.CameraAlt, spec.camera)
      }

      Text(
        text = "iOS maks: ${spec.maxIos} • Model: ${spec.modelNumbers}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      if (spec.legacyWarning != null) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(semantic.dangerContainer.copy(alpha = 0.55f))
            .padding(horizontal = 8.dp, vertical = 5.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = semantic.danger, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = spec.legacyWarning,
            style = MaterialTheme.typography.labelSmall,
            color = semantic.danger,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun SpecInlineRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
  Row(verticalAlignment = Alignment.Top) {
    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp).size(15.dp))
    Spacer(modifier = Modifier.width(6.dp))
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
  }
}

@Composable
private fun SpecDetailSheetContent(spec: IPhoneSpec, onCompare: () -> Unit) {
  val semantic = AppTheme.semantic
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Column {
      Text(
        text = "${spec.series} • ${spec.year} • ${spec.category}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(text = spec.name, style = MaterialTheme.typography.headlineSmall)
      if (spec.needsVerification) {
        Spacer(modifier = Modifier.height(4.dp))
        PillTag("Sebagian data perlu dicek di situs Apple", semantic.warningContainer, semantic.warning)
      }
    }

    if (spec.legacyWarning != null) {
      Surface(color = semantic.dangerContainer.copy(alpha = 0.7f), shape = RoundedCornerShape(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.Top) {
          Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = semantic.danger, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(spec.legacyWarning, style = MaterialTheme.typography.bodySmall, color = semantic.danger)
        }
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    DetailRow("Tahun Rilis", spec.year.toString())
    DetailRow("Chip", spec.chip)
    DetailRow("RAM", spec.ram)
    DetailRow("Layar", spec.display)
    DetailRow("Kamera", spec.camera)
    DetailRow("Video", spec.video)
    DetailRow("Kapasitas", spec.storageOptions)
    DetailRow("Warna", spec.colors)
    DetailRow("Port", spec.port)
    DetailRow("Biometrik", spec.biometric)
    DetailRow("iOS Maksimal", spec.maxIos)
    DetailRow("Nomor Model", spec.modelNumbers)
    DetailRow("Pengisian Daya", spec.charging)
    DetailRow("Jaringan", spec.network)

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Text("Fitur Utama", style = MaterialTheme.typography.titleSmall)
    spec.keyFeatures.forEach { feat ->
      Text("• $feat", style = MaterialTheme.typography.bodyMedium)
    }

    Surface(color = semantic.warningContainer.copy(alpha = 0.55f), shape = RoundedCornerShape(12.dp)) {
      Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = semantic.warning, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text("Tips Cek Bekas", style = MaterialTheme.typography.labelLarge, color = semantic.warning)
          Text(spec.buyingTip, style = MaterialTheme.typography.bodySmall)
        }
      }
    }

    Button(onClick = onCompare, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
      Icon(Icons.AutoMirrored.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("Bandingkan Model Ini")
    }
  }
}

@Composable
private fun DetailRow(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      fontWeight = FontWeight.Medium,
      modifier = Modifier.width(108.dp),
    )
    Text(text = value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
  }
}
