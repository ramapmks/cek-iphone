package id.cekiphone.app.data

object ScoreCalculator {
  fun evaluate(
    statuses: Map<String, CheckStatus>,
    model: IPhoneSpec? = null,
    items: List<CheckItem> = ChecklistCatalog.activeItemsFor(model),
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
      val label = item.resolvedTitle(model)
      when (status) {
        CheckStatus.SAFE -> {
          safeCount++
          if (item.isMandatory) mandatorySafe++
        }
        CheckStatus.ISSUE -> {
          issueCount++
          issueTitles.add(label)
          if (item.isMandatory) failedMandatoryTitles.add(label)
        }
        CheckStatus.UNCHECKED -> {
          uncheckedCount++
          if (item.isMandatory) uncheckedMandatoryTitles.add(label)
        }
      }
    }

    val totalItems = items.size
    val mandatoryIssues = failedMandatoryTitles.size
    val mandatoryUnchecked = uncheckedMandatoryTitles.size
    val optionalIssues = issueCount - mandatoryIssues
    val optionalUnchecked = uncheckedCount - mandatoryUnchecked

    val score = if (totalItems == 0) 0 else (safeCount * 100) / totalItems

    // Aturan penilaian eksak (Bagian C):
    // 1. Ada item Keamanan bermasalah -> "Jangan Beli"
    // 2. Ada item Keamanan belum dicek -> "Belum Lengkap"
    // 3. Keamanan aman, ada item lain bermasalah -> "Nego"
    // 4. Keamanan aman, ada item lain belum dicek -> "Belum Lengkap"
    // 5. Semua aman -> "Layak Beli"
    val (verdict, reason) = when {
      mandatoryIssues > 0 -> {
        VerdictType.DONT_BUY to
          "Ada $mandatoryIssues item Keamanan (Wajib) yang bermasalah. Jangan lanjutkan transaksi."
      }
      mandatoryUnchecked > 0 -> {
        VerdictType.INCOMPLETE to
          "Masih ada $mandatoryUnchecked item Keamanan (Wajib) yang belum dicek."
      }
      optionalIssues > 0 -> {
        val extra = if (optionalUnchecked > 0) " ($optionalUnchecked item lain juga belum dicek.)" else ""
        VerdictType.NEGOTIATE to
          "Keamanan wajib aman, tetapi ditemukan $optionalIssues item lain yang bermasalah untuk bahan negosiasi.$extra"
      }
      optionalUnchecked > 0 -> {
        VerdictType.INCOMPLETE to
          "Keamanan wajib aman, tetapi masih ada $optionalUnchecked item lain yang belum dicek."
      }
      else -> {
        VerdictType.BUY to
          "Seluruh $totalItems item yang berlaku untuk model ini dinyatakan aman."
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
