package com.invoicechat.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.invoicechat.app.data.local.entity.BusinessProfileEntity
import com.invoicechat.app.data.repository.DashboardMetrics
import com.invoicechat.app.data.repository.DocumentWithDetails
import com.invoicechat.app.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: InvoiceRepository
) : ViewModel() {

    val metrics: StateFlow<DashboardMetrics> = repository.getDashboardMetrics()
        .stateIn(viewModelScope, SharingStarted.WhileSubsubscribed(5000), DashboardMetrics())

    val recentDocuments: StateFlow<List<DocumentWithDetails>> = repository.getRecentDocuments(5)
        .stateIn(viewModelScope, SharingStarted.WhileSubsubscribed(5000), emptyList())

    val profile: StateFlow<BusinessProfileEntity?> = repository.getBusinessProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubsubscribed(5000), null)

    fun convertQuoteToInvoice(quoteId: Long, onConverted: (Long) -> Unit) {
        viewModelScope.launch {
            val newInvoiceId = repository.convertQuoteToInvoice(quoteId)
            onConverted(newInvoiceId)
        }
    }
}
