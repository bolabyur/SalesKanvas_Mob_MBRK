package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mhyddnn.mubarokappmobile.core.common.Result
import com.mhyddnn.mubarokappmobile.core.datastore.SessionManager
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.OutletDto
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.domain.InvoiceOutlet
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.domain.InvoiceOutletRepository
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.domain.PendingInvoiceOutlet
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InvoiceOutletListUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val invoices: List<InvoiceOutlet> = emptyList(),
    val errorMessage: String? = null,
    val pendingInvoices: List<PendingInvoiceOutlet> = emptyList(),
    val availableOutlets: List<OutletDto> = emptyList(),
    val canCreate: Boolean = false
)

@HiltViewModel
class InvoiceOutletListViewModel @Inject constructor(
    private val repository: InvoiceOutletRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InvoiceOutletListUiState())
    val uiState: StateFlow<InvoiceOutletListUiState> = _uiState.asStateFlow()

    init {
        checkPermissions()
        load()
        loadOutlets()
        repository.pendingInvoices
            .onEach { list ->
                val synced = list.size < _uiState.value.pendingInvoices.size
                _uiState.update { it.copy(pendingInvoices = list) }
                if (synced) refresh()
            }
            .launchIn(viewModelScope)
    }

    private fun checkPermissions() {
        viewModelScope.launch {
            val session = sessionManager.session.firstOrNull()
            val hasCreate = session?.permissions?.contains("invoice:create") == true ||
                    session?.permissions?.contains("superadmin") == true ||
                    session?.roleName?.lowercase()?.contains("super") == true
            _uiState.update { it.copy(canCreate = hasCreate) }
        }
    }

    fun loadOutlets() {
        viewModelScope.launch {
            when (val result = repository.getOutlets()) {
                is Result.Success -> _uiState.update { it.copy(availableOutlets = result.data) }
                is Result.Error -> { }
                Result.Loading -> Unit
            }
        }
    }

    fun retryPending(id: String) { viewModelScope.launch { repository.retryPending(id) } }
    fun discardPending(id: String) { viewModelScope.launch { repository.discardPending(id) } }
    fun load() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val cached = repository.cachedInvoices()
            if (cached.isNotEmpty() && _uiState.value.invoices.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, isRefreshing = true, invoices = cached) }
            }
            fetch()
        }
    }

    fun refresh() {
        if (_uiState.value.isRefreshing) return
        _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
        viewModelScope.launch { fetch() }
    }

    private fun Result.Error.isTransientNetwork(): Boolean =
        code == null || code == 408 || code == 429 || (code in 500..599)

    private fun Result.Error.userMessage(): String = when {
        code == 401 -> "Sesi berakhir. Silakan login ulang."
        code == 403 -> "Anda tidak memiliki izin untuk melihat data ini."
        code == 404 -> "Data tidak ditemukan."
        else -> message
    }

    private suspend fun fetch() {
        when (val result = repository.getInvoices()) {
            is Result.Success -> _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    isRefreshing = false,
                    invoices = result.data,
                    errorMessage = null,
                )
            }
            is Result.Error -> {
                val cached = repository.cachedInvoices()
                val transient = result.isTransientNetwork()
                val msg = result.userMessage()
                _uiState.update { state ->
                    if (cached.isNotEmpty()) {
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            invoices = cached,
                            errorMessage = if (!transient) msg else null,
                        )
                    } else {
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = msg,
                        )
                    }
                }
            }
            Result.Loading -> Unit
        }
    }
}