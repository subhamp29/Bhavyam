package com.bhavya.music.ui.shell

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.toSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.zIndex
import android.view.HapticFeedbackConstants
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.platform.LocalView
import android.graphics.Bitmap
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.core.graphics.scale
import com.bhavya.music.ui.theme.drawInteractiveGlass
import com.bhavya.music.ui.theme.liquidGlass
import com.bhavya.music.ui.theme.rememberGlassInteraction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.nio.IntBuffer
import kotlin.time.Duration.Companion.seconds
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bhavya.music.ui.common.ExpressiveMotion
import com.bhavya.music.ui.common.PredictiveBackScreen
import com.bhavya.music.ui.common.adaptiveContentWidth
import com.bhavya.music.ui.feed.FeedScreen
import com.bhavya.music.ui.home.HomeScreen
import com.bhavya.music.ui.player.LocalMiniPlayerScrollClearance
import com.bhavya.music.ui.playlist.PlaylistScreen
import androidx.compose.foundation.shape.CornerBasedShape
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow
import kotlin.math.sign
import com.bhavya.music.ui.theme.LocalIsDarkTheme
import com.bhavya.music.ui.theme.LocalLiquidGlass
import com.bhavya.music.ui.theme.LiquidGlassPreset
import com.bhavya.music.ui.theme.liquidGlassChrome
import com.bhavya.music.ui.theme.liquidGlassContainerColor
import com.bhavya.music.ui.theme.LayerBackdrop
import com.bhavya.music.ui.theme.SquircleShape
import com.bhavya.music.ui.theme.rememberLayerBackdrop
import com.bhavya.music.ui.theme.isLiquidGlassBackdropSupported
import com.bhavya.music.ui.theme.liquidGlassSource
import com.bhavya.music.ui.common.updateActionEnabled
import com.bhavya.music.ui.common.updateActionLabel
import com.bhavya.music.ui.common.updateInstallSubtitle
import com.bhavya.music.ui.common.updateStateIcon
import com.bhavya.music.ui.common.updateDownloadProgress
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.BorderStroke
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Thin bridge exposing AppUpdateManager's live update state to MainShell */
@HiltViewModel
class MainShellViewModel @Inject constructor(
    val appUpdateManager: com.bhavya.music.data.update.AppUpdateManager,
) : ViewModel() {
    val updateInfo = appUpdateManager.updateInfo

    fun dismissUpdate() {
        appUpdateManager.dismissUpdate()
    }

    fun onUpdateAction(context: android.content.Context) {
        appUpdateManager.performPrimaryUpdateAction(context)
    }
}

private enum class MainTab(val labelRes: Int) {
    FEED(com.bhavya.music.R.string.nav_feed),
    STATS(com.bhavya.music.R.string.nav_stats),
    PLAYLISTS(com.bhavya.music.R.string.nav_playlists),
}

/** Shared with any screen hosted inside [MainShell] so their scrolling
 *  lists know how much bottom content padding to reserve — the nav
 *  overlays content (it's not a Scaffold bottomBar reserving space), so
 *  each screen leaves this much room for its last item to clear it. */
object FloatingNavDefaults {
    val ContentBottomPadding = 112.dp

    /**
     * Full bottom clearance for edge-to-edge scrolling content: the floating
     * dock's visual height + margins ([ContentBottomPadding]) PLUS the live
     * navigation-bar (gesture area) inset. Screens that let their list draw
     * beneath the transparent gesture area must use this instead of the raw
     * constant, otherwise the last row hides behind the dock/gesture bar.
     */
    @Composable
    fun contentBottomPadding(): Dp =
        ContentBottomPadding +
            LocalMiniPlayerScrollClearance.current +
            WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()
}

private val DockShape: CornerBasedShape = RoundedCornerShape(32.dp)
private val PillShape: Shape = CircleShape

private fun <T> navSpring() = ExpressiveMotion.spatialSpring<T>()

