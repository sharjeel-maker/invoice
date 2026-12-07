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

    val metrics: StateFlow<DashboardMetrics> = repository.getDashboardMetricsFlow()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DashboardMetrics(
                totalOutstanding = 0.0,
                paidThisMonth = 0.0,
                overdueTotal = 0.0,
                pendingQuotesCount = 0
            )
        )

    val recentDocuments: StateFlow<List<DocumentWithDetails>> = repository.getRecentDocumentsFlow(5)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profile: StateFlow<BusinessProfileEntity?> = repository.businessProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun convertQuoteToInvoice(quoteId: Long, onConverted: (Long) -> Unit) {
        viewModelScope.launch {
            val newInvoiceId = repository.convertQuoteToInvoice(quoteId)
            if (newInvoiceId != null) {
                onConverted(newInvoiceId)
            }
        }
    }
}
