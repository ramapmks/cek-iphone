package id.cekiphone.app.report

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import id.cekiphone.app.data.AppLanguage
import id.cekiphone.app.data.CheckStatus
import id.cekiphone.app.data.ChecklistCatalog
import id.cekiphone.app.data.IPhoneSpec
import id.cekiphone.app.data.InspectionRecord
import id.cekiphone.app.data.ScoreCalculator
import id.cekiphone.app.data.VerdictType
import id.cekiphone.app.ui.i18n.stringsFor
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {
  // Ukuran standar kertas A4 dalam PostScript point (72 dpi)
  private const val PAGE_WIDTH = 595
  private const val PAGE_HEIGHT = 842
  private const val MARGIN_X = 38f
  private const val MARGIN_TOP = 40f
  private const val MARGIN_BOTTOM = 44f
  private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2)

  private data class RenderItem(
    val number: Int,
    val categoryTitle: String,
    val title: String,
    val status: CheckStatus,
    val isMandatory: Boolean,
    val note: String,
  )

  fun buildFileName(record: InspectionRecord): String {
    val safeName = record.unitName
      .lowercase(Locale.ROOT)
      .replace(Regex("[^a-z0-9]+"), "-")
      .trim('-')
      .ifBlank { "iphone" }
    val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date(record.timestampMillis))
    return "laporan-cek-$safeName-$stamp.pdf"
  }

  fun writePdf(
    record: InspectionRecord,
    model: IPhoneSpec?,
    maskSensitive: Boolean,
    outputStream: OutputStream,
    language: AppLanguage = AppLanguage.INDONESIAN,
  ) {
    val document = createPdfDocument(record, model, maskSensitive, language)
    try {
      document.writeTo(outputStream)
    } finally {
      document.close()
    }
  }

  fun shareReport(
    context: Context,
    record: InspectionRecord,
    model: IPhoneSpec?,
    maskSensitive: Boolean,
    language: AppLanguage = AppLanguage.INDONESIAN,
  ) {
    val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
    // Bersihkan file laporan lama agar cache tetap ringan
    reportsDir.listFiles()?.filter { it.isFile && it.name.endsWith(".pdf") }?.forEach {
      if (System.currentTimeMillis() - it.lastModified() > 24 * 60 * 60 * 1000L) {
        it.delete()
      }
    }
    val file = File(reportsDir, buildFileName(record))
    FileOutputStream(file).use { out ->
      writePdf(record, model, maskSensitive, out, language)
    }
    val uri = FileProvider.getUriForFile(
      context,
      "${context.packageName}.fileprovider",
      file,
    )
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "application/pdf"
      putExtra(Intent.EXTRA_STREAM, uri)
      putExtra(Intent.EXTRA_SUBJECT, "Cek iPhone Report - ${record.unitName}")
      putExtra(
        Intent.EXTRA_TEXT,
        if (language == AppLanguage.ENGLISH) "Attached inspection report for ${record.unitName}."
        else "Terlampir laporan hasil pemeriksaan ${record.unitName}.",
      )
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(
      Intent.createChooser(
        shareIntent,
        if (language == AppLanguage.ENGLISH) "Share PDF Report" else "Bagikan Laporan PDF",
      ),
    )
  }

  fun printReport(
    context: Context,
    record: InspectionRecord,
    model: IPhoneSpec?,
    maskSensitive: Boolean,
    language: AppLanguage = AppLanguage.INDONESIAN,
  ) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
    val jobName = "Laporan Cek iPhone - ${record.unitName}"
    val adapter = object : PrintDocumentAdapter() {
      private var cachedBytes: ByteArray? = null

      override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?,
      ) {
        if (cancellationSignal?.isCanceled == true) {
          callback.onLayoutCancelled()
          return
        }
        val info = PrintDocumentInfo.Builder(buildFileName(record))
          .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
          .build()
        callback.onLayoutFinished(info, true)
      }

      override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback,
      ) {
        try {
          if (cancellationSignal?.isCanceled == true) {
            callback.onWriteCancelled()
            return
          }
          val bytes = cachedBytes ?: java.io.ByteArrayOutputStream().use { baos ->
            writePdf(record, model, maskSensitive, baos, language)
            baos.toByteArray()
          }.also { cachedBytes = it }

          FileOutputStream(destination.fileDescriptor).use { out ->
            out.write(bytes)
            out.flush()
          }
          callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
          callback.onWriteFailed(e.message ?: "Failed to print PDF")
        }
      }
    }
    val attributes = PrintAttributes.Builder()
      .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
      .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
      .build()
    printManager.print(jobName, adapter, attributes)
  }

  private fun createPdfDocument(
    record: InspectionRecord,
    model: IPhoneSpec?,
    maskSensitive: Boolean,
    language: AppLanguage,
  ): PdfDocument {
    val s = stringsFor(language)
    val isEn = language == AppLanguage.ENGLISH
    val activeItems = ChecklistCatalog.activeItemsFor(model)
    val scoreResult = ScoreCalculator.evaluate(record.statuses, model = model, items = activeItems)

    // Urutkan item: Bermasalah paling atas, lalu Belum Dicek, lalu Aman
    val sortedItems = activeItems
      .sortedBy { item ->
        when (record.statuses[item.id] ?: CheckStatus.UNCHECKED) {
          CheckStatus.ISSUE -> 0
          CheckStatus.UNCHECKED -> 1
          CheckStatus.SAFE -> 2
        }
      }
      .mapIndexed { idx, item ->
        RenderItem(
          number = idx + 1,
          categoryTitle = s.categoryTitle(item.category),
          title = s.itemTitle(item.id, item.resolvedTitle(model)),
          status = record.statuses[item.id] ?: CheckStatus.UNCHECKED,
          isMandatory = item.isMandatory,
          note = record.itemNotes[item.id].orEmpty().trim(),
        )
      }

    val localeTag = if (isEn) "en-US" else "id-ID"
    val dateLabel = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.forLanguageTag(localeTag))
      .format(Date(record.timestampMillis))

    val document = PdfDocument()
    val maxY = PAGE_HEIGHT - MARGIN_BOTTOM

    // Paint definitions (selalu kontras tinggi di latar putih A4)
    val inkPrimary = Color.parseColor("#111827")
    val inkSecondary = Color.parseColor("#4B5563")
    val borderColor = Color.parseColor("#D1D5DB")
    val surfaceLight = Color.parseColor("#F3F4F6")
    val safeColor = Color.parseColor("#15803D")
    val safeBg = Color.parseColor("#DCFCE7")
    val warnColor = Color.parseColor("#B45309")
    val warnBg = Color.parseColor("#FEF3C7")
    val dangerColor = Color.parseColor("#B91C1C")
    val dangerBg = Color.parseColor("#FEE2E2")
    val neutralColor = Color.parseColor("#374151")
    val neutralBg = Color.parseColor("#E5E7EB")
    val accentColor = Color.parseColor("#0B4F6C")

    val bgPaint = Paint().apply { color = Color.WHITE }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 0.8f
      color = borderColor
    }
    val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = inkPrimary
      textSize = 18f
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = accentColor
      textSize = 11.5f
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = inkPrimary
      textSize = 9.5f
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    val bodyBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = inkPrimary
      textSize = 9.5f
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val smallPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = inkSecondary
      textSize = 8.2f
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = inkSecondary
      textSize = 8f
    }

    val pages = mutableListOf<PdfDocument.Page>()
    var pageNumber = 1
    var currentPage = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
    pages.add(currentPage)
    var canvas = currentPage.canvas
    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)
    var y = MARGIN_TOP

    fun drawFooter(c: Canvas, num: Int) {
      c.drawLine(MARGIN_X, PAGE_HEIGHT - 30f, PAGE_WIDTH - MARGIN_X, PAGE_HEIGHT - 30f, strokePaint)
      val leftText = if (isEn) "Cek iPhone (Offline) • Manual Inspection Report • by ramapmks" else "Cek iPhone (Offline) • Laporan Pemeriksaan Manual • oleh ramapmks"
      val rightText = if (isEn) "Page $num" else "Halaman $num"
      c.drawText(leftText, MARGIN_X, PAGE_HEIGHT - 18f, footerPaint)
      val rw = footerPaint.measureText(rightText)
      c.drawText(rightText, PAGE_WIDTH - MARGIN_X - rw, PAGE_HEIGHT - 18f, footerPaint)
    }

    fun newPage() {
      drawFooter(canvas, pageNumber)
      document.finishPage(currentPage)
      pageNumber++
      currentPage = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
      pages.add(currentPage)
      canvas = currentPage.canvas
      canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)
      y = MARGIN_TOP
      val contTitle = if (isEn) "Used iPhone Inspection Report (continued) — ${record.unitName}" else "Laporan Pemeriksaan iPhone Bekas (lanjutan) — ${record.unitName}"
      canvas.drawText(contTitle, MARGIN_X, y + 8f, smallPaint)
      y += 18f
      canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, strokePaint)
      y += 12f
    }

    fun ensureSpace(needed: Float) {
      if (y + needed > maxY) newPage()
    }

    fun staticLayout(text: String, paint: TextPaint, width: Int): StaticLayout =
      StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(20))
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setLineSpacing(1.5f, 1.0f)
        .setIncludePad(false)
        .build()

    // 1. HEADER
    fillPaint.color = accentColor
    canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 4f, fillPaint)
    y += 22f
    canvas.drawText(if (isEn) "Used iPhone Inspection Report" else "Laporan Pemeriksaan iPhone Bekas", MARGIN_X, y, titlePaint)
    y += 16f
    canvas.drawText(if (isEn) "Date & Time: $dateLabel" else "Tanggal & Jam: $dateLabel", MARGIN_X, y, smallPaint)
    val privacyNote = when {
      maskSensitive && isEn -> "IMEI & Serial masked (last 4 digits)"
      maskSensitive -> "IMEI & Nomor Seri disamarkan (4 digit terakhir)"
      isEn -> "IMEI & Serial shown in full"
      else -> "IMEI & Nomor Seri ditampilkan penuh"
    }
    val pnw = smallPaint.measureText(privacyNote)
    canvas.drawText(privacyNote, PAGE_WIDTH - MARGIN_X - pnw, y, smallPaint)
    y += 14f
    canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, strokePaint)
    y += 14f

    // 2. KESIMPULAN / VONIS
    val (vColor, vBg) = when (scoreResult.verdict) {
      VerdictType.BUY -> safeColor to safeBg
      VerdictType.NEGOTIATE -> warnColor to warnBg
      VerdictType.DONT_BUY -> dangerColor to dangerBg
      VerdictType.INCOMPLETE -> neutralColor to neutralBg
    }
    val localizedReason = s.verdictReason(
      verdict = scoreResult.verdict,
      mandatoryIssues = scoreResult.mandatoryIssues,
      mandatoryUnchecked = scoreResult.mandatoryUnchecked,
      optionalIssues = scoreResult.issueCount - scoreResult.mandatoryIssues,
      optionalUnchecked = scoreResult.uncheckedCount - scoreResult.mandatoryUnchecked,
      totalItems = scoreResult.totalItems,
      idFallback = scoreResult.reason,
    )
    val reasonLayout = staticLayout(localizedReason, bodyPaint, (CONTENT_WIDTH - 130f).toInt())
    val verdictBoxHeight = maxOf(56f, 34f + reasonLayout.height)
    fillPaint.color = vBg
    val vRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + verdictBoxHeight)
    canvas.drawRoundRect(vRect, 8f, 8f, fillPaint)
    strokePaint.color = vColor
    canvas.drawRoundRect(vRect, 8f, 8f, strokePaint)
    strokePaint.color = borderColor

    val vTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = vColor
      textSize = 14f
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val verdictPrefix = if (isEn) "VERDICT" else "KESIMPULAN"
    canvas.drawText("$verdictPrefix: ${s.verdictTitle(scoreResult.verdict).uppercase(Locale.ROOT)}", MARGIN_X + 12f, y + 20f, vTitlePaint)
    canvas.save()
    canvas.translate(MARGIN_X + 12f, y + 28f)
    reasonLayout.draw(canvas)
    canvas.restore()

    val scoreText = "${scoreResult.score}/100"
    val scorePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = vColor
      textSize = 20f
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val sw = scorePaint.measureText(scoreText)
    canvas.drawText(scoreText, PAGE_WIDTH - MARGIN_X - 14f - sw, y + 28f, scorePaint)
    val subCounts = "${scoreResult.safeCount} ${s.safe} • ${scoreResult.issueCount} ${s.issueShort} • ${scoreResult.uncheckedCount} ${s.uncheckedShort}"
    val scw = smallPaint.measureText(subCounts)
    canvas.drawText(subCounts, PAGE_WIDTH - MARGIN_X - 14f - scw, y + 43f, smallPaint)
    y += verdictBoxHeight + 16f

    // 3. DATA UNIT & BATERAI
    canvas.drawText(if (isEn) "UNIT & BATTERY DETAILS" else "DATA UNIT & BATERAI", MARGIN_X, y, sectionPaint)
    y += 8f
    val maskedImei = PrivacyMasker.maskLast4(record.imei, maskSensitive)
    val maskedSerial = PrivacyMasker.maskLast4(record.serialNumber, maskSensitive)
    val batteryText = buildString {
      if (record.batteryHealth.isNotBlank()) {
        append(record.batteryHealth.trim())
        if (!record.batteryHealth.contains("%")) append("%")
      } else {
        append("-")
      }
      if (record.batteryCycles.isNotBlank()) {
        append(if (isEn) "  |  Cycles: ${record.batteryCycles.trim()}" else "  |  Siklus: ${record.batteryCycles.trim()}")
      }
    }
    val infoPairs = listOf(
      (if (isEn) "Model / Unit" else "Model / Unit") to record.unitName.ifBlank { "-" },
      (if (isEn) "Storage" else "Kapasitas") to record.storage.ifBlank { "-" },
      (if (isEn) "Color" else "Warna") to record.color.ifBlank { "-" },
      (if (isEn) "Offer Price" else "Harga Penawaran") to record.offerPrice.ifBlank { "-" },
      (if (isEn) "Seller Name" else "Nama Penjual") to record.sellerName.ifBlank { "-" },
      (if (isEn) "Battery Health" else "Kesehatan Baterai") to batteryText,
      "IMEI" to maskedImei,
      (if (isEn) "Serial Number" else "Nomor Seri") to maskedSerial,
    )
    val rowH = 18f
    val infoBoxH = ((infoPairs.size + 1) / 2) * rowH + 14f
    fillPaint.color = surfaceLight
    val infoRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + infoBoxH)
    canvas.drawRoundRect(infoRect, 6f, 6f, fillPaint)
    canvas.drawRoundRect(infoRect, 6f, 6f, strokePaint)

    val halfW = CONTENT_WIDTH / 2f
    infoPairs.forEachIndexed { idx, (label, value) ->
      val col = idx % 2
      val row = idx / 2
      val rx = MARGIN_X + 10f + (col * halfW)
      val ry = y + 17f + (row * rowH)
      canvas.drawText("$label:", rx, ry, smallPaint)
      val valX = rx + 82f
      val clippedValue = if (value.length > 26) value.take(25) + "…" else value
      canvas.drawText(clippedValue, valX, ry, bodyBoldPaint)
    }
    y += infoBoxH + 10f

    if (record.notes.isNotBlank()) {
      val noteLayout = staticLayout("Catatan Umum: ${record.notes}", bodyPaint, CONTENT_WIDTH.toInt() - 16)
      ensureSpace(noteLayout.height + 16f)
      val nRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + noteLayout.height + 12f)
      canvas.drawRoundRect(nRect, 6f, 6f, strokePaint)
      canvas.save()
      canvas.translate(MARGIN_X + 8f, y + 6f)
      noteLayout.draw(canvas)
      canvas.restore()
      y += noteLayout.height + 22f
    } else {
      y += 8f
    }

    // 4. SEMUA ITEM CHECKLIST (bermasalah diurutkan paling atas)
    ensureSpace(40f)
    canvas.drawText(
      if (isEn) "CHECKLIST DETAILS (Issues Listed First)" else "RINCIAN CHECKLIST (Item Bermasalah di Paling Atas)",
      MARGIN_X, y, sectionPaint,
    )
    y += 10f

    // Header tabel
    fillPaint.color = accentColor
    canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 20f, fillPaint)
    val thPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      textSize = 8.5f
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    canvas.drawText("#", MARGIN_X + 6f, y + 13.5f, thPaint)
    canvas.drawText(if (isEn) "Inspection Item & Note" else "Item Pemeriksaan & Catatan", MARGIN_X + 26f, y + 13.5f, thPaint)
    canvas.drawText("Status", PAGE_WIDTH - MARGIN_X - 74f, y + 13.5f, thPaint)
    y += 20f

    sortedItems.forEach { item ->
      val textWidth = (CONTENT_WIDTH - 115f).toInt()
      val titlePrefix = if (item.isMandatory) "[${s.mandatoryBadge}] " else ""
      val itemTitleLayout = staticLayout("$titlePrefix${item.title}", bodyBoldPaint, textWidth)
      val metaText = buildString {
        append(item.categoryTitle)
        if (item.note.isNotBlank()) {
          append("\n${s.notePrefix} ${item.note}")
        }
      }
      val metaLayout = staticLayout(metaText, smallPaint, textWidth)
      val neededH = itemTitleLayout.height + metaLayout.height + 12f
      ensureSpace(neededH)

      val rowBg = when (item.status) {
        CheckStatus.ISSUE -> dangerBg
        CheckStatus.UNCHECKED -> Color.WHITE
        CheckStatus.SAFE -> if (item.number % 2 == 0) surfaceLight else Color.WHITE
      }
      fillPaint.color = rowBg
      canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + neededH, fillPaint)
      canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + neededH, strokePaint)

      canvas.drawText(item.number.toString(), MARGIN_X + 6f, y + 14f, smallPaint)

      canvas.save()
      canvas.translate(MARGIN_X + 26f, y + 5f)
      itemTitleLayout.draw(canvas)
      canvas.translate(0f, itemTitleLayout.height.toFloat() + 2f)
      metaLayout.draw(canvas)
      canvas.restore()

      val statusColor = when (item.status) {
        CheckStatus.SAFE -> safeColor
        CheckStatus.ISSUE -> dangerColor
        CheckStatus.UNCHECKED -> neutralColor
      }
      val stPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = statusColor
        textSize = 8.5f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      }
      canvas.drawText(s.statusLabel(item.status), PAGE_WIDTH - MARGIN_X - 74f, y + 15f, stPaint)
      y += neededH
    }

    y += 18f

    // 5. BLOK PENJUAL, HARGA & TANDA TANGAN
    ensureSpace(125f)
    canvas.drawText(if (isEn) "TRANSACTION SIGN-OFF" else "PENGESAHAN TRANSAKSI", MARGIN_X, y, sectionPaint)
    y += 10f
    canvas.drawText(
      (if (isEn) "Seller Name: " else "Nama Penjual: ") + record.sellerName.ifBlank { "_______________________" },
      MARGIN_X, y + 12f, bodyPaint,
    )
    val priceLine = (if (isEn) "Agreed Price: " else "Harga Disepakati: ") + record.offerPrice.ifBlank { "Rp _________________" }
    val pw = bodyPaint.measureText(priceLine)
    canvas.drawText(priceLine, PAGE_WIDTH - MARGIN_X - pw, y + 12f, bodyPaint)
    y += 30f

    val sigBoxW = (CONTENT_WIDTH - 40f) / 2f
    val sigY = y
    canvas.drawText(if (isEn) "Buyer," else "Pembeli,", MARGIN_X + 20f, sigY, bodyBoldPaint)
    canvas.drawText(if (isEn) "Seller," else "Penjual,", MARGIN_X + sigBoxW + 60f, sigY, bodyBoldPaint)
    val lineY = sigY + 56f
    canvas.drawLine(MARGIN_X + 12f, lineY, MARGIN_X + sigBoxW - 12f, lineY, strokePaint)
    canvas.drawLine(MARGIN_X + sigBoxW + 52f, lineY, PAGE_WIDTH - MARGIN_X - 12f, lineY, strokePaint)
    canvas.drawText("( ________________________ )", MARGIN_X + 18f, lineY + 13f, smallPaint)
    val sellerSigName = if (record.sellerName.isNotBlank()) "( ${record.sellerName} )" else "( ________________________ )"
    canvas.drawText(sellerSigName, MARGIN_X + sigBoxW + 58f, lineY + 13f, smallPaint)

    y = lineY + 26f
    canvas.drawText(
      "Catatan: Laporan ini merupakan hasil pemeriksaan manual menggunakan panduan aplikasi Cek iPhone, bukan diagnosis otomatis perangkat.",
      MARGIN_X,
      y,
      smallPaint,
    )

    drawFooter(canvas, pageNumber)
    document.finishPage(currentPage)
    return document
  }
}
