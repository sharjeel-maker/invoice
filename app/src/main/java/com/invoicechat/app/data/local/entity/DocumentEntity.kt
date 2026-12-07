package com.invoicechat.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.invoicechat.app.data.model.DocStatus
import com.invoicechat.app.data.model.DocType

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val docType: DocType = DocType.INVOICE,
    val docNumber: String,
    val clientId: Long,
    val issueDate: Long = System.currentTimeMillis(),
    val dueDate: Long = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L),
    val validUntilDate: Long? = System.currentTimeMillis() + (14 * 24 * 60 * 60 * 1000L),
    val status: DocStatus = DocStatus.DRAFT,
    val subtotal: Double = 0.0,
    val vatAmount: Double = 0.0,
    val documentDiscountAmount: Double = 0.0,
    val grandTotal: Double = 0.0,
    val notes: String = "",
    val terms: String = "",
    val currency: String = "AED",
    val vatEnabled: Boolean = true,
    val vatRatePercent: Double = 5.0,
    val isBilingual: Boolean = false,
    val convertedFromQuoteId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
