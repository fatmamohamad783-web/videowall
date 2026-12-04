package com.example.vidwall
import android.app.*
import android.content.*
import android.os.IBinder

class LockService : Service() {
    private val r = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            c.startActivity(Intent(c, LockActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
    override fun onBind(i: Intent?): IBinder? = null
    override fun onCreate() {
        super.onCreate()
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel("l", "Lock video", NotificationManager.IMPORTANCE_MIN))
        startForeground(1, Notification.Builder(this, "l")
            .setContentTitle("Lock screen video is on")
            .setSmallIcon(android.R.drawable.ic_media_play).build())
        registerReceiver(r, IntentFilter(Intent.ACTION_SCREEN_ON))
    }
    override fun onStartCommand(i: Intent?, f: Int, id: Int) = START_STICKY
    override fun onDestroy() { unregisterReceiver(r); super.onDestroy() }
}
