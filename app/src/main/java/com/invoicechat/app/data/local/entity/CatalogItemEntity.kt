package com.invoicechat.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catalog_items")
data class CatalogItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val unitPrice: Double = 0.0,
    val defaultUnit: String = "pcs",
    val category: String = "General"
)
