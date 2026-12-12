package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mhyddnn.mubarokappmobile.core.common.Formatters
import com.mhyddnn.mubarokappmobile.core.designsystem.*
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.domain.InvoiceOutlet
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.domain.PendingInvoiceOutlet
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun InvoiceOutletListScreen(
    onInvoiceClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onBack: () -> Unit,
    viewModel: InvoiceOutletListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showFilterSheet by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTipePembayaran by remember { mutableStateOf("Semua") }
    var selectedOutletFilter by remember { mutableStateOf("Semua outlet") }

    AppScaffold(
        title = "Invoice Outlet",
        onBack = onBack,
        actions = {
            AppIconButton(onClick = { showFilterSheet = true }) {
                AppStitchIcon(Icons.Default.FilterList, contentDescription = "Filter")
            }
            if (state.canCreate) {
                AppIconButton(onClick = onAddClick) {
                    AppStitchIcon(Icons.Default.Add, contentDescription = "Tambah")
                }
            }
        },
    ) {
        Box(modifier = Modifier.fillMaxSize().background(AppTheme.colors.background)) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                AppStitchSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Cari nomor invoice / outlet...",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Semua", "Tunai", "Kredit").forEach { filter ->
                        val isSelected = selectedTipePembayaran == filter
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) AppTheme.colors.primary else AppTheme.colors.surface,
                                    RoundedCornerShape(999.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) AppTheme.colors.primary else AppTheme.colors.outline,
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable { selectedTipePembayaran = filter }
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AppText(
                                text = filter,
                                style = AppTheme.typography.labelMedium,
                                color = if (isSelected) AppTheme.colors.onPrimary else AppTheme.colors.onSurface
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    val filteredInvoices = state.invoices.filter { invoice ->
                        val matchSearch = searchQuery.isEmpty() ||
                                invoice.documentNumber?.contains(searchQuery, true) == true ||
                                invoice.outletName?.contains(searchQuery, true) == true
                        val matchTipe = selectedTipePembayaran == "Semua" || invoice.tipePembayaran == selectedTipePembayaran
                        val matchOutlet = selectedOutletFilter == "Semua outlet" || invoice.outletName == selectedOutletFilter
                        matchSearch && matchTipe && matchOutlet
                    }

                    if (state.isLoading) {
                        LoadingView(Modifier.fillMaxSize())
                    } else if (state.invoices.isEmpty() && state.pendingInvoices.isEmpty()) {
                        EmptyView("Belum ada Invoice", Modifier.fillMaxSize())
                    } else if (filteredInvoices.isEmpty() && state.pendingInvoices.isEmpty()) {
                        EmptyView("Tidak ada invoice yang sesuai filter", Modifier.fillMaxSize())
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            state.pendingInvoices.forEach { pending ->
                                item { PendingInvoiceCard(pending, viewModel::retryPending, viewModel::discardPending) }
                            }
                            items(filteredInvoices) { invoice ->
                                InvoiceCard(invoice, onClick = { onInvoiceClick(invoice.id) })
                            }
                        }
                    }
                }
            }

            InvoiceFilterBottomSheet(
                isVisible = showFilterSheet,
                availableOutlets = state.availableOutlets,
                onDismiss = { showFilterSheet = false },
                onApply = { outletFilter, tipeFilter, _ ->
                    selectedOutletFilter = outletFilter
                    selectedTipePembayaran = tipeFilter
                    showFilterSheet = false
                }
            )
        }
    }
}

@Composable
fun InvoiceCard(invoice: InvoiceOutlet, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
            .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            AppText(invoice.documentNumber ?: "INV-${invoice.id}", style = AppTheme.typography.titleMedium)
            AppBadge(text = "Terkirim", isOutline = true)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                AppStitchIcon(Icons.Default.Storefront, contentDescription = "Outlet", modifier = Modifier.size(16.dp), tint = AppTheme.colors.onSurfaceVariant)
                AppText(invoice.outletName ?: "-", style = AppTheme.typography.bodyMedium, color = AppTheme.colors.onSurfaceVariant)
            }
            AppText(Formatters.displayIsoDate(invoice.tglInvoice), style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurfaceVariant)
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            AppText(Formatters.rupiah(invoice.totalTagihan.toLong()), style = AppTheme.typography.titleMedium)
            AppBadge(text = invoice.tipePembayaran, isPrimary = true)
        }
    }
}

@Composable
fun PendingInvoiceCard(invoice: PendingInvoiceOutlet, onRetry: (String) -> Unit, onDiscard: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
            .border(1.dp, AppTheme.colors.error, RoundedCornerShape(10.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AppText("Draft Pending", style = AppTheme.typography.titleMedium)
            AppBadge(text = "Belum terkirim", isOutline = true)
        }
        AppText("Outlet ID: ${invoice.outletId}", style = AppTheme.typography.bodyMedium)
        AppText(Formatters.rupiah(invoice.totalTagihan.toLong()), style = AppTheme.typography.titleMedium)
        if (invoice.failedMessage != null) {
            AppText(invoice.failedMessage, style = AppTheme.typography.bodySmall, color = AppTheme.colors.error)
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                AppSecondaryButton(text = "Hapus", onClick = { onDiscard(invoice.id) }, modifier = Modifier.height(32.dp))
                Spacer(Modifier.width(8.dp))
                AppPrimaryButton(text = "Kirim Ulang", onClick = { onRetry(invoice.id) }, modifier = Modifier.height(32.dp))
            }
        }
    }
}