package com.piloulabs.eggdogwinterwonderland

import android.app.Activity
import android.graphics.Color
import android.util.Log
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.media3.common.C
import androidx.media3.common.AudioAttributes
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

class MainActivity : Activity() {
    private var videoPlayer: ExoPlayer? = null
    private var audioPlayer: ExoPlayer? = null
    private var playerView: PlayerView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemUi()

        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        playerView = PlayerView(this).apply {
            useController = false
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
            setShutterBackgroundColor(Color.BLACK)
            layoutParams = FrameLayout.LayoutParams(-1, -1)
        }
        root.addView(playerView)
        setContentView(root)
        initializePlayers()
    }

    @Suppress("DEPRECATION")
    private fun hideSystemUi() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }

    private fun initializePlayers() {
        if (videoPlayer != null && audioPlayer != null) return

        videoPlayer = ExoPlayer.Builder(this).build().also { exo ->
            // The video must always be completely silent; music is played by the separate audio player.
            exo.volume = 0f
            playerView?.player = exo
            exo.trackSelectionParameters = exo.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                .build()
            exo.addListener(object : Player.Listener {
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    Log.e("EggdogVideo", "Video playback failed", error)
                }
            })
            exo.repeatMode = Player.REPEAT_MODE_ONE
            exo.setMediaItem(MediaItem.fromUri("asset:///eggdog_winter_wonderland.mp4"))
            exo.prepare()
        }

        audioPlayer = ExoPlayer.Builder(this).build().also { exo ->
            exo.trackSelectionParameters = exo.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true)
                .build()
            exo.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            exo.addListener(object : Player.Listener {
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    Log.e("EggdogAudio", "Audio playback failed", error)
                }
            })
            exo.repeatMode = Player.REPEAT_MODE_ONE
            exo.volume = 1f
            exo.setMediaItem(MediaItem.fromUri("asset:///eggdog_deck_the_halls_seamless_loop.mp3"))
            exo.prepare()
        }

        videoPlayer?.playWhenReady = true
        audioPlayer?.playWhenReady = true
    }

    override fun onStart() {
        super.onStart()
        hideSystemUi()
        initializePlayers()
        playerView?.player = videoPlayer
        videoPlayer?.playWhenReady = true
        audioPlayer?.playWhenReady = true
    }

    override fun onStop() {
        videoPlayer?.playWhenReady = false
        audioPlayer?.playWhenReady = false
        super.onStop()
    }

    override fun onDestroy() {
        playerView?.player = null
        videoPlayer?.release()
        audioPlayer?.release()
        videoPlayer = null
        audioPlayer = null
        super.onDestroy()
    }
}
