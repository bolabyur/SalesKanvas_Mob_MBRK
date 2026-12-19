package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.R as LucideR
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun AppScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(AppTheme.colors.background)) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppTheme.colors.background)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    AppIconButton(onClick = onBack) {
                        AppLucideIcon(
                            drawableRes = LucideR.drawable.lucide_ic_arrow_left,
                            contentDescription = "Kembali"
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
                AppText(text = title, style = AppTheme.typography.titleLarge)
            }
            Row(content = actions)
        }

        // Offline Banner (Desain Stitch)
        OfflineCacheBanner(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)
        )

        // Content
        Box(modifier = Modifier.weight(1f)) {
            content(PaddingValues(0.dp))
        }
    }
}