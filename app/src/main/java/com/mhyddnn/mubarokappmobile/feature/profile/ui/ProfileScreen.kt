package com.mhyddnn.mubarokappmobile.feature.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun ProfileScreen(
    onBottomNavClick: (Any) -> Unit,
    currentRoute: Any?,
    isDarkTheme: Boolean,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val session by viewModel.session.collectAsStateWithLifecycle(initialValue = null)

    Column(modifier = Modifier.fillMaxSize().background(AppTheme.colors.background)) {
        Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            AppText("Akun", style = AppTheme.typography.titleLarge)
        }

        Column(
            modifier = Modifier.weight(1f).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
                    .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp).background(AppTheme.colors.outlineVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AppText(
                        text = session?.username?.take(2)?.uppercase() ?: "SA",
                        style = AppTheme.typography.titleMedium
                    )
                }
                Column {
                    AppText(session?.username ?: "Super Admin", style = AppTheme.typography.titleMedium)
                    AppText(
                        session?.roleName ?: "Super Admin",
                        style = AppTheme.typography.bodySmall,
                        color = AppTheme.colors.onSurfaceVariant
                    )
                }
            }

            // Theme Switch Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
                    .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    AppLucideIcon(
                        drawableRes = LucideR.drawable.lucide_ic_moon,
                        contentDescription = "Tema",
                        tint = AppTheme.colors.onSurfaceVariant
                    )
                    AppText("Ganti tema", style = AppTheme.typography.labelMedium)
                }
                AppSwitch(
                    checked = isDarkTheme,
                    onCheckedChange = { viewModel.toggleTheme(isDarkTheme) }
                )
            }

            // Logout Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
                    .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
                    .clickable { viewModel.logout() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppLucideIcon(
                    drawableRes = LucideR.drawable.lucide_ic_log_out,
                    contentDescription = "Keluar",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                AppText("Keluar", style = AppTheme.typography.labelLarge)
            }
        }

        MubarokBottomNav(
            currentRoute = currentRoute,
            onNavigate = onBottomNavClick
        )
    }
}