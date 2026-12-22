package id.cekiphone.app.data

object ScoreCalculator {
  fun evaluate(
    statuses: Map<String, CheckStatus>,
    items: List<CheckItem> = ChecklistCatalog.items,
  ): ScoreResult {
    var safeCount = 0
    var issueCount = 0
    var uncheckedCount = 0

    val mandatoryItems = items.filter { it.isMandatory }
    var mandatorySafe = 0
    val failedMandatoryTitles = mutableListOf<String>()
    val uncheckedMandatoryTitles = mutableListOf<String>()
    val issueTitles = mutableListOf<String>()

    for (item in items) {
      val status = statuses[item.id] ?: CheckStatus.UNCHECKED
      when (status) {
        CheckStatus.SAFE -> {
          safeCount++
          if (item.isMandatory) mandatorySafe++
        }
        CheckStatus.ISSUE -> {
          issueCount++
          issueTitles.add(item.title)
          if (item.isMandatory) failedMandatoryTitles.add(item.title)
        }
        CheckStatus.UNCHECKED -> {
          uncheckedCount++
          if (item.isMandatory) uncheckedMandatoryTitles.add(item.title)
        }
      }
    }

    val totalItems = items.size
    val mandatoryIssues = failedMandatoryTitles.size
    val mandatoryUnchecked = uncheckedMandatoryTitles.size
    val optionalIssues = issueCount - mandatoryIssues
    val optionalUnchecked = uncheckedCount - mandatoryUnchecked

    val score = if (totalItems == 0) 0 else (safeCount * 100) / totalItems

    val (verdict, reason) = when {
      // Aturan 1: Gagal satu item wajib = Jangan Beli
      mandatoryIssues > 0 -> {
        VerdictType.DONT_BUY to "Gagal di $mandatoryIssues item Keamanan (Wajib). Risiko tinggi terkunci atau bermasalah secara hukum/sinyal."
      }
      // Aturan 2: Ada item wajib yang belum dicek -> JANGAN pernah tampilkan "Layak Beli"
      mandatoryUnchecked > 0 -> {
        VerdictType.INCOMPLETE to "Masih ada $mandatoryUnchecked item Keamanan (Wajib) yang belum dicek. Selesaikan dulu sebelum memutuskan membeli."
      }
      // Aturan 3: Semua wajib aman, evaluasi minus fisik/fungsi
      optionalIssues >= 4 || (optionalIssues > 0 && optionalUnchecked == 0 && score < 60) -> {
        VerdictType.DONT_BUY to "Semua item wajib aman, tetapi ditemukan $optionalIssues masalah fisik/fungsi yang cukup banyak."
      }
      optionalIssues in 1..3 -> {
        val extra = if (optionalUnchecked > 0) " Masih ada $optionalUnchecked item belum dicek." else ""
        VerdictType.NEGOTIATE to "Item wajib aman, namun ada $optionalIssues minus yang bisa dijadikan bahan nego harga.$extra"
      }
      optionalUnchecked > 0 -> {
        VerdictType.INCOMPLETE to "Semua item wajib aman dan belum ada minus, tetapi $optionalUnchecked item pemeriksaan lain belum dicek."
      }
      else -> {
        VerdictType.BUY to "Seluruh $totalItems item (termasuk $mandatorySafe item Keamanan Wajib) lolos tanpa masalah."
      }
    }

    return ScoreResult(
      score = score,
      verdict = verdict,
      reason = reason,
      totalItems = totalItems,
      safeCount = safeCount,
      issueCount = issueCount,
      uncheckedCount = uncheckedCount,
      mandatoryTotal = mandatoryItems.size,
      mandatorySafe = mandatorySafe,
      mandatoryIssues = mandatoryIssues,
      mandatoryUnchecked = mandatoryUnchecked,
      failedMandatoryTitles = failedMandatoryTitles,
      uncheckedMandatoryTitles = uncheckedMandatoryTitles,
      issueTitles = issueTitles,
    )
  }
}
