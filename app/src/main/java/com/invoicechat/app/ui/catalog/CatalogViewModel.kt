package com.invoicechat.app.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.invoicechat.app.data.local.entity.CatalogItemEntity
import com.invoicechat.app.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CatalogViewModel(
    private val repository: InvoiceRepository
) : ViewModel() {

    val catalogItems: StateFlow<List<CatalogItemEntity>> = repository.getAllCatalogItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubsubscribed(5000), emptyList())

    fun saveCatalogItem(item: CatalogItemEntity, onSaved: () -> Unit) {
        viewModelScope.launch {
            repository.insertCatalogItem(item)
            onSaved()
        }
    }

    fun deleteCatalogItem(item: CatalogItemEntity) {
        viewModelScope.launch {
            repository.deleteCatalogItem(item)
        }
    }
}