@Composable
fun MainShell(
    onOpenSettings: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenGenres: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenFriendProfile: (username: String, displayName: String?, avatarUrl: String?) -> Unit = { _, _, _ -> },
    onOpenFeedPlaylist: (String) -> Unit,
    onOpenPlaylist: (Long) -> Unit = {},
    onOpenGenerator: () -> Unit = {},
    onOpenNewReleases: () -> Unit = {},
    onOpenDownloads: () -> Unit = {},
    onOpenExternalImport: () -> Unit = {},
    mainShellViewModel: MainShellViewModel = hiltViewModel(),
) {
    val tabs = MainTab.entries
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    // Drive the dock selection from an explicit tab index instead of
    // pagerState.currentPage. currentPage flips mid-scroll (halfway through
    // animateScrollToPage), which re-triggers the pill width animation + the
    // generator FAB enter/exit while the pager is still moving — the two
    // competing size animations clip the dock (rectangular, limited) and let
    // the FAB draw over the pill. Updating immediately on tap and syncing from
    // settledPage on swipe keeps one clean transition.
    var selectedTabIndex by remember { mutableIntStateOf(pagerState.currentPage) }
    LaunchedEffect(pagerState.settledPage) {
        if (selectedTabIndex != pagerState.settledPage) {
            selectedTabIndex = pagerState.settledPage
        }
    }
    val updateInfo by mainShellViewModel.updateInfo.collectAsStateWithLifecycle()
    val showUpdateBanner = updateInfo.isUpdateAvailable && !updateInfo.isDismissed
    val backgroundColor = MaterialTheme.colorScheme.background
    // Unconditional remember keeps composition stable; usage gated below.
    val navigationBackdrop = rememberLayerBackdrop {
        drawRect(backgroundColor)
        drawContent()
    }
    val navGlass = isLiquidGlassBackdropSupported()

    Box(Modifier.fillMaxSize()) {
        val feedIndex = tabs.indexOf(MainTab.FEED)
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 0,
            modifier = Modifier.fillMaxSize().liquidGlassSource(if (navGlass) navigationBackdrop else null),
        ) { page ->
            val isCurrent = page == pagerState.currentPage
            PredictiveBackScreen(
                enabled = isCurrent && tabs[page] != MainTab.FEED,
                onBack = { scope.launch { pagerState.animateScrollToPage(feedIndex) } },
            ) {
                when (tabs[page]) {
                    MainTab.FEED -> FeedScreen(
                        onOpenSettings = onOpenSettings,
                        onOpenSearch = onOpenSearch,
                        onOpenDiscover = onOpenDiscover,
                        onOpenPlaylist = onOpenPlaylist,
                        onOpenFeedPlaylist = onOpenFeedPlaylist,
                        onOpenGenerator = onOpenGenerator,
                        onOpenFriends = onOpenFriends,
                        onOpenFriendProfile = onOpenFriendProfile,
                        onOpenNewReleases = onOpenNewReleases,
                        onOpenDownloads = onOpenDownloads,
                    )
                    MainTab.STATS -> HomeScreen(
                        onOpenSettings = onOpenSettings,
                        onOpenSearch = onOpenSearch,
                        onOpenDiscover = onOpenDiscover,
                        onOpenGenres = onOpenGenres,
                        onOpenFriends = onOpenFriends,
                        onOpenDownloads = onOpenDownloads,
                    )
                    MainTab.PLAYLISTS -> PlaylistScreen(
                        onOpenPlaylist = onOpenPlaylist,
                        onOpenExternalImport = onOpenExternalImport,
                    )
                }
            }
        }

        // App update prompt banner (only shown on app open when an update is available and not dismissed)
        AnimatedVisibility(
            visible = showUpdateBanner,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .adaptiveContentWidth(maxWidth = 600.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = FloatingNavDefaults.ContentBottomPadding + 8.dp)
                .zIndex(10f),
        ) {
            UpdatePromptCard(
                installState = updateInfo.installState,
                canInstallInApp = updateInfo.canInstallInApp,
                version = updateInfo.latestVersion,
                releaseNotes = updateInfo.releaseNotes,
                backdrop = if (navGlass) navigationBackdrop else null,
                onUpdate = { mainShellViewModel.onUpdateAction(context) },
                onDismiss = { mainShellViewModel.dismissUpdate() },
            )
        }

        val bottomNavSlot = com.bhavya.music.ui.player.LocalBottomNavSlot.current
        val currentSelectedIndex by androidx.compose.runtime.rememberUpdatedState(selectedTabIndex)
        val currentOnSelect by androidx.compose.runtime.rememberUpdatedState { index: Int ->
            if (index != selectedTabIndex) selectedTabIndex = index
            scope.launch { pagerState.animateScrollToPage(index) }
        }
        val currentOnOpenGenerator by androidx.compose.runtime.rememberUpdatedState(onOpenGenerator)

        androidx.compose.runtime.DisposableEffect(navigationBackdrop, tabs) {
            bottomNavSlot.value = {
                Box(Modifier.fillMaxSize()) {
                    FloatingNavBar(
                        backdrop = navigationBackdrop,
                        tabs = tabs,
                        selectedIndex = currentSelectedIndex,
                        pagerState = pagerState,
                        onSelect = { currentOnSelect(it) },
                        onOpenGenerator = currentOnOpenGenerator,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
            onDispose { bottomNavSlot.value = {} }
        }
    }
}

@Composable
private fun UpdatePromptCard(
    installState: com.bhavya.music.data.update.UpdateInstallState,
    canInstallInApp: Boolean,
    version: String,
    releaseNotes: String = "",
    backdrop: LayerBackdrop? = null,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
) {
    val subtitle = updateInstallSubtitle(installState, version, canInstallInApp)
    val actionLabel = updateActionLabel(installState, canInstallInApp)
    val actionEnabled = updateActionEnabled(installState)
    val isFailed = installState is com.bhavya.music.data.update.UpdateInstallState.Failed
    val isDownloading = installState is com.bhavya.music.data.update.UpdateInstallState.Downloading
    val downloadProgress = updateDownloadProgress(installState)
    val stateIcon = updateStateIcon(installState)

    val cardShape = RoundedCornerShape(22.dp)
    val liquidGlass = LocalLiquidGlass.current && isLiquidGlassBackdropSupported() && backdrop != null

    val isDark = LocalIsDarkTheme.current
    val containerColor = when {
        isFailed -> MaterialTheme.colorScheme.errorContainer
        liquidGlass -> Color.Transparent
        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
        else -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.92f)
    }

    val contentColor = when {
        isFailed -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    val iconTint = when {
        isFailed -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    var notesExpanded by remember { mutableStateOf(false) }

    val glassModifier = if (liquidGlass && !isFailed) {
        Modifier.liquidGlass(
            backdrop = backdrop!!,
            shape = cardShape,
            interactive = false,
        )
    } else {
        Modifier
    }

    Surface(
        shape = cardShape,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = if (liquidGlass && !isFailed) 0.dp else 8.dp,
        tonalElevation = if (liquidGlass && !isFailed) 0.dp else 4.dp,
        border = if (isFailed) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
        } else if (!liquidGlass) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        } else null,
        modifier = Modifier
            .fillMaxWidth()
            .then(glassModifier),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = if (isDownloading) 10.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = stateIcon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (isFailed) {
                            androidx.compose.ui.res.stringResource(com.bhavya.music.R.string.update_title_failed)
                        } else {
                            androidx.compose.ui.res.stringResource(com.bhavya.music.R.string.update_available)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = contentColor.copy(alpha = 0.85f),
                    )

                    if (releaseNotes.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { notesExpanded = !notesExpanded }
                                .padding(vertical = 2.dp)
                                .semantics { role = Role.Button },
                        ) {
                            Text(
                                text = androidx.compose.ui.res.stringResource(com.bhavya.music.R.string.update_whats_new),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = iconTint,
                            )
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                imageVector = if (notesExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = androidx.compose.ui.res.stringResource(
                                    if (notesExpanded) com.bhavya.music.R.string.update_collapse_notes else com.bhavya.music.R.string.update_expand_notes,
                                ),
                                tint = iconTint,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                FilledTonalButton(
                    onClick = onUpdate,
                    enabled = actionEnabled,
                    shape = RoundedCornerShape(14.dp),
                    colors = if (isFailed) {
                        ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                            disabledContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.38f),
                            disabledContentColor = MaterialTheme.colorScheme.onError.copy(alpha = 0.38f),
                        )
                    } else {
                        ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                        )
                    },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .semantics { role = Role.Button },
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = androidx.compose.ui.res.stringResource(com.bhavya.music.R.string.dismiss_update),
                        tint = contentColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            AnimatedVisibility(visible = notesExpanded && releaseNotes.isNotBlank()) {
                Text(
                    text = releaseNotes.trim(),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.8f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 52.dp, end = 16.dp, bottom = 12.dp),
                )
            }

            if (isDownloading) {
                if (downloadProgress != null) {
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    )
                }
            }
        }
    }
}

