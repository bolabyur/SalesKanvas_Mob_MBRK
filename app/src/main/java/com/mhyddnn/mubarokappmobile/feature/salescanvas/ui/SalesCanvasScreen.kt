package com.mhyddnn.mubarokappmobile.feature.salescanvas.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.R as LucideR
import com.mhyddnn.mubarokappmobile.core.designsystem.*
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.InvoiceOutletRoutes
import com.mhyddnn.mubarokappmobile.feature.salescanvas.SalesCanvasRoutes
import com.mhyddnn.mubarokappmobile.feature.visit.VisitRoutes
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun SalesCanvasScreen(
    onMenuClick: (Any) -> Unit,
    onBack: () -> Unit,
) {
    AppScaffold(title = "Sales Kanvas", onBack = onBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppText("Transaksi", style = AppTheme.typography.titleSmall)
            listOf(
                Triple("Plan", LucideR.drawable.lucide_ic_calendar_check, SalesCanvasRoutes.Plan),
                Triple("Kunjungan", LucideR.drawable.lucide_ic_map_pin, VisitRoutes.VisitList),
                Triple("Invoice Outlet", LucideR.drawable.lucide_ic_file_text, InvoiceOutletRoutes.InvoiceOutletList),
                Triple("Penjualan", LucideR.drawable.lucide_ic_shopping_cart, SalesCanvasRoutes.Hub),
            ).chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { (label, iconRes, route) ->
                        MenuShortcutCard(
                            label = label,
                            iconRes = iconRes,
                            onClick = { onMenuClick(route) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

/** Layar kosong untuk menu yang belum dibuat (Penjualan, Retur, Tagihan). */
@Composable
fun SalesCanvasPlaceholderScreen(title: String, onBack: () -> Unit) {
    AppScaffold(title = title, onBack = onBack) {
        EmptyView(
            message = "Belum ada konten",
            modifier = Modifier.background(AppTheme.colors.background),
        )
    }
}