package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.R as LucideR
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
                AppLucideIcon(
                    drawableRes = LucideR.drawable.lucide_ic_list_filter,
                    contentDescription = "Filter",
                    modifier = Modifier.size(24.dp)
                )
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
                        val matchTipe = selectedTipePembayaran == "Semua" ||
                                invoice.tipePembayaran == selectedTipePembayaran
                        val matchOutlet = selectedOutletFilter == "Semua outlet" ||
                                invoice.outletName == selectedOutletFilter
                        matchSearch && matchTipe && matchOutlet
                    }

                    when {
                        state.isLoading -> AppSkeletonList(modifier = Modifier.fillMaxSize(), count = 5)
                        state.invoices.isEmpty() && state.pendingInvoices.isEmpty() -> {
                            EmptyView("Belum ada Invoice", Modifier.fillMaxSize())
                        }
                        filteredInvoices.isEmpty() && state.pendingInvoices.isEmpty() -> {
                            EmptyView("Tidak ada invoice yang sesuai filter", Modifier.fillMaxSize())
                        }
                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 88.dp)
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
            }

            if (state.canCreate) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .background(AppTheme.colors.primary, RoundedCornerShape(999.dp))
                        .clickable { onAddClick() }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLucideIcon(
                            drawableRes = LucideR.drawable.lucide_ic_plus,
                            contentDescription = "Buat Invoice",
                            modifier = Modifier.size(20.dp),
                            tint = AppTheme.colors.onPrimary
                        )
                        AppText(
                            "Buat Invoice",
                            style = AppTheme.typography.labelLarge,
                            color = AppTheme.colors.onPrimary
                        )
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
    val isDraft = invoice.status.equals("DRAFT", ignoreCase = true)
    val shape = RoundedCornerShape(10.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface, shape)
            .then(
                if (isDraft) Modifier.dashedBorder(1.dp, AppTheme.colors.outline, 10.dp)
                else Modifier.border(1.dp, AppTheme.colors.outline, shape)
            )
            .clickable { onClick() }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppText(
                text = invoice.documentNumber ?: "INV-${invoice.id}",
                style = AppTheme.typography.titleMedium
            )
            StatusChip(InvoiceOutletStatusUi.status(invoice.status))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                AppLucideIcon(
                    drawableRes = LucideR.drawable.lucide_ic_store,
                    contentDescription = "Outlet",
                    modifier = Modifier.size(16.dp),
                    tint = AppTheme.colors.onSurfaceVariant
                )
                BasicText(
                    text = invoice.outletName ?: "-",
                    style = AppTheme.typography.bodyMedium.copy(color = AppTheme.colors.onSurfaceVariant),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AppLucideIcon(
                    drawableRes = LucideR.drawable.lucide_ic_calendar,
                    contentDescription = "Tanggal",
                    modifier = Modifier.size(14.dp),
                    tint = AppTheme.colors.onSurfaceVariant
                )
                AppText(
                    text = Formatters.displayIsoDate(invoice.tglInvoice),
                    style = AppTheme.typography.bodySmall,
                    color = AppTheme.colors.onSurfaceVariant
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(AppTheme.colors.outline))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PaymentTypeChip(invoice.tipePembayaran)
            AppText(
                text = Formatters.rupiah(invoice.totalTagihan.toLong()),
                style = AppTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun PaymentTypeChip(type: String) {
    val isKredit = type.equals("Kredit", ignoreCase = true)
    Box(
        modifier = Modifier
            .background(
                if (isKredit) AppTheme.colors.primary else AppTheme.colors.surface,
                RoundedCornerShape(999.dp)
            )
            .then(
                if (isKredit) Modifier
                else Modifier.border(1.dp, AppTheme.colors.outline, RoundedCornerShape(999.dp))
            )
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        AppText(
            text = type.ifBlank { "-" },
            style = AppTheme.typography.labelSmall,
            color = if (isKredit) AppTheme.colors.onPrimary else AppTheme.colors.onSurface
        )
    }
}

@Composable
fun PendingInvoiceCard(
    invoice: PendingInvoiceOutlet,
    onRetry: (String) -> Unit,
    onDiscard: (String) -> Unit,
) {
    val borderColor = if (invoice.failedMessage != null) AppTheme.colors.error else AppTheme.colors.outline
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
            .dashedBorder(width = 1.dp, color = borderColor, cornerRadius = 10.dp)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppText("Draft Pending", style = AppTheme.typography.titleMedium)
            StatusChip(text = "Belum terkirim", tone = StatusTone.Warning)
        }
        AppText(
            "Outlet ID: ${invoice.outletId}",
            style = AppTheme.typography.bodyMedium,
            color = AppTheme.colors.onSurfaceVariant
        )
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

private fun Modifier.dashedBorder(
    width: Dp,
    color: Color,
    cornerRadius: Dp,
): Modifier = this.drawBehind {
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
        style = Stroke(
            width = width.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
        ),
    )
}