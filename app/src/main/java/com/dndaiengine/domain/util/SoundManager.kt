package com.dndaiengine.domain.util

import android.content.Context
import android.media.AudioManager
import android.media.SoundPool
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SoundPool wrapper. Sound files (MP3) should be placed in app/src/main/res/raw/:
 *   - dice_roll.mp3
 *   - sword_hit.mp3
 *   - level_up.mp3
 *   - button_click.mp3
 *
 * Until those files are present the manager is a no-op so the build is unaffected.
 * To wire actual sounds, declare R.raw.dice_roll etc. by adding the files,
 * then update the loadSound() calls below to pass the resource IDs.
 */
@Singleton
class SoundManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<String, Int>()

    init {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .build()
        soundIds.forEach { (_, id) ->
            if (id != 0) soundPool?.load(context, id, 1)
        }
    }

    private fun play(name: String, volume: Float = 1f) {
        val id = soundIds[name] ?: return
        if (id == 0) return
        soundPool?.play(id, volume, volume, 1, 0, 1f)
    }

    fun playDiceRoll() = play("dice_roll")
    fun playSwordHit() = play("sword_hit")
    fun playLevelUp() = play("level_up")
    fun playButtonClick() = play("button_click", volume = 0.5f)

    fun release() {
        soundPool?.release()
        soundPool = null
    }
}
