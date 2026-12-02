package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.example.R

class GameAudioManager(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val gameAudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val ambientAudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(gameAudioAttributes)
        .build()

    private val loadedIds = HashSet<Int>(8)
    private val sfxStepId: Int
    private val sfxBackId: Int
    private val sfxWaypointId: Int
    private val sfxBridgeId: Int
    private val sfxErrorId: Int
    private val sfxVictoryId: Int
    private val sfxClickId: Int

    private var ambientPlayer: MediaPlayer? = null
    private var ambientPrepared = false
    private var ambientPreparing = false

    private var ambientEnabled = true
    private var sfxEnabled = true
    private var isForeground = false
    private var hasAudioFocus = false
    private var lastErrorPlayMs = 0L

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                hasAudioFocus = true
                ambientPlayer?.setVolume(AMBIENT_VOLUME, AMBIENT_VOLUME)
                syncAmbientPlayback()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                ambientPlayer?.setVolume(AMBIENT_DUCK_VOLUME, AMBIENT_DUCK_VOLUME)
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                pauseAmbientInternal()
            }
            AudioManager.AUDIOFOCUS_LOSS -> {
                hasAudioFocus = false
                pauseAmbientInternal()
            }
        }
    }

    private val focusRequest: AudioFocusRequest? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(ambientAudioAttributes)
                .setOnAudioFocusChangeListener(focusChangeListener, Handler(Looper.getMainLooper()))
                .build()
        } else {
            null
        }

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            }
        }
        sfxStepId = soundPool.load(appContext, R.raw.sfx_pen_step, 1)
        sfxBackId = soundPool.load(appContext, R.raw.sfx_pen_back, 1)
        sfxWaypointId = soundPool.load(appContext, R.raw.sfx_waypoint, 1)
        sfxBridgeId = soundPool.load(appContext, R.raw.sfx_bridge, 1)
        sfxErrorId = soundPool.load(appContext, R.raw.sfx_error, 1)
        sfxVictoryId = soundPool.load(appContext, R.raw.sfx_victory, 1)
        sfxClickId = soundPool.load(appContext, R.raw.sfx_click, 1)
    }

    fun updateSettings(ambient: Boolean, sfx: Boolean) {
        ambientEnabled = ambient
        sfxEnabled = sfx
        syncAmbientPlayback()
    }

    fun setForeground(foreground: Boolean) {
        if (isForeground == foreground) return
        isForeground = foreground
        syncAmbientPlayback()
    }

    fun playPenStep(stepCount: Int) {
        val rate = 0.94f + (stepCount % 7) * 0.025f
        playSfx(sfxStepId, volume = 0.42f, rate = rate)
    }

    fun playPenBack() {
        playSfx(sfxBackId, volume = 0.38f, rate = 1.0f)
    }

    fun playWaypoint(order: Int) {
        val rate = 0.94f + (order - 1).coerceIn(0, 5) * 0.085f
        playSfx(sfxWaypointId, volume = 0.56f, rate = rate)
    }

    fun playBridge() {
        playSfx(sfxBridgeId, volume = 0.48f, rate = 1.0f)
    }

    fun playError() {
        val now = System.currentTimeMillis()
        if (now - lastErrorPlayMs < 260L) return
        lastErrorPlayMs = now
        playSfx(sfxErrorId, volume = 0.45f, rate = 1.0f)
    }

    fun playVictory() {
        playSfx(sfxVictoryId, volume = 0.65f, rate = 1.0f)
    }

    fun playClick() {
        playSfx(sfxClickId, volume = 0.34f, rate = 1.0f)
    }

    private fun playSfx(soundId: Int, volume: Float, rate: Float) {
        if (!sfxEnabled || !isForeground || soundId !in loadedIds) return
        soundPool.play(soundId, volume, volume, 1, 0, rate)
    }

    private fun syncAmbientPlayback() {
        if (ambientEnabled && isForeground) {
            if (!hasAudioFocus) {
                requestFocus()
            }
            if (hasAudioFocus) {
                startOrPrepareAmbient()
            }
        } else {
            pauseAmbientInternal()
            abandonFocus()
        }
    }

    private fun startOrPrepareAmbient() {
        val player = ambientPlayer
        if (player != null) {
            if (ambientPrepared && !player.isPlaying) {
                player.setVolume(AMBIENT_VOLUME, AMBIENT_VOLUME)
                player.start()
            }
            return
        }
        if (ambientPreparing) return
        ambientPreparing = true

        try {
            val afd = appContext.resources.openRawResourceFd(R.raw.ambient_notebook) ?: run {
                ambientPreparing = false
                return
            }
            val newPlayer = MediaPlayer().apply {
                setAudioAttributes(ambientAudioAttributes)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                isLooping = true
                setVolume(AMBIENT_VOLUME, AMBIENT_VOLUME)
                setOnPreparedListener { mp ->
                    ambientPreparing = false
                    ambientPrepared = true
                    if (ambientEnabled && isForeground && hasAudioFocus) {
                        mp.setVolume(AMBIENT_VOLUME, AMBIENT_VOLUME)
                        mp.start()
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    ambientPreparing = false
                    ambientPrepared = false
                    runCatching { mp.release() }
                    if (ambientPlayer === mp) {
                        ambientPlayer = null
                    }
                    true
                }
            }
            afd.close()
            ambientPlayer = newPlayer
            newPlayer.prepareAsync()
        } catch (_: Exception) {
            ambientPreparing = false
            ambientPrepared = false
        }
    }

    private fun pauseAmbientInternal() {
        val player = ambientPlayer ?: return
        if (ambientPrepared && player.isPlaying) {
            runCatching { player.pause() }
        }
    }

    private fun requestFocus() {
        val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && focusRequest != null) {
            audioManager.requestAudioFocus(focusRequest)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
        }
        hasAudioFocus = (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED)
    }

    private fun abandonFocus() {
        if (!hasAudioFocus) return
        hasAudioFocus = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && focusRequest != null) {
            audioManager.abandonAudioFocusRequest(focusRequest)
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(focusChangeListener)
        }
    }

    fun release() {
        pauseAmbientInternal()
        abandonFocus()
        ambientPlayer?.let { runCatching { it.release() } }
        ambientPlayer = null
        ambientPrepared = false
        ambientPreparing = false
        soundPool.release()
    }

    private companion object {
        const val AMBIENT_VOLUME = 0.28f
        const val AMBIENT_DUCK_VOLUME = 0.08f
    }
}