/**
 * Lets a finger sliding along the nav dock drive the HorizontalPager directly,
 * so the pages (and the glass thumb, which always reads the pager position)
 * follow the finger one-to-one.
 *
 * The pager scroll is held open for the whole drag (one long `scroll {}` block).
 * That matters: the pager reports "scroll in progress", so `settledPage` doesn't
 * flip mid-drag and the dock's labels don't reflow under the finger.
 *
 * Two things keep a fast slide from getting stuck:
 *  - Finger positions are sent as absolute targets through a CONFLATED channel, so
 *    if the pager can't keep up only the newest position is kept. A queue of
 *    relative deltas used to pile up and take a long time to drain.
 *  - [finish] returns at once. Compose's drag handling runs one gesture event at a
 *    time, so waiting for the scroll block there made the next touch wait too.
 *    The wait now happens in a separate coroutine, and each drag has its own
 *    [Session], so a new drag can never be disturbed by the previous one's cleanup.
 *
 * Positions are in "tab units": 0f = first tab, 1f = second, 0.5f = halfway.
 */
private class DockScrubber(
    private val pagerState: PagerState,
    private val tabCount: Int,
    private val scope: CoroutineScope,
    private val onTabCrossed: () -> Unit,
) {
    /** State of one drag; never shared with the next one. */
    private class Session {
        val targets = Channel<Float>(Channel.CONFLATED)
        var job: Job? = null
    }

    private var session: Session? = null
    private var dragPosition = 0f
    private var lastTab = 0

    /** Current scrub position, in tab units. Only meaningful during a drag. */
    val position: Float get() = dragPosition

    fun start() {
        // If the previous drag is still winding down, stop feeding it; the new
        // scroll block below takes the pager over (same priority interrupts it).
        session?.targets?.close()
        dragPosition = pagerState.currentPage + pagerState.currentPageOffsetFraction
        lastTab = dragPosition.roundToInt()
        val s = Session()
        session = s
        s.job = scope.launch {
            pagerState.scroll(MutatePriority.UserInput) {
                // Where the pager really is when this block gets the scroll lock; it may
                // still have been animating when the finger went down.
                var applied = pagerState.currentPage + pagerState.currentPageOffsetFraction
                for (target in s.targets) {
                    val pageSizePx = pagerState.layoutInfo.pageSize + pagerState.layoutInfo.pageSpacing
                    scrollBy((target - applied) * pageSizePx)
                    applied = target
                }
            }
        }
    }

    fun moveTo(newPosition: Float) {
        val clamped = newPosition.coerceIn(0f, (tabCount - 1).toFloat())
        session?.targets?.trySend(clamped)
        dragPosition = clamped
        val tab = clamped.roundToInt()
        if (tab != lastTab) {
            lastTab = tab
            onTabCrossed()
        }
    }

    /**
     * Ends the drag and settles on the nearest tab, or the next one in the direction of a
     * quick flick ([velocityPxPerSec] > 0 is rightwards). Returns immediately; [onSettle]
     * runs once the drag's scroll block has actually ended, so the settle animation
     * that [onSettle] starts is never blocked by it.
     */
    fun finish(velocityPxPerSec: Float, onSettle: (Int) -> Unit) {
        val s = session ?: return
        session = null
        s.targets.close()
        val p = dragPosition
        val target = when {
            velocityPxPerSec > FLICK_PX_PER_SEC -> ceil(p - 0.05f)
            velocityPxPerSec < -FLICK_PX_PER_SEC -> floor(p + 0.05f)
            else -> p.roundToInt().toFloat()
        }.toInt().coerceIn(0, tabCount - 1)
        scope.launch {
            s.job?.join()
            // A newer drag grabbed the dock while this one was winding down: it will
            // settle itself, and selecting a stale tab now would reflow the dock under
            // the finger.
            if (session == null) onSettle(target)
        }
    }

    private companion object {
        const val FLICK_PX_PER_SEC = 900f
    }
}

