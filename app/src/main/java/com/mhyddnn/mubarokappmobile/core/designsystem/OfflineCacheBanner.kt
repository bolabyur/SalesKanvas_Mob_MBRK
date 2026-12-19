package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.R as LucideR
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme
import dev.jordond.connectivity.Connectivity
import dev.jordond.connectivity.compose.rememberConnectivityState

@Composable
fun OfflineCacheBanner(modifier: Modifier = Modifier) {
    val connectivityState = rememberConnectivityState { autoStart = true }
    val isOffline = connectivityState.status !is Connectivity.Status.Connected

    AnimatedVisibility(
        visible = isOffline,
        enter = slideInVertically() + fadeIn(),
        exit = slideOutVertically() + fadeOut(),
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .background(AppTheme.colors.primaryContainer, RoundedCornerShape(10.dp))
                .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppLucideIcon(
                drawableRes = LucideR.drawable.lucide_ic_wifi_off,
                contentDescription = "Offline",
                tint = AppTheme.colors.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            AppText(
                text = "Anda sedang offline. Menampilkan data tersimpan.",
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurface,
            )
        }
    }
}
