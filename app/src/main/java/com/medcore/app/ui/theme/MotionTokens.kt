package com.medcore.app.ui.theme

import android.provider.Settings
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalContext

/**
 * Motion tokens derived from 21ar/open-ui:
 * - Trackables Card Morph to Screen (1925098757): fluid spring expansion & reversal without overshoot under reduced motion.
 * - Google AI Mode Search Morph (1851038948): quick background fade + anchored search bar settle + staggered filter pills.
 */
object MotionTokens {
    const val BackgroundFadeOutMs = 140
    const val PillStaggerStepMs = 40
    const val ReducedFadeMs = 90

    fun cardMorphBoundsSpec(reducedMotion: Boolean): FiniteAnimationSpec<Rect> {
        return if (reducedMotion) {
            snap()
        } else {
            spring(
                dampingRatio = 0.86f,
                stiffness = Spring.StiffnessMediumLow
            )
        }
    }

    fun searchMorphBoundsSpec(reducedMotion: Boolean): FiniteAnimationSpec<Rect> {
        return if (reducedMotion) {
            snap()
        } else {
            spring(
                dampingRatio = 0.90f,
                stiffness = Spring.StiffnessMedium
            )
        }
    }

    fun fadeSpec(reducedMotion: Boolean): FiniteAnimationSpec<Float> {
        return if (reducedMotion) {
            tween(durationMillis = ReducedFadeMs)
        } else {
            tween(durationMillis = BackgroundFadeOutMs)
        }
    }

    @OptIn(ExperimentalSharedTransitionApi::class)
    fun cardBoundsTransform(reducedMotion: Boolean): BoundsTransform =
        BoundsTransform { _, _ -> cardMorphBoundsSpec(reducedMotion) }

    @OptIn(ExperimentalSharedTransitionApi::class)
    fun searchBoundsTransform(reducedMotion: Boolean): BoundsTransform =
        BoundsTransform { _, _ -> searchMorphBoundsSpec(reducedMotion) }
}

/**
 * Reads system animator duration scale so reduced motion is respected automatically.
 */
@Composable
fun rememberSystemReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
        scale == 0f
    }
}
