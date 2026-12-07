package com.invoicechat.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val company: String = "",
    val whatsappNumber: String = "",
    val email: String = "",
    val address: String = "",
    val trn: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
