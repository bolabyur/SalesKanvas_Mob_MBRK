package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.R as LucideR
import com.mhyddnn.mubarokappmobile.core.common.Formatters
import com.mhyddnn.mubarokappmobile.core.designsystem.*
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun InvoiceOutletFormScreen(
    onCreated: (Int) -> Unit,
    onQueued: () -> Unit,
    onBack: () -> Unit,
    viewModel: InvoiceOutletFormViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    AppHaptic(trigger = state.createdId, pattern = HapticPattern.Success)
    AppHaptic(trigger = state.queued, pattern = HapticPattern.Success)
    AppHaptic(trigger = state.errorMessage, pattern = HapticPattern.Error)

    LaunchedEffect(state.createdId) {
        state.createdId?.let { id ->
            Toast.makeText(context, "Invoice berhasil dibuat!", Toast.LENGTH_SHORT).show()
            onCreated(id)
        }
    }

    LaunchedEffect(state.queued) {
        if (state.queued) {
            Toast.makeText(context, "Invoice disimpan offline. Akan dikirim otomatis.", Toast.LENGTH_LONG).show()
            onQueued()
        }
    }

    AppScaffold(title = "Buat Invoice", onBack = onBack) {
        when {
            state.isLoadingMaster -> LoadingView(Modifier.fillMaxSize())
            state.isOffline && !state.hasCachedData -> OfflineEmptyState(
                onRetry = viewModel::loadMasterData
            )
            else -> InvoiceFormContent(
                state = state,
                viewModel = viewModel,
                modifier = Modifier.fillMaxSize().background(AppTheme.colors.background)
            )
        }

        InvoiceItemPickerBottomSheet(
            isVisible = state.isBottomSheetOpen,
            state = state,
            onDismiss = viewModel::closeBottomSheet,
            onSearchChange = viewModel::setSearchQuery,
            onAddItem = viewModel::addProduct
        )
    }
}

@Composable
private fun OfflineEmptyState(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(AppTheme.colors.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
                    .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppLucideIcon(
                    drawableRes = LucideR.drawable.lucide_ic_cloud_off,
                    contentDescription = "No Data",
                    tint = AppTheme.colors.onSurfaceVariant,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(16.dp))
                AppText("Data belum tersimpan", style = AppTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                AppText(
                    "Data belum tersimpan. Buka fitur ini saat online terlebih dahulu.",
                    style = AppTheme.typography.bodyMedium,
                    color = AppTheme.colors.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                AppSecondaryButton(text = "Coba lagi", onClick = onRetry)
            }
        }
    }
}

@Composable
private fun InvoiceFormContent(
    state: InvoiceOutletFormUiState,
    viewModel: InvoiceOutletFormViewModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        state.errorMessage?.let { error ->
            NoticeBanner(text = error, tone = StatusTone.Danger)
        }

        AppDropdown(
            label = "Plan kanvas *",
            items = state.plans,
            selected = state.selectedPlan,
            onSelected = viewModel::selectPlan,
            itemLabel = { "${it.invoice} • ${Formatters.displayIsoDate(it.tglPergiKanvas?.take(10) ?: "")}" },
            errorText = state.fieldErrors["plan"]
        )

        AppDropdown(
            label = "Outlet *",
            items = state.outlets,
            selected = state.selectedOutlet,
            onSelected = viewModel::selectOutlet,
            itemLabel = { it.namaToko ?: "Outlet ${it.id}" },
            errorText = state.fieldErrors["outlet"]
        )

        Column {
            AppText("Tipe pembayaran *", style = AppTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
                    .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
                    .padding(4.dp)
            ) {
                listOf("Tunai", "Kredit").forEach { type ->
                    val isSelected = state.tipePembayaran == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isSelected) AppTheme.colors.primary else AppTheme.colors.surface,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { viewModel.setTipePembayaran(type) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AppText(
                            type,
                            style = AppTheme.typography.labelMedium,
                            color = if (isSelected) AppTheme.colors.onPrimary else AppTheme.colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
                .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppText("Item", style = AppTheme.typography.titleSmall)
                AppSecondaryButton(
                    text = "+ Tambah item",
                    onClick = viewModel::openBottomSheet,
                    modifier = Modifier.height(32.dp)
                )
            }
            Spacer(Modifier.height(12.dp))

            state.details.forEachIndexed { index, detail ->
                val product = state.products.find { it.id == detail.produkId }
                val harga = product?.produkHargas
                    ?.find { it.tipeHargaId == state.selectedOutlet?.tipeHargaId }?.harga ?: 0.0
                val isHargaError = harga == 0.0
                val isQtyError = detail.qty <= 0

                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            AppText(product?.name ?: "-", style = AppTheme.typography.bodyMedium)
                            if (isHargaError) {
                                AppText(
                                    "Harga belum diatur",
                                    style = AppTheme.typography.bodySmall,
                                    color = AppTheme.colors.error
                                )
                            } else {
                                AppText(
                                    "${Formatters.rupiah(harga.toLong())} / pcs",
                                    style = AppTheme.typography.bodySmall,
                                    color = AppTheme.colors.onSurfaceVariant
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppText(
                                Formatters.rupiah((detail.qty * harga).toLong()),
                                style = AppTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.width(8.dp))
                            AppIconButton(onClick = { viewModel.removeDetail(index) }) {
                                AppLucideIcon(
                                    drawableRes = LucideR.drawable.lucide_ic_trash_2,
                                    contentDescription = "Hapus",
                                    tint = AppTheme.colors.error,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                    if (isQtyError) {
                        AppText(
                            "Qty harus lebih dari 0",
                            style = AppTheme.typography.bodySmall,
                            color = AppTheme.colors.error
                        )
                    }
                    if (isHargaError) {
                        AppText(
                            "Harga produk belum diatur untuk tipe harga outlet ini.",
                            style = AppTheme.typography.bodySmall,
                            color = AppTheme.colors.error
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
                .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AppText("Perkiraan total", style = AppTheme.typography.titleSmall)
            AppText(
                Formatters.rupiah(state.totalEstimasi.toLong()),
                style = AppTheme.typography.titleMedium
            )
        }

        AppPrimaryButton(
            text = "Simpan invoice",
            onClick = viewModel::submit,
            loading = state.isSaving,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
