package com.example.vidwall
import android.media.MediaPlayer
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder

class VideoWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = E()
    inner class E : Engine() {
        var mp: MediaPlayer? = null
        override fun onSurfaceCreated(h: SurfaceHolder) { mp = makePlayer(applicationContext, h.surface) }
        override fun onVisibilityChanged(v: Boolean) {
            try { if (v) mp?.start() else mp?.pause() } catch (e: Exception) {}
        }
        override fun onSurfaceDestroyed(h: SurfaceHolder) { mp?.release(); mp = null }
    }
}
