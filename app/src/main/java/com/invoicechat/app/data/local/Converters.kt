package com.invoicechat.app.data.local

import androidx.room.TypeConverter
import com.invoicechat.app.data.model.DocStatus
import com.invoicechat.app.data.model.DocType
import com.invoicechat.app.data.model.PaymentMethod

class Converters {
    @TypeConverter
    fun fromDocType(value: DocType): String = value.name

    @TypeConverter
    fun toDocType(value: String): DocType = try {
        DocType.valueOf(value)
    } catch (e: Exception) {
        DocType.INVOICE
    }

    @TypeConverter
    fun fromDocStatus(value: DocStatus): String = value.name

    @TypeConverter
    fun toDocStatus(value: String): DocStatus = try {
        DocStatus.valueOf(value)
    } catch (e: Exception) {
        DocStatus.DRAFT
    }

    @TypeConverter
    fun fromPaymentMethod(value: PaymentMethod): String = value.name

    @TypeConverter
    fun toPaymentMethod(value: String): PaymentMethod = try {
        PaymentMethod.valueOf(value)
    } catch (e: Exception) {
        PaymentMethod.BANK_TRANSFER
    }
}
