package com.example.vidwall
import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun shape(color: Int, r: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(r).toFloat()
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val M = LinearLayout.LayoutParams.MATCH_PARENT
        val W = LinearLayout.LayoutParams.WRAP_CONTENT
        val l = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(56), dp(20), dp(32))
        }
        l.addView(TextView(this).apply {
            text = "خلفيتي المتحركة"; textSize = 28f; setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(24))
        })
        fun btn(t: String, c: String, f: () -> Unit) {
            l.addView(Button(this).apply {
                text = t; textSize = 17f; setTextColor(Color.WHITE); isAllCaps = false
                typeface = Typeface.DEFAULT_BOLD
                background = shape(Color.parseColor(c), 28)
                setOnClickListener { f() }
            }, LinearLayout.LayoutParams(M, dp(64)).apply { bottomMargin = dp(14) })
        }
        btn("1) اختر فيديو", "#EC4899") {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("video/*")
                .addCategory(Intent.CATEGORY_OPENABLE)
                .addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION), 1)
        }
        l.addView(Switch(this).apply {
            text = "تمديد الفيديو ليملأ الشاشة"; textSize = 16f; setTextColor(Color.WHITE)
            setPadding(dp(20), dp(14), dp(20), dp(14))
            background = shape(0x33FFFFFF, 28)
            isChecked = Prefs.stretch(this@MainActivity)
            setOnCheckedChangeListener { _, c ->
                Prefs.sp(this@MainActivity).edit().putBoolean("stretch", c).apply()
            }
        }, LinearLayout.LayoutParams(M, W).apply { bottomMargin = dp(14) })
        btn("2) تعيين كخلفية متحركة", "#F59E0B") {
            startActivity(Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(this, VideoWallpaperService::class.java)))
        }
        btn("3) السماح بالظهور فوق التطبيقات", "#10B981") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        btn("4) تشغيل الفيديو في شاشة القفل", "#14B8A6") {
            startForegroundService(Intent(this, LockService::class.java))
        }
        btn("إيقاف شاشة القفل", "#EF4444") { stopService(Intent(this, LockService::class.java)) }
        btn("إعدادات البطارية (اختر: بدون قيود)", "#64748B") {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
        val bg = GradientDrawable(GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor("#6C2BD9"), Color.parseColor("#2563EB")))
        setContentView(ScrollView(this).apply { background = bg; isFillViewport = true; addView(l) })
    }

    override fun onActivityResult(req: Int, res: Int, d: Intent?) {
        val u = d?.data ?: return
        try { contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (e: Exception) {}
        Prefs.sp(this).edit().putString("uri", u.toString()).apply()
        Toast.makeText(this, "تم اختيار الفيديو", Toast.LENGTH_SHORT).show()
    }
}