/**
 * How far the glass thumb extends past the pill it sits behind, on each side. A thumb
 * exactly the size of the pill is hidden by a fingertip while dragging; a little extra
 * glass around it keeps the icon and label visible. Stays inside the dock's own padding
 * (8dp horizontal, 6dp vertical), so the thumb never touches the dock's edge.
 */
private val ThumbGrowX = 6.dp
private val ThumbGrowY = 4.dp

/** The glass thumb's rectangle for a fractional tab position, from the live pill bounds. */
private fun thumbRect(position: Float, bounds: Map<Int, Rect>, tabCount: Int): Rect? {
    if (tabCount <= 0) return null
    val p = position.coerceIn(0f, (tabCount - 1).toFloat())
    val a = floor(p).toInt().coerceIn(0, tabCount - 1)
    val b = min(a + 1, tabCount - 1)
    val ra = bounds[a] ?: return null
    val rb = bounds[b] ?: return null
    val f = p - a
    return Rect(
        left = lerp(ra.left, rb.left, f),
        top = lerp(ra.top, rb.top, f),
        right = lerp(ra.right, rb.right, f),
        bottom = lerp(ra.bottom, rb.bottom, f),
    )
}

/** Inverse of [thumbRect] along the x axis: which tab position has its centre at [centerX]. */
private fun positionForCenterX(centerX: Float, bounds: Map<Int, Rect>, tabCount: Int): Float? {
    if (tabCount <= 0) return null
    val centers = FloatArray(tabCount)
    for (i in 0 until tabCount) {
        centers[i] = bounds[i]?.center?.x ?: return null
    }
    if (centerX <= centers.first()) return 0f
    if (centerX >= centers.last()) return (tabCount - 1).toFloat()
    for (i in 0 until tabCount - 1) {
        if (centerX <= centers[i + 1]) {
            val span = centers[i + 1] - centers[i]
            return if (span <= 0f) i.toFloat() else i + (centerX - centers[i]) / span
        }
    }
    return (tabCount - 1).toFloat()
}

