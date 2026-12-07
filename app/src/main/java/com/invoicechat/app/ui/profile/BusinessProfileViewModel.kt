package com.invoicechat.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.invoicechat.app.data.local.entity.BusinessProfileEntity
import com.invoicechat.app.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BusinessProfileViewModel(
    private val repository: InvoiceRepository
) : ViewModel() {

    val profile: StateFlow<BusinessProfileEntity?> = repository.businessProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun saveProfile(updated: BusinessProfileEntity, onSaved: () -> Unit) {
        viewModelScope.launch {
            repository.updateBusinessProfile(updated)
            onSaved()
        }
    }
}
