package com.invoicechat.app.util

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.invoicechat.app.data.local.AppDatabase
import com.invoicechat.app.data.local.entity.BusinessProfileEntity
import com.invoicechat.app.data.local.entity.CatalogItemEntity
import com.invoicechat.app.data.local.entity.ClientEntity
import com.invoicechat.app.data.local.entity.DocumentEntity
import com.invoicechat.app.data.local.entity.DocumentItemEntity
import com.invoicechat.app.data.local.entity.PaymentEntity
import com.invoicechat.app.data.local.entity.TemplateEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BackupData(
    val profile: BusinessProfileEntity,
    val clients: List<ClientEntity>,
    val documents: List<DocumentEntity>,
    val items: List<DocumentItemEntity>,
    val catalog: List<CatalogItemEntity>,
    val payments: List<PaymentEntity>,
    val templates: List<TemplateEntity>,
    val exportedAt: Long = System.currentTimeMillis()
)

object BackupUtil {

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun exportJsonBackup(context: Context, db: AppDatabase): File = withContext(Dispatchers.IO) {
        val backupData = BackupData(
            profile = db.businessProfileDao().getProfile() ?: BusinessProfileEntity(),
            clients = db.clientDao().getAllClientsList(),
            documents = db.documentDao().getAllDocumentsList(),
            items = db.documentDao().getAllDocumentItemsList(),
            catalog = db.catalogDao().getAllCatalogItemsList(),
            payments = db.paymentDao().getAllPaymentsList(),
            templates = db.templateDao().getAllTemplatesList()
        )

        val backupDir = File(context.filesDir, "backups").apply { if (!exists()) mkdirs() }
        val fileName = "InvoiceChat_Backup_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ENGLISH).format(Date())}.json"
        val backupFile = File(backupDir, fileName)

        FileWriter(backupFile).use { writer ->
            gson.toJson(backupData, writer)
        }

        backupFile
    }

    suspend fun importJsonBackup(context: Context, db: AppDatabase, backupFile: File): Boolean = withContext(Dispatchers.IO) {
        try {
            val backupData = FileReader(backupFile).use { reader ->
                gson.fromJson(reader, BackupData::class.java)
            } ?: return@withContext false

            db.businessProfileDao().insertOrUpdate(backupData.profile)

            for (client in backupData.clients) {
                db.clientDao().insertClient(client)
            }
            for (catalogItem in backupData.catalog) {
                db.catalogDao().insertCatalogItem(catalogItem)
            }
            for (doc in backupData.documents) {
                db.documentDao().insertDocument(doc)
            }
            db.documentDao().insertDocumentItems(backupData.items)
            for (payment in backupData.payments) {
                db.paymentDao().insertPayment(payment)
            }
            db.templateDao().insertTemplates(backupData.templates)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun exportDocumentsCsv(context: Context, db: AppDatabase): File = withContext(Dispatchers.IO) {
        val docs = db.documentDao().getAllDocumentsList()
        val clients = db.clientDao().getAllClientsList().associateBy { it.id }

        val csvDir = File(context.filesDir, "reports").apply { if (!exists()) mkdirs() }
        val fileName = "InvoiceChat_Report_${SimpleDateFormat("yyyyMMdd", Locale.ENGLISH).format(Date())}.csv"
        val csvFile = File(csvDir, fileName)

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

        FileWriter(csvFile).use { writer ->
            writer.append("Document Number,Type,Client Name,Issue Date,Due Date,Status,Subtotal,VAT,Discount,Grand Total,Currency\n")
            for (doc in docs) {
                val clientName = clients[doc.clientId]?.name ?: "Unknown"
                writer.append("${doc.docNumber},")
                writer.append("${doc.docType.displayName},")
                writer.append("\"${clientName.replace("\"", "\"\"")}\",")
                writer.append("${dateFormat.format(Date(doc.issueDate))},")
                writer.append("${dateFormat.format(Date(doc.dueDate))},")
                writer.append("${doc.status.label},")
                writer.append("${doc.subtotal},")
                writer.append("${doc.vatAmount},")
                writer.append("${doc.documentDiscountAmount},")
                writer.append("${doc.grandTotal},")
                writer.append("${doc.currency}\n")
            }
        }

        csvFile
    }
}
