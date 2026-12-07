package com.invoicechat.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.invoicechat.app.data.local.entity.PaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE documentId = :documentId ORDER BY paymentDate DESC")
    fun getPaymentsForDocumentFlow(documentId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE documentId = :documentId ORDER BY paymentDate DESC")
    suspend fun getPaymentsForDocument(documentId: Long): List<PaymentEntity>

    @Query("SELECT SUM(amount) FROM payments WHERE documentId = :documentId")
    fun getTotalPaidForDocumentFlow(documentId: Long): Flow<Double?>

    @Query("SELECT SUM(amount) FROM payments WHERE documentId = :documentId")
    suspend fun getTotalPaidForDocument(documentId: Long): Double?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Delete
    suspend fun deletePayment(payment: PaymentEntity)

    @Query("SELECT * FROM payments")
    suspend fun getAllPaymentsList(): List<PaymentEntity>
}
