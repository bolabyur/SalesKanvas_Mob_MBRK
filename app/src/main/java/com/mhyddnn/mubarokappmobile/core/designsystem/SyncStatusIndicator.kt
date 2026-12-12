package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun SyncStatusIndicator(
    tag: String = "sync",
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var isSyncing by remember { mutableStateOf(false) }

    LaunchedEffect(tag) {
        WorkManager.getInstance(context)
            .getWorkInfosByTagFlow(tag)
            .collect { infos ->
                isSyncing = infos.any { it.state == WorkInfo.State.RUNNING }
            }
    }

    if (isSyncing) {
        BasicText(
            text = "Menyinkronkan data...",
            modifier = modifier
                .fillMaxWidth()
                .background(AppTheme.colors.primary)
                .padding(8.dp),
            style = TextStyle(color = AppTheme.colors.onPrimary),
        )
    }
}