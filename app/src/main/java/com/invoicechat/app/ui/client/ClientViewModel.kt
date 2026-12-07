package com.invoicechat.app.ui.client

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.invoicechat.app.data.local.entity.ClientEntity
import com.invoicechat.app.data.repository.DocumentWithDetails
import com.invoicechat.app.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClientViewModel(
    private val repository: InvoiceRepository
) : ViewModel() {

    val clients: StateFlow<List<ClientEntity>> = repository.getAllClients()
        .stateIn(viewModelScope, SharingStarted.WhileSubsubscribed(5000), emptyList())

    private val selectedClientId = MutableStateFlow<Long?>(null)

    val selectedClient: StateFlow<ClientEntity?> = selectedClientId
        .flatMapLatest { id ->
            if (id != null) repository.getClientById(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubsubscribed(5000), null)

    val clientDocuments: StateFlow<List<DocumentWithDetails>> = selectedClientId
        .flatMapLatest { id ->
            if (id != null) repository.getDocumentsForClient(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubsubscribed(5000), emptyList())

    fun setSelectedClient(id: Long) {
        selectedClientId.value = id
    }

    fun saveClient(client: ClientEntity, onSaved: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repository.insertClient(client)
            onSaved(id)
        }
    }

    fun deleteClient(client: ClientEntity, onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteClient(client)
            onDeleted()
        }
    }
}
