package com.ctis487.onephoto.util

import android.content.Context
import android.media.MediaPlayer

// SOUND FILE requirement: plays files from res/raw
object SoundPlayer {
    fun play(context: Context, rawId: Int) {
        val player = MediaPlayer.create(context, rawId) ?: return
        player.setOnCompletionListener { it.release() }
        player.start()
    }
}
