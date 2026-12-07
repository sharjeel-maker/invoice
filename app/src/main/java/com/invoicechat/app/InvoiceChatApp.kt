package com.invoicechat.app

import android.app.Application
import com.invoicechat.app.data.local.AppDatabase
import com.invoicechat.app.data.repository.InvoiceRepository
import com.invoicechat.app.util.NotificationHelper

class InvoiceChatApp : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var repository: InvoiceRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        repository = InvoiceRepository(database)

        NotificationHelper.createNotificationChannel(this)
    }
}
