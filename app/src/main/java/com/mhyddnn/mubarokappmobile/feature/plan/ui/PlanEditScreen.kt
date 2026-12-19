package com.mhyddnn.mubarokappmobile.feature.plan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mhyddnn.mubarokappmobile.core.designsystem.AppDatePickerField
import com.mhyddnn.mubarokappmobile.core.designsystem.AppDropdown
import com.mhyddnn.mubarokappmobile.core.designsystem.AppHaptic
import com.mhyddnn.mubarokappmobile.core.designsystem.AppPrimaryButton
import com.mhyddnn.mubarokappmobile.core.designsystem.AppScaffold
import com.mhyddnn.mubarokappmobile.core.designsystem.AppTextField
import com.mhyddnn.mubarokappmobile.core.designsystem.ErrorView
import com.mhyddnn.mubarokappmobile.core.designsystem.HapticPattern
import com.mhyddnn.mubarokappmobile.core.designsystem.LoadingView
import com.mhyddnn.mubarokappmobile.core.designsystem.NoticeBanner
import com.mhyddnn.mubarokappmobile.core.designsystem.SectionCard
import com.mhyddnn.mubarokappmobile.core.designsystem.StatusTone
import com.mhyddnn.mubarokappmobile.feature.plan.domain.PlanMasterData
import com.mhyddnn.mubarokappmobile.feature.plan.domain.PlanOption
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun PlanEditScreen(
    onSaved: (Int) -> Unit,
    onQueued: () -> Unit,
    onBack: () -> Unit,
    viewModel: PlanEditViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AppHaptic(trigger = state.saved, pattern = HapticPattern.Success)
    AppHaptic(trigger = state.queued, pattern = HapticPattern.Success)
    AppHaptic(trigger = state.errorMessage, pattern = HapticPattern.Error)

    LaunchedEffect(state.saved) {
        if (state.saved) state.planId?.let(onSaved)
    }
    LaunchedEffect(state.queued) {
        if (state.queued) onQueued()
    }

    AppScaffold(title = "Edit Plan", onBack = onBack) {
        val contentModifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
        val master = state.master
        when {
            state.isLoading -> LoadingView(contentModifier)
            master == null || state.planId == null -> ErrorView(
                message = state.loadError ?: "Gagal memuat plan",
                modifier = contentModifier,
                onRetry = viewModel::load,
            )
            else -> PlanEditContent(
                state = state,
                master = master,
                onEdit = viewModel::edit,
                onSubmit = viewModel::submit,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun PlanEditContent(
    state: PlanEditUiState,
    master: PlanMasterData,
    onEdit: ((PlanEditUiState) -> PlanEditUiState) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val err = state.fieldErrors
    fun List<PlanOption>.find(id: Int?) = firstOrNull { it.id == id }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.errorMessage?.let { NoticeBanner(text = it, tone = StatusTone.Danger) }

        SectionCard(title = "Data plan") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppDatePickerField(
                    label = "Tgl invoice",
                    value = state.invoiceDate,
                    onValueChange = { v -> onEdit { it.copy(invoiceDate = v) } },
                    errorText = err["tgl_invoice"],
                )
                AppDatePickerField(
                    label = "Tgl pergi kanvas",
                    value = state.departDate,
                    onValueChange = { v -> onEdit { it.copy(departDate = v) } },
                    errorText = err["tgl_pergi_kanvas"],
                )
                AppDatePickerField(
                    label = "Tgl kembali kanvas (opsional)",
                    value = state.returnDate,
                    onValueChange = { v -> onEdit { it.copy(returnDate = v) } },
                    errorText = err["tgl_kembali_kanvas"],
                )
                AppDropdown(
                    label = "Market area",
                    items = master.marketAreas,
                    selected = master.marketAreas.find(state.marketAreaId),
                    onSelected = { o -> onEdit { it.copy(marketAreaId = o.id) } },
                    itemLabel = PlanOption::label,
                    errorText = err["market_area_id"],
                )
                AppDropdown(
                    label = "Kendaraan",
                    items = master.vehicles,
                    selected = master.vehicles.find(state.vehicleId),
                    onSelected = { o -> onEdit { it.copy(vehicleId = o.id) } },
                    itemLabel = PlanOption::label,
                    errorText = err["vehicle_id"],
                )
                AppTextField(
                    value = state.note,
                    onValueChange = { v -> onEdit { it.copy(note = v) } },
                    label = "Catatan (opsional)",
                    singleLine = false,
                    errorText = err["note"],
                )
            }
        }

        AppPrimaryButton(
            text = "Simpan perubahan",
            onClick = onSubmit,
            loading = state.isSaving,
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}