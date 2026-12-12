package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

object AppNavTransitions {
    private const val DURATION = 300

    val enter: EnterTransition =
        slideInHorizontally(animationSpec = tween(DURATION), initialOffsetX = { it }) +
            fadeIn(animationSpec = tween(DURATION))

    val exit: ExitTransition =
        slideOutHorizontally(animationSpec = tween(DURATION), targetOffsetX = { -it / 4 }) +
            fadeOut(animationSpec = tween(DURATION))

    val popEnter: EnterTransition =
        slideInHorizontally(animationSpec = tween(DURATION), initialOffsetX = { -it / 4 }) +
            fadeIn(animationSpec = tween(DURATION))

    val popExit: ExitTransition =
        slideOutHorizontally(animationSpec = tween(DURATION), targetOffsetX = { it }) +
            fadeOut(animationSpec = tween(DURATION))
}