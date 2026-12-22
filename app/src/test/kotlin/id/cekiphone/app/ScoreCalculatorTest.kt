package id.cekiphone.app

import id.cekiphone.app.data.AppLanguage
import id.cekiphone.app.data.BackupManager
import id.cekiphone.app.data.CheckStatus
import id.cekiphone.app.data.ChecklistCatalog
import id.cekiphone.app.data.IPhoneSpec
import id.cekiphone.app.data.InspectionRecord
import id.cekiphone.app.data.ScoreCalculator
import id.cekiphone.app.data.ThemeMode
import id.cekiphone.app.data.VerdictType
import id.cekiphone.app.report.PrivacyMasker
import id.cekiphone.app.ui.i18n.stringsFor
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreCalculatorTest {
  private val json = Json { ignoreUnknownKeys = true }

  private fun loadSpecs(): List<IPhoneSpec> {
    val file = File("src/main/assets/iphone_specs.json")
    assertTrue("iphone_specs.json harus tersedia di src/main/assets", file.exists())
    return json.decodeFromString(file.readText())
  }

  private fun allSafeFor(model: IPhoneSpec?): MutableMap<String, CheckStatus> =
    ChecklistCatalog.activeItemsFor(model)
      .associate { it.id to CheckStatus.SAFE }
      .toMutableMap()

  @Test
  fun rule1_mandatoryIssue_returnsDontBuy() {
    val model = loadSpecs().first { it.id == "iphone-15" }
    val statuses = allSafeFor(model).apply { put("sec_mdm", CheckStatus.ISSUE) }
    val result = ScoreCalculator.evaluate(statuses, model = model)
    assertEquals(VerdictType.DONT_BUY, result.verdict)
    assertEquals(1, result.mandatoryIssues)
  }

  @Test
  fun rule2_mandatoryUnchecked_returnsIncomplete() {
    val model = loadSpecs().first { it.id == "iphone-15" }
    val statuses = allSafeFor(model).apply { put("sec_imei", CheckStatus.UNCHECKED) }
    val result = ScoreCalculator.evaluate(statuses, model = model)
    assertEquals(VerdictType.INCOMPLETE, result.verdict)
    assertEquals(1, result.mandatoryUnchecked)
  }

  @Test
  fun rule3_mandatorySafeWithAnyOtherIssue_returnsNegotiate() {
    val model = loadSpecs().first { it.id == "iphone-15" }
    val statuses = allSafeFor(model).apply {
      put("bat_health", CheckStatus.ISSUE)
      put("disp_truetone", CheckStatus.ISSUE)
      put("cam_flash", CheckStatus.ISSUE)
      put("phys_water", CheckStatus.ISSUE)
    }
    val result = ScoreCalculator.evaluate(statuses, model = model)
    assertEquals(VerdictType.NEGOTIATE, result.verdict)
    assertEquals(4, result.issueCount)
  }

  @Test
  fun rule4_mandatorySafeWithOtherUnchecked_returnsIncomplete() {
    val model = loadSpecs().first { it.id == "iphone-15" }
    val statuses = allSafeFor(model).apply { put("conn_nfc", CheckStatus.UNCHECKED) }
    val result = ScoreCalculator.evaluate(statuses, model = model)
    assertEquals(VerdictType.INCOMPLETE, result.verdict)
    assertEquals(1, result.uncheckedCount)
  }

  @Test
  fun rule5_allApplicableSafe_returnsBuy() {
    val model = loadSpecs().first { it.id == "iphone-15" }
    val result = ScoreCalculator.evaluate(allSafeFor(model), model = model)
    assertEquals(VerdictType.BUY, result.verdict)
    assertEquals(100, result.score)
  }

  @Test
  fun modelFilter_hidesInapplicableItemsOnOldModels() {
    val specs = loadSpecs()
    val iphone2g = specs.first { it.id == "iphone-2g" }
    val ids2g = ChecklistCatalog.activeItemsFor(iphone2g).map { it.id }.toSet()
    assertFalse("btn_wireless" in ids2g)
    assertFalse("conn_nfc" in ids2g)
    assertFalse("disp_truetone" in ids2g)
    assertFalse("bat_cycles" in ids2g)
    assertFalse("disp_biometric" in ids2g)
    assertFalse("cam_flash" in ids2g)
    assertFalse("cam_front" in ids2g)
    assertFalse("unit_parts_history" in ids2g)

    val iphone15 = specs.first { it.id == "iphone-15" }
    val ids15 = ChecklistCatalog.activeItemsFor(iphone15).map { it.id }.toSet()
    assertTrue("bat_cycles" in ids15)
    assertTrue("btn_wireless" in ids15)
    assertTrue("conn_nfc" in ids15)
    assertTrue("disp_truetone" in ids15)
    assertTrue("disp_biometric" in ids15)
  }

  @Test
  fun privacyMasker_masksAllExceptLastFourCharacters() {
    assertEquals("•••••••••••1234", PrivacyMasker.maskLast4("356789012341234", shouldMask = true))
    assertEquals("356789012341234", PrivacyMasker.maskLast4("356789012341234", shouldMask = false))
    assertEquals("••••••WXYZ", PrivacyMasker.maskLast4("ABCDEFWXYZ", shouldMask = true))
    assertEquals("-", PrivacyMasker.maskLast4("   ", shouldMask = true))
  }

  @Test
  fun specsJson_containsAll55RequestedModelsAndWarnings() {
    val specs = loadSpecs()
    assertEquals(55, specs.size)
    val ids = specs.map { it.id }.toSet()
    assertEquals(55, ids.size)
    val requiredIds = listOf(
      "iphone-2g", "iphone-3g", "iphone-3gs", "iphone-4", "iphone-4s",
      "iphone-5", "iphone-5c", "iphone-5s", "iphone-6", "iphone-6-plus",
      "iphone-6s", "iphone-6s-plus", "iphone-se-1", "iphone-7", "iphone-7-plus",
      "iphone-8", "iphone-8-plus", "iphone-x", "iphone-xr", "iphone-xs", "iphone-xs-max",
      "iphone-11", "iphone-11-pro", "iphone-11-pro-max", "iphone-se-2",
      "iphone-12-mini", "iphone-12", "iphone-12-pro", "iphone-12-pro-max",
      "iphone-13-mini", "iphone-13", "iphone-13-pro", "iphone-13-pro-max", "iphone-se-3",
      "iphone-14", "iphone-14-plus", "iphone-14-pro", "iphone-14-pro-max",
      "iphone-15", "iphone-15-plus", "iphone-15-pro", "iphone-15-pro-max",
      "iphone-16", "iphone-16-plus", "iphone-16-pro", "iphone-16-pro-max", "iphone-16e",
      "iphone-17", "iphone-air", "iphone-17-pro", "iphone-17-pro-max", "iphone-17e",
      "iphone-18-pro", "iphone-18-pro-max", "iphone-duo",
    )
    requiredIds.forEach { assertTrue("Model hilang: $it", it in ids) }
    assertNotNull(specs.first { it.id == "iphone-6" }.legacyWarning)
    assertTrue(specs.first { it.id == "iphone-17" }.needsVerification)
  }

  @Test
  fun backupManager_roundTripAndMergeWorkCorrectly() {
    val rec1 = InspectionRecord(
      id = "r1",
      timestampMillis = 1000L,
      modelId = "iphone-15",
      unitName = "iPhone 15 A",
      storage = "128 GB",
      offerPrice = "Rp 9.000.000",
      notes = "Bagus",
      score = 100,
      verdictName = VerdictType.BUY.name,
      statuses = mapOf("sec_icloud" to CheckStatus.SAFE),
    )
    val encoded = BackupManager.encodeBackup(
      history = listOf(rec1),
      themeMode = ThemeMode.DARK,
      maskSensitiveByDefault = false,
      language = AppLanguage.ENGLISH,
      nowMillis = 2000L,
    )
    val decoded = BackupManager.decodeBackup(encoded).getOrThrow()
    assertEquals(ThemeMode.DARK, decoded.themeMode)
    assertEquals(false, decoded.maskSensitiveByDefault)
    assertEquals(AppLanguage.ENGLISH, decoded.language)
    assertEquals(1, decoded.history.size)
    assertEquals("r1", decoded.history.first().id)

    val rec2 = rec1.copy(id = "r2", timestampMillis = 3000L, unitName = "iPhone 15 B")
    val merged = BackupManager.mergeHistory(listOf(rec1), listOf(rec1, rec2))
    assertEquals(2, merged.size)
    assertEquals("r2", merged.first().id)
    assertTrue(BackupManager.decodeBackup("{broken").isFailure)
  }

  @Test
  fun appStrings_supportsIndonesianAndEnglish() {
    val idStrings = stringsFor(AppLanguage.INDONESIAN)
    val enStrings = stringsFor(AppLanguage.ENGLISH)
    assertEquals("Layak Beli", idStrings.verdictTitle(VerdictType.BUY))
    assertEquals("Buy", enStrings.verdictTitle(VerdictType.BUY))
    assertTrue(idStrings.creatorLabel.contains("ramapmks"))
    assertTrue(enStrings.creatorLabel.contains("ramapmks"))
  }
}
