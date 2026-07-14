package com.senal.tv.ui.player

import android.net.Uri
import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.senal.tv.domain.model.MediaType
import com.senal.tv.ui.components.ElegantErrorBanner
import com.senal.tv.ui.components.LoadingSpinner
import com.senal.tv.ui.theme.SenalPurple
import com.senal.tv.ui.theme.SenalTurquoise
import com.senal.tv.ui.theme.SenalWhite
import kotlinx.coroutines.delay

private const val MAX_RECONNECT_ATTEMPTS = 5
private const val PROGRESS_SAVE_INTERVAL_MS = 5000L
private const val OVERLAY_AUTO_HIDE_MS = 5000L

@Composable
fun PlayerScreen(
    onBack: () -> Unit,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val state = viewModel.uiState

    BackHandler(onBack = onBack)

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        when {
            state.isLoading -> LoadingSpinner(modifier = Modifier.fillMaxSize())
            state.errorMessage != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ElegantErrorBanner(message = state.errorMessage)
                        Spacer(Modifier.height(16.dp))
                        androidx.tv.material3.Button(onClick = viewModel::retry) {
                            Text("Reintentar")
                        }
                    }
                }
            }
            state.playbackInfo != null -> {
                ExoPlayerContent(
                    streamUrl = state.playbackInfo.streamUrl,
                    headers = state.playbackInfo.headers,
                    subtitles = state.playbackInfo.subtitleTracks,
                    startPositionMs = state.startPositionMs,
                    isLive = viewModel.mediaType == MediaType.LIVE,
                    title = viewModel.title,
                    onBack = onBack,
                    onProgress = viewModel::onProgress,
                )
            }
        }
    }
}

@Composable
private fun ExoPlayerContent(
    streamUrl: String,
    headers: Map<String, String>,
    subtitles: List<com.senal.tv.domain.model.SubtitleTrack>,
    startPositionMs: Long,
    isLive: Boolean,
    title: String,
    onBack: () -> Unit,
    onProgress: (positionMs: Long, durationMs: Long) -> Unit,
) {
    val context = LocalContext.current
    var reconnectAttempts by remember { mutableStateOf(0) }
    var isBuffering by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var overlayVisible by remember { mutableStateOf(true) }
    var resizeMode by remember { mutableStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var playbackSpeed by remember { mutableStateOf(1f) }
    var showTrackSheet by remember { mutableStateOf(false) }
    var availableTracks by remember { mutableStateOf<Tracks?>(null) }

    val dataSourceFactory = remember(headers) {
        DefaultHttpDataSource.Factory().apply {
            if (headers.isNotEmpty()) setDefaultRequestProperties(headers)
            setAllowCrossProtocolRedirects(true)
        }
    }

    val exoPlayer = remember(streamUrl) {
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setLoadControl(
                DefaultLoadControl.Builder()
                    .setBufferDurationsMs(
                        /* minBufferMs = */ 15_000,
                        /* maxBufferMs = */ 50_000,
                        /* bufferForPlaybackMs = */ 1_500,
                        /* bufferForPlaybackAfterRebufferMs = */ 3_000,
                    )
                    .build(),
            )
            .build()
    }

    DisposableEffect(exoPlayer) {
        val subtitleConfigs = subtitles.map { track ->
            MediaItem.SubtitleConfiguration.Builder(Uri.parse(track.url))
                .setMimeType("text/vtt")
                .setLanguage(track.language)
                .setLabel(track.label ?: track.language)
                .build()
        }
        val mediaItem = MediaItem.Builder()
            .setUri(streamUrl)
            .setSubtitleConfigurations(subtitleConfigs)
            .build()

        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    reconnectAttempts = 0
                    playbackError = null
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (isLive && reconnectAttempts < MAX_RECONNECT_ATTEMPTS) {
                    reconnectAttempts += 1
                    exoPlayer.prepare()
                    exoPlayer.play()
                } else {
                    playbackError = "Se perdió la conexión con la señal"
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                availableTracks = tracks
            }
        }
        exoPlayer.addListener(listener)
        exoPlayer.setMediaItem(mediaItem, startPositionMs)
        exoPlayer.playWhenReady = true
        exoPlayer.prepare()

        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(exoPlayer) {
        while (true) {
            delay(PROGRESS_SAVE_INTERVAL_MS)
            if (exoPlayer.duration > 0) {
                onProgress(exoPlayer.currentPosition, exoPlayer.duration)
            }
        }
    }

    LaunchedEffect(overlayVisible) {
        if (overlayVisible) {
            delay(OVERLAY_AUTO_HIDE_MS)
            overlayVisible = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                    overlayVisible = true
                    if (keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
                        keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_ENTER
                    ) {
                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                        true
                    } else {
                        false
                    }
                } else {
                    false
                }
            },
    ) {
        AndroidView(
            factory = {
                PlayerView(context).apply {
                    player = exoPlayer
                    useController = false
                    this.resizeMode = resizeMode
                }
            },
            update = { it.resizeMode = resizeMode },
            modifier = Modifier.fillMaxSize(),
        )

        if (isBuffering) {
            LoadingSpinner(modifier = Modifier.fillMaxSize())
        }

        if (playbackError != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                ElegantErrorBanner(message = playbackError.orEmpty())
            }
        }

        AnimatedVisibility(visible = overlayVisible) {
            PlayerOverlay(
                title = title,
                isLive = isLive,
                resizeMode = resizeMode,
                playbackSpeed = playbackSpeed,
                tracks = availableTracks,
                onBack = onBack,
                onCycleAspectRatio = {
                    resizeMode = when (resizeMode) {
                        AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                        else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                },
                onCycleSpeed = {
                    playbackSpeed = when (playbackSpeed) {
                        1f -> 1.25f
                        1.25f -> 1.5f
                        1.5f -> 0.75f
                        else -> 1f
                    }
                    exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
                },
                onOpenTracks = { showTrackSheet = true },
            )
        }

        if (showTrackSheet) {
            TrackSelectionSheet(
                tracks = availableTracks,
                onSelect = { trackType, group, trackIndex ->
                    val override = TrackSelectionOverride(group.mediaTrackGroup, trackIndex)
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                        .buildUpon()
                        .setOverrideForType(override)
                        .build()
                    showTrackSheet = false
                },
                onDismiss = { showTrackSheet = false },
            )
        }
    }
}

