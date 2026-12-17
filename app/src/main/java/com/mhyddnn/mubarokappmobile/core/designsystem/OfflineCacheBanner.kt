package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme
import dev.jordond.connectivity.compose.rememberConnectivityState

@Composable
fun ConnectivityBanner(modifier: Modifier = Modifier) {
    val connectivity = rememberConnectivityState { autoStart = true }
    AnimatedVisibility(
        visible = !connectivity.isConnected,
        enter = slideInVertically() + fadeIn(),
        exit = slideOutVertically() + fadeOut(),
    ) {
        BasicText(
            text = "Tidak ada koneksi internet",
            modifier = modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .background(AppTheme.colors.error)
                .padding(8.dp),
            style = TextStyle(color = AppTheme.colors.onError),
        )
    }
}