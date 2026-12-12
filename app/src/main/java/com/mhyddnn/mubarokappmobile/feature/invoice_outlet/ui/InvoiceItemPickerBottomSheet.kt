package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import com.composables.icons.lucide.R as LucideR
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mhyddnn.mubarokappmobile.core.common.Formatters
import com.mhyddnn.mubarokappmobile.core.designsystem.*
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.ProductDto
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun InvoiceItemPickerBottomSheet(
    isVisible: Boolean,
    state: InvoiceOutletFormUiState,
    onDismiss: () -> Unit,
    onSearchChange: (String) -> Unit,
    onAddItem: (Int, Int) -> Unit,
) {
    var selectedProduct by remember { mutableStateOf<ProductDto?>(null) }
    var qty by remember { mutableIntStateOf(1) }

    AppBottomSheet(isVisible = isVisible, onDismiss = onDismiss) {
        AppBottomSheetHandle()
        AppText("Tambah item", style = AppTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        AppStitchSearchField(value = state.searchProductQuery, onValueChange = onSearchChange, placeholder = "Cari produk...")
        Spacer(Modifier.height(16.dp))

        if (selectedProduct == null) {
            val filteredProducts = state.products.filter { product ->
                val matchSearch = product.name?.contains(state.searchProductQuery, true) == true
                val hasPrice = product.produkHargas?.any { it.tipeHargaId == state.selectedOutlet?.tipeHargaId } == true
                matchSearch && hasPrice
            }

            if (filteredProducts.isEmpty()) {
                AppText(
                    text = "Tidak ada produk yang harganya diatur untuk Outlet ini.",
                    style = AppTheme.typography.bodyMedium,
                    color = AppTheme.colors.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 350.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredProducts) { product ->
                        val harga = product.produkHargas?.find { it.tipeHargaId == state.selectedOutlet?.tipeHargaId }?.harga ?: 0.0
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { selectedProduct = product }.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                AppText(product.name ?: "-", style = AppTheme.typography.labelLarge)
                                AppText(product.code ?: "-", style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurfaceVariant)
                            }
                            AppText(Formatters.rupiah(harga.toLong()), style = AppTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth().background(AppTheme.colors.outlineVariant.copy(alpha = 0.2f), RoundedCornerShape(10.dp)).border(1.dp, AppTheme.colors.primary, RoundedCornerShape(10.dp)).padding(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        AppText(selectedProduct!!.name ?: "", style = AppTheme.typography.labelLarge)
                        AppText(selectedProduct!!.code ?: "", style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurfaceVariant)
                    }
                    val harga = selectedProduct!!.produkHargas?.find { it.tipeHargaId == state.selectedOutlet?.tipeHargaId }?.harga ?: 0.0
                    AppText(Formatters.rupiah(harga.toLong()), style = AppTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    AppText("Jumlah", style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurfaceVariant)
                    Row(
                        modifier = Modifier
                            .background(AppTheme.colors.surface, RoundedCornerShape(8.dp))
                            .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(8.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconButton(onClick = { if (qty > 1) qty-- }, modifier = Modifier.size(36.dp)) {
                            AppLucideIcon(
                                drawableRes = LucideR.drawable.lucide_ic_minus,
                                contentDescription = "Kurangi",
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        AppText(qty.toString(), modifier = Modifier.padding(horizontal = 12.dp), style = AppTheme.typography.labelLarge)
                        AppIconButton(onClick = { qty++ }, modifier = Modifier.size(36.dp)) {
                            AppLucideIcon(
                                drawableRes = LucideR.drawable.lucide_ic_plus,
                                contentDescription = "Tambah",
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppSecondaryButton(text = "Batal", onClick = { selectedProduct = null; qty = 1 }, modifier = Modifier.weight(1f))
                AppPrimaryButton(text = "Tambah", onClick = { onAddItem(selectedProduct!!.id, qty); selectedProduct = null; qty = 1 }, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}