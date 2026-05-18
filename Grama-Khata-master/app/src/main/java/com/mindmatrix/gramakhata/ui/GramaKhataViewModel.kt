package com.mindmatrix.gramakhata.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindmatrix.gramakhata.data.CustomerEntity
import com.mindmatrix.gramakhata.data.LedgerRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class GramaKhataViewModel(private val repository: LedgerRepository) : ViewModel() {
    private val selectedCustomerId = MutableStateFlow<Long?>(null)
    private val _reportText = MutableStateFlow<String?>(null)
    private val _isAuthenticated = MutableStateFlow(false)

    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated

    val customerBalances = repository.customerBalances.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val selectedCustomer: StateFlow<CustomerEntity?> = selectedCustomerId
        .flatMapLatest { customerId ->
            customerId?.let(repository::observeCustomer) ?: flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val selectedTransactions = selectedCustomerId
        .flatMapLatest { customerId ->
            customerId?.let(repository::observeTransactions) ?: flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reportText: StateFlow<String?> = _reportText

    fun selectCustomer(customerId: Long) {
        selectedCustomerId.value = customerId
    }

    fun clearSelection() {
        selectedCustomerId.value = null
    }

    fun addCustomer(name: String, phone: String, photoUri: String?) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = repository.addCustomer(name, phone, photoUri)
            selectCustomer(id)
        }
    }

    fun updateCustomer(customer: CustomerEntity, name: String, phone: String, photoUri: String?) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.updateCustomer(customer, name, phone, photoUri)
        }
    }

    fun deleteCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
            clearSelection()
        }
    }

    fun recordCredit(customerId: Long, amountPaise: Long, note: String) {
        viewModelScope.launch {
            repository.recordCredit(customerId, amountPaise, note)
        }
    }

    fun recordPayment(customerId: Long, amountPaise: Long, note: String) {
        viewModelScope.launch {
            repository.recordPayment(customerId, amountPaise, note)
        }
    }

    fun generateDailyReport() {
        viewModelScope.launch {
            _reportText.value = repository.buildDailyReport()
        }
    }

    fun clearReport() {
        _reportText.value = null
    }

    fun generateCustomerReport(customerId: Long, start: Long, end: Long) {
        viewModelScope.launch {
            _reportText.value = repository.buildCustomerReport(customerId, start, end)
        }
    }

    fun authenticate(pin: String): Boolean {
        return if (pin == "1234") {
            _isAuthenticated.value = true
            true
        } else {
            false
        }
    }
}

class GramaKhataViewModelFactory(
    private val repository: LedgerRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GramaKhataViewModel::class.java)) {
            return GramaKhataViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class ${modelClass.name}")
    }
}
