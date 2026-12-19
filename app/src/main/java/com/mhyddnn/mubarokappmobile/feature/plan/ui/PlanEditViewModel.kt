package com.mhyddnn.mubarokappmobile.feature.plan.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.mhyddnn.mubarokappmobile.core.common.Formatters
import com.mhyddnn.mubarokappmobile.core.common.Result
import com.mhyddnn.mubarokappmobile.feature.plan.domain.Plan
import com.mhyddnn.mubarokappmobile.feature.plan.domain.PlanMasterData
import com.mhyddnn.mubarokappmobile.feature.plan.domain.PlanRepository
import com.mhyddnn.mubarokappmobile.feature.plan.domain.PlanUpdate
import com.mhyddnn.mubarokappmobile.feature.plan.domain.UpdatePlanOutcome
import com.mhyddnn.mubarokappmobile.feature.salescanvas.SalesCanvasRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class PlanEditUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val master: PlanMasterData? = null,
    val planId: Int? = null,
    val invoiceDate: String = Formatters.toApiDate(LocalDate.now()),
    val departDate: String? = null,
    val returnDate: String? = null,
    val marketAreaId: Int? = null,
    val vehicleId: Int? = null,
    val note: String = "",
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val saved: Boolean = false,
    val queued: Boolean = false,
)

@HiltViewModel
class PlanEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: PlanRepository,
) : ViewModel() {

    private val planId = savedStateHandle.toRoute<SalesCanvasRoutes.PlanEdit>().id

    private val _uiState = MutableStateFlow(PlanEditUiState())
    val uiState: StateFlow<PlanEditUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            if (_uiState.value.master == null) {
                repository.cachedMasterData()?.let { m -> _uiState.update { it.copy(master = m) } }
            }
            if (_uiState.value.planId == null) {
                repository.cachedPlan(planId)?.let { p -> applyPlan(p) }
            }
            if (_uiState.value.master != null && _uiState.value.planId != null) {
                _uiState.update { it.copy(isLoading = false) }
            }

            when (val masterResult = repository.getMasterData()) {
                is Result.Success -> _uiState.update { it.copy(master = masterResult.data) }
                is Result.Error -> if (_uiState.value.master == null) {
                    _uiState.update { it.copy(loadError = masterResult.message) }
                }
                Result.Loading -> Unit
            }

            when (val planResult = repository.getPlan(planId)) {
                is Result.Success -> {
                    applyPlan(planResult.data)
                    _uiState.update { it.copy(isLoading = false, loadError = null) }
                }
                is Result.Error -> {
                    if (_uiState.value.planId == null) {
                        _uiState.update { it.copy(isLoading = false, loadError = planResult.message) }
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                    }
                }
                Result.Loading -> Unit
            }
        }
    }

    private fun applyPlan(plan: Plan) {
        _uiState.update {
            it.copy(
                planId = plan.id,
                invoiceDate = plan.invoiceDate?.take(10) ?: it.invoiceDate,
                departDate = plan.departDate?.take(10) ?: it.departDate,
                returnDate = plan.returnDate?.take(10) ?: it.returnDate,
                marketAreaId = plan.marketAreaId ?: it.marketAreaId,
                vehicleId = plan.vehicleId ?: it.vehicleId,
                note = plan.note ?: it.note,
            )
        }
    }

    fun edit(transform: (PlanEditUiState) -> PlanEditUiState) = _uiState.update(transform)

    fun submit() {
        val state = _uiState.value
        if (state.isSaving) return
        val errors = buildMap {
            if (state.invoiceDate.isBlank()) put("tgl_invoice", "Wajib diisi")
            if (state.departDate == null) put("tgl_pergi_kanvas", "Wajib diisi")
            if (state.marketAreaId == null) put("market_area_id", "Wajib diisi")
            if (state.vehicleId == null) put("vehicle_id", "Wajib diisi")
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors, errorMessage = "Lengkapi isian yang ditandai.") }
            return
        }
        _uiState.update { it.copy(isSaving = true, fieldErrors = emptyMap(), errorMessage = null) }
        viewModelScope.launch {
            val update = PlanUpdate(
                invoiceDate = state.invoiceDate,
                departDate = state.departDate!!,
                returnDate = state.returnDate,
                marketAreaId = state.marketAreaId!!,
                vehicleId = state.vehicleId!!,
                note = state.note.trim().ifBlank { null },
            )
            when (val result = repository.updatePlan(planId, update)) {
                is Result.Success -> when (result.data) {
                    is UpdatePlanOutcome.Updated -> _uiState.update { it.copy(isSaving = false, saved = true) }
                    UpdatePlanOutcome.Queued -> _uiState.update { it.copy(isSaving = false, queued = true) }
                }
                is Result.Error -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = result.message,
                        fieldErrors = result.fieldErrors.orEmpty(),
                    )
                }
                Result.Loading -> Unit
            }
        }
    }
}