package com.bhavya.music.ui.common

import android.os.SystemClock
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.navigation.NavBackStackEntry
import com.bhavya.music.data.local.ScreenTransitionStyle
import com.bhavya.music.ui.navigation.Screen
import java.util.concurrent.ConcurrentHashMap

/**
 * User-selectable screen transitions for the NavHost, ported from Ever Dialer.
 *
 *  - SPRING:        the app's existing Material 3 Expressive springs (default, unchanged).
 *  - ZOOM:          the new screen grows out of the exact spot that was tapped and
 *                   shrinks back into it on back. The screen underneath eases back
 *                   slightly so it reads as depth.
 *  - CARDS:         the new screen slides in as a card over the old one, which recedes
 *                   (scales down, dims and parallaxes left); back reverses it. The card
 *                   also starts with rounded corners and a shadow that flatten as it
 *                   lands (see [PredictiveBackScreen]).
 *  - WINDOWS_PHONE: Metro turnstile. Soft fades at the NavHost level, and the entering
 *                   page swings in on a left-edge hinge (see [WindowsPhoneTurnstile.kt]).
 *
 * Splash/Login hand-offs always use SPRING: there is no meaningful "tapped
 * spot" there and a zoom or turnstile into the app would look odd.
 *
 * Timings and curves are Ever Dialer's own. They are deliberately long and soft;
 * lower the *_MS constants to make a style snappier.
 *
 * [style] is written by BhavyaTheme from the saved preference and read from the
 * NavHost transition lambdas (which are not composable), hence the volatile var.
 */
object ScreenTransitions {
    @Volatile
    var style: ScreenTransitionStyle = ScreenTransitionStyle.SPRING

    // Same curves Ever Dialer uses: fast departure, long soft landing.
    private val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    private val EmphasizedIn = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
    internal val CardsEase = CubicBezierEasing(0.2f, 0f, 0.2f, 1f)

    private const val ZOOM_ENTER_MS = 600
    private const val ZOOM_EXIT_MS = 800
    private const val ZOOM_POP_MS = 800
    internal const val CARDS_PUSH_MS = 780
    private const val CARDS_POP_MS = 700

    private const val ZOOM_FROM_SCALE = 0.04f
    private const val ZOOM_UNDERLAY_SCALE = 0.96f

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.isRootHandOff(): Boolean {
        val from = initialState.destination.route
        val to = targetState.destination.route
        return from == Screen.Splash.route || from == Screen.Login.route ||
            to == Screen.Splash.route || to == Screen.Login.route
    }

    private fun effectiveStyle(scope: AnimatedContentTransitionScope<NavBackStackEntry>): ScreenTransitionStyle =
        if (scope.isRootHandOff()) ScreenTransitionStyle.SPRING else style

    /** A screen is being pushed on top of another. */
    fun enter(scope: AnimatedContentTransitionScope<NavBackStackEntry>): EnterTransition {
        TurnstileNavigationTracker.recordEnter(isBack = false, entryId = scope.targetState.id)
        return when (effectiveStyle(scope)) {
            ScreenTransitionStyle.SPRING -> ExpressiveMotion.forwardEnter()
            ScreenTransitionStyle.ZOOM -> {
                val origin = TapOriginTracker.currentOrigin()
                // Remember where this exact screen opened from so back can shrink into it.
                TapOriginTracker.rememberForEntry(scope.targetState.id, origin)
                scaleIn(
                    animationSpec = tween(ZOOM_ENTER_MS, easing = Emphasized),
                    initialScale = ZOOM_FROM_SCALE,
                    transformOrigin = origin,
                ) + fadeIn(tween(ZOOM_ENTER_MS, easing = Emphasized))
            }
            ScreenTransitionStyle.CARDS ->
                slideInHorizontally(tween(CARDS_PUSH_MS, easing = CardsEase)) { it } +
                    scaleIn(tween(CARDS_PUSH_MS, easing = CardsEase), initialScale = 0.91f)
            ScreenTransitionStyle.WINDOWS_PHONE ->
                fadeIn(tween(WP_ENTER_MS, easing = LinearOutSlowInEasing))
        }
    }

    /** The screen underneath, while another is pushed over it. */
    fun exit(scope: AnimatedContentTransitionScope<NavBackStackEntry>): ExitTransition =
        when (effectiveStyle(scope)) {
            ScreenTransitionStyle.SPRING -> ExpressiveMotion.forwardExit()
            ScreenTransitionStyle.ZOOM ->
                scaleOut(
                    animationSpec = tween(ZOOM_EXIT_MS, easing = Emphasized),
                    targetScale = ZOOM_UNDERLAY_SCALE,
                ) + fadeOut(tween(ZOOM_EXIT_MS, easing = EmphasizedIn))
            ScreenTransitionStyle.CARDS ->
                slideOutHorizontally(tween(CARDS_PUSH_MS, easing = CardsEase)) { -it / 8 } +
                    scaleOut(tween(CARDS_PUSH_MS, easing = CardsEase), targetScale = 0.95f) +
                    fadeOut(tween(CARDS_PUSH_MS, easing = CardsEase), targetAlpha = 0.70f)
            ScreenTransitionStyle.WINDOWS_PHONE ->
                fadeOut(tween(WP_EXIT_MS, easing = FastOutLinearInEasing))
        }

