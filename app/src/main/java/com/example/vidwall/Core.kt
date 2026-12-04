package com.example.vidwall
import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface

object Prefs {
    fun sp(c: Context) = c.getSharedPreferences("p", 0)
    fun uri(c: Context): String? = sp(c).getString("uri", null)
    fun stretch(c: Context) = sp(c).getBoolean("stretch", false)
}

fun makePlayer(c: Context, s: Surface): MediaPlayer? {
    val u = Prefs.uri(c) ?: return null
    return try {
        MediaPlayer().apply {
            setDataSource(c, Uri.parse(u)); setSurface(s)
            isLooping = true; setVolume(0f, 0f)
            setOnPreparedListener {
                it.setVideoScalingMode(
                    if (Prefs.stretch(c)) MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT
                    else MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                it.start()
            }
            prepareAsync()
        }
    } catch (e: Exception) { null }
}
