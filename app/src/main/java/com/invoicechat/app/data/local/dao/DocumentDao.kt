package com.invoicechat.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.invoicechat.app.data.local.entity.DocumentEntity
import com.invoicechat.app.data.local.entity.DocumentItemEntity
import com.invoicechat.app.data.model.DocStatus
import com.invoicechat.app.data.model.DocType
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents ORDER BY createdAt DESC")
    fun getAllDocumentsFlow(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1")
    suspend fun getDocumentById(id: Long): DocumentEntity?

    @Query("SELECT * FROM documents WHERE clientId = :clientId ORDER BY createdAt DESC")
    fun getDocumentsForClientFlow(clientId: Long): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE docType = :type ORDER BY createdAt DESC")
    fun getDocumentsByTypeFlow(type: DocType): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM document_items WHERE documentId = :documentId")
    suspend fun getItemsForDocument(documentId: Long): List<DocumentItemEntity>

    @Query("SELECT * FROM document_items WHERE documentId = :documentId")
    fun getItemsForDocumentFlow(documentId: Long): Flow<List<DocumentItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DocumentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocumentItems(items: List<DocumentItemEntity>)

    @Query("DELETE FROM document_items WHERE documentId = :documentId")
    suspend fun deleteItemsForDocument(documentId: Long)

    @Update
    suspend fun updateDocument(document: DocumentEntity)

    @Query("UPDATE documents SET status = :status WHERE id = :documentId")
    suspend fun updateDocumentStatus(documentId: Long, status: DocStatus)

    @Delete
    suspend fun deleteDocument(document: DocumentEntity)

    @Query("SELECT * FROM documents")
    suspend fun getAllDocumentsList(): List<DocumentEntity>

    @Query("SELECT * FROM document_items")
    suspend fun getAllDocumentItemsList(): List<DocumentItemEntity>
}
