package com.example.vidwall
import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 96, 48, 48) }
        fun btn(t: String, f: () -> Unit) =
            l.addView(Button(this).apply { text = t; setOnClickListener { f() } })
        btn("1) اختر فيديو") {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("video/*")
                .addCategory(Intent.CATEGORY_OPENABLE)
                .addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION), 1)
        }
        l.addView(CheckBox(this).apply {
            text = "تمديد الفيديو ليملأ الشاشة (بدون قص)"
            isChecked = Prefs.stretch(this@MainActivity)
            setOnCheckedChangeListener { _, c ->
                Prefs.sp(this@MainActivity).edit().putBoolean("stretch", c).apply()
            }
        })
        btn("2) تعيين كخلفية متحركة (الرئيسية)") {
            startActivity(Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(this, VideoWallpaperService::class.java)))
        }
        btn("3) السماح بالظهور فوق التطبيقات") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        btn("4) تشغيل الفيديو في شاشة القفل") { startForegroundService(Intent(this, LockService::class.java)) }
        btn("إيقاف شاشة القفل") { stopService(Intent(this, LockService::class.java)) }
        btn("إعدادات البطارية (اختر: بدون قيود)") {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
        setContentView(ScrollView(this).apply { addView(l) })
    }
    override fun onActivityResult(req: Int, res: Int, d: Intent?) {
        val u = d?.data ?: return
        try { contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (e: Exception) {}
        Prefs.sp(this).edit().putString("uri", u.toString()).apply()
        Toast.makeText(this, "تم اختيار الفيديو", Toast.LENGTH_SHORT).show()
    }
}
