package com.bhavya.music.ui.player

import android.app.Activity
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.bhavya.music.data.lyrics.LyricLine
import com.bhavya.music.playback.MusicPlayer
import com.bhavya.music.playback.MusicPlayerState
import com.bhavya.music.ui.theme.LiquidGlassPreset
import com.bhavya.music.ui.theme.LocalLiquidGlass
import com.bhavya.music.ui.theme.liquidGlassChrome
import com.bhavya.music.ui.theme.liquidGlassContainerColor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Fullscreen landscape-only Immersive Liquid Glass Ambient Mode.
 */
@Composable
fun AmbientModeScreen(
    player: MusicPlayer,
    state: MusicPlayerState,
    lyricsLines: List<LyricLine>,
    dominantColor: Color,
    secondaryColor: Color,
    tertiaryColor: Color,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onExit)

    val view = LocalView.current
    val context = LocalContext.current
    DisposableEffect(view) {
        val window = (context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var showSignalPath by remember { mutableStateOf(false) }
    val signalPath by player.signalPath.collectAsStateWithLifecycle()
    val liveState by player.state.collectAsStateWithLifecycle()

    val track = state.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // 1. Dynamic Album-Art-Based Ambient Background
        if (track != null) {
            FluidArtworkBackground(
                track = track,
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(dominantColor, secondaryColor, tertiaryColor),
                            ),
                        ),
                )
            }
        }

        // Subtle atmospheric bokeh particles
        AmbientBokehOverlay(
            dominantColor = dominantColor,
            secondaryColor = secondaryColor,
            isPlaying = state.isPlaying,
            modifier = Modifier.fillMaxSize(),
        )

        // Soft readability scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.22f),
                            Color.Black.copy(alpha = 0.14f),
                            Color.Black.copy(alpha = 0.36f),
                        ),
                    ),
                ),
        )

        if (!isLandscape) {
            // Minimal rotate-device prompt when held in portrait
            PortraitRotatePrompt(
                onExit = onExit,
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            )
        } else {
            // Landscape Fullscreen Ambient Layout
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 28.dp, vertical = 16.dp),
            ) {
                // Main Content: Left Artwork + Right Lyrics
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 84.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                ) {
                    // Left: Album Artwork Card
                    Box(
                        modifier = Modifier
                            .weight(0.45f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        AmbientArtworkCard(
                            artworkUrl = track?.artworkUrl,
                            title = track?.title.orEmpty(),
                            artist = track?.artist.orEmpty(),
                            dominantColor = dominantColor,
                            secondaryColor = secondaryColor,
                            isPlaying = state.isPlaying,
                        )
                    }

                    // Right: Apple Music-Style Synced Lyrics Area (45-50% width)
                    Box(
                        modifier = Modifier
                            .weight(0.55f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        AmbientLyricsPanel(
                            lines = lyricsLines,
                            positionMs = liveState.positionMs,
                            trackTitle = track?.title.orEmpty(),
                            trackArtist = track?.artist.orEmpty(),
                            onSeekTo = { player.seekTo(it) },
                        )
                    }
                }

                // Bottom Floating Liquid Glass Control Pill (wide, matching reference)
                LiquidGlassControlPill(
                    isPlaying = state.isPlaying,
                    shuffleEnabled = state.shuffleEnabled,
                    repeatMode = state.repeatMode,
                    positionMs = liveState.positionMs,
                    durationMs = state.durationMs,
                    trackKey = track?.videoId ?: track?.title ?: "",
                    dominantColor = dominantColor,
                    secondaryColor = secondaryColor,
                    tertiaryColor = tertiaryColor,
                    onToggleShuffle = { player.toggleShuffle() },
                    onPrevious = { player.previous() },
                    onTogglePlayPause = { player.togglePlayPause() },
                    onNext = { player.next() },
                    onCycleRepeat = { player.cycleRepeatMode() },
                    onSeekTo = { player.seekTo(it) },
                    onShowInfo = { showSignalPath = true },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp),
                )

                // Exit button (top-right, rendered last with high zIndex so it always receives clicks)
                IconButton(
                    onClick = onExit,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .zIndex(10f)
                        .size(44.dp)
                        .clip(CircleShape)
                        .liquidGlassChrome(CircleShape, LocalLiquidGlass.current, LiquidGlassPreset.FloatingControls)
                        .background(liquidGlassContainerColor(Color.White.copy(alpha = 0.14f))),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Exit Ambient Mode",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        if (showSignalPath) {
            SignalPathDialog(
                report = signalPath,
                needsUsbPermission = false,
                onRequestUsbAccess = {},
                onDismiss = { showSignalPath = false },
            )
        }
    }
}

@Composable
private fun PortraitRotatePrompt(
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .padding(32.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(28.dp))
                .padding(horizontal = 28.dp, vertical = 24.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ScreenRotation,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text = "Rotate to Landscape",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Ambient Mode is designed for horizontal viewing.",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            Surface(
                onClick = onExit,
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.18f),
            ) {
                Text(
                    text = "Exit Ambient Mode",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun AmbientArtworkCard(
    artworkUrl: String?,
    title: String,
    artist: String,
    dominantColor: Color,
    secondaryColor: Color,
    isPlaying: Boolean,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "artworkBreath")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathScale",
    )
    val activeScale = if (isPlaying) breathScale else 0.97f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .graphicsLayer {
                    scaleX = activeScale
                    scaleY = activeScale
                },
        ) {
            // Soft ambient glow behind artwork
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .blur(42.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                dominantColor.copy(alpha = 0.55f),
                                secondaryColor.copy(alpha = 0.25f),
                                Color.Transparent,
                            ),
                        ),
                        shape = RoundedCornerShape(36.dp),
                    ),
            )

        AsyncImage(
            model = artworkUrl,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(236.dp)
                .aspectRatio(1f)
                .shadow(28.dp, RoundedCornerShape(24.dp), ambientColor = dominantColor)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.18f),
                            dominantColor.copy(alpha = 0.45f),
                        ),
                    ),
                    shape = RoundedCornerShape(24.dp),
                ),
        )
    }

    if (title.isNotBlank()) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 260.dp),
        )
    }
    }
}

@Composable
private fun AmbientLyricsPanel(
    lines: List<LyricLine>,
    positionMs: Long,
    trackTitle: String,
    trackArtist: String,
    onSeekTo: (Long) -> Unit,
) {
    if (lines.isEmpty()) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = trackTitle.ifBlank { "Now Playing" },
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 38.sp,
            )
            if (trackArtist.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = trackArtist,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        return
    }

    val activeIndex = remember(lines, positionMs) {
        val idx = lines.indexOfLast { it.timeMs <= positionMs }
        if (idx >= 0) idx else 0
    }

    val listState = rememberLazyListState()
    LaunchedEffect(activeIndex) {
        listState.animateScrollToItem(
            index = activeIndex,
            scrollOffset = -140,
        )
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(vertical = 110.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        itemsIndexed(lines, key = { index, line -> "${index}_${line.timeMs}" }) { index, line ->
            val distance = abs(index - activeIndex)
            val isCurrent = distance == 0
            val targetAlpha = when (distance) {
                0 -> 1f
                1 -> 0.52f
                2 -> 0.30f
                else -> 0.16f
            }
            val targetScale = if (isCurrent) 1.0f else 0.93f
            val alpha by animateFloatAsState(
                targetValue = targetAlpha,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                label = "lyricAlpha",
            )
            val scale by animateFloatAsState(
                targetValue = targetScale,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                label = "lyricScale",
            )
            val blurDp = when (distance) {
                0 -> 0.dp
                1 -> 1.2.dp
                else -> 2.8.dp
            }

            Text(
                text = line.text,
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                lineHeight = 40.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        this.alpha = alpha
                        scaleX = scale
                        scaleY = scale
                    }
                    .then(if (blurDp > 0.dp) Modifier.blur(blurDp) else Modifier)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSeekTo(line.timeMs) },
            )
        }
    }
}

@Composable
private fun LiquidGlassControlPill(
    isPlaying: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    positionMs: Long,
    durationMs: Long,
    trackKey: String,
    dominantColor: Color,
    secondaryColor: Color,
    tertiaryColor: Color,
    onToggleShuffle: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onShowInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val widthFraction by animateFloatAsState(
        targetValue = if (isPlaying) 0.94f else 0.90f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "ambientPillWidth",
    )
    val pillHeight by animateDpAsState(
        targetValue = if (isPlaying) 76.dp else 70.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "ambientPillHeight",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(pillHeight)
            .liquidGlassChrome(RoundedCornerShape(50), LocalLiquidGlass.current, LiquidGlassPreset.FloatingControls)
            .background(liquidGlassContainerColor(Color.White.copy(alpha = 0.14f)), RoundedCornerShape(50))
            .padding(horizontal = 24.dp),
    ) {
        // Left: Repeat circular liquid glass button
        IconButton(
            onClick = onCycleRepeat,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .liquidGlassChrome(CircleShape, LocalLiquidGlass.current, LiquidGlassPreset.PlayerControls)
                .background(liquidGlassContainerColor(Color.White.copy(alpha = 0.12f))),
        ) {
            Icon(
                imageVector = if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                contentDescription = "Repeat",
                tint = if (repeatMode != Player.REPEAT_MODE_OFF) Color.White else Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp),
            )
        }

        IconButton(onClick = onPrevious, modifier = Modifier.size(36.dp)) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Previous",
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }

        // Large Play/Pause with soft glow
        Box(contentAlignment = Alignment.Center) {
            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .blur(14.dp)
                        .background(dominantColor.copy(alpha = 0.55f), CircleShape),
                )
            }
            IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .liquidGlassChrome(CircleShape, LocalLiquidGlass.current, LiquidGlassPreset.FloatingControls)
                    .background(liquidGlassContainerColor(Color.White.copy(alpha = 0.18f))),
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
        }

        // Wide centered wavy playing bar (same as main player)
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 6.dp),
        ) {
            WavySeekBar(
                positionMs = positionMs,
                durationMs = durationMs,
                isPlaying = isPlaying,
                onSeek = onSeekTo,
                isTranslucent = true,
                trackKey = trackKey,
                primaryColor = dominantColor,
                secondaryColor = secondaryColor,
                tertiaryColor = tertiaryColor,
            )
        }

        IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Next",
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }

        // Right: Song Info circular liquid glass button
        IconButton(
            onClick = onShowInfo,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .liquidGlassChrome(CircleShape, LocalLiquidGlass.current, LiquidGlassPreset.PlayerControls)
                .background(liquidGlassContainerColor(Color.White.copy(alpha = 0.12f))),
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "Song Information",
                tint = Color.White.copy(alpha = 0.90f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun MusicReactiveWaveform(
    isPlaying: Boolean,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wavePhase",
    )

    Canvas(modifier = modifier) {
        val barCount = 36
        val gap = (size.width / (barCount * 2.2f)).coerceAtLeast(2.dp.toPx())
        val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(2f)
        val centerY = size.height / 2f
        val brush = Brush.horizontalGradient(colors = gradientColors)

        for (i in 0 until barCount) {
            // Tapered envelope: taller in the center, smaller at outer edges
            val centerNorm = 1f - abs((i - (barCount - 1) / 2f) / ((barCount - 1) / 2f))
            val envelope = 0.25f + 0.75f * centerNorm
            val norm = if (isPlaying) {
                envelope * (0.35f + 0.65f * abs(sin(phase + i * 0.45f)))
            } else {
                envelope * 0.28f
            }
            val barHeight = (size.height * norm).coerceAtLeast(4f)
            val x = i * (barWidth + gap)
            drawRoundRect(
                brush = brush,
                alpha = if (isPlaying) 0.95f else 0.45f,
                topLeft = Offset(x, centerY - barHeight / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

@Composable
private fun AmbientBokehOverlay(
    dominantColor: Color,
    secondaryColor: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bokeh")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bokehDrift",
    )

    Canvas(modifier = modifier) {
        val activeDrift = if (isPlaying) drift else 0f
        val particles = listOf(
            Triple(0.18f, 0.25f, 90f),
            Triple(0.78f, 0.20f, 110f),
            Triple(0.55f, 0.72f, 130f),
            Triple(0.86f, 0.68f, 80f),
        )
        particles.forEachIndexed { idx, (px, py, radius) ->
            val dx = sin(activeDrift + idx * 1.4f) * 24f
            val dy = sin(activeDrift * 0.8f + idx * 2.1f) * 18f
            val color = if (idx % 2 == 0) dominantColor else secondaryColor
            drawCircle(
                color = color.copy(alpha = 0.08f),
                radius = radius,
                center = Offset(size.width * px + dx, size.height * py + dy),
            )
        }
    }
}
