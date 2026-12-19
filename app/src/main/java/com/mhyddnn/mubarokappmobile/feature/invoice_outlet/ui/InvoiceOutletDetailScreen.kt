package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.R as LucideR
import com.mhyddnn.mubarokappmobile.core.common.Formatters
import com.mhyddnn.mubarokappmobile.core.designsystem.*
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.DetailInvoiceOutletDto
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.InvoiceOutletDto
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun InvoiceOutletDetailScreen(
    onBack: () -> Unit,
    viewModel: InvoiceOutletDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCancelDialog by remember { mutableStateOf(false) }

    AppScaffold(title = "Detail Invoice", onBack = onBack) {
        when {
            state.isLoading -> LoadingView(Modifier.fillMaxSize())
            state.invoice == null -> ErrorView(
                message = state.errorMessage ?: "Invoice tidak ditemukan",
                modifier = Modifier.fillMaxSize(),
                onRetry = viewModel::load
            )
            else -> {
                val invoice = state.invoice!!
                val isBatal = invoice.status == "BATAL"
                val canCancel = !isBatal && invoice.status == "DRAFT" && state.canUpdate
                val cancelErrorMessage = state.cancelErrorMessage

                Column(modifier = Modifier.fillMaxSize().background(AppTheme.colors.background)) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (cancelErrorMessage != null) {
                            ErrorBanner(message = cancelErrorMessage)
                        }
                        if (isBatal) CancelledBanner()

                        HeaderCard(invoice = invoice, isBatal = isBatal)

                        Column(
                            modifier = Modifier.alpha(if (isBatal) 0.65f else 1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            InfoCard(invoice = invoice)
                            ItemCard(invoice = invoice)

                            if (invoice.tipePembayaran == "Kredit" && invoice.kartuPiutangOutlet != null) {
                                PiutangCard(invoice = invoice)
                            }
                        }
                    }

                    if (canCancel) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AppTheme.colors.background)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
                                    .border(1.dp, AppTheme.colors.error, RoundedCornerShape(10.dp))
                                    .clickable(enabled = !state.isCancelling) { showCancelDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                AppText(
                                    text = if (state.isCancelling) "Membatalkan invoice..." else "Batalkan invoice",
                                    style = AppTheme.typography.labelLarge,
                                    color = AppTheme.colors.error
                                )
                            }
                        }
                    }
                }

                AppConfirmDialog(
                    isVisible = showCancelDialog,
                    title = "Batalkan invoice?",
                    message = "Stok akan dikembalikan dan piutang dihapus. Tindakan ini tidak dapat diurungkan.",
                    confirmText = "Ya, batalkan",
                    isDestructive = true,
                    onConfirm = {
                        showCancelDialog = false
                        viewModel.cancelInvoice()
                    },
                    onDismiss = { showCancelDialog = false }
                )
            }
        }
    }
}

@Composable
private fun HeaderCard(invoice: InvoiceOutletDto, isBatal: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
            .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            BasicText(
                text = invoice.documentNumber ?: "-",
                style = AppTheme.typography.titleMedium.copy(
                    textDecoration = if (isBatal) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (isBatal) AppTheme.colors.onSurfaceVariant else AppTheme.colors.onSurface
                )
            )
            StatusChip(InvoiceOutletStatusUi.status(invoice.status.orEmpty()))
        }
        AppText(
            Formatters.displayIsoDate(invoice.tglInvoice?.take(10) ?: ""),
            style = AppTheme.typography.bodySmall,
            color = AppTheme.colors.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        AppText(
            text = Formatters.rupiah((invoice.totalTagihan?.toDoubleOrNull() ?: 0.0).toLong()),
            style = AppTheme.typography.titleLarge,
            color = if (isBatal) AppTheme.colors.onSurfaceVariant else AppTheme.colors.onSurface
        )
    }
}

