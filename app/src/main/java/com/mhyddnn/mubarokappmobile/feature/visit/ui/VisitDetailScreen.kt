package com.mhyddnn.mubarokappmobile.feature.visit.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mhyddnn.mubarokappmobile.core.common.Formatters
import com.mhyddnn.mubarokappmobile.core.designsystem.*
import com.mhyddnn.mubarokappmobile.feature.visit.domain.Visit
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme
import com.mhyddnn.mubarokappmobile.ui.theme.MubarokAppTheme

@Composable
fun VisitDetailScreen(
    onBack: () -> Unit,
    viewModel: VisitDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AppScaffold(title = "Detail Kunjungan", onBack = onBack) {
        val contentModifier = Modifier.fillMaxSize().background(AppTheme.colors.background)
        val visit = state.visit
        when {
            state.isLoading -> LoadingView(contentModifier)
            visit == null -> ErrorView(
                message = state.errorMessage ?: "Kunjungan tidak ditemukan",
                modifier = contentModifier,
                onRetry = viewModel::load,
            )
            else -> VisitDetailContent(
                visit = visit,
                state = state,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun VisitDetailContent(
    visit: Visit,
    state: VisitDetailUiState,
    modifier: Modifier = Modifier,
) {
    val dash = "-"

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionCard(
            title = visit.storeName,
            trailing = { StatusChip(VisitStatusUi.status(visit.status)) },
        ) {
            LabeledRow(
                "Tgl kunjungan",
                visit.visitDate.takeIf { it.isNotBlank() }
                    ?.let { Formatters.displayIsoDate(it) } ?: dash,
            )
            LabeledRow("Market area", visit.marketArea ?: dash)
            visit.note?.let { LabeledRow("Catatan", it) }
        }
    }
}

@Preview(name = "Terang")
@Preview(name = "Gelap", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VisitDetailPreview() {
    MubarokAppTheme {
        AppScaffold(title = "Detail Kunjungan", onBack = {}) {
            VisitDetailContent(
                visit = previewVisit,
                state = VisitDetailUiState(
                    isLoading = false,
                    visit = previewVisit,
                    offlineMessage = "Gagal terhubung ke server.",
                ),
                modifier = Modifier.fillMaxSize().background(AppTheme.colors.background),
            )
        }
    }
}