@Composable
private fun PlayerOverlay(
    title: String,
    isLive: Boolean,
    resizeMode: Int,
    playbackSpeed: Float,
    tracks: Tracks?,
    onBack: () -> Unit,
    onCycleAspectRatio: () -> Unit,
    onCycleSpeed: () -> Unit,
    onOpenTracks: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xCC0B0B0F))
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = SenalWhite,
                modifier = Modifier.padding(end = 16.dp),
            )
            Column {
                Text(text = title, style = MaterialTheme.typography.titleLarge, color = SenalWhite)
                if (isLive) {
                    Text(text = "EN VIVO", style = MaterialTheme.typography.labelMedium, color = SenalTurquoise)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xCC0B0B0F))
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            OverlayAction(label = "Relación de aspecto", onClick = onCycleAspectRatio)
            if (!isLive) {
                OverlayAction(label = "Velocidad ${playbackSpeed}x", onClick = onCycleSpeed)
            }
            if (tracks != null) {
                OverlayAction(label = "Audio / Subtítulos / Calidad", onClick = onOpenTracks)
            }
        }
    }
}

@Composable
private fun OverlayAction(label: String, onClick: () -> Unit) {
    androidx.tv.material3.Surface(
        onClick = onClick,
        colors = androidx.tv.material3.ClickableSurfaceDefaults.colors(
            containerColor = Color(0x33FFFFFF),
            focusedContainerColor = SenalPurple,
        ),
        shape = androidx.tv.material3.ClickableSurfaceDefaults.shape(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        ),
    ) {
        Text(text = label, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), color = SenalWhite)
    }
}

@Composable
private fun TrackSelectionSheet(
    tracks: Tracks?,
    onSelect: (trackType: Int, group: Tracks.Group, trackIndex: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000)),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Column(
            modifier = Modifier
                .width(360.dp)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(20.dp),
        ) {
            Text(text = "Pistas disponibles", style = MaterialTheme.typography.headlineMedium, color = SenalWhite)
            Spacer(Modifier.height(16.dp))
            tracks?.groups?.forEachIndexed { _, group ->
                for (i in 0 until group.length) {
                    val format = group.getTrackFormat(i)
                    val label = format.label ?: format.language ?: "${format.sampleMimeType} · ${format.bitrate / 1000}kbps"
                    androidx.tv.material3.Surface(
                        onClick = { onSelect(group.type, group, i) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    ) {
                        Text(text = label, modifier = Modifier.padding(12.dp))
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            androidx.tv.material3.Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cerrar")
            }
        }
    }
}
