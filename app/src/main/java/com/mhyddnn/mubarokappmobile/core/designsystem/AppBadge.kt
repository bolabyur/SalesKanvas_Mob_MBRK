package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun AppBadge(
    text: String,
    isPrimary: Boolean = false,
    isOutline: Boolean = false,
    isDanger: Boolean = false
) {
    val bgColor = when {
        isDanger -> AppTheme.colors.error.copy(alpha = 0.1f)
        isPrimary -> AppTheme.colors.primary
        isOutline -> AppTheme.colors.surface
        else -> AppTheme.colors.outline.copy(alpha = 0.1f) // Menggantikan surfaceVariant yang tidak ada
    }
    val textColor = when {
        isDanger -> AppTheme.colors.error
        isPrimary -> AppTheme.colors.onPrimary
        isOutline -> AppTheme.colors.onSurface
        else -> AppTheme.colors.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(999.dp))
            .then(
                if (isOutline) Modifier.border(1.dp, AppTheme.colors.outline, RoundedCornerShape(999.dp)) else Modifier
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        AppText(text = text, style = AppTheme.typography.labelSmall, color = textColor)
    }
}