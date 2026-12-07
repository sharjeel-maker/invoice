package com.invoicechat.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.invoicechat.app.data.local.entity.CatalogItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {
    @Query("SELECT * FROM catalog_items ORDER BY name ASC")
    fun getAllCatalogItemsFlow(): Flow<List<CatalogItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCatalogItem(item: CatalogItemEntity): Long

    @Update
    suspend fun updateCatalogItem(item: CatalogItemEntity)

    @Delete
    suspend fun deleteCatalogItem(item: CatalogItemEntity)

    @Query("SELECT * FROM catalog_items")
    suspend fun getAllCatalogItemsList(): List<CatalogItemEntity>
}
