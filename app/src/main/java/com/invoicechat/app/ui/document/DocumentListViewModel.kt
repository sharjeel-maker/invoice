package com.invoicechat.app.ui.document

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.invoicechat.app.data.repository.DocumentWithDetails
import com.invoicechat.app.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class DocumentListViewModel(
    private val repository: InvoiceRepository
) : ViewModel() {

    val documents: StateFlow<List<DocumentWithDetails>> = repository.allDocumentsFlow
        .map { docs ->
            docs.mapNotNull { doc ->
                repository.getDocumentWithDetails(doc.id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
