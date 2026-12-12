package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme
import com.valentinilk.shimmer.shimmer

@Composable
fun AppSkeletonListItem(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(20.dp)
                .shimmer()
                .background(AppTheme.colors.outlineVariant, RoundedCornerShape(4.dp))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.4f)
                .height(16.dp)
                .shimmer()
                .background(AppTheme.colors.outlineVariant, RoundedCornerShape(4.dp))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.3f)
                .height(24.dp)
                .shimmer()
                .background(AppTheme.colors.outlineVariant, RoundedCornerShape(4.dp))
        )
    }
}

@Composable
fun AppSkeletonList(
    modifier: Modifier = Modifier,
    count: Int = 5
) {
    Column(modifier = modifier) {
        repeat(count) {
            AppSkeletonListItem()
        }
    }
}