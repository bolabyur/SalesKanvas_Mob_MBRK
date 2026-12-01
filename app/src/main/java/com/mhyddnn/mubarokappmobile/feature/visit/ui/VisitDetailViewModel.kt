package com.mhyddnn.mubarokappmobile.feature.visit.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.mhyddnn.mubarokappmobile.core.common.Result
import com.mhyddnn.mubarokappmobile.feature.visit.VisitRoutes
import com.mhyddnn.mubarokappmobile.feature.visit.domain.Visit
import com.mhyddnn.mubarokappmobile.feature.visit.domain.VisitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VisitDetailUiState(
    val isLoading: Boolean = true,
    val visit: Visit? = null,
    val errorMessage: String? = null,
    val offlineMessage: String? = null,
    /** Status yang baru diantrekan dari layar ini, belum tentu sudah diterima server. */
    val queuedStatus: String? = null,
)

@HiltViewModel
class VisitDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: VisitRepository,
) : ViewModel() {

    private val visitId = savedStateHandle.toRoute<VisitRoutes.VisitDetail>().id

    private val _uiState = MutableStateFlow(VisitDetailUiState())
    val uiState: StateFlow<VisitDetailUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            // Cache hanya untuk tampilan pertama; muat ulang tidak boleh menimpa data server.
            val cached = if (_uiState.value.visit == null) repository.cachedVisit(visitId) else null
            _uiState.update {
                val visit = it.visit ?: cached
                it.copy(isLoading = visit == null, visit = visit, errorMessage = null)
            }
            when (val result = repository.getVisit(visitId)) {
                is Result.Success -> _uiState.update {
                    it.copy(isLoading = false, visit = result.data, offlineMessage = null)
                }
                is Result.Error -> _uiState.update {
                    if (it.visit != null) it.copy(isLoading = false, offlineMessage = result.message)
                    else it.copy(isLoading = false, errorMessage = result.message)
                }
                Result.Loading -> Unit
            }
        }
    }

    /** Hanya mengantrekan; pengiriman oleh SyncWorker (otomatis saat ada sinyal). */
    fun updateStatus(status: String) {
        _uiState.update { it.copy(queuedStatus = status) }
        viewModelScope.launch { repository.updateStatus(visitId, status) }
    }
}