package com.invoicechat.app.ui.document

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.invoicechat.app.data.local.entity.BusinessProfileEntity
import com.invoicechat.app.data.local.entity.CatalogItemEntity
import com.invoicechat.app.data.local.entity.ClientEntity
import com.invoicechat.app.data.local.entity.DocumentEntity
import com.invoicechat.app.data.local.entity.DocumentItemEntity
import com.invoicechat.app.data.model.DocStatus
import com.invoicechat.app.data.model.DocType
import com.invoicechat.app.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CreateDocumentViewModel(
    private val repository: InvoiceRepository
) : ViewModel() {

    val clients: StateFlow<List<ClientEntity>> = repository.getAllClients()
        .stateIn(viewModelScope, SharingStarted.WhileSubsubscribed(5000), emptyList())

    val catalog: StateFlow<List<CatalogItemEntity>> = repository.getAllCatalogItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubsubscribed(5000), emptyList())

    val profile: StateFlow<BusinessProfileEntity?> = repository.getBusinessProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubsubscribed(5000), null)

    var docType = MutableStateFlow(DocType.INVOICE)
    var docNumber = MutableStateFlow("")
    var selectedClient = MutableStateFlow<ClientEntity?>(null)
    var issueDate = MutableStateFlow(System.currentTimeMillis())
    var dueDate = MutableStateFlow(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L) // Default Net 7
    var validUntil = MutableStateFlow(System.currentTimeMillis() + 14 * 24 * 60 * 60 * 1000L)
    var currency = MutableStateFlow("AED")
    var isVatEnabled = MutableStateFlow(true)
    var vatRate = MutableStateFlow(5.0)
    var documentDiscount = MutableStateFlow(0.0)
    var isPercentageDiscount = MutableStateFlow(false)
    var notes = MutableStateFlow("")
    var paymentTerms = MutableStateFlow("")

    val items = MutableStateFlow<List<DocumentItemEntity>>(emptyList())

    private var editingDocId: Long? = null

    fun init(docId: Long?, initialDocType: DocType) {
        viewModelScope.launch {
            val prof = repository.getBusinessProfile().first()
            if (prof != null) {
                currency.value = prof.currencyDefault
                isVatEnabled.value = prof.isVatEnabled
                vatRate.value = prof.vatRateDefault
                paymentTerms.value = prof.paymentTermsDefault
            }

            if (docId != null && docId > 0) {
                editingDocId = docId
                val details = repository.getDocumentById(docId).first()
                if (details != null) {
                    docType.value = details.document.docType
                    docNumber.value = details.document.docNumber
                    selectedClient.value = details.client
                    issueDate.value = details.document.issueDate
                    dueDate.value = details.document.dueDate
                    validUntil.value = details.document.validUntilDate ?: (details.document.dueDate + 7 * 24 * 3600 * 1000L)
                    currency.value = details.document.currency
                    isVatEnabled.value = details.document.isVatEnabled
                    vatRate.value = details.document.vatRate
                    documentDiscount.value = details.document.documentDiscountAmount
                    notes.value = details.document.notes
                    paymentTerms.value = details.document.termsAndConditions
                    items.value = details.items
                }
            } else {
                docType.value = initialDocType
                docNumber.value = repository.generateAutoDocNumber(initialDocType)
                if (items.value.isEmpty()) {
                    addItem(DocumentItemEntity(description = "Service / Product Item", quantity = 1.0, unitPrice = 0.0))
                }
            }
        }
    }

    fun setType(type: DocType) {
        docType.value = type
        viewModelScope.launch {
            if (editingDocId == null) {
                docNumber.value = repository.generateAutoDocNumber(type)
            }
        }
    }

    fun addItem(item: DocumentItemEntity) {
        items.value = items.value + item
    }

    fun removeItem(index: Int) {
        val current = items.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            items.value = current
        }
    }

    fun updateItem(index: Int, updated: DocumentItemEntity) {
        val current = items.value.toMutableList()
        if (index in current.indices) {
            current[index] = updated
            items.value = current
        }
    }

    fun addItemFromCatalog(catalogItem: CatalogItemEntity) {
        addItem(
            DocumentItemEntity(
                description = catalogItem.name + if (catalogItem.description.isNotEmpty()) " - ${catalogItem.description}" else "",
                quantity = 1.0,
                unitPrice = catalogItem.unitPrice,
                isTaxable = catalogItem.isTaxable
            )
        )
    }

    fun saveDocument(status: DocStatus = DocStatus.UNPAID, onSaved: (Long) -> Unit) {
        viewModelScope.launch {
            val subtotal = items.value.sumOf { item ->
                val lineTotal = item.quantity * item.unitPrice
                lineTotal - (lineTotal * (item.discountPercent / 100.0))
            }

            val discAmount = if (isPercentageDiscount.value) {
                subtotal * (documentDiscount.value / 100.0)
            } else {
                documentDiscount.value
            }

            val taxableSubtotal = items.value.filter { it.isTaxable }.sumOf { item ->
                val lineTotal = item.quantity * item.unitPrice
                lineTotal - (lineTotal * (item.discountPercent / 100.0))
            }

            val vatAmt = if (isVatEnabled.value) {
                (taxableSubtotal - discAmount.coerceAtMost(taxableSubtotal)) * (vatRate.value / 100.0)
            } else 0.0

            val grandTotal = (subtotal - discAmount) + vatAmt

            val doc = DocumentEntity(
                id = editingDocId ?: 0L,
                docNumber = docNumber.value,
                docType = docType.value,
                clientId = selectedClient.value?.id ?: 0L,
                issueDate = issueDate.value,
                dueDate = dueDate.value,
                validUntilDate = if (docType.value == DocType.QUOTE) validUntil.value else null,
                status = if (status == DocStatus.UNPAID && docType.value == DocType.QUOTE) DocStatus.SENT else status,
                currency = currency.value,
                isVatEnabled = isVatEnabled.value,
                vatRate = vatRate.value,
                subtotal = subtotal,
                vatAmount = vatAmt,
                documentDiscountAmount = discAmount,
                grandTotal = grandTotal,
                notes = notes.value,
                termsAndConditions = paymentTerms.value
            )

            val docId = repository.insertOrUpdateDocument(doc, items.value)
            onSaved(docId)
        }
    }
}
