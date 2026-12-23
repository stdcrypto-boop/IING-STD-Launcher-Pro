package com.iingstd.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val navy = Color.rgb(15, 25, 40)
    private val card = Color.rgb(31, 48, 69)
    private val gold = Color.rgb(213, 177, 105)
    private val white = Color.rgb(245, 247, 250)
    private lateinit var grid: GridLayout
    private lateinit var clock: TextView
    private val apps = mutableListOf<ResolveInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        makeHome()
    }

    private fun rounded(color: Int, border: Int = Color.TRANSPARENT): GradientDrawable = GradientDrawable().apply {
        setColor(color); cornerRadius = 20f
        if (border != Color.TRANSPARENT) setStroke(3, border)
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false): TextView = TextView(this).apply {
        text = value; textSize = size; setTextColor(color); gravity = Gravity.CENTER_VERTICAL
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun makeHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(42, 22, 42, 18)
            setBackgroundColor(navy)
        }
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(label("IING TV", 25f, white, true), LinearLayout.LayoutParams(0, 54, 1f))
        clock = label("", 14f, 0xffb8c6d8.toInt())
        header.addView(clock)
        root.addView(header)
        updateClock()

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(25, 12, 25, 12)
            background = rounded(Color.rgb(35, 56, 80))
        }
        hero.addView(label("Selamat Datang", 27f, white, true))
        hero.addView(label("Semua hiburan dalam satu tempat", 15f, 0xffc8d3e0.toInt()))
        root.addView(hero, LinearLayout.LayoutParams(-1, 104).apply { bottomMargin = 18 })

        root.addView(label("APLIKASI", 13f, gold, true), LinearLayout.LayoutParams(-1, 32))
        val scroll = ScrollView(this)
        grid = GridLayout(this).apply { columnCount = 5; useDefaultMargins = false }
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(label("Pilih dengan tombol arah • OK untuk membuka", 11f, 0xff8293a8.toInt()).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(-1, 25))
        setContentView(root)
        loadApps()
    }

    private fun updateClock() {
        clock.text = SimpleDateFormat("EEE, dd MMM  •  HH:mm", Locale("id", "ID")).format(Date())
        clock.postDelayed({ if (!isFinishing) updateClock() }, 30_000)
    }

    @Suppress("DEPRECATION")
    private fun loadApps() {
        val pm = packageManager
        val tvIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val found = LinkedHashMap<String, ResolveInfo>()
        pm.queryIntentActivities(tvIntent, 0).forEach { found[it.activityInfo.packageName] = it }
        val appIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(appIntent, 0).forEach { found.putIfAbsent(it.activityInfo.packageName, it) }
        apps.clear()
        apps.addAll(found.values.filter { it.activityInfo.packageName != packageName }.sortedBy { it.loadLabel(pm).toString().lowercase(Locale.ROOT) })
        grid.removeAllViews()
        apps.forEach { info ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                setPadding(8, 10, 8, 8); background = rounded(card)
                isFocusable = true; isClickable = true
                onFocusChangeListener = View.OnFocusChangeListener { v, focused -> v.background = rounded(if (focused) Color.rgb(48, 69, 94) else card, if (focused) gold else Color.TRANSPARENT) }
                setOnClickListener { openApp(info) }
            }
            val icon = ImageView(this).apply { setImageDrawable(info.loadIcon(pm)); scaleType = ImageView.ScaleType.FIT_CENTER }
            tile.addView(icon, LinearLayout.LayoutParams(52, 52))
            tile.addView(TextView(this).apply {
                text = info.loadLabel(pm); textSize = 13f; setTextColor(white); gravity = Gravity.CENTER
                maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-1, 29))
            val lp = GridLayout.LayoutParams().apply {
                width = 0; height = 105
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(6, 6, 6, 6)
            }
            grid.addView(tile, lp)
        }
        if (apps.isEmpty()) grid.addView(label("Belum ada aplikasi yang terdeteksi", 16f, white))
        if (grid.childCount > 0) grid.getChildAt(0).requestFocus()
    }

    private fun openApp(info: ResolveInfo) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            component = android.content.ComponentName(info.activityInfo.packageName, info.activityInfo.name)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try { startActivity(intent) } catch (_: Exception) { }
    }
}
