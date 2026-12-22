package id.cekiphone.app.report

object PrivacyMasker {
  /**
   * Menyamarkan nilai sensitif (IMEI / Nomor Seri) sehingga hanya 4 karakter terakhir terlihat.
   * Jika panjang <= 4 karakter, tampilkan apa adanya hanya jika kosong/strip; selain itu samarkan.
   */
  fun maskLast4(value: String, shouldMask: Boolean = true): String {
    val trimmed = value.trim()
    if (trimmed.isEmpty()) return "-"
    if (!shouldMask) return trimmed
    if (trimmed.length <= 4) return "•".repeat(trimmed.length)
    val hiddenCount = trimmed.length - 4
    return "•".repeat(hiddenCount) + trimmed.takeLast(4)
  }
}
