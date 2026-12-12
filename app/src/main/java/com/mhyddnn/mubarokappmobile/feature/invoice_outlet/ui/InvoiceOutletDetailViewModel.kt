package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.mhyddnn.mubarokappmobile.core.datastore.SessionManager
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.InvoiceOutletRoutes
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.InvoiceOutletDto
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.InvoiceOutletApi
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
    private val api: InvoiceOutletApi,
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

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = api.getInvoice(invoiceId)
                if (response.isSuccessful && response.body()?.data != null) {
                    _uiState.update { it.copy(isLoading = false, invoice = response.body()?.data) }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMsg = if (!errorBody.isNullOrEmpty()) "Error ${response.code()}: $errorBody" else "Gagal memuat detail"
                    _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Kesalahan jaringan") }
            }
        }
    }

    fun cancelInvoice(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCancelling = true, cancelErrorMessage = null) }
            try {
                val response = api.cancelInvoice(invoiceId)
                if (response.isSuccessful) {
                    onSuccess()
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMsg = if (!errorBody.isNullOrEmpty()) errorBody else "Gagal membatalkan invoice"
                    _uiState.update { it.copy(isCancelling = false, cancelErrorMessage = errorMsg) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isCancelling = false, cancelErrorMessage = e.message ?: "Terjadi kesalahan jaringan") }
            }
        }
    }
}