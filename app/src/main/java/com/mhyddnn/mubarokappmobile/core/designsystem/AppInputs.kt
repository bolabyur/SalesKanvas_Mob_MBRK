package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.R as LucideR
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun AppStitchSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
            .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppLucideIcon(
            drawableRes = LucideR.drawable.lucide_ic_search,
            contentDescription = "Cari",
            tint = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = AppTheme.typography.bodyMedium.copy(color = AppTheme.colors.onSurface),
            cursorBrush = SolidColor(AppTheme.colors.primary),
            modifier = Modifier.weight(1f),
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    AppText(placeholder, style = AppTheme.typography.bodyMedium, color = AppTheme.colors.onSurfaceVariant)
                }
                innerTextField()
            }
        )
        if (value.isNotEmpty()) {
            AppIconButton(onClick = { onValueChange("") }, modifier = Modifier.size(24.dp)) {
                AppLucideIcon(
                    drawableRes = LucideR.drawable.lucide_ic_x,
                    contentDescription = "Hapus",
                    tint = AppTheme.colors.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun AppStitchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    errorText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true
) {
    Column(modifier = modifier) {
        if (label.isNotEmpty()) {
            AppText(label, style = AppTheme.typography.titleSmall, color = AppTheme.colors.onSurface)
            Spacer(Modifier.height(4.dp))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = AppTheme.typography.bodyMedium.copy(color = AppTheme.colors.onSurface),
            cursorBrush = SolidColor(AppTheme.colors.primary),
            keyboardOptions = keyboardOptions,
            singleLine = singleLine,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
                .border(1.dp, if (errorText != null) AppTheme.colors.error else AppTheme.colors.outline, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    AppText("Masukkan $label", style = AppTheme.typography.bodyMedium, color = AppTheme.colors.onSurfaceVariant)
                }
                innerTextField()
            }
        )
        if (errorText != null) {
            Spacer(Modifier.height(4.dp))
            AppText(errorText, style = AppTheme.typography.bodySmall, color = AppTheme.colors.error)
        }
    }
}