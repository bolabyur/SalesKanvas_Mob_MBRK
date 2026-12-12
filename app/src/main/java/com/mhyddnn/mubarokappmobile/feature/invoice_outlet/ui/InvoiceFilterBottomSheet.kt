package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mhyddnn.mubarokappmobile.core.designsystem.*
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.OutletDto
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

// KONSTANTA UNTUK MENGHINDARI DUPLIKASI STRING
internal const val SEMUA_OUTLET = "Semua outlet"

@Composable
fun InvoiceFilterBottomSheet(
    isVisible: Boolean,
    availableOutlets: List<OutletDto>,
    onDismiss: () -> Unit,
    onApply: (outlet: String, tipePembayaran: String, tanggal: String) -> Unit
) {
    var selectedOutlet by remember { mutableStateOf(SEMUA_OUTLET) } // Menggunakan konstanta
    var startDate by remember { mutableStateOf("2026-12-01") }
    var endDate by remember { mutableStateOf("2026-12-03") }
    var paymentType by remember { mutableStateOf("Semua") }

    AppBottomSheet(isVisible = isVisible, onDismiss = onDismiss) {
        AppBottomSheetHandle()

        AppText("Filter", style = AppTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        // OUTLET DROPDOWN (DATA ASLI)
        val outletNames = listOf(SEMUA_OUTLET) + availableOutlets.map { it.namaToko ?: "Outlet ${it.id}" } // Menggunakan konstanta
        AppStitchDropdown(
            label = "Outlet",
            items = outletNames,
            selected = selectedOutlet,
            onSelected = { selectedOutlet = it },
            itemLabel = { it }
        )
        Spacer(Modifier.height(16.dp))

        // TANGGAL
        Column {
            AppText("Tanggal", style = AppTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppStitchTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = "",
                    modifier = Modifier.weight(1f)
                )
                AppStitchTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = "",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        // TIPE PEMBAYARAN
        Column {
            AppText("Tipe pembayaran", style = AppTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTheme.colors.outlineVariant.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                    .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Semua", "Tunai", "Kredit").forEach { type ->
                    val isSelected = paymentType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isSelected) AppTheme.colors.surface else AppTheme.colors.outlineVariant.copy(alpha = 0.2f),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { paymentType = type }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AppText(
                            text = type,
                            style = AppTheme.typography.labelMedium,
                            color = if (isSelected) AppTheme.colors.onSurface else AppTheme.colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // TOMBOL AKSI
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppSecondaryButton(
                text = "Reset",
                onClick = {
                    selectedOutlet = SEMUA_OUTLET // Menggunakan konstanta
                    paymentType = "Semua"
                },
                modifier = Modifier.weight(1f)
            )
            AppPrimaryButton(
                text = "Terapkan",
                onClick = {
                    onApply(selectedOutlet, paymentType, "$startDate s/d $endDate")
                },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}