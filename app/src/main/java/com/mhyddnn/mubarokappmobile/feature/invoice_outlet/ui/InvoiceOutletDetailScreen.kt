package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mhyddnn.mubarokappmobile.core.common.Formatters
import com.mhyddnn.mubarokappmobile.core.designsystem.*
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
        Box(modifier = Modifier.fillMaxSize().background(AppTheme.colors.background)) {
            when {
                state.isLoading -> LoadingView(Modifier.fillMaxSize())
                state.invoice == null -> ErrorView(
                    message = state.errorMessage ?: "Invoice tidak ditemukan",
                    modifier = Modifier.fillMaxSize(),
                    onRetry = viewModel::load
                )
                else -> InvoiceDetailContent(
                    invoice = state.invoice!!,
                    cancelErrorMessage = state.cancelErrorMessage,
                    canUpdate = state.canUpdate,
                    onShowCancelDialog = { showCancelDialog = true }
                )
            }

            AppConfirmDialog(
                isVisible = showCancelDialog,
                title = "Batalkan invoice?",
                message = "Stok akan dikembalikan dan piutang dihapus. Tindakan ini tidak dapat diurungkan.",
                confirmText = "Ya, batalkan",
                isDestructive = true,
                onConfirm = {
                    showCancelDialog = false
                    viewModel.cancelInvoice(onSuccess = { onBack() })
                },
                onDismiss = { showCancelDialog = false }
            )
        }
    }
}

@Composable
private fun InvoiceDetailContent(
    invoice: InvoiceOutletDto,
    cancelErrorMessage: String?,
    canUpdate: Boolean,
    onShowCancelDialog: () -> Unit
) {
    val isBatal = invoice.status == "BATAL"
    val canCancel = !isBatal && invoice.status == "DRAFT"

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (cancelErrorMessage != null) ErrorBanner(message = cancelErrorMessage)
        if (isBatal) CancelledBanner()

        HeaderCard(invoice = invoice, isBatal = isBatal)

        Column(modifier = Modifier.alpha(if (isBatal) 0.65f else 1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoCard(invoice = invoice)
            ItemCard(invoice = invoice)

            // KARTU PIUTANG (HANYA UNTUK KREDIT)
            if (invoice.tipePembayaran == "Kredit" && invoice.kartuPiutangOutlet != null) {
                PiutangCard(invoice = invoice)
            }
        }

        // TOMBOL BATAL (HANYA JIKA PUNYA IZIN & STATUS DRAFT)
        if (canCancel && canUpdate) {
            Spacer(Modifier.height(16.dp))
            AppSecondaryButton(
                text = "Batalkan invoice",
                onClick = onShowCancelDialog,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PiutangCard(invoice: InvoiceOutletDto) {
    Column(
        modifier = Modifier.fillMaxWidth().background(AppTheme.colors.surface, RoundedCornerShape(10.dp)).border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppText(text = "Piutang", style = AppTheme.typography.titleSmall)
        LabeledRow("Sisa piutang", Formatters.rupiah((invoice.kartuPiutangOutlet?.sisaPiutang?.toDoubleOrNull() ?: 0.0).toLong()))
        LabeledRow("Jatuh tempo", Formatters.displayIsoDate(invoice.kartuPiutangOutlet?.jatuhTempo?.take(10) ?: "-"))
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Row(
        modifier = Modifier.fillMaxWidth().background(AppTheme.colors.error.copy(alpha = 0.1f), RoundedCornerShape(10.dp)).border(1.dp, AppTheme.colors.error, RoundedCornerShape(10.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppStitchIcon(Icons.Default.Warning, contentDescription = "Error", tint = AppTheme.colors.error, modifier = Modifier.size(16.dp))
        AppText(text = message, color = AppTheme.colors.error, style = AppTheme.typography.bodyMedium)
    }
}

@Composable
private fun CancelledBanner() {
    Row(
        modifier = Modifier.fillMaxWidth().background(AppTheme.colors.error.copy(alpha = 0.1f), RoundedCornerShape(10.dp)).border(1.dp, AppTheme.colors.error.copy(alpha = 0.3f), RoundedCornerShape(10.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppStitchIcon(Icons.Default.Block, contentDescription = "Batal", tint = AppTheme.colors.error, modifier = Modifier.size(16.dp))
        AppText(text = "Invoice ini telah dibatalkan.", color = AppTheme.colors.error, style = AppTheme.typography.bodyMedium)
    }
}

@Composable
private fun HeaderCard(invoice: InvoiceOutletDto, isBatal: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth().background(AppTheme.colors.surface, RoundedCornerShape(10.dp)).border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp)).padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                text = invoice.documentNumber ?: "-",
                style = AppTheme.typography.titleMedium.copy(
                    textDecoration = if (isBatal) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (isBatal) AppTheme.colors.onSurfaceVariant else AppTheme.colors.onSurface
                )
            )
            if (isBatal) AppBadge(text = "Batal", isDanger = true) else AppBadge(text = invoice.status ?: "DRAFT", isOutline = true)
        }
        Spacer(Modifier.height(4.dp))
        AppText(Formatters.displayIsoDate(invoice.tglInvoice?.take(10) ?: ""), style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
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
        modifier = Modifier.fillMaxWidth().background(AppTheme.colors.surface, RoundedCornerShape(10.dp)).border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp)).padding(16.dp)
    ) {
        AppText(text = "Informasi", style = AppTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
        LabeledRow("Outlet", invoice.outlet?.namaToko ?: "-")
        LabeledRow("Tipe Pembayaran", invoice.tipePembayaran ?: "-")
        LabeledRow("Tanggal", Formatters.displayIsoDate(invoice.tglInvoice?.take(10) ?: ""))
    }
}

@Composable
private fun ItemCard(invoice: InvoiceOutletDto) {
    Column(
        modifier = Modifier.fillMaxWidth().background(AppTheme.colors.surface, RoundedCornerShape(10.dp)).border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp)).padding(16.dp)
    ) {
        AppText(text = "Item", style = AppTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
        invoice.detailInvoiceOutlets?.forEach { detail ->
            LabeledRow(
                label = "${detail.produk?.name ?: "Produk"} (Qty: ${detail.qty})",
                value = Formatters.rupiah((detail.subtotal?.toDoubleOrNull() ?: 0.0).toLong())
            )
        }
    }
}

@Composable
private fun LabeledRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        AppText(label, style = AppTheme.typography.bodyMedium, color = AppTheme.colors.onSurfaceVariant)
        AppText(value, style = AppTheme.typography.bodyMedium, color = AppTheme.colors.onSurface)
    }
}