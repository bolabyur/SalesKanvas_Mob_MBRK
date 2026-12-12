package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun MenuShortcutCard(
    label: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
            .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppLucideIcon(
            drawableRes = iconRes,
            contentDescription = label
        )
        AppText(text = label, style = AppTheme.typography.labelMedium)
    }
}