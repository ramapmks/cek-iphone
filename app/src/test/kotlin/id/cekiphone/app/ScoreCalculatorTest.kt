package id.cekiphone.app

import id.cekiphone.app.data.CheckStatus
import id.cekiphone.app.data.ChecklistCatalog
import id.cekiphone.app.data.IPhoneSpec
import id.cekiphone.app.data.ScoreCalculator
import id.cekiphone.app.data.VerdictType
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreCalculatorTest {
  private fun allSafe(): MutableMap<String, CheckStatus> =
    ChecklistCatalog.items.associate { it.id to CheckStatus.SAFE }.toMutableMap()

  @Test
  fun allItemsSafe_returnsBuyAndFullScore() {
    val result = ScoreCalculator.evaluate(allSafe())
    assertEquals(VerdictType.BUY, result.verdict)
    assertEquals(100, result.score)
    assertEquals(0, result.issueCount)
    assertEquals(0, result.uncheckedCount)
  }

  @Test
  fun singleMandatoryIssue_alwaysReturnsDontBuy() {
    val statuses = allSafe().apply {
      put("sec_mdm", CheckStatus.ISSUE)
    }
    val result = ScoreCalculator.evaluate(statuses)
    assertEquals(VerdictType.DONT_BUY, result.verdict)
    assertEquals(1, result.mandatoryIssues)
    assertTrue(result.failedMandatoryTitles.isNotEmpty())
  }

  @Test
  fun singleMandatoryUnchecked_neverReturnsBuy() {
    val statuses = allSafe().apply {
      put("sec_imei", CheckStatus.UNCHECKED)
    }
    val result = ScoreCalculator.evaluate(statuses)
    assertNotEquals(VerdictType.BUY, result.verdict)
    assertEquals(VerdictType.INCOMPLETE, result.verdict)
    assertEquals(1, result.mandatoryUnchecked)
  }

  @Test
  fun mandatorySafeWithTwoOptionalIssues_returnsNegotiate() {
    val statuses = allSafe().apply {
      put("bat_health", CheckStatus.ISSUE)
      put("phys_body", CheckStatus.ISSUE)
    }
    val result = ScoreCalculator.evaluate(statuses)
    assertEquals(VerdictType.NEGOTIATE, result.verdict)
    assertEquals(2, result.issueCount)
  }

  @Test
  fun mandatorySafeWithFourOptionalIssues_returnsDontBuy() {
    val statuses = allSafe().apply {
      put("bat_health", CheckStatus.ISSUE)
      put("disp_truetone", CheckStatus.ISSUE)
      put("cam_flash", CheckStatus.ISSUE)
      put("phys_water", CheckStatus.ISSUE)
    }
    val result = ScoreCalculator.evaluate(statuses)
    assertEquals(VerdictType.DONT_BUY, result.verdict)
    assertEquals(4, result.issueCount)
  }

  @Test
  fun mandatorySafeWithNoIssuesButUncheckedOptional_returnsIncomplete() {
    val statuses = allSafe().apply {
      put("conn_nfc", CheckStatus.UNCHECKED)
    }
    val result = ScoreCalculator.evaluate(statuses)
    assertEquals(VerdictType.INCOMPLETE, result.verdict)
    assertEquals(1, result.uncheckedCount)
  }

  @Test
  fun specsJsonAsset_parsesCleanlyAndContainsExpectedSeries() {
    val file = File("src/main/assets/iphone_specs.json")
    assertTrue("iphone_specs.json harus tersedia di src/main/assets", file.exists())
    val specs = Json { ignoreUnknownKeys = true }.decodeFromString<List<IPhoneSpec>>(file.readText())
    assertTrue(specs.size >= 15)
    val ids = specs.map { it.id }.toSet()
    assertTrue("iphone-11" in ids)
    assertTrue("iphone-16e" in ids)
    assertTrue("iphone-17" in ids)
    assertTrue("iphone-17-air" in ids)
    assertTrue("iphone-17e" in ids)
    assertTrue("iphone-18-pro" in ids)
    assertTrue("iphone-duo" in ids)
  }
}
