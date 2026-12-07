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

    val clients: StateFlow<List<ClientEntity>> = repository.allClientsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val catalog: StateFlow<List<CatalogItemEntity>> = repository.catalogItemsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profile: StateFlow<BusinessProfileEntity?> = repository.businessProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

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
            val prof = repository.businessProfileFlow.first()
            if (prof != null) {
                currency.value = prof.defaultCurrency
                isVatEnabled.value = prof.vatEnabled
                vatRate.value = prof.vatRatePercent
                paymentTerms.value = prof.paymentTermsDefault
            }

            if (docId != null && docId > 0) {
                editingDocId = docId
                val details = repository.getDocumentWithDetails(docId)
                if (details != null) {
                    docType.value = details.document.docType
                    docNumber.value = details.document.docNumber
                    selectedClient.value = details.client
                    issueDate.value = details.document.issueDate
                    dueDate.value = details.document.dueDate
                    validUntil.value = details.document.validUntilDate ?: (details.document.dueDate + 7 * 24 * 3600 * 1000L)
                    currency.value = details.document.currency
                    isVatEnabled.value = details.document.vatEnabled
                    vatRate.value = details.document.vatRatePercent
                    documentDiscount.value = details.document.documentDiscountAmount
                    notes.value = details.document.notes
                    paymentTerms.value = details.document.terms
                    items.value = details.items
                }
            } else {
                docType.value = initialDocType
                docNumber.value = repository.generateNextDocNumber(initialDocType)
                if (items.value.isEmpty()) {
                    addItem(DocumentItemEntity(documentId = 0L, description = "Service / Product Item", quantity = 1.0, unitPrice = 0.0))
                }
            }
        }
    }

    fun setType(type: DocType) {
        docType.value = type
        viewModelScope.launch {
            if (editingDocId == null) {
                docNumber.value = repository.generateNextDocNumber(type)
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
                documentId = 0L,
                description = catalogItem.name + if (catalogItem.description.isNotEmpty()) " - ${catalogItem.description}" else "",
                quantity = 1.0,
                unitPrice = catalogItem.unitPrice
            )
        )
    }

    fun saveDocument(status: DocStatus = DocStatus.DRAFT, onSaved: (Long) -> Unit) {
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

            val vatAmt = if (isVatEnabled.value) {
                (subtotal - discAmount.coerceAtMost(subtotal)) * (vatRate.value / 100.0)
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
                status = if (status == DocStatus.DRAFT && docType.value == DocType.QUOTE) DocStatus.DRAFT else status,
                currency = currency.value,
                vatEnabled = isVatEnabled.value,
                vatRatePercent = vatRate.value,
                subtotal = subtotal,
                vatAmount = vatAmt,
                documentDiscountAmount = discAmount,
                grandTotal = grandTotal,
                notes = notes.value,
                terms = paymentTerms.value
            )

            val docId = repository.saveDocumentWithItems(doc, items.value)
            onSaved(docId)
        }
    }

    fun saveClientOnFly(client: ClientEntity, onDone: (ClientEntity) -> Unit) {
        viewModelScope.launch {
            val id = repository.saveClient(client)
            onDone(client.copy(id = id))
        }
    }
}
