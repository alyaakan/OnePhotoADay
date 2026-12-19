package com.ctis487.onephoto.util

/* AI- mediaplayerdan biz aldık deriz
 * SOUND FILE requirement: plays a file from res/raw with android.media.MediaPlayer
 * (Android developer docs "MediaPlayer overview"). Used when a photo is saved.
 */

import android.content.Context
import android.media.MediaPlayer

//addentryactivity calls this with R.raw.shutter when u save a photo!
// SOUND FILE requirement: plays files from res/raw
object SoundPlayer {
    fun play(context: Context, rawId: Int) {
        val player = MediaPlayer.create(context, rawId) ?: return
        player.setOnCompletionListener { it.release() }
        player.start()
    }
}
