package com.example.myapplication.ui.components

import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import com.example.myapplication.ui.viewmodel.TaskViewModel
import java.io.File

@Composable
fun TaskMediaContent(
    viewModel: TaskViewModel,
    taskId: Long
) {

    val context = LocalContext.current

    val media by remember(viewModel, taskId) {
        viewModel.observeMedia(taskId)
    }.collectAsState(initial = emptyList())

    var playingId by remember(taskId) {
        mutableStateOf<Long?>(null)
    }

    if (media.isEmpty()) return

    Column(

        modifier = Modifier.fillMaxWidth(),

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        media.forEach { item ->

            key(item.id) {

                val file = File(
                    File(context.filesDir, "media"),
                    item.fileName
                )

                if (!file.isFile) {

                    Text(
                        text = "Mediendatei nicht verfügbar",
                        color = MaterialTheme.colorScheme.error
                    )

                } else if (item.mimeType.startsWith("image/")) {

                    var imageError by remember(item.id) {
                        mutableStateOf(false)
                    }

                    AsyncImage(

                        model = file,

                        contentDescription = item.displayName,

                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp)
                            .clip(RoundedCornerShape(16.dp)),

                        contentScale = ContentScale.Fit,

                        onError = {
                            imageError = true
                        },

                        onSuccess = {
                            imageError = false
                        }
                    )

                    if (imageError) {

                        Text("Bild konnte nicht geladen werden.")
                    }

                } else if (item.mimeType.startsWith("video/")) {

                    if (playingId == item.id) {

                        TaskVideoPlayer(file)

                        TextButton(

                            onClick = {
                                playingId = null
                            }

                        ) {
                            Text("Video schließen")
                        }

                    } else {

                        FilledTonalButton(

                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp),

                            onClick = {

                                playingId = item.id
                            }

                        ) {
                            Text("▶ Video abspielen")
                        }
                    }
                }
            }
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun TaskVideoPlayer(file: File) {

    val context = LocalContext.current

    var playbackError by remember(file) {
        mutableStateOf(false)
    }

    val player = remember(file.absolutePath) {

        ExoPlayer.Builder(
            context.applicationContext
        ).build().apply {

            setMediaItem(
                MediaItem.fromUri(
                    Uri.fromFile(file)
                )
            )

            prepare()

            playWhenReady = true
        }
    }

    DisposableEffect(player, context) {

        val lifecycle =
            context.findMediaLifecycleOwner()?.lifecycle

        val observer = LifecycleEventObserver { _, event ->

            if (event == Lifecycle.Event.ON_PAUSE) {

                player.pause()
            }
        }

        val listener = object : Player.Listener {

            override fun onPlayerError(
                error: PlaybackException
            ) {
                playbackError = true
            }
        }

        player.addListener(listener)

        lifecycle?.addObserver(observer)

        onDispose {

            lifecycle?.removeObserver(observer)

            player.removeListener(listener)

            player.release()
        }
    }

    AndroidView(

        factory = { viewContext ->

            PlayerView(viewContext).apply {

                this.player = player

                useController = true
            }
        },

        update = {
            it.player = player
        },

        onRelease = {
            it.player = null
        },

        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(16.dp))
    )

    if (playbackError) {

        Text(

            text = "Video konnte nicht abgespielt werden.",

            color = MaterialTheme.colorScheme.error
        )
    }
}

private tailrec fun Context.findMediaLifecycleOwner(): LifecycleOwner? {

    return when (this) {

        is LifecycleOwner -> this

        is ContextWrapper ->
            baseContext.findMediaLifecycleOwner()

        else -> null
    }
}