@Composable
private fun InfoCard(invoice: InvoiceOutletDto) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
            .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppText("Informasi", style = AppTheme.typography.titleSmall)
        DividerLine()
        InfoRow(
            label = "Outlet",
            value = invoice.outlet?.namaToko ?: "-",
            subvalue = invoice.outlet?.alamat
        )
        InfoRow(
            label = "Plan kanvas",
            value = invoice.salesKanvasPlan?.invoice ?: "-"
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppText("Tipe pembayaran", style = AppTheme.typography.bodyMedium, color = AppTheme.colors.onSurfaceVariant)
            StatusChip(
                text = invoice.tipePembayaran ?: "-",
                tone = if (invoice.tipePembayaran == "Kredit") StatusTone.Info else StatusTone.Neutral
            )
        }
        InfoRow(
            label = "Tanggal invoice",
            value = Formatters.displayIsoDate(invoice.tglInvoice?.take(10) ?: "")
        )
    }
}

@Composable
private fun ItemCard(invoice: InvoiceOutletDto) {
    val items = invoice.detailInvoiceOutlets.orEmpty()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
            .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppText("Item", style = AppTheme.typography.titleSmall)
        DividerLine()
        if (items.isEmpty()) {
            AppText("-", style = AppTheme.typography.bodyMedium, color = AppTheme.colors.onSurfaceVariant)
        } else {
            items.forEachIndexed { index, detail ->
                if (index > 0) DividerLine()
                ItemRow(detail)
            }
        }
        DividerLine()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppText("Total tagihan", style = AppTheme.typography.labelLarge)
            AppText(
                Formatters.rupiah((invoice.totalTagihan?.toDoubleOrNull() ?: 0.0).toLong()),
                style = AppTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun ItemRow(detail: DetailInvoiceOutletDto) {
    val harga = detail.hargaSatuan?.toDoubleOrNull() ?: 0.0
    val subtotal = detail.subtotal?.toDoubleOrNull() ?: 0.0
    val batchLine = listOfNotNull(
        detail.batch?.kodeBatch?.takeIf { it.isNotBlank() }?.let { "Batch $it" },
        detail.batch?.expiredDate?.take(10)?.takeIf { it.isNotBlank() }?.let { "Exp ${Formatters.displayIsoDate(it)}" }
    ).joinToString(" • ")

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            AppText(
                detail.produk?.name ?: "Produk",
                style = AppTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            detail.produk?.code?.let { code ->
                AppText(code, style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurfaceVariant)
            }
        }
        if (batchLine.isNotBlank()) {
            AppText(batchLine, style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurfaceVariant)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AppText(
                "${detail.qty} x ${Formatters.rupiah(harga.toLong())}",
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant
            )
            AppText(
                Formatters.rupiah(subtotal.toLong()),
                style = AppTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun PiutangCard(invoice: InvoiceOutletDto) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
            .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppText("Piutang", style = AppTheme.typography.titleSmall)
        DividerLine()
        InfoRow(
            label = "Sisa piutang",
            value = Formatters.rupiah((invoice.kartuPiutangOutlet?.sisaPiutang?.toDoubleOrNull() ?: 0.0).toLong())
        )
        InfoRow(
            label = "Jatuh tempo",
            value = Formatters.displayIsoDate(invoice.kartuPiutangOutlet?.jatuhTempo?.take(10) ?: "-")
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String, subvalue: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        AppText(label, style = AppTheme.typography.bodyMedium, color = AppTheme.colors.onSurfaceVariant)
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f).padding(start = 16.dp)) {
            AppText(value, style = AppTheme.typography.labelLarge)
            if (!subvalue.isNullOrBlank()) {
                AppText(subvalue, style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DividerLine() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(AppTheme.colors.outline))
}

@Composable
private fun ErrorBanner(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.error.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
            .border(1.dp, AppTheme.colors.error, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppLucideIcon(
            drawableRes = LucideR.drawable.lucide_ic_triangle_alert,
            contentDescription = "Error",
            tint = AppTheme.colors.error,
            modifier = Modifier.size(16.dp)
        )
        AppText(text = message, color = AppTheme.colors.error, style = AppTheme.typography.bodyMedium)
    }
}

@Composable
private fun CancelledBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.error.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
            .border(1.dp, AppTheme.colors.error.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppLucideIcon(
            drawableRes = LucideR.drawable.lucide_ic_ban,
            contentDescription = "Batal",
            tint = AppTheme.colors.error,
            modifier = Modifier.size(16.dp)
        )
        AppText(text = "Invoice ini telah dibatalkan.", color = AppTheme.colors.error, style = AppTheme.typography.bodyMedium)
    }
}