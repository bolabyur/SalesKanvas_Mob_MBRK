package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.R as LucideR
import com.mhyddnn.mubarokappmobile.core.navigation.Routes
import com.mhyddnn.mubarokappmobile.feature.salescanvas.SalesCanvasRoutes
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

data class BottomNavItem(val label: String, @DrawableRes val iconRes: Int, val route: Any)

@Composable
fun MubarokBottomNav(
    currentRoute: Any?,
    onNavigate: (Any) -> Unit
) {
    val items = listOf(
        BottomNavItem("Beranda", LucideR.drawable.lucide_ic_house, Routes.Home),
        BottomNavItem("Transaksi", LucideR.drawable.lucide_ic_receipt, SalesCanvasRoutes.Hub),
        BottomNavItem("Master", LucideR.drawable.lucide_ic_database, SalesCanvasRoutes.Hub),
        BottomNavItem("Akun", LucideR.drawable.lucide_ic_user, Routes.Profile)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.background)
            .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
                    .background(
                        if (isSelected) AppTheme.colors.primary else AppTheme.colors.background,
                        RoundedCornerShape(999.dp)
                    )
                    .clickable { onNavigate(item.route) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AppLucideIcon(
                    drawableRes = item.iconRes,
                    contentDescription = item.label,
                    tint = if (isSelected) AppTheme.colors.onPrimary else AppTheme.colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                AppText(
                    text = item.label,
                    style = AppTheme.typography.labelSmall,
                    color = if (isSelected) AppTheme.colors.onPrimary else AppTheme.colors.onSurfaceVariant
                )
            }
        }
    }
}