package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned // TAMBAHKAN IMPORT INI
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun <T> AppStitchDropdown(
    label: String,
    items: List<T>,
    selected: T?,
    onSelected: (T) -> Unit,
    itemLabel: (T) -> String,
    modifier: Modifier = Modifier,
    errorText: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    var dropdownWidth by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    Column(modifier = modifier.onGloballyPositioned { dropdownWidth = it.size.width }) {
        if (label.isNotEmpty()) {
            AppText(label, color = AppTheme.colors.onSurface, style = AppTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
                .border(1.dp, if (errorText != null) AppTheme.colors.error else AppTheme.colors.outline, RoundedCornerShape(10.dp))
                .clickable { expanded = !expanded }
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            AppText(
                text = selected?.let(itemLabel) ?: "Pilih $label",
                color = if (selected == null) AppTheme.colors.onSurfaceVariant else AppTheme.colors.onSurface,
                style = AppTheme.typography.bodyMedium,
                maxLines = 1
            )
            AppIcon(
                Icons.Default.ArrowDropDown,
                contentDescription = "Buka",
                tint = AppTheme.colors.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }

        if (errorText != null) {
            AppText(errorText, color = AppTheme.colors.error, style = AppTheme.typography.bodySmall)
        }

        if (expanded) {
            Popup(
                onDismissRequest = { expanded = false },
                properties = PopupProperties(focusable = true)
            ) {
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.95f),
                    exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.95f)
                ) {
                    Box(
                        modifier = Modifier
                            .width(with(density) { dropdownWidth.toDp() })
                            .heightIn(max = 200.dp) // Maksimal tinggi
                            .background(AppTheme.colors.surface, RoundedCornerShape(10.dp))
                            .border(1.dp, AppTheme.colors.outline, RoundedCornerShape(10.dp))
                    ) {
                        LazyColumn {
                            items(items) { item ->
                                val isSelected = item == selected
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelected(item)
                                            expanded = false
                                        }
                                        .background(if (isSelected) AppTheme.colors.primaryContainer else AppTheme.colors.surface)
                                        .padding(horizontal = 12.dp, vertical = 12.dp)
                                ) {
                                    AppText(
                                        text = itemLabel(item),
                                        style = AppTheme.typography.bodyMedium,
                                        color = if (isSelected) AppTheme.colors.onPrimaryContainer else AppTheme.colors.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}