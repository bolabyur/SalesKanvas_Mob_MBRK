package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.Modifier

fun Modifier.keyboardAware(): Modifier = this
    .navigationBarsPadding()
    .imePadding()