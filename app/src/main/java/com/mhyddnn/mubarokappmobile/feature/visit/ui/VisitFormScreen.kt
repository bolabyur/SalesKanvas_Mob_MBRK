package com.mhyddnn.mubarokappmobile.feature.visit.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mhyddnn.mubarokappmobile.core.designsystem.*
import com.mhyddnn.mubarokappmobile.feature.visit.domain.VisitMasterData
import com.mhyddnn.mubarokappmobile.feature.visit.domain.VisitOption
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme
import com.mhyddnn.mubarokappmobile.ui.theme.MubarokAppTheme

@Composable
fun VisitFormScreen(
    onCreated: (Int) -> Unit,
    onQueued: () -> Unit,
    onBack: () -> Unit,
    viewModel: VisitFormViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Haptic Feedback
    AppHaptic(trigger = state.createdId, pattern = HapticPattern.Success)
    AppHaptic(trigger = state.queued, pattern = HapticPattern.Success)
    AppHaptic(trigger = state.errorMessage, pattern = HapticPattern.Error)

    LaunchedEffect(state.createdId) { state.createdId?.let(onCreated) }
    LaunchedEffect(state.queued) { if (state.queued) onQueued() }

    AppScaffold(title = "Tambah Kunjungan", onBack = onBack) {
        val contentModifier = Modifier.fillMaxSize().background(AppTheme.colors.background)
        val master = state.master
        when {
            state.isLoading -> LoadingView(contentModifier)
            master == null -> ErrorView(
                message = state.loadError ?: "Gagal memuat data",
                modifier = contentModifier,
                onRetry = viewModel::loadMaster,
            )
            else -> VisitFormContent(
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
private fun VisitFormContent(
    state: VisitFormUiState,
    master: VisitMasterData,
    onEdit: ((VisitFormUiState) -> VisitFormUiState) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val err = state.fieldErrors

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        master.offlineMessage?.let { reason ->
            NoticeBanner(
                text = "Pilihan dari data tersimpan di HP. Kunjungan dikirim otomatis saat " +
                        "ada sinyal. $reason",
                tone = StatusTone.Warning,
            )
        }
        state.errorMessage?.let { NoticeBanner(text = it, tone = StatusTone.Danger) }

        SectionCard(title = "Data kunjungan") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTextField(
                    value = state.storeName,
                    onValueChange = { v -> onEdit { it.copy(storeName = v) } },
                    label = "Nama toko",
                    errorText = err["store_name"],
                )
                AppDatePickerField(
                    label = "Tgl kunjungan",
                    value = state.visitDate,
                    onValueChange = { v -> onEdit { it.copy(visitDate = v) } },
                    errorText = err["visit_date"],
                )
                AppDropdown(
                    label = "Market area",
                    items = master.marketAreas,
                    selected = master.marketAreas.firstOrNull { it.id == state.marketAreaId },
                    onSelected = { o -> onEdit { it.copy(marketAreaId = o.id) } },
                    itemLabel = VisitOption::label,
                    errorText = err["market_area_id"],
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
            text = "Simpan kunjungan",
            onClick = onSubmit,
            loading = state.isSaving,
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(name = "Terang")
@Preview(name = "Gelap", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VisitFormPreview() {
    val master = VisitMasterData(
        marketAreas = listOf(VisitOption(1, "Kudus"), VisitOption(2, "Pati")),
        offlineMessage = "Gagal terhubung ke server.",
    )
    MubarokAppTheme {
        AppScaffold(title = "Tambah Kunjungan", onBack = {}) {
            VisitFormContent(
                state = VisitFormUiState(
                    isLoading = false,
                    master = master,
                    marketAreaId = 1,
                    fieldErrors = mapOf("store_name" to "Wajib diisi"),
                ),
                master = master,
                onEdit = {}, onSubmit = {},
                modifier = Modifier.fillMaxSize().background(AppTheme.colors.background),
            )
        }
    }
}