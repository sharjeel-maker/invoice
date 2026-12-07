package com.invoicechat.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.invoicechat.app.data.local.entity.BusinessProfileEntity
import com.invoicechat.app.data.repository.DocumentWithDetails
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WhatsAppUtil {

    fun formatTemplateMessage(
        rawTemplate: String,
        details: DocumentWithDetails,
        profile: BusinessProfileEntity
    ): String {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

        val clientName = details.client?.name ?: "Valued Customer"
        val docType = details.document.docType.displayName
        val docNumber = details.document.docNumber
        val grandTotalStr = "${details.document.currency} ${String.format(Locale.ENGLISH, "%.2f", details.document.grandTotal)}"
        val dueDateStr = dateFormat.format(Date(details.document.dueDate))
        val businessName = profile.name

        val paymentDetails = "Bank: ${profile.bankName}\nAccount Name: ${profile.accountName}\nIBAN: ${profile.iban}\nTerms: ${profile.paymentTermsDefault}"

        return rawTemplate
            .replace("{client}", clientName)
            .replace("{doc_type}", docType)
            .replace("{number}", docNumber)
            .replace("{total}", grandTotalStr)
            .replace("{due_date}", dueDateStr)
            .replace("{business}", businessName)
            .replace("{payment_details}", paymentDetails)
    }

    fun cleanPhoneNumber(phone: String): String {
        val digits = phone.replace(Regex("[^0-9+]"), "")
        return if (digits.startsWith("+")) {
            digits.substring(1)
        } else if (digits.startsWith("0")) {
            "971" + digits.substring(1) // Default UAE prefix +971
        } else if (!digits.startsWith("971") && digits.length == 9) {
            "971" + digits
        } else {
            digits
        }
    }

    fun sendDocumentOnWhatsApp(
        context: Context,
        pdfFile: File,
        details: DocumentWithDetails,
        profile: BusinessProfileEntity,
        templateMessage: String
    ) {
        val authority = "com.invoicechat.app.fileprovider"
        val pdfUri: Uri = FileProvider.getUriForFile(context, authority, pdfFile)

        val rawPhone = details.client?.whatsappNumber.orEmpty()
        val cleanedPhone = cleanPhoneNumber(rawPhone)

        val messageText = formatTemplateMessage(templateMessage, details, profile)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, pdfUri)
            putExtra(Intent.EXTRA_TEXT, messageText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        if (cleanedPhone.isNotEmpty()) {
            val whatsappPackages = listOf("com.whatsapp", "com.whatsapp.w4b")
            var launched = false

            for (pkg in whatsappPackages) {
                try {
                    val targetIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, pdfUri)
                        putExtra(Intent.EXTRA_TEXT, messageText)
                        putExtra("jid", "$cleanedPhone@s.whatsapp.net")
                        setPackage(pkg)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }

                    // Grant URI permission to the target package explicitly
                    context.grantUriPermission(pkg, pdfUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)

                    context.startActivity(targetIntent)
                    launched = true
                    break
                } catch (e: Exception) {
                    // Package not installed or error launching
                }
            }

            if (!launched) {
                // Open WhatsApp chat directly via api.whatsapp.com link, then share file
                val webUrl = "https://api.whatsapp.com/send?phone=$cleanedPhone&text=${Uri.encode(messageText)}"
                try {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webUrl))
                    context.startActivity(browserIntent)
                } catch (e: Exception) {
                    val chooser = Intent.createChooser(shareIntent, "Share Document").apply {
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(chooser)
                }
            }
        } else {
            Toast.makeText(context, "No WhatsApp number saved. Opening Share sheet...", Toast.LENGTH_SHORT).show()
            val chooser = Intent.createChooser(shareIntent, "Share Invoice PDF").apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
        }
    }
}
