package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.runtime.Composable
import io.github.compose.jindong.Jindong
import io.github.compose.jindong.dsl.Haptic
import io.github.compose.jindong.core.model.HapticIntensity
import kotlin.time.Duration.Companion.milliseconds

enum class HapticPattern {
    Short, Success, Error
}

@Composable
fun AppHaptic(
    trigger: Any?,
    pattern: HapticPattern = HapticPattern.Short
) {
    Jindong(trigger) {
        when (pattern) {
            HapticPattern.Short -> {
                Haptic(duration = 30.milliseconds)
            }
            HapticPattern.Success -> {
                Haptic(duration = 30.milliseconds, intensity = HapticIntensity.LIGHT)
                Haptic(duration = 80.milliseconds, intensity = HapticIntensity.STRONG)
            }
            HapticPattern.Error -> {
                Haptic(duration = 50.milliseconds, intensity = HapticIntensity.STRONG)
                Haptic(duration = 100.milliseconds, intensity = HapticIntensity.STRONG)
            }
        }
    }
}