    /** Back: the screen underneath returns. */
    fun popEnter(scope: AnimatedContentTransitionScope<NavBackStackEntry>): EnterTransition {
        TurnstileNavigationTracker.recordEnter(isBack = true, entryId = scope.targetState.id)
        return when (effectiveStyle(scope)) {
            ScreenTransitionStyle.SPRING -> ExpressiveMotion.backEnter()
            ScreenTransitionStyle.ZOOM ->
                scaleIn(
                    animationSpec = tween(ZOOM_POP_MS, easing = Emphasized),
                    initialScale = ZOOM_UNDERLAY_SCALE,
                ) + fadeIn(tween(ZOOM_POP_MS, easing = Emphasized), initialAlpha = 0.95f)
            ScreenTransitionStyle.CARDS ->
                slideInHorizontally(tween(CARDS_POP_MS, easing = CardsEase)) { -it / 8 } +
                    scaleIn(tween(CARDS_POP_MS, easing = CardsEase), initialScale = 0.95f) +
                    fadeIn(tween(CARDS_POP_MS, easing = CardsEase), initialAlpha = 0.70f)
            ScreenTransitionStyle.WINDOWS_PHONE ->
                fadeIn(tween(WP_ENTER_MS, easing = LinearOutSlowInEasing))
        }
    }

    /** Back: the pushed screen leaves. */
    fun popExit(scope: AnimatedContentTransitionScope<NavBackStackEntry>): ExitTransition =
        when (effectiveStyle(scope)) {
            ScreenTransitionStyle.SPRING -> ExpressiveMotion.backExit()
            ScreenTransitionStyle.ZOOM ->
                scaleOut(
                    animationSpec = tween(ZOOM_POP_MS, easing = Emphasized),
                    targetScale = ZOOM_FROM_SCALE,
                    transformOrigin = TapOriginTracker.originForEntry(scope.initialState.id),
                ) + fadeOut(tween(ZOOM_POP_MS, easing = Emphasized))
            ScreenTransitionStyle.CARDS ->
                slideOutHorizontally(tween(CARDS_POP_MS, easing = CardsEase)) { it } +
                    scaleOut(tween(CARDS_POP_MS, easing = CardsEase), targetScale = 0.85f) +
                    fadeOut(tween(CARDS_POP_MS, easing = CardsEase), targetAlpha = 0.85f)
            ScreenTransitionStyle.WINDOWS_PHONE ->
                slideOutHorizontally(
                    animationSpec = tween(WP_EXIT_MS, easing = FastOutLinearInEasing),
                ) { it / 6 } + fadeOut(tween(WP_EXIT_MS, easing = FastOutLinearInEasing))
        }
}

/**
 * Remembers where the user last touched the screen (as a 0..1 fraction of the
 * NavHost area) so ZOOM can grow a new screen out of that exact point. Fed by
 * [trackTapOrigin] once at the NavHost root, so no card or button needs wiring.
 *
 * Origins are stored per back stack entry (not per route), so two screens of the
 * same kind opened from different spots each shrink back into their own spot.
 */
object TapOriginTracker {
    /** A touch older than this is not what triggered the current navigation. */
    private const val FRESH_TOUCH_WINDOW_MS = 1_500L
    private const val MAX_REMEMBERED_ENTRIES = 64

    @Volatile private var width = 0
    @Volatile private var height = 0
    @Volatile private var fractionX = 0.5f
    @Volatile private var fractionY = 0.5f
    @Volatile private var touchedAtMs = 0L

    private val entryOrigins = ConcurrentHashMap<String, TransformOrigin>()

    fun setContainerSize(w: Int, h: Int) {
        width = w
        height = h
    }

    fun record(x: Float, y: Float) {
        val w = width
        val h = height
        if (w <= 0 || h <= 0) return
        fractionX = (x / w).coerceIn(0f, 1f)
        fractionY = (y / h).coerceIn(0f, 1f)
        touchedAtMs = SystemClock.uptimeMillis()
    }

    /** Origin for a navigation happening right now; center when nothing was tapped recently. */
    fun currentOrigin(): TransformOrigin =
        if (SystemClock.uptimeMillis() - touchedAtMs > FRESH_TOUCH_WINDOW_MS) {
            TransformOrigin.Center
        } else {
            TransformOrigin(fractionX, fractionY)
        }

    fun rememberForEntry(entryId: String, origin: TransformOrigin) {
        if (entryOrigins.size >= MAX_REMEMBERED_ENTRIES) entryOrigins.clear()
        entryOrigins[entryId] = origin
    }

    fun originForEntry(entryId: String): TransformOrigin =
        entryOrigins[entryId] ?: TransformOrigin.Center
}

/**
 * Observes (never consumes) touch-downs over the whole area it is applied to and
 * feeds [TapOriginTracker]. Apply once, to the NavHost.
 */
fun Modifier.trackTapOrigin(): Modifier = this
    .onSizeChanged { TapOriginTracker.setContainerSize(it.width, it.height) }
    .pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val down = event.changes.firstOrNull { it.changedToDown() }
                if (down != null) TapOriginTracker.record(down.position.x, down.position.y)
            }
        }
    }
