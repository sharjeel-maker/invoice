package com.invoicechat.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "business_profile")
data class BusinessProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "My Dubai Business LLC",
    val logoUri: String? = null,
    val address: String = "Business Bay, Dubai, UAE",
    val phone: String = "+971 50 123 4567",
    val email: String = "info@mydubaibusiness.ae",
    val trn: String = "100293847500003",
    val bankName: String = "Emirates NBD",
    val accountName: String = "My Dubai Business LLC",
    val iban: String = "AE00 0000 0000 0000 0000 000",
    val paymentTermsDefault: String = "Net 7 Days. 50% advance required.",
    val accentColorHex: String = "#0067FF",
    val signatureUri: String? = null,
    val defaultCurrency: String = "AED",
    val vatEnabled: Boolean = true,
    val vatRatePercent: Double = 5.0,
    val invoicePrefix: String = "INV-",
    val invoiceCounter: Int = 1,
    val quotePrefix: String = "QT-",
    val quoteCounter: Int = 1
)
