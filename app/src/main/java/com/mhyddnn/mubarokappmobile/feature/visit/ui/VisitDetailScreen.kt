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
                onReload = viewModel::load,
                onChangeStatus = viewModel::updateStatus,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun VisitDetailContent(
    visit: Visit,
    state: VisitDetailUiState,
    onReload: () -> Unit,
    onChangeStatus: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = state.queuedStatus ?: visit.status
    val dash = "-"

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.offlineMessage?.let { reason ->
            NoticeBanner(
                text = "Menampilkan data tersimpan di HP. $reason",
                tone = StatusTone.Warning,
                actionText = "Muat ulang",
                onAction = onReload,
            )
        }
        state.queuedStatus?.let {
            NoticeBanner(
                text = "Status ${VisitStatusUi.status(it).text} menunggu sinkron. " +
                        "Dikirim otomatis saat ada sinyal.",
                tone = StatusTone.Warning,
            )
        }

        SectionCard(
            title = visit.storeName,
            trailing = { StatusChip(VisitStatusUi.status(status)) },
        ) {
            LabeledRow(
                "Tgl kunjungan",
                visit.visitDate.takeIf { it.isNotBlank() }
                    ?.let { Formatters.displayIsoDate(it) } ?: dash,
            )
            LabeledRow("Market area", visit.marketArea ?: dash)
            visit.note?.let { LabeledRow("Catatan", it) }
        }

        // BATAL terkunci di BE (VisitService menolak), jadi tombol disembunyikan.
        if (status != VisitStatusUi.CANCELLED) {
            StatusActions(current = status, onChangeStatus = onChangeStatus)
        }
    }
}

@Composable
private fun StatusActions(current: String, onChangeStatus: (String) -> Unit) {
    var target by remember { mutableStateOf<String?>(null) }

    SectionCard(title = "Ubah status") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(VisitStatusUi.DONE, VisitStatusUi.CANCELLED)
                .filter { it != current }
                .forEach { status ->
                    AppSecondaryButton(
                        text = VisitStatusUi.status(status).text,
                        onClick = { target = status },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
        }
    }

    target?.let { status ->
        val cancel = status == VisitStatusUi.CANCELLED
        ConfirmDialog(
            title = "Ubah status ke ${VisitStatusUi.status(status).text}?",
            message = if (cancel)
                "Kunjungan yang dibatalkan tidak bisa diubah lagi. Dikirim otomatis saat ada sinyal."
            else "Dikirim otomatis saat ada sinyal.",
            confirmText = "Ubah",
            onConfirm = { onChangeStatus(status) },
            onDismiss = { target = null },
            destructive = cancel,
        )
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
                    queuedStatus = VisitStatusUi.DONE,
                ),
                onReload = {}, onChangeStatus = {},
                modifier = Modifier.fillMaxSize().background(AppTheme.colors.background),
            )
        }
    }
}