/**
 * The sliding glass bar behind the dock's icons. It always reads the pager's live
 * position, so it glides on a tap, follows the finger while dragging, and tracks a
 * plain page swipe too. Drawn first, so the icons and label sit on top of it.
 */
@Composable
private fun DockThumb(
    bounds: Map<Int, Rect>,
    tabCount: Int,
    position: () -> Float,
    liquidGlass: Boolean,
    backdrop: LayerBackdrop?,
    modifier: Modifier = Modifier,
) {
    val glassActive = liquidGlass && backdrop != null && isLiquidGlassBackdropSupported()
    Layout(
        content = {
            Box(
                Modifier
                    .fillMaxSize()
                    .liquidGlassChrome(PillShape, liquidGlass, LiquidGlassPreset.BottomNavigation, backdrop)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (glassActive) 0.22f else 0.28f),
                        PillShape,
                    ),
            )
        },
        modifier = modifier,
    ) { measurables, constraints ->
        // Position and bounds are read here, in the layout phase, so every frame of a
        // drag or pager scroll only re-places the thumb and never recomposes.
        val growX = ThumbGrowX.toPx()
        val growY = ThumbGrowY.toPx()
        val rect = thumbRect(position(), bounds, tabCount)?.let {
            Rect(it.left - growX, it.top - growY, it.right + growX, it.bottom + growY)
        }
        val w = rect?.width?.roundToInt() ?: 0
        val h = rect?.height?.roundToInt() ?: 0
        if (rect == null || w <= 0 || h <= 0) {
            layout(constraints.maxWidth, constraints.maxHeight) {}
        } else {
            val placeable = measurables.first().measure(Constraints.fixed(w, h))
            layout(constraints.maxWidth, constraints.maxHeight) {
                placeable.place(rect.left.roundToInt(), rect.top.roundToInt())
            }
        }
    }
}

@Composable
private fun FloatingNavBar(
    backdrop: LayerBackdrop?,
    tabs: List<MainTab>,
    selectedIndex: Int,
    pagerState: PagerState,
    onSelect: (Int) -> Unit,
    onOpenGenerator: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val liquidGlass = LocalLiquidGlass.current
    // Live bounds of each pill inside the dock row. The glass thumb is placed from
    // these, and they also turn a finger's x position into a tab position.
    val itemBounds = remember { mutableStateMapOf<Int, Rect>() }
    val haptic = LocalHapticFeedback.current
    val scrubScope = rememberCoroutineScope()
    val scrubber = remember(pagerState, tabs.size, scrubScope) {
        DockScrubber(pagerState, tabs.size, scrubScope) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
    val dockInteraction = remember { MutableInteractionSource() }
    val fabInteraction = remember { MutableInteractionSource() }
    
    if (!liquidGlass) {
        // The classic bar has equal-width slots, so a drag maps straight onto tab units.
        var barWidthPx by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
        val classicDragState = rememberDraggableState { delta ->
            val perTab = barWidthPx / tabs.size
            if (perTab > 0f) scrubber.moveTo(scrubber.position + delta / perTab)
        }
        androidx.compose.material3.NavigationBar(
            modifier = modifier
                .fillMaxWidth()
                .onSizeChanged { barWidthPx = it.width.toFloat() }
                .draggable(
                    state = classicDragState,
                    orientation = Orientation.Horizontal,
                    onDragStarted = { scrubber.start() },
                    onDragStopped = { velocity -> scrubber.finish(velocity, onSelect) },
                ),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ) {
            tabs.forEachIndexed { index, tab ->
                val onClick = remember(index) { { onSelect(index) } }
                NavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = onClick,
                    icon = { Icon(tab.icon(), contentDescription = null) },
                    label = { Text(androidx.compose.ui.res.stringResource(tab.labelRes), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }
        return
    }

    Box(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        // No animateContentSize here: the dock pills already animate their own
        // width and the FAB animates its enter/exit size. Animating this outer
        // wrapper at the same time squeezes the Row mid-transition, clipping
        // the dock to a narrow rectangle and pushing the FAB over the pill.
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Surface(
                shape = DockShape,
                color = liquidGlassContainerColor(
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    enabled = liquidGlass,
                    backdrop = backdrop,
                ),
                tonalElevation = if (liquidGlass) 0.dp else 6.dp,
                shadowElevation = if (liquidGlass) 0.dp else 12.dp,
                modifier = Modifier.liquidGlassChrome(DockShape, liquidGlass, LiquidGlassPreset.BottomNavigation, backdrop, interactionSource = dockInteraction),
            ) {
                // Dragging anywhere on the dock slides the glass thumb (and the pages
                // with it). Taps still reach the pills: draggable only claims the touch
                // once it moves past touch slop horizontally.
                val dockDragState = rememberDraggableState { delta ->
                    val centerX = thumbRect(scrubber.position, itemBounds, tabs.size)?.center?.x
                    val next = centerX?.let { positionForCenterX(it + delta, itemBounds, tabs.size) }
                    if (next != null) scrubber.moveTo(next)
                }
                Box(
                    modifier = Modifier
                        .draggable(
                            state = dockDragState,
                            orientation = Orientation.Horizontal,
                            onDragStarted = { scrubber.start() },
                            onDragStopped = { velocity -> scrubber.finish(velocity, onSelect) },
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    DockThumb(
                        bounds = itemBounds,
                        tabCount = tabs.size,
                        position = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
                        liquidGlass = liquidGlass,
                        backdrop = backdrop,
                        modifier = Modifier.matchParentSize(),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            val onClick = remember(index) { { onSelect(index) } }
                            FloatingNavItem(
                                label = androidx.compose.ui.res.stringResource(tab.labelRes),
                                icon = tab.icon(),
                                selected = selectedIndex == index,
                                onClick = onClick,
                                // The shared glass thumb is the selection background now.
                                drawSelectedBackground = false,
                                modifier = Modifier.onGloballyPositioned { coords ->
                                    itemBounds[index] = Rect(coords.positionInParent(), coords.size.toSize())
                                },
                            )
                        }
                    }
                }
            }

            // Satellite Companion Generator Button (only visible on Playlists tab).
            // Size-affecting enter/exit run with clip = false so the circular
            // FAB is never sliced into a rectangle mid-transition, and the
            // dock Row is never squeezed — the FAB grows beside the dock
            // instead of drawing over the selected pill.
            AnimatedVisibility(
                visible = selectedIndex == tabs.indexOf(MainTab.PLAYLISTS),
                enter = fadeIn(animationSpec = tween(180)) +
                    scaleIn(initialScale = 0.6f, animationSpec = navSpring()) +
                    expandHorizontally(
                        animationSpec = navSpring(),
                        expandFrom = Alignment.End,
                        clip = false,
                    ),
                exit = fadeOut(animationSpec = tween(120)) +
                    scaleOut(targetScale = 0.6f, animationSpec = navSpring()) +
                    shrinkHorizontally(
                        animationSpec = navSpring(),
                        shrinkTowards = Alignment.End,
                        clip = false,
                    ),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        shape = CircleShape,
                        color = liquidGlassContainerColor(MaterialTheme.colorScheme.primaryContainer, backdrop = backdrop),
                        shadowElevation = if (liquidGlass) 0.dp else 10.dp,
                        tonalElevation = if (liquidGlass) 0.dp else 4.dp,
                        modifier = Modifier
                            .size(56.dp)
                            .liquidGlassChrome(CircleShape, liquidGlass, LiquidGlassPreset.FloatingControls, backdrop, interactionSource = fabInteraction)
                            .clickable(interactionSource = fabInteraction, indication = null, onClick = onOpenGenerator),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = androidx.compose.ui.res.stringResource(com.bhavya.music.R.string.nav_create_playlist),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** False when a shared sliding thumb (see DockThumb) draws the selection instead. */
    drawSelectedBackground: Boolean = true,
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected && drawSelectedBackground) MaterialTheme.colorScheme.primaryContainer.copy(
            alpha = if (LocalLiquidGlass.current) 0.28f else 1f,
        ) else Color.Transparent,
        animationSpec = navSpring(),
        label = "navItemBackground",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = navSpring(),
        label = "navItemContent",
    )
    // Animate the pill padding instead of jumping it: combined with the label
    // expand below this gives one smooth width change. (Previously this
    // Surface also had animateContentSize on top of the label expand — the two
    // competing width animations clipped the pill to a rectangle and cut the
    // label mid-switch.)
    val horizontalPadding by animateDpAsState(
        targetValue = if (selected) 18.dp else 12.dp,
        animationSpec = navSpring(),
        label = "navItemPadding",
    )

    Surface(
        onClick = onClick,
        shape = PillShape,
        color = backgroundColor,
        modifier = modifier.height(48.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(horizontal = horizontalPadding)
                .height(48.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn(animationSpec = navSpring()) + expandHorizontally(
                    animationSpec = navSpring(),
                    expandFrom = Alignment.Start,
                    clip = false,
                ),
                exit = fadeOut(animationSpec = tween(90)) + shrinkHorizontally(
                    animationSpec = navSpring(),
                    shrinkTowards = Alignment.Start,
                    clip = false,
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

private fun MainTab.icon(): ImageVector = when (this) {
    MainTab.FEED -> Icons.Filled.Home
    MainTab.STATS -> Icons.Filled.Leaderboard
    MainTab.PLAYLISTS -> Icons.AutoMirrored.Filled.QueueMusic
}
