package com.invoicechat.app.ui.document

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.invoicechat.app.data.local.entity.BusinessProfileEntity
import com.invoicechat.app.data.local.entity.PaymentEntity
import com.invoicechat.app.data.model.DocStatus
import com.invoicechat.app.data.model.DocType
import com.invoicechat.app.data.model.PaymentMethod
import com.invoicechat.app.data.repository.DocumentWithDetails
import com.invoicechat.app.data.repository.InvoiceRepository
import com.invoicechat.app.pdf.PdfGenerator
import com.invoicechat.app.util.WhatsAppUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class DocumentPreviewViewModel(
    private val repository: InvoiceRepository
) : ViewModel() {

    val documentDetails = MutableStateFlow<DocumentWithDetails?>(null)
    val profile: StateFlow<BusinessProfileEntity?> = repository.businessProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val pdfPreviewBitmap = MutableStateFlow<Bitmap?>(null)
    var generatedPdfFile: File? = null

    fun loadDocument(docId: Long, context: Context) {
        viewModelScope.launch {
            val details = repository.getDocumentWithDetails(docId)
            val prof = repository.getBusinessProfile()
            documentDetails.value = details
            if (details != null) {
                generateAndRenderPdf(context, details, prof)
            }
        }
    }

    suspend fun generateAndRenderPdf(context: Context, details: DocumentWithDetails, prof: BusinessProfileEntity) = withContext(Dispatchers.IO) {
        try {
            val pdfFile = PdfGenerator.generatePdf(context, details, prof)
            generatedPdfFile = pdfFile

            val input = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(input)
            if (renderer.pageCount > 0) {
                val page = renderer.openPage(0)
                // Downscale render size for instant preview rendering without lag/OOM
                val renderWidth = (page.width * 1.5f).toInt()
                val renderHeight = (page.height * 1.5f).toInt()
                val bitmap = Bitmap.createBitmap(renderWidth, renderHeight, Bitmap.Config.ARGB_8888)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                renderer.close()
                input.close()
                pdfPreviewBitmap.value = bitmap
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun recordPayment(amount: Double, method: PaymentMethod, reference: String, notes: String) {
        val details = documentDetails.value ?: return
        viewModelScope.launch {
            val payment = PaymentEntity(
                documentId = details.document.id,
                amount = amount,
                paymentDate = System.currentTimeMillis(),
                method = method,
                referenceNumber = reference,
                notes = notes
            )
            repository.addPayment(payment)
            documentDetails.value = repository.getDocumentWithDetails(details.document.id)
        }
    }

    fun convertQuoteToInvoice(onConverted: (Long) -> Unit) {
        val details = documentDetails.value ?: return
        if (details.document.docType == DocType.QUOTE) {
            viewModelScope.launch {
                val newInvId = repository.convertQuoteToInvoice(details.document.id)
                if (newInvId != null) {
                    onConverted(newInvId)
                }
            }
        }
    }

    fun sendOnWhatsApp(context: Context, customTemplateMessage: String) {
        val details = documentDetails.value ?: return
        viewModelScope.launch {
            val prof = profile.value ?: repository.getBusinessProfile()
            val file = generatedPdfFile ?: withContext(Dispatchers.IO) {
                PdfGenerator.generatePdf(context, details, prof)
            }
            generatedPdfFile = file
            WhatsAppUtil.sendDocumentOnWhatsApp(context, file, details, prof, customTemplateMessage)
        }
    }

    fun shareDocument(context: Context) {
        val details = documentDetails.value ?: return
        viewModelScope.launch {
            val prof = profile.value ?: repository.getBusinessProfile()
            val file = generatedPdfFile ?: withContext(Dispatchers.IO) {
                PdfGenerator.generatePdf(context, details, prof)
            }
            generatedPdfFile = file

            try {
                val authority = "com.invoicechat.app.fileprovider"
                val pdfUri = androidx.core.content.FileProvider.getUriForFile(context, authority, file)

                val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(android.content.Intent.EXTRA_STREAM, pdfUri)
                    putExtra(android.content.Intent.EXTRA_SUBJECT, "${details.document.docNumber} - ${prof.name}")
                    putExtra(android.content.Intent.EXTRA_TEXT, "Please find attached ${details.document.docNumber}.")
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = android.content.Intent.createChooser(shareIntent, "Share Document via...").apply {
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(chooser)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
