package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mhyddnn.mubarokappmobile.core.common.Result
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.OutletDto
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.PlanDto
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.ProductDto
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.domain.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class InvoiceOutletFormUiState(
    val plans: List<PlanDto> = emptyList(),
    val outlets: List<OutletDto> = emptyList(),
    val products: List<ProductDto> = emptyList(),
    val isLoadingMaster: Boolean = true,
    val isOffline: Boolean = false,
    val hasCachedData: Boolean = false,

    val selectedPlan: PlanDto? = null,
    val selectedOutlet: OutletDto? = null,
    val tipePembayaran: String = "Tunai",
    val tglInvoice: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),

    val details: List<NewInvoiceOutletDetail> = emptyList(),
    val isBottomSheetOpen: Boolean = false,
    val searchProductQuery: String = "",

    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),

    val createdId: Int? = null,
    val queued: Boolean = false,
) {
    val totalEstimasi: Double get() = details.sumOf { detail ->
        val product = products.find { it.id == detail.produkId }
        val harga = product?.produkHargas?.find { it.tipeHargaId == selectedOutlet?.tipeHargaId }?.harga ?: 0.0
        harga * detail.qty
    }
}

@HiltViewModel
class InvoiceOutletFormViewModel @Inject constructor(
    private val repository: InvoiceOutletRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InvoiceOutletFormUiState())
    val uiState: StateFlow<InvoiceOutletFormUiState> = _uiState.asStateFlow()

    init {
        loadMasterData()
    }

    fun loadMasterData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMaster = true) }

            val cachedPlans = repository.getPlans()
            val cachedOutlets = repository.getOutlets()
            val cachedProducts = repository.getProducts()

            val hasData = cachedPlans is Result.Success || cachedOutlets is Result.Success

            _uiState.update { state ->
                state.copy(
                    plans = (cachedPlans as? Result.Success)?.data ?: emptyList(),
                    outlets = (cachedOutlets as? Result.Success)?.data ?: emptyList(),
                    products = (cachedProducts as? Result.Success)?.data ?: emptyList(),
                    isLoadingMaster = false,
                    isOffline = cachedPlans is Result.Error,
                    hasCachedData = hasData
                )
            }
        }
    }

    fun selectPlan(plan: PlanDto) = _uiState.update { it.copy(selectedPlan = plan) }
    fun selectOutlet(outlet: OutletDto) = _uiState.update { it.copy(selectedOutlet = outlet) }
    fun setTipePembayaran(type: String) = _uiState.update { it.copy(tipePembayaran = type) }

    fun openBottomSheet() = _uiState.update { it.copy(isBottomSheetOpen = true) }
    fun closeBottomSheet() = _uiState.update { it.copy(isBottomSheetOpen = false, searchProductQuery = "") }
    fun setSearchQuery(query: String) = _uiState.update { it.copy(searchProductQuery = query) }

    fun addProduct(productId: Int, qty: Int) {
        if (qty <= 0) return
        _uiState.update { state ->
            val existing = state.details.find { it.produkId == productId }
            val newDetails = if (existing != null) {
                state.details.map { if (it.produkId == productId) it.copy(qty = it.qty + qty) else it }
            } else {
                state.details + NewInvoiceOutletDetail(productId, qty)
            }
            state.copy(details = newDetails, isBottomSheetOpen = false)
        }
    }

    fun removeDetail(index: Int) {
        _uiState.update { state ->
            val newList = state.details.toMutableList()
            if (index in newList.indices) newList.removeAt(index)
            state.copy(details = newList)
        }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isSaving) return

        val errors = buildMap {
            if (state.selectedPlan == null) put("plan", "Wajib dipilih")
            if (state.selectedOutlet == null) put("outlet", "Wajib dipilih")
            if (state.details.isEmpty()) put("details", "Minimal 1 barang")
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors, errorMessage = "Lengkapi isian yang ditandai.") }
            return
        }

        _uiState.update { it.copy(isSaving = true, fieldErrors = emptyMap(), errorMessage = null) }

        viewModelScope.launch {
            val newInvoice = NewInvoiceOutlet(
                outletId = state.selectedOutlet!!.id,
                salesKanvasPlanId = state.selectedPlan!!.id,
                tipePembayaran = state.tipePembayaran,
                tglInvoice = state.tglInvoice,
                details = state.details
            )

            when (val result = repository.createInvoice(newInvoice)) {
                is Result.Success -> _uiState.update {
                    when (val outcome = result.data) {
                        is CreateInvoiceOutcome.Created -> it.copy(isSaving = false, createdId = outcome.invoice.id)
                        CreateInvoiceOutcome.Queued -> it.copy(queued = true)
                    }
                }
                is Result.Error -> _uiState.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }
                Result.Loading -> Unit
            }
        }
    }
}