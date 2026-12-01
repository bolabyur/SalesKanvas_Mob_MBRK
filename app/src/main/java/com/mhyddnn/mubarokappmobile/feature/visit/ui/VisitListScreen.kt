package com.mhyddnn.mubarokappmobile.feature.visit.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mhyddnn.mubarokappmobile.core.common.Formatters
import com.mhyddnn.mubarokappmobile.core.designsystem.*
import com.mhyddnn.mubarokappmobile.feature.visit.domain.PendingVisit
import com.mhyddnn.mubarokappmobile.feature.visit.domain.Visit
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme
import com.mhyddnn.mubarokappmobile.ui.theme.MubarokAppTheme

@Composable
fun VisitListScreen(
    onVisitClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onBack: () -> Unit,
    viewModel: VisitListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AppScaffold(
        title = "Kunjungan",
        onBack = onBack,
        actions = {
            // ponytail: belum dicek session.has("visit:write"); tambahkan saat fitur permission ada.
            AppIconButton(onClick = onAddClick) {
                AppIcon(
                    Icons.Default.Add,
                    contentDescription = "Tambah kunjungan",
                    tint = AppTheme.colors.onPrimaryContainer,
                )
            }
        },
    ) {
        val contentModifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
        when {
            state.isLoading -> LoadingView(contentModifier)
            state.errorMessage != null && state.visits.isEmpty() && state.pendingVisits.isEmpty() ->
                ErrorView(state.errorMessage!!, contentModifier, onRetry = viewModel::load)
            state.visits.isEmpty() && state.pendingVisits.isEmpty() ->
                EmptyView("Belum ada kunjungan", contentModifier)
            else -> VisitList(
                state = state,
                onRefresh = viewModel::refresh,
                onLoadMore = viewModel::loadMore,
                onVisitClick = onVisitClick,
                onRetryPending = viewModel::retryPending,
                onDiscardPending = viewModel::discardPending,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun VisitList(
    state: VisitListUiState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onVisitClick: (Int) -> Unit,
    onRetryPending: (String) -> Unit,
    onDiscardPending: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    PaginationEffect(listState = listState, onLoadMore = onLoadMore)
    RefreshableBox(isRefreshing = state.isRefreshing, onRefresh = onRefresh, modifier = modifier) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.offlineMessage?.let { reason ->
                item(key = "offline") {
                    NoticeBanner(
                        text = "Menampilkan data tersimpan di HP. $reason",
                        tone = StatusTone.Warning,
                        actionText = "Muat ulang",
                        onAction = onRefresh,
                    )
                }
            }
            items(state.pendingVisits, key = { "pending-${it.id}" }) { pending ->
                PendingVisitCard(pending, onRetry = onRetryPending, onDiscard = onDiscardPending)
            }
            items(state.visits, key = { it.id }) { visit ->
                ListItemCard(
                    title = visit.storeName,
                    subtitle = visit.marketArea,
                    trailingValue = visit.visitDate
                        .takeIf { it.isNotBlank() }
                        ?.let { Formatters.displayIsoDate(it) },
                    trailingLabel = "Tgl kunjungan",
                    chips = { StatusChip(VisitStatusUi.status(visit.status)) },
                    onClick = { onVisitClick(visit.id) },
                )
            }
            if (state.isAppending) {
                item(key = "append-loading") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        AppSpinner(color = AppTheme.colors.primary, strokeWidth = 2.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingVisitCard(
    visit: PendingVisit,
    onRetry: (String) -> Unit,
    onDiscard: (String) -> Unit,
) {
    var confirmDiscard by remember { mutableStateOf(false) }
    val failed = visit.failedMessage != null

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ListItemCard(
            title = visit.storeName,
            subtitle = visit.failedMessage ?: "Menunggu sinkron",
            trailingValue = Formatters.displayIsoDate(visit.visitDate),
            trailingLabel = "Tgl kunjungan",
            chips = {
                StatusChip(
                    text = if (failed) "Gagal" else "Belum terkirim",
                    tone = if (failed) StatusTone.Danger else StatusTone.Warning,
                )
            },
        )
        if (failed) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                AppTextButton(
                    text = "Hapus",
                    onClick = { confirmDiscard = true },
                    color = AppTheme.colors.error,
                )
                AppTextButton(text = "Kirim ulang", onClick = { onRetry(visit.id) })
            }
        }
    }

    if (confirmDiscard) {
        ConfirmDialog(
            title = "Hapus kunjungan ini?",
            message = "Kunjungan belum pernah tercatat di server dan akan hilang permanen dari HP.",
            confirmText = "Hapus",
            onConfirm = { onDiscard(visit.id) },
            onDismiss = { confirmDiscard = false },
            destructive = true,
        )
    }
}

/** Contoh data untuk preview (dipakai juga oleh preview detail). */
internal val previewVisit = Visit(
    id = 1,
    storeName = "Toko Berkah",
    visitDate = "2026-11-12",
    status = VisitStatusUi.PLANNED,
    note = "Bawa katalog baru",
    marketArea = "Kudus",
)

@Preview(name = "Terang")
@Preview(name = "Gelap", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VisitListPreview() {
    MubarokAppTheme {
        AppScaffold(title = "Kunjungan", onBack = {}) {
            VisitList(
                state = VisitListUiState(
                    visits = listOf(
                        previewVisit,
                        previewVisit.copy(id = 2, storeName = "Toko Makmur", status = VisitStatusUi.DONE),
                    ),
                    pendingVisits = listOf(
                        PendingVisit("k1", "Toko Sejahtera", "2026-11-13", failedMessage = null),
                        PendingVisit("k2", "Toko Lancar", "2026-11-13", failedMessage = "Invalid reference"),
                    ),
                    offlineMessage = "Gagal terhubung ke server.",
                ),
                onRefresh = {}, onLoadMore = {}, onVisitClick = {},
                onRetryPending = {}, onDiscardPending = {},
                modifier = Modifier.fillMaxSize().background(AppTheme.colors.background),
            )
        }
    }
}