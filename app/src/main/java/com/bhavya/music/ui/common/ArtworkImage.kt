package com.bhavya.music.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.transform.Transformation
import com.bhavya.music.data.artwork.ArtworkNormalizer
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Shows a track's cover at the best quality available.
 *
 * Which image wins, in order:
 *  1. A cover extracted from the user's own file (`file://`) — never replaced by an
 *     online lookup, and no lookup is started for it.
 *  2. The high-resolution cover resolved by [ArtworkViewModel] (Apple Music, Tidal,
 *     Deezer, Spotify, YouTube Music, Last.fm — in that order, see ArtworkRepository).
 *  3. While that lookup is still running, the track's own embedded thumbnail, upscaled
 *     (YouTube's `=w120-h120` / `hqdefault` become 1200px / `maxresdefault`) so
 *     something sharp is on screen immediately.
 *
 * Before this, a track that already carried any thumbnail showed it as-is and never
 * looked for a better one, which is why covers looked like 144p/240p. The last
 * successfully drawn image is kept as the placeholder, so swapping the embedded
 * thumbnail for the high-res cover crossfades instead of flashing blank.
 * The fallback icon appears only once every source has reported nothing.
 */
@Composable
fun ArtworkImage(
    name: String,
    artist: String,
    embeddedUrl: String?,
    fallbackIcon: ImageVector,
    modifier: Modifier = Modifier,
    decodeSizePx: Int? = null,
    alignment: Alignment = Alignment.Center,
    transformations: List<Transformation> = emptyList(),
    artworkViewModel: ArtworkViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val key = remember(name, artist) { ArtworkNormalizer.cacheKey(name, artist) }
    // Collect ONLY this row's slot of the shared resolved-map. Collecting the
    // whole map meant every resolution anywhere recomposed every visible
    // artwork row; with distinctUntilChanged each row recomposes exactly once —
    // when its own URL resolves.
    val resolvedUrl by remember(key) {
        artworkViewModel.resolved.map { it[key] }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = artworkViewModel.resolved.value[key])
    var resolvedFailed by remember(key, resolvedUrl) { mutableStateOf(false) }
    var embeddedFailed by remember(name, artist, embeddedUrl) { mutableStateOf(false) }
    var refreshRequested by remember(key) { mutableStateOf(false) }
    var lastSuccessfulPainter by remember(key) { mutableStateOf<Painter?>(null) }

    val localCover = embeddedUrl?.startsWith("file://") == true && !embeddedFailed

    LaunchedEffect(key, resolvedFailed, localCover) {
        if (localCover) return@LaunchedEffect
        if (resolvedFailed && !refreshRequested) {
            refreshRequested = true
            artworkViewModel.refresh(name, artist)
        } else if (resolvedUrl == null) {
            artworkViewModel.resolve(name, artist)
        }
    }

    val highResUrl = resolvedUrl?.takeIf { it.isNotBlank() }
    val useHighRes = highResUrl != null && !resolvedFailed
    val displayUrl = when {
        localCover -> embeddedUrl
        useHighRes -> highResUrl
        ArtworkNormalizer.isRealImage(embeddedUrl) && !embeddedFailed ->
            ArtworkNormalizer.upscaleYoutubeArtwork(embeddedUrl)
        else -> null
    }

    val retainedPainter = lastSuccessfulPainter
    Box(modifier = modifier, contentAlignment = alignment) {
        if (!displayUrl.isNullOrBlank()) {
            val model = remember(displayUrl, decodeSizePx, transformations, context) {
                val builder = ImageRequest.Builder(context)
                    .data(displayUrl)
                    .diskCacheKey(displayUrl)
                    .crossfade(300)
                if (decodeSizePx != null) builder.size(decodeSizePx)
                if (transformations.isNotEmpty()) builder.transformations(transformations)
                builder.build()
            }
            AsyncImage(
                model = model,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = alignment,
                placeholder = retainedPainter,
                error = retainedPainter,
                onSuccess = { lastSuccessfulPainter = it.painter },
                modifier = Modifier.fillMaxSize(),
                onError = {
                    // A failed upscaled/high-res URL falls back one step instead of
                    // leaving the row empty: high-res -> embedded -> icon.
                    if (localCover) {
                        embeddedFailed = true
                    } else if (useHighRes) {
                        resolvedFailed = true
                    } else {
                        embeddedFailed = true
                    }
                },
            )
        } else if (retainedPainter != null) {
            Image(
                painter = retainedPainter,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = alignment,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                fallbackIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (resolvedUrl == null) 0.35f else 0.6f),
                modifier = Modifier.fillMaxSize(0.42f),
            )
        }
    }
}
