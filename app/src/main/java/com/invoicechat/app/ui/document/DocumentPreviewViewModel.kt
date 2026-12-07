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
        val pdfFile = PdfGenerator.generatePdf(context, details, prof)
        generatedPdfFile = pdfFile

        try {
            val input = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(input)
            if (renderer.pageCount > 0) {
                val page = renderer.openPage(0)
                val bitmap = Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                renderer.close()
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
}
