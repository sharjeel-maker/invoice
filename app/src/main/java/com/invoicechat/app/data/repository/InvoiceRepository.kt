package com.invoicechat.app.data.repository

import com.invoicechat.app.data.local.AppDatabase
import com.invoicechat.app.data.local.entity.BusinessProfileEntity
import com.invoicechat.app.data.local.entity.CatalogItemEntity
import com.invoicechat.app.data.local.entity.ClientEntity
import com.invoicechat.app.data.local.entity.DocumentEntity
import com.invoicechat.app.data.local.entity.DocumentItemEntity
import com.invoicechat.app.data.local.entity.PaymentEntity
import com.invoicechat.app.data.local.entity.TemplateEntity
import com.invoicechat.app.data.model.DocStatus
import com.invoicechat.app.data.model.DocType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.Calendar

data class DocumentWithDetails(
    val document: DocumentEntity,
    val client: ClientEntity?,
    val items: List<DocumentItemEntity>,
    val payments: List<PaymentEntity>,
    val totalPaid: Double,
    val balanceDue: Double
)

data class DashboardMetrics(
    val totalOutstanding: Double,
    val paidThisMonth: Double,
    val overdueTotal: Double,
    val pendingQuotesCount: Int
)

class InvoiceRepository(private val db: AppDatabase) {

    private val profileDao = db.businessProfileDao()
    private val clientDao = db.clientDao()
    private val docDao = db.documentDao()
    private val catalogDao = db.catalogDao()
    private val paymentDao = db.paymentDao()
    private val templateDao = db.templateDao()

    // Business Profile
    val businessProfileFlow: Flow<BusinessProfileEntity?> = profileDao.getProfileFlow()
    suspend fun getBusinessProfile(): BusinessProfileEntity {
        return profileDao.getProfile() ?: BusinessProfileEntity().also {
            profileDao.insertOrUpdate(it)
        }
    }
    suspend fun updateBusinessProfile(profile: BusinessProfileEntity) = profileDao.insertOrUpdate(profile)

    // Clients
    val allClientsFlow: Flow<List<ClientEntity>> = clientDao.getAllClientsFlow()
    fun searchClientsFlow(query: String) = clientDao.searchClientsFlow(query)
    suspend fun getClientById(id: Long) = clientDao.getClientById(id)
    suspend fun saveClient(client: ClientEntity): Long {
        return if (client.id == 0L) {
            clientDao.insertClient(client)
        } else {
            clientDao.updateClient(client)
            client.id
        }
    }
    suspend fun deleteClient(client: ClientEntity) = clientDao.deleteClient(client)

    // Catalog
    val catalogItemsFlow: Flow<List<CatalogItemEntity>> = catalogDao.getAllCatalogItemsFlow()
    suspend fun saveCatalogItem(item: CatalogItemEntity): Long {
        return if (item.id == 0L) catalogDao.insertCatalogItem(item) else {
            catalogDao.updateCatalogItem(item)
            item.id
        }
    }
    suspend fun deleteCatalogItem(item: CatalogItemEntity) = catalogDao.deleteCatalogItem(item)

    // Templates
    val templatesFlow: Flow<List<TemplateEntity>> = templateDao.getAllTemplatesFlow()
    suspend fun getTemplateByType(typeKey: String) = templateDao.getTemplateByType(typeKey)
    suspend fun saveTemplate(template: TemplateEntity) {
        if (template.id == 0L) templateDao.insertTemplate(template) else templateDao.updateTemplate(template)
    }

    // Documents
    val allDocumentsFlow: Flow<List<DocumentEntity>> = docDao.getAllDocumentsFlow()
    fun getDocumentsForClientFlow(clientId: Long) = docDao.getDocumentsForClientFlow(clientId)

    suspend fun getDocumentWithDetails(documentId: Long): DocumentWithDetails? {
        val doc = docDao.getDocumentById(documentId) ?: return null
        val client = clientDao.getClientById(doc.clientId)
        val items = docDao.getItemsForDocument(documentId)
        val payments = paymentDao.getPaymentsForDocument(documentId)
        val totalPaid = payments.sumOf { it.amount }
        val balanceDue = (doc.grandTotal - totalPaid).coerceAtLeast(0.0)

        return DocumentWithDetails(doc, client, items, payments, totalPaid, balanceDue)
    }

    suspend fun generateNextDocNumber(docType: DocType): String {
        val profile = getBusinessProfile()
        return if (docType == DocType.INVOICE) {
            val prefix = profile.invoicePrefix
            val counter = profile.invoiceCounter
            String.format("%s%04d", prefix, counter)
        } else {
            val prefix = profile.quotePrefix
            val counter = profile.quoteCounter
            String.format("%s%04d", prefix, counter)
        }
    }

    suspend fun saveDocumentWithItems(
        document: DocumentEntity,
        items: List<DocumentItemEntity>
    ): Long {
        val profile = getBusinessProfile()
        var finalDoc = document

        if (document.id == 0L) {
            // Auto increment profile counter
            if (document.docType == DocType.INVOICE) {
                profileDao.insertOrUpdate(profile.copy(invoiceCounter = profile.invoiceCounter + 1))
            } else {
                profileDao.insertOrUpdate(profile.copy(quoteCounter = profile.quoteCounter + 1))
            }
        }

        val docId = docDao.insertDocument(finalDoc)
        docDao.deleteItemsForDocument(docId)

        val updatedItems = items.map { it.copy(documentId = docId) }
        docDao.insertDocumentItems(updatedItems)

        // Evaluate auto status if invoice with payments
        updateDocumentStatusFromPayments(docId)

        return docId
    }

