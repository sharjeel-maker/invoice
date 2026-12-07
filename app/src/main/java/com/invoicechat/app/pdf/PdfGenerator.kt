package com.invoicechat.app.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.invoicechat.app.data.local.entity.BusinessProfileEntity
import com.invoicechat.app.data.repository.DocumentWithDetails
import com.invoicechat.app.data.model.DocStatus
import com.invoicechat.app.data.model.DocType
import com.invoicechat.app.util.NumberToWords
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerator {

    // A4 Standard Dimensions at 72 dpi (595 x 842)
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    fun generatePdf(
        context: Context,
        details: DocumentWithDetails,
        profile: BusinessProfileEntity
    ): File {
        val pdfDoc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = pdfDoc.startPage(pageInfo)
        val canvas = page.canvas

        val doc = details.document
        val client = details.client
        val items = details.items

        val accentColorInt = try {
            Color.parseColor(profile.accentColorHex)
        } catch (e: Exception) {
            Color.parseColor("#0067FF")
        }

        val primaryPaint = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val headerPaint = Paint().apply {
            isAntiAlias = true
            color = accentColorInt
            style = Paint.Style.FILL
        }

        val textWhitePaint = Paint().apply {
            isAntiAlias = true
            color = Color.WHITE
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

        // 1. TOP HEADER ACCENT BANNER
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 120f, headerPaint)

        // Business Logo / Title
        var startX = 30f
        var logoBitmap = loadBitmapFromUri(context, profile.logoUri)
        if (logoBitmap != null) {
            val scaledLogo = Bitmap.createScaledBitmap(logoBitmap, 70, 70, true)
            canvas.drawBitmap(scaledLogo, 30f, 25f, null)
            startX = 110f
        }

        // Business Name & TRN on Header
        textWhitePaint.textSize = 18f
        textWhitePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(profile.name, startX, 45f, textWhitePaint)

        textWhitePaint.textSize = 10f
        textWhitePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("TRN: ${profile.trn}", startX, 65f, textWhitePaint)
        canvas.drawText("${profile.address} | ${profile.phone}", startX, 82f, textWhitePaint)

        // Document Title Banner on Top Right
        val titleText = if (doc.docType == DocType.INVOICE) {
            if (doc.isBilingual) "TAX INVOICE / فاتورة ضريبية" else "TAX INVOICE"
        } else {
            if (doc.isBilingual) "PRICE QUOTE / عرض سعر" else "PRICE QUOTE"
        }

        textWhitePaint.textSize = 16f
        textWhitePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val titleWidth = textWhitePaint.measureText(titleText)
        canvas.drawText(titleText, PAGE_WIDTH - titleWidth - 30f, 45f, textWhitePaint)

        textWhitePaint.textSize = 11f
        val numText = "${doc.docNumber}"
        val numWidth = textWhitePaint.measureText(numText)
        canvas.drawText(numText, PAGE_WIDTH - numWidth - 30f, 68f, textWhitePaint)

        // 2. DOCUMENT & CLIENT INFO BOX
        var y = 145f

        // Document Details (Left Box)
        primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        primaryPaint.textSize = 11f
        canvas.drawText("DOCUMENT DETAILS", 30f, y, primaryPaint)

        primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        primaryPaint.textSize = 9.5f
        y += 18f
        canvas.drawText("Issue Date: ${dateFormat.format(Date(doc.issueDate))}", 30f, y, primaryPaint)
        y += 15f
        canvas.drawText("Due Date: ${dateFormat.format(Date(doc.dueDate))}", 30f, y, primaryPaint)
        if (doc.docType == DocType.QUOTE && doc.validUntilDate != null) {
            y += 15f
            canvas.drawText("Valid Until: ${dateFormat.format(Date(doc.validUntilDate))}", 30f, y, primaryPaint)
        }
        y += 15f
        canvas.drawText("Currency: ${doc.currency}", 30f, y, primaryPaint)

        // Client Details (Right Box)
        var clientY = 145f
        primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        primaryPaint.textSize = 11f
        canvas.drawText("BILL TO / CLIENT", 320f, clientY, primaryPaint)

        primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        primaryPaint.textSize = 9.5f
        clientY += 18f
        canvas.drawText("Name: ${client?.name ?: "N/A"}", 320f, clientY, primaryPaint)
        if (!client?.company.isNullOrEmpty()) {
            clientY += 15f
            canvas.drawText("Company: ${client?.company}", 320f, clientY, primaryPaint)
        }
        if (!client?.trn.isNullOrEmpty()) {
            clientY += 15f
            canvas.drawText("TRN: ${client?.trn}", 320f, clientY, primaryPaint)
        }
        if (!client?.whatsappNumber.isNullOrEmpty()) {
            clientY += 15f
            canvas.drawText("WhatsApp: ${client?.whatsappNumber}", 320f, clientY, primaryPaint)
        }
        if (!client?.address.isNullOrEmpty()) {
            clientY += 15f
            canvas.drawText("Address: ${client?.address}", 320f, clientY, primaryPaint)
        }

        y = maxOf(y, clientY) + 25f

        // 3. ITEMS TABLE
        val tableHeaderPaint = Paint().apply {
            color = Color.parseColor("#F1F5F9")
            style = Paint.Style.FILL
        }

        canvas.drawRect(30f, y, PAGE_WIDTH - 30f, y + 25f, tableHeaderPaint)

        primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        primaryPaint.textSize = 10f
        canvas.drawText("Description", 40f, y + 17f, primaryPaint)
        canvas.drawText("Qty", 320f, y + 17f, primaryPaint)
        canvas.drawText("Unit Price", 380f, y + 17f, primaryPaint)
        canvas.drawText("Discount", 460f, y + 17f, primaryPaint)
        canvas.drawText("Total (${doc.currency})", 510f, y + 17f, primaryPaint)

        y += 25f

        // Table Rows
        primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        primaryPaint.textSize = 9.5f

        val linePaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            strokeWidth = 1f
        }

        for (item in items) {
            y += 20f
            // Description truncated if needed
            val desc = if (item.description.length > 45) item.description.substring(0, 42) + "..." else item.description
            canvas.drawText(desc, 40f, y, primaryPaint)
            canvas.drawText("${item.quantity} ${item.unit}", 320f, y, primaryPaint)
            canvas.drawText(String.format(Locale.ENGLISH, "%.2f", item.unitPrice), 380f, y, primaryPaint)
            canvas.drawText(String.format(Locale.ENGLISH, "%.2f", item.discountAmount), 460f, y, primaryPaint)
            canvas.drawText(String.format(Locale.ENGLISH, "%.2f", item.lineTotal), 510f, y, primaryPaint)

            y += 5f
            canvas.drawLine(30f, y, PAGE_WIDTH - 30f, y, linePaint)
        }

        y += 20f

        // 4. FINANCIAL TOTALS SUMMARY (Right aligned box)
        val totalsX = 350f
        primaryPaint.textSize = 10f

        canvas.drawText("Subtotal:", totalsX, y, primaryPaint)
        canvas.drawText("${doc.currency} ${String.format(Locale.ENGLISH, "%.2f", doc.subtotal)}", PAGE_WIDTH - 120f, y, primaryPaint)

        if (doc.documentDiscountAmount > 0) {
            y += 18f
            canvas.drawText("Discount:", totalsX, y, primaryPaint)
            canvas.drawText("- ${doc.currency} ${String.format(Locale.ENGLISH, "%.2f", doc.documentDiscountAmount)}", PAGE_WIDTH - 120f, y, primaryPaint)
        }

        if (doc.vatEnabled) {
            y += 18f
            canvas.drawText("VAT (${doc.vatRatePercent.toInt()}%):", totalsX, y, primaryPaint)
            canvas.drawText("${doc.currency} ${String.format(Locale.ENGLISH, "%.2f", doc.vatAmount)}", PAGE_WIDTH - 120f, y, primaryPaint)
        }

        y += 22f
        // Grand Total Accent Line
        canvas.drawRect(totalsX - 10f, y - 15f, PAGE_WIDTH - 30f, y + 10f, headerPaint)

        textWhitePaint.textSize = 11f
        textWhitePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Grand Total:", totalsX, y, textWhitePaint)
        canvas.drawText("${doc.currency} ${String.format(Locale.ENGLISH, "%.2f", doc.grandTotal)}", PAGE_WIDTH - 120f, y, textWhitePaint)

        if (details.totalPaid > 0) {
            y += 28f
            primaryPaint.color = Color.parseColor("#16A34A") // Green
            primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Amount Paid:", totalsX, y, primaryPaint)
            canvas.drawText("${doc.currency} ${String.format(Locale.ENGLISH, "%.2f", details.totalPaid)}", PAGE_WIDTH - 120f, y, primaryPaint)

            y += 18f
            primaryPaint.color = Color.parseColor("#DC2626") // Red
            canvas.drawText("Balance Due:", totalsX, y, primaryPaint)
            canvas.drawText("${doc.currency} ${String.format(Locale.ENGLISH, "%.2f", details.balanceDue)}", PAGE_WIDTH - 120f, y, primaryPaint)
            primaryPaint.color = Color.BLACK
        }

        // 5. AMOUNT IN WORDS BOX (Left side)
        y += 35f
        val amountWords = NumberToWords.convert(doc.grandTotal, doc.currency)
        primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        primaryPaint.textSize = 10f
        canvas.drawText("Amount in Words:", 30f, y - 40f, primaryPaint)

        primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        primaryPaint.textSize = 9.5f
        canvas.drawText(amountWords, 30f, y - 25f, primaryPaint)

        // 6. BANK DETAILS & TERMS
        val boxPaint = Paint().apply {
            color = Color.parseColor("#F8FAFC")
            style = Paint.Style.FILL
        }
        val strokePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        canvas.drawRoundRect(RectF(30f, y, 320f, y + 100f), 8f, 8f, boxPaint)
        canvas.drawRoundRect(RectF(30f, y, 320f, y + 100f), 8f, 8f, strokePaint)

        primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        primaryPaint.textSize = 10f
        canvas.drawText("BANK PAYMENT DETAILS", 40f, y + 20f, primaryPaint)

        primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        primaryPaint.textSize = 9f
        canvas.drawText("Bank: ${profile.bankName}", 40f, y + 38f, primaryPaint)
        canvas.drawText("Account: ${profile.accountName}", 40f, y + 53f, primaryPaint)
        canvas.drawText("IBAN: ${profile.iban}", 40f, y + 68f, primaryPaint)
        canvas.drawText("Terms: ${profile.paymentTermsDefault}", 40f, y + 83f, primaryPaint)

        // 7. SIGNATURE / STAMP BOX (Right side)
        var stampBitmap = loadBitmapFromUri(context, profile.signatureUri)
        if (stampBitmap != null) {
            val scaledStamp = Bitmap.createScaledBitmap(stampBitmap, 120, 60, true)
            canvas.drawBitmap(scaledStamp, PAGE_WIDTH - 160f, y + 10f, null)
        }
        primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        primaryPaint.textSize = 9f
        canvas.drawText("Authorized Signature & Stamp", PAGE_WIDTH - 170f, y + 85f, primaryPaint)

        // 8. WATERMARK / STATUS STAMP
        val watermarkPaint = Paint().apply {
            isAntiAlias = true
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            alpha = 70
        }

        when (doc.status) {
            DocStatus.PAID -> {
                watermarkPaint.color = Color.parseColor("#16A34A")
                canvas.drawText("PAID", PAGE_WIDTH - 200f, 220f, watermarkPaint)
            }
            DocStatus.PARTIALLY_PAID -> {
                watermarkPaint.color = Color.parseColor("#EA580C")
                canvas.drawText("PARTIAL", PAGE_WIDTH - 220f, 220f, watermarkPaint)
            }
            DocStatus.OVERDUE -> {
                watermarkPaint.color = Color.parseColor("#DC2626")
                canvas.drawText("OVERDUE", PAGE_WIDTH - 220f, 220f, watermarkPaint)
            }
            DocStatus.ACCEPTED -> {
                watermarkPaint.color = Color.parseColor("#2563EB")
                canvas.drawText("ACCEPTED", PAGE_WIDTH - 230f, 220f, watermarkPaint)
            }
            else -> {}
        }

        // FOOTER
        primaryPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        primaryPaint.textSize = 8.5f
        primaryPaint.color = Color.GRAY
        canvas.drawText("Generated by InvoiceChat - Dubai, UAE", 30f, PAGE_HEIGHT - 20f, primaryPaint)

        pdfDoc.finishPage(page)

        // Save PDF to output cache directory
        val pdfDir = File(context.cacheDir, "pdf_documents").apply { if (!exists()) mkdirs() }
        val pdfFile = File(pdfDir, "${doc.docNumber}.pdf")
        pdfDoc.writeTo(FileOutputStream(pdfFile))
        pdfDoc.close()

        return pdfFile
    }

    private fun loadBitmapFromUri(context: Context, uriString: String?): Bitmap? {
        if (uriString.isNull_or_empty()) return null
        return try {
            val uri = Uri.parse(uriString)
            val inputStream = context.contentResolver.openInputStream(uri)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: Exception) {
            null
        }
    }
}

private fun String?.isNull_or_empty(): Boolean = this == null || this.trim().isEmpty()
