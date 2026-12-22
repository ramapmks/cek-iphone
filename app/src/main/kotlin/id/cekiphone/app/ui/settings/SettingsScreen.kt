package id.cekiphone.app.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.cekiphone.app.data.AppLanguage
import id.cekiphone.app.data.BackupManager
import id.cekiphone.app.data.BackupPayload
import id.cekiphone.app.data.ThemeMode
import id.cekiphone.app.ui.i18n.AppThemeStrings

private const val CREATOR_GITHUB_NAME = "ramapmks"
private const val CREATOR_GITHUB_URL = "https://github.com/ramapmks"
private const val REPO_GITHUB_URL = "https://github.com/ramapmks/cek-iphone"

@Composable
fun SettingsScreen(
  language: AppLanguage,
  themeMode: ThemeMode,
  maskSensitiveByDefault: Boolean,
  specsCount: Int,
  historyCount: Int,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSelectTheme: (ThemeMode) -> Unit,
  onToggleMaskSensitive: (Boolean) -> Unit,
  onExportBackupJson: () -> String,
  onRestoreBackup: (BackupPayload, Boolean) -> Unit,
  onMessage: (String) -> Unit,
) {
  val s = AppThemeStrings.current
  val context = LocalContext.current
  val uriHandler = LocalUriHandler.current
  var pendingRestore by remember { mutableStateOf<BackupPayload?>(null) }

  val backupLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri ->
    if (uri != null) {
      runCatching {
        val jsonText = onExportBackupJson()
        context.contentResolver.openOutputStream(uri)?.use { out ->
          out.write(jsonText.toByteArray(Charsets.UTF_8))
          out.flush()
        }
      }.onSuccess {
        onMessage(
          if (language == AppLanguage.ENGLISH) "Backup JSON saved successfully."
          else "File backup JSON berhasil disimpan.",
        )
      }.onFailure { err ->
        onMessage(
          if (language == AppLanguage.ENGLISH) "Backup failed: ${err.message}"
          else "Gagal backup: ${err.message}",
        )
      }
    }
  }

  val restoreLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      runCatching {
        val raw = context.contentResolver.openInputStream(uri)
          ?.bufferedReader(Charsets.UTF_8)
          ?.use { it.readText() }
          .orEmpty()
        BackupManager.decodeBackup(raw).getOrThrow()
      }.onSuccess { payload ->
        pendingRestore = payload
      }.onFailure { err ->
        onMessage(
          if (language == AppLanguage.ENGLISH) "Invalid backup file: ${err.message}"
          else "File backup tidak valid: ${err.message}",
        )
      }
    }
  }

  pendingRestore?.let { payload ->
    AlertDialog(
      onDismissRequest = { pendingRestore = null },
      title = { Text(s.restoreDialogTitle) },
      text = { Text(s.restoreDialogBodyFmt(payload.history.size)) },
      confirmButton = {
        Button(
          onClick = {
            pendingRestore = null
            onRestoreBackup(payload, false)
          },
        ) {
          Text(s.restoreMergeBtn)
        }
      },
      dismissButton = {
        Row {
          TextButton(onClick = { pendingRestore = null }) {
            Text(s.cancel)
          }
          TextButton(
            onClick = {
              pendingRestore = null
              onRestoreBackup(payload, true)
            },
          ) {
            Text(s.restoreReplaceBtn)
          }
        }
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
        Text(text = s.settingsTitle, style = MaterialTheme.typography.titleLarge)
        Text(
          text = s.settingsSubtitle,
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
      // Language section
      item(key = "language") {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          shape = RoundedCornerShape(14.dp),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(s.languageSectionTitle, style = MaterialTheme.typography.titleSmall)
            }
            Text(
              text = s.languageSectionDesc,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
            AppLanguage.entries.forEach { option ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { onSelectLanguage(option) }
                  .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                RadioButton(selected = language == option, onClick = { onSelectLanguage(option) })
                Spacer(modifier = Modifier.width(6.dp))
                Text(option.label, style = MaterialTheme.typography.bodyLarge)
              }
            }
          }
        }
      }

      // Theme section
      item(key = "theme") {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          shape = RoundedCornerShape(14.dp),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(s.themeSectionTitle, style = MaterialTheme.typography.titleSmall)
            }
            Text(
              text = s.themeSectionDesc,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
            ThemeMode.entries.forEach { mode ->
              val icon = when (mode) {
                ThemeMode.LIGHT -> Icons.Rounded.LightMode
                ThemeMode.DARK -> Icons.Rounded.DarkMode
                ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
              }
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { onSelectTheme(mode) }
                  .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                RadioButton(selected = themeMode == mode, onClick = { onSelectTheme(mode) })
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(s.themeLabel(mode), style = MaterialTheme.typography.bodyLarge)
                  Text(
                    s.themeDescription(mode),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      // Backup & Restore section
      item(key = "backup") {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          shape = RoundedCornerShape(14.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(s.backupSectionTitle, style = MaterialTheme.typography.titleSmall)
            }
            Text(
              text = s.backupSectionDesc,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = { backupLauncher.launch(BackupManager.buildFileName()) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
              ) {
                Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(s.backupNowBtn, maxLines = 1)
              }
              OutlinedButton(
                onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
              ) {
                Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(s.restoreBackupBtn, maxLines = 1)
              }
            }
          }
        }
      }

      // Privacy section
      item(key = "privacy") {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          shape = RoundedCornerShape(14.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(s.privacySectionTitle, style = MaterialTheme.typography.titleSmall)
            }
            Row(
              modifier = Modifier.fillMaxWidth().clickable { onToggleMaskSensitive(!maskSensitiveByDefault) },
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(s.maskSensitiveTitle, style = MaterialTheme.typography.bodyLarge)
                Text(
                  text = s.maskSensitiveSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Switch(checked = maskSensitiveByDefault, onCheckedChange = onToggleMaskSensitive)
            }
          }
        }
      }

      // About + Creator GitHub profile
      item(key = "about") {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          shape = RoundedCornerShape(14.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(s.aboutSectionTitle, style = MaterialTheme.typography.titleSmall)
            }
            Text("Cek iPhone • v2.1", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = s.creatorLabel,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  runCatching { uriHandler.openUri(CREATOR_GITHUB_URL) }
                    .onFailure { onMessage("Tidak dapat membuka browser: $CREATOR_GITHUB_URL") }
                },
                modifier = Modifier.weight(1.2f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
              ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(s.githubProfileBtn, style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }
              OutlinedButton(
                onClick = {
                  runCatching { uriHandler.openUri(REPO_GITHUB_URL) }
                    .onFailure { onMessage("Tidak dapat membuka browser: $REPO_GITHUB_URL") }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
              ) {
                Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(s.githubRepoBtn, style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }
            }
            Text(
              text = CREATOR_GITHUB_URL,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.clickable {
                runCatching { uriHandler.openUri(CREATOR_GITHUB_URL) }
              },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
              text = s.aboutOfflineStatsFmt(specsCount, historyCount),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = s.aboutDisclaimer,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = s.aboutVerifyHint,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
