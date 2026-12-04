package com.example.vidwall
import android.app.Activity
import android.app.KeyguardManager
import android.content.*
import android.media.MediaPlayer
import android.os.Bundle
import android.view.SurfaceHolder
import android.view.SurfaceView

class LockActivity : Activity(), SurfaceHolder.Callback {
    private var mp: MediaPlayer? = null
    private val r = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) { finish() }
    }
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val sv = SurfaceView(this)
        sv.holder.addCallback(this)
        setContentView(sv)
        // المس الشاشة لفتح القفل
        sv.setOnClickListener {
            getSystemService(KeyguardManager::class.java).requestDismissKeyguard(this,
                object : KeyguardManager.KeyguardDismissCallback() {
                    override fun onDismissSucceeded() { finish() }
                })
        }
        registerReceiver(r, IntentFilter(Intent.ACTION_USER_PRESENT))
    }
    override fun surfaceCreated(h: SurfaceHolder) { mp = makePlayer(this, h.surface) }
    override fun surfaceChanged(h: SurfaceHolder, f: Int, w: Int, hh: Int) {}
    override fun surfaceDestroyed(h: SurfaceHolder) { mp?.release(); mp = null }
    override fun onDestroy() { unregisterReceiver(r); super.onDestroy() }
}
