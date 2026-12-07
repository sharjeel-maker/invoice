package com.invoicechat.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.invoicechat.app.data.local.dao.BusinessProfileDao
import com.invoicechat.app.data.local.dao.CatalogDao
import com.invoicechat.app.data.local.dao.ClientDao
import com.invoicechat.app.data.local.dao.DocumentDao
import com.invoicechat.app.data.local.dao.PaymentDao
import com.invoicechat.app.data.local.dao.TemplateDao
import com.invoicechat.app.data.local.entity.BusinessProfileEntity
import com.invoicechat.app.data.local.entity.CatalogItemEntity
import com.invoicechat.app.data.local.entity.ClientEntity
import com.invoicechat.app.data.local.entity.DocumentEntity
import com.invoicechat.app.data.local.entity.DocumentItemEntity
import com.invoicechat.app.data.local.entity.PaymentEntity
import com.invoicechat.app.data.local.entity.TemplateEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        BusinessProfileEntity::class,
        ClientEntity::class,
        DocumentEntity::class,
        DocumentItemEntity::class,
        CatalogItemEntity::class,
        PaymentEntity::class,
        TemplateEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun businessProfileDao(): BusinessProfileDao
    abstract fun clientDao(): ClientDao
    abstract fun documentDao(): DocumentDao
    abstract fun catalogDao(): CatalogDao
    abstract fun paymentDao(): PaymentDao
    abstract fun templateDao(): TemplateDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "invoice_chat_db"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                populateDefaults(getInstance(context))
                            }
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun populateDefaults(db: AppDatabase) {
            db.businessProfileDao().insertOrUpdate(BusinessProfileEntity())

            // Default templates
            val defaultTemplates = listOf(
                TemplateEntity(
                    title = "Send Quote",
                    typeKey = "QUOTE",
                    content = "Hello {client},\n\nPlease find attached price quote {number} for total {total}.\nValid until: {due_date}.\n\nBest regards,\n{business}",
                    isDefault = true
                ),
                TemplateEntity(
                    title = "Send Tax Invoice",
                    typeKey = "INVOICE",
                    content = "Hello {client},\n\nPlease find attached Tax Invoice {number} for total {total}.\nDue date: {due_date}.\n\nPayment Details:\n{payment_details}\n\nThank you for your business,\n{business}",
                    isDefault = true
                ),
                TemplateEntity(
                    title = "Payment Reminder",
                    typeKey = "REMINDER",
                    content = "Hi {client},\n\nThis is a friendly payment reminder for Tax Invoice {number} (Total {total}), which was due on {due_date}.\n\nPayment details:\n{payment_details}\n\nKindly send us the transfer receipt once completed.\nBest regards,\n{business}",
                    isDefault = true
                ),
                TemplateEntity(
                    title = "Thank You After Payment",
                    typeKey = "THANK_YOU",
                    content = "Dear {client},\n\nThank you! We have received your payment for invoice {number}.\n\nWe appreciate working with you,\n{business}",
                    isDefault = true
                )
            )
            db.templateDao().insertTemplates(defaultTemplates)

            // Default Catalog Items
            db.catalogDao().insertCatalogItem(
                CatalogItemEntity(
                    name = "Consulting & Strategy Service",
                    description = "Professional Business Advisory & Consulting Services",
                    unitPrice = 500.0,
                    defaultUnit = "hrs",
                    category = "Services"
                )
            )
            db.catalogDao().insertCatalogItem(
                CatalogItemEntity(
                    name = "Web & Mobile App Development",
                    description = "Custom Software Engineering & Maintenance",
                    unitPrice = 2500.0,
                    defaultUnit = "project",
                    category = "Development"
                )
            )
        }
    }
}