    suspend fun convertQuoteToInvoice(quoteId: Long): Long? {
        val quoteDetails = getDocumentWithDetails(quoteId) ?: return null
        val quote = quoteDetails.document

        // Mark quote as ACCEPTED
        docDao.updateDocumentStatus(quoteId, DocStatus.ACCEPTED)

        // Generate new invoice number
        val newDocNumber = generateNextDocNumber(DocType.INVOICE)

        val newInvoice = quote.copy(
            id = 0,
            docType = DocType.INVOICE,
            docNumber = newDocNumber,
            issueDate = System.currentTimeMillis(),
            dueDate = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L),
            status = DocStatus.DRAFT,
            convertedFromQuoteId = quoteId,
            createdAt = System.currentTimeMillis()
        )

        val items = quoteDetails.items.map { it.copy(id = 0, documentId = 0) }
        return saveDocumentWithItems(newInvoice, items)
    }

    suspend fun duplicateDocument(docId: Long): Long? {
        val details = getDocumentWithDetails(docId) ?: return null
        val original = details.document
        val newDocNumber = generateNextDocNumber(original.docType)

        val duplicated = original.copy(
            id = 0,
            docNumber = newDocNumber,
            issueDate = System.currentTimeMillis(),
            dueDate = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L),
            status = DocStatus.DRAFT,
            createdAt = System.currentTimeMillis()
        )

        val items = details.items.map { it.copy(id = 0, documentId = 0) }
        return saveDocumentWithItems(duplicated, items)
    }

    suspend fun addPayment(payment: PaymentEntity): Long {
        val paymentId = paymentDao.insertPayment(payment)
        updateDocumentStatusFromPayments(payment.documentId)
        return paymentId
    }

    suspend fun deletePayment(payment: PaymentEntity) {
        paymentDao.deletePayment(payment)
        updateDocumentStatusFromPayments(payment.documentId)
    }

    private suspend fun updateDocumentStatusFromPayments(documentId: Long) {
        val doc = docDao.getDocumentById(documentId) ?: return
        if (doc.docType != DocType.INVOICE) return

        val totalPaid = paymentDao.getTotalPaidForDocument(documentId) ?: 0.0
        val grandTotal = doc.grandTotal
        val now = System.currentTimeMillis()

        val newStatus = when {
            totalPaid >= grandTotal && grandTotal > 0 -> DocStatus.PAID
            totalPaid > 0 -> DocStatus.PARTIALLY_PAID
            doc.dueDate < now && doc.status != DocStatus.PAID -> DocStatus.OVERDUE
            else -> if (doc.status == DocStatus.OVERDUE && doc.dueDate >= now) DocStatus.SENT else doc.status
        }

        if (newStatus != doc.status) {
            docDao.updateDocumentStatus(documentId, newStatus)
        }
    }

    suspend fun deleteDocument(document: DocumentEntity) = docDao.deleteDocument(document)

    fun getDashboardMetricsFlow(): Flow<DashboardMetrics> = kotlinx.coroutines.flow.flow {
        emit(getDashboardMetrics())
    }

    fun getRecentDocumentsFlow(limit: Int): Flow<List<DocumentWithDetails>> = kotlinx.coroutines.flow.flow {
        val docs = docDao.getAllDocumentsList().take(limit)
        val list = docs.mapNotNull { getDocumentWithDetails(it.id) }
        emit(list)
    }

    suspend fun getDashboardMetrics(): DashboardMetrics {
        val allDocs = docDao.getAllDocumentsList()
        val allPayments = paymentDao.getAllPaymentsList()

        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfMonth = cal.timeInMillis

        var outstanding = 0.0
        var paidMonth = 0.0
        var overdueSum = 0.0
        var pendingQuotes = 0

        val docPaymentMap = allPayments.groupBy { it.documentId }

        for (doc in allDocs) {
            val payments = docPaymentMap[doc.id] ?: emptyList()
            val totalPaid = payments.sumOf { it.amount }

            if (doc.docType == DocType.INVOICE) {
                val balance = (doc.grandTotal - totalPaid).coerceAtLeast(0.0)
                if (balance > 0) {
                    outstanding += balance
                    if (doc.dueDate < now) {
                        overdueSum += balance
                    }
                }
            } else if (doc.docType == DocType.QUOTE) {
                if (doc.status == DocStatus.DRAFT || doc.status == DocStatus.SENT) {
                    pendingQuotes++
                }
            }
        }

        for (payment in allPayments) {
            if (payment.paymentDate >= startOfMonth) {
                paidMonth += payment.amount
            }
        }

        return DashboardMetrics(
            totalOutstanding = outstanding,
            paidThisMonth = paidMonth,
            overdueTotal = overdueSum,
            pendingQuotesCount = pendingQuotes
        )
    }

    suspend fun getAllDataForBackup(): Map<String, Any> {
        return mapOf(
            "profile" to (profileDao.getProfile() ?: BusinessProfileEntity()),
            "clients" to clientDao.getAllClientsList(),
            "documents" to docDao.getAllDocumentsList(),
            "items" to docDao.getAllDocumentItemsList(),
            "catalog" to catalogDao.getAllCatalogItemsList(),
            "payments" to paymentDao.getAllPaymentsList(),
            "templates" to templateDao.getAllTemplatesList()
        )
    }
}
