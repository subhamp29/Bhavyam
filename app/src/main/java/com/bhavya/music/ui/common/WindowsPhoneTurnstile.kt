package com.bhavya.music.ui.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.bhavya.music.data.local.ScreenTransitionStyle
import kotlinx.coroutines.delay

/**
 * Windows Phone / Metro "turnstile" motion, ported from Ever Dialer.
 *
 * Two layers make up the look:
 *  1. NavHost level (see [ScreenTransitions]): a soft fade in, fade out, and a
 *     small slide when a screen is popped.
 *  2. Content level (this file): the entering page swings in on a hinge along
 *     its left edge, like a turnstile. [PredictiveBackScreen] applies this to
 *     every pushed screen automatically through [wpTurnstilePage].
 *
 * The per-element modifiers further down ([wpTurnstileHeader], [wpTurnstileCard],
 * [wpTurnstileItem] ...) are the original Ever Dialer cascade, where each header,
 * card or list row flips in with its own delay. They are NOT wired into any
 * screen yet. Use them on a screen's elements if you want the cascade; if you do,
 * skip the page-level swing for that screen so the two don't stack.
 */

/** Rapid start that decelerates hard with zero overshoot: the Metro curve. */
val MetroTurnstileEasing = CubicBezierEasing(0.1f, 0.9f, 0.2f, 1f)

const val WP_ENTER_MS = 750
const val WP_EXIT_MS = 650

/**
 * Remembers whether the screen that is entering arrived by a forward push or by
 * popping back, so it knows which way to swing in. Written from the NavHost
 * transition lambdas, read when the entering screen first composes.
 */
object TurnstileNavigationTracker {
    @Volatile
    var lastNavigationIsBack: Boolean = false
        private set

    @Volatile
    var navigationGeneration: Long = 0L
        private set

    @Volatile
    private var lastEntryId: String? = null

    /**
     * Idempotent per back stack entry: the NavHost may evaluate a transition
     * lambda more than once for the same navigation, and that must not restart
     * the per-element animations.
     */
    fun recordEnter(isBack: Boolean, entryId: String?) {
        lastNavigationIsBack = isBack
        if (entryId == null || entryId != lastEntryId) {
            lastEntryId = entryId
            navigationGeneration++
        }
    }
}

/** Starting pose of one element or page, depending on travel direction. */
private fun turnstileRotationY(isBack: Boolean, forward: Float, back: Float) = if (isBack) back else forward

/**
 * Whole-page turnstile used by [PredictiveBackScreen]. [progress] runs 0 -> 1.
 * Hinged on the left edge, rotates in from -30 degrees (forward) or +20 degrees
 * (back) while sliding in and fading up. Values match Ever Dialer's "Card" role.
 */
internal fun Modifier.wpTurnstilePage(progress: () -> Float, isBack: Boolean): Modifier =
    this.graphicsLayer {
        val p = progress().coerceIn(0f, 1f)
        val remaining = 1f - p
        rotationY = remaining * turnstileRotationY(isBack, -30f, 20f)
        translationX = remaining * (if (isBack) -60f else 75f).dp.toPx()
        alpha = p
        transformOrigin = TransformOrigin(0f, 0.5f)
        cameraDistance = 16f * density
    }

/**
 * What kind of element is animating. Decides its delay and how far it swings,
 * so headers land first and list rows follow in a short cascade.
 */
sealed class TurnstileRole {
    data object Header : TurnstileRole()
    data object Control : TurnstileRole()
    data class Card(val order: Int = 0) : TurnstileRole()
    data class ListItem(val index: Int = 0) : TurnstileRole()
}

/**
 * Per-element turnstile (the original Ever Dialer cascade). No-ops unless the
 * Windows Phone style is selected.
 */
@Composable
fun Modifier.wpTurnstile(
    role: TurnstileRole = TurnstileRole.Card(),
    customDelayMs: Int? = null,
    durationMs: Int = WP_ENTER_MS,
): Modifier {
    if (ScreenTransitions.style != ScreenTransitionStyle.WINDOWS_PHONE) return this

    val isBack = TurnstileNavigationTracker.lastNavigationIsBack
    val generation = TurnstileNavigationTracker.navigationGeneration

    val delayMs = customDelayMs ?: when (role) {
        is TurnstileRole.Header -> 0
        is TurnstileRole.Control -> 60
        is TurnstileRole.Card -> 110 + (role.order * 45).coerceAtMost(260)
        is TurnstileRole.ListItem -> (80 + role.index * 45).coerceAtMost(360)
    }

    val initialRotationY = if (!isBack) {
        when (role) {
            is TurnstileRole.Header -> -22f
            is TurnstileRole.Control -> -26f
            is TurnstileRole.Card -> -30f
            is TurnstileRole.ListItem -> -32f
        }
    } else {
        when (role) {
            is TurnstileRole.Header -> 16f
            is TurnstileRole.Control -> 18f
            is TurnstileRole.Card -> 20f
            is TurnstileRole.ListItem -> 22f
        }
    }

    val initialTranslationXDp = if (!isBack) {
        when (role) {
            is TurnstileRole.Header -> 40f
            is TurnstileRole.Control -> 60f
            is TurnstileRole.Card -> 75f
            is TurnstileRole.ListItem -> 80f
        }
    } else {
        when (role) {
            is TurnstileRole.Header -> -35f
            is TurnstileRole.Control -> -50f
            is TurnstileRole.Card -> -60f
            is TurnstileRole.ListItem -> -65f
        }
    }

    val progress = remember(generation) { Animatable(0f) }

    LaunchedEffect(generation) {
        if (delayMs > 0) delay(delayMs.toLong())
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = MetroTurnstileEasing),
        )
    }

    // Once settled, set no rotation or translation at all so scrolling stays fully native.
    if (progress.value >= 1f) return this

    return this.graphicsLayer {
        val currentProgress = progress.value
        val remaining = 1f - currentProgress
        rotationY = remaining * initialRotationY
        translationX = remaining * initialTranslationXDp.dp.toPx()
        alpha = currentProgress.coerceIn(0f, 1f)
        transformOrigin = TransformOrigin(0f, 0.5f) // hinged on the left edge
        cameraDistance = 16f * density
    }
}

/** Headers and top app bars. */
@Composable
fun Modifier.wpTurnstileHeader(delayMs: Int? = null): Modifier =
    this.wpTurnstile(role = TurnstileRole.Header, customDelayMs = delayMs)

/** Tabs, search pills, buttons and chips. */
@Composable
fun Modifier.wpTurnstileControl(delayMs: Int? = null): Modifier =
    this.wpTurnstile(role = TurnstileRole.Control, customDelayMs = delayMs)

/** Section cards and containers. */
@Composable
fun Modifier.wpTurnstileCard(order: Int = 0, delayMs: Int? = null): Modifier =
    this.wpTurnstile(role = TurnstileRole.Card(order), customDelayMs = delayMs)

/** Staggered list rows in a LazyColumn. */
@Composable
fun Modifier.wpTurnstileItem(index: Int, delayMs: Int? = null): Modifier =
    this.wpTurnstile(role = TurnstileRole.ListItem(index), customDelayMs = delayMs)
