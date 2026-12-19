package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.mhyddnn.mubarokappmobile.core.common.Result
import com.mhyddnn.mubarokappmobile.core.datastore.SessionManager
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.InvoiceOutletRoutes
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.InvoiceOutletDto
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.domain.InvoiceOutletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InvoiceOutletDetailUiState(
    val isLoading: Boolean = true,
    val isCancelling: Boolean = false,
    val invoice: InvoiceOutletDto? = null,
    val errorMessage: String? = null,
    val cancelErrorMessage: String? = null,
    val canUpdate: Boolean = false
)

@HiltViewModel
class InvoiceOutletDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: InvoiceOutletRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {
    private val invoiceId = savedStateHandle.toRoute<InvoiceOutletRoutes.InvoiceOutletDetail>().id
    private val _uiState = MutableStateFlow(InvoiceOutletDetailUiState())
    val uiState: StateFlow<InvoiceOutletDetailUiState> = _uiState.asStateFlow()

    init {
        checkPermissions()
        load()
    }

    private fun checkPermissions() {
        viewModelScope.launch {
            val session = sessionManager.session.firstOrNull()
            val hasUpdate = session?.permissions?.contains("invoice:update") == true ||
                    session?.permissions?.contains("superadmin") == true ||
                    session?.roleName?.lowercase()?.contains("super") == true
            _uiState.update { it.copy(canUpdate = hasUpdate) }
        }
    }

    private fun Result.Error.isTransientNetwork(): Boolean = when (code) {
        null, 408, 429 -> true
        in 500..599 -> true
        else -> false
    }

    private fun Result.Error.userMessage(): String = when (code) {
        401 -> "Sesi berakhir. Silakan login ulang."
        403 -> "Anda tidak memiliki izin untuk melihat detail invoice."
        404 -> "Invoice tidak ditemukan."
        else -> message
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.invoice == null, errorMessage = null) }

            if (_uiState.value.invoice == null) {
                repository.cachedInvoiceDetail(invoiceId)?.let { cached ->
                    _uiState.update { it.copy(isLoading = false, invoice = cached) }
                }
            }

            when (val result = repository.getInvoiceDetail(invoiceId)) {
                is Result.Success -> _uiState.update {
                    it.copy(isLoading = false, invoice = result.data, errorMessage = null)
                }
                is Result.Error -> {
                    val transient = result.isTransientNetwork()
                    val msg = result.userMessage()
                    _uiState.update {
                        if (it.invoice != null) {
                            it.copy(
                                isLoading = false,
                                errorMessage = if (!transient) msg else it.errorMessage
                            )
                        } else {
                            it.copy(isLoading = false, errorMessage = msg)
                        }
                    }
                }
                Result.Loading -> Unit
            }
        }
    }

    fun cancelInvoice() {
        if (_uiState.value.isCancelling) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCancelling = true, cancelErrorMessage = null) }
            when (val result = repository.cancelInvoice(invoiceId)) {
                is Result.Success -> {
                    val current = _uiState.value.invoice
                    _uiState.update {
                        it.copy(
                            isCancelling = false,
                            cancelErrorMessage = null,
                            invoice = current?.copy(status = "BATAL") ?: it.invoice,
                        )
                    }
                    load()
                }
                is Result.Error -> _uiState.update {
                    it.copy(isCancelling = false, cancelErrorMessage = result.userMessage())
                }
                Result.Loading -> Unit
            }
        }
    }
}
