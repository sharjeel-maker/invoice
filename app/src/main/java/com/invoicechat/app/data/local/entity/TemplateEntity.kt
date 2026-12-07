package com.invoicechat.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "message_templates")
data class TemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val typeKey: String, // "QUOTE", "INVOICE", "REMINDER", "THANK_YOU"
    val content: String,
    val isDefault: Boolean = false
)
