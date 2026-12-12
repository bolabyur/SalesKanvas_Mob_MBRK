package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.R as LucideR
import com.composeunstyled.UnstyledButton
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

private val CardPadding = PaddingValues(14.dp)

@Composable
fun MenuListItem(
    title: String,
    modifier: Modifier = Modifier,
    @DrawableRes leadingIconRes: Int? = null,
    subtitle: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography

    UnstyledButton(
        onClick = onClick ?: {},
        enabled = enabled && onClick != null,
        shape = CardShape,
        contentPadding = CardPadding,
        modifier = modifier
            .fillMaxWidth()
            .surface(color = colors.surface, elevation = 1.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIconRes != null) {
            Box(
                modifier = Modifier
                    .surface(color = colors.primaryContainer, shape = RoundedCornerShape(12.dp))
                    .padding(8.dp),
            ) {
                AppLucideIcon(
                    drawableRes = leadingIconRes,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = colors.onPrimaryContainer,
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            AppText(
                text = title,
                style = typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                AppText(
                    text = subtitle,
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onClick != null) {
            AppLucideIcon(
                drawableRes = LucideR.drawable.lucide_ic_chevron_right,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}