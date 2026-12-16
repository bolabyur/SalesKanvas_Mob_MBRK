package com.mhyddnn.mubarokappmobile.feature.dashboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.R as LucideR
import com.mhyddnn.mubarokappmobile.core.designsystem.*
import com.mhyddnn.mubarokappmobile.feature.salescanvas.SalesCanvasRoutes
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun DashboardScreen(
    onMenuClick: (Any) -> Unit,
    onOpenProfile: () -> Unit,
    onRelogin: () -> Unit,
    onBottomNavClick: (Any) -> Unit,
    currentRoute: Any?,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val menus by viewModel.menus.collectAsStateWithLifecycle()
    val needsRelogin by viewModel.needsRelogin.collectAsStateWithLifecycle()
    val unsyncedCount by viewModel.unsyncedCount.collectAsStateWithLifecycle()

    if (session == null) {
        // Skeleton Loading State
        Column(modifier = modifier.fillMaxSize().background(AppTheme.colors.background)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(40.dp).background(AppTheme.colors.outlineVariant, CircleShape))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.width(120.dp).height(20.dp).background(AppTheme.colors.outlineVariant, RoundedCornerShape(4.dp)))
                        Box(modifier = Modifier.width(80.dp).height(16.dp).background(AppTheme.colors.outlineVariant, RoundedCornerShape(4.dp)))
                    }
                }
                Spacer(Modifier.height(8.dp))
                AppSkeletonList(count = 6)
            }
            Spacer(modifier = Modifier.weight(1f))
            MubarokBottomNav(
                currentRoute = currentRoute,
                onNavigate = onBottomNavClick
            )
        }
        return
    }

    // Loaded State
    Column(modifier = modifier.fillMaxSize().background(AppTheme.colors.background)) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (needsRelogin) {
                // NoticeBanner relogin
            } else if (unsyncedCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppTheme.colors.outlineVariant.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLucideIcon(
                        drawableRes = LucideR.drawable.lucide_ic_refresh_cw,
                        contentDescription = "Sync",
                        tint = AppTheme.colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    AppText("$unsyncedCount data belum terkirim", style = AppTheme.typography.bodyMedium)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp).background(AppTheme.colors.outlineVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AppText("SA", style = AppTheme.typography.labelMedium)
                    }
                    Column {
                        AppText("Halo, ${session?.username ?: "User"}", style = AppTheme.typography.titleLarge)
                        AppText(session?.roleName ?: "", style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurfaceVariant)
                    }
                }
                AppIconButton(onClick = onOpenProfile) {
                    AppLucideIcon(
                        drawableRes = LucideR.drawable.lucide_ic_bell,
                        contentDescription = "Notifikasi"
                    )
                }
            }
        }

        // Content Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val groupedMenus = menus.groupBy { it.section }
            groupedMenus.forEach { (section, sectionMenus) ->
                item(span = { GridItemSpan(2) }) {
                    AppText(
                        text = section,
                        style = AppTheme.typography.titleSmall,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                items(sectionMenus) { menu ->
                    MenuCard(menu, onClick = { onMenuClick(menu.route) })
                }
            }
        }

        // Bottom Nav
        MubarokBottomNav(
            currentRoute = currentRoute,
            onNavigate = onBottomNavClick
        )
    }
}

@Composable
private fun MenuCard(menu: DashboardMenu, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
            .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppLucideIcon(
            drawableRes = menu.iconRes,
            contentDescription = menu.title
        )
        AppText(text = menu.title, style = AppTheme.typography.labelMedium)
    }
}