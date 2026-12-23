package com.iingstd.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(9, 16, 29)
    private val panel = Color.rgb(19, 31, 49)
    private val tileColor = Color.argb(168, 18, 34, 56)
    private val blue = Color.rgb(42, 76, 111)
    private val gold = Color.rgb(220, 184, 112)
    private val white = Color.rgb(242, 246, 252)
    private val muted = Color.rgb(157, 174, 195)
    private lateinit var grid: GridLayout
    private lateinit var clock: TextView
    private lateinit var count: TextView
    private lateinit var categoryBar: LinearLayout
    private lateinit var videoRow: LinearLayout
    private val apps = mutableListOf<ResolveInfo>()
    private var selectedCategory = "Semua"
    private val categories = listOf("Semua", "TV & Live", "Video", "Musik", "Browser", "Sistem")
    private val hiddenPrefs by lazy { getSharedPreferences("iing_hidden_apps", MODE_PRIVATE) }

    private inner class PremiumBackground(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private fun wave(canvas: Canvas, w: Float, h: Float, y: Float, color: Int, thickness: Float, phase: Float) {
            val path = Path().apply {
                moveTo(-w * 0.08f, y)
                cubicTo(w * 0.20f, y + h * phase, w * 0.32f, y - h * phase, w * 0.56f, y + h * 0.02f)
                cubicTo(w * 0.78f, y + h * phase * 1.4f, w * 0.90f, y - h * phase, w * 1.08f, y + h * 0.01f)
            }
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = thickness
            paint.strokeCap = Paint.Cap.ROUND
            paint.color = color
            canvas.drawPath(path, paint)
        }
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            paint.shader = LinearGradient(0f, 0f, w, h,
                intArrayOf(Color.rgb(0, 151, 190), Color.rgb(0, 75, 99), Color.rgb(0, 48, 66)),
                null, Shader.TileMode.CLAMP)
            canvas.drawRect(0f, 0f, w, h, paint)
            paint.shader = null
            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(0, 83, 107)
            canvas.drawOval(-w * .18f, h * .10f, w * 1.12f, h * .92f, paint)
            paint.color = Color.argb(105, 0, 137, 169)
            canvas.drawOval(-w * .15f, h * .48f, w * .48f, h * 1.16f, paint)
            paint.color = Color.argb(85, 0, 132, 164)
            canvas.drawOval(w * .52f, h * .58f, w * 1.15f, h * 1.22f, paint)
            wave(canvas, w, h, h * .12f, Color.rgb(255, 145, 35), h * .115f, .19f)
            wave(canvas, w, h, h * .17f, Color.rgb(0, 174, 211), h * .055f, .15f)
            wave(canvas, w, h, h * .20f, Color.rgb(255, 225, 35), h * .022f, .13f)
            wave(canvas, w, h, h * .91f, Color.rgb(255, 145, 35), h * .085f, .13f)
            wave(canvas, w, h, h * .95f, Color.rgb(0, 177, 213), h * .06f, .10f)
            wave(canvas, w, h, h * .98f, Color.rgb(255, 226, 40), h * .018f, .08f)
            wave(canvas, w, h, h * .28f, Color.argb(125, 110, 218, 237), 2.2f, .12f)
            wave(canvas, w, h, h * .83f, Color.argb(110, 110, 218, 237), 2f, .10f)
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(115, 220, 245, 250)
            for (i in 0..7) {
                canvas.drawCircle(w * .025f, h * (.34f + i * .026f), 2.2f, paint)
                canvas.drawCircle(w * (.965f + (i % 2) * .012f), h * (.68f + i * .018f), 2.0f, paint)
            }
            paint.color = Color.argb(235, 255, 231, 180)
            paint.textAlign = Paint.Align.RIGHT
            paint.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            paint.textSize = h * .065f
            paint.setShadowLayer(8f, 2f, 3f, Color.argb(150, 0, 25, 40))
            canvas.drawText("IING STD", w * .94f, h * .25f, paint)
            paint.clearShadowLayer()
        }
    }

    private fun appPriority(info: ResolveInfo): Int {
        val id = (info.activityInfo.packageName + " " + info.loadLabel(packageManager)).lowercase(Locale.ROOT)
        return when {
            "smarttube" in id -> 0
            "youtube" in id -> 1
            "cloudstream" in id -> 2
            "netflix" in id -> 3
            "moviebox" in id -> 3
            "iptv" in id || "vidio" in id || "live tv" in id -> 4
            "chrome" in id || "browser" in id -> 5
            "aptoide" in id || "play store" in id -> 6
            "localsend" in id -> 7
            else -> 100
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        buildScreen()
    }

    private fun shape(color: Int, stroke: Int = Color.TRANSPARENT, radius: Float = 18f): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
            if (stroke != Color.TRANSPARENT) setStroke(3, stroke)
        }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER_VERTICAL
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(34, 18, 34, 14)
            setBackgroundColor(Color.TRANSPARENT)
        }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val searchBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(18, 0, 18, 0)
            background = shape(Color.argb(82, 25, 25, 35), Color.argb(90, 255, 224, 183), 28f)
            isFocusable = true
        }
        searchBar.addView(text("⌕", 27f, white, true))
        searchBar.addView(text("  Search movies, TV and more", 15f, Color.rgb(242, 220, 198)))
        top.addView(searchBar, LinearLayout.LayoutParams(0, 48, 1f))
        clock = text("", 16f, white, true).apply { gravity = Gravity.CENTER }
        top.addView(clock, LinearLayout.LayoutParams(-2, 48).apply { leftMargin = 18 })
        root.addView(top)
        updateClock()
        root.addView(text("VIDEO", 13f, white, true), LinearLayout.LayoutParams(-1, 27).apply { topMargin = 13 })
        val videoScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        videoRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        videoScroll.addView(videoRow)
        root.addView(videoScroll, LinearLayout.LayoutParams(-1, 104).apply { bottomMargin = 12 })
        val section = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        section.addView(text("APPS", 15f, white, true), LinearLayout.LayoutParams(0, 27, 1f))
        count = text("", 11f, white, true)
        section.addView(count)
        root.addView(section)
        categoryBar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        root.addView(categoryBar, LinearLayout.LayoutParams(-1, 38).apply { bottomMargin = 5 })
        renderCategories()
        val scroll = ScrollView(this).apply { isFillViewport = true }
        grid = GridLayout(this).apply { columnCount = 6; useDefaultMargins = false }
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(text("PILIH DENGAN TOMBOL ARAH  •  OK UNTUK MEMBUKA  •  TAHAN OK UNTUK KELOLA", 10f, Color.rgb(250, 229, 211)).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(-1, 22))
        val screen = FrameLayout(this)
        screen.addView(PremiumBackground(this), FrameLayout.LayoutParams(-1, -1))
        screen.addView(View(this).apply { setBackgroundColor(Color.argb(42, 22, 12, 22)) }, FrameLayout.LayoutParams(-1, -1))
        screen.addView(root, FrameLayout.LayoutParams(-1, -1))
        setContentView(screen)
        loadApps()
    }
    private fun updateClock() {
        clock.text = SimpleDateFormat("EEE, dd MMM  •  HH:mm", Locale("id", "ID")).format(Date())
        clock.postDelayed({ if (!isFinishing) updateClock() }, 30_000)
    }

    private fun renderCategories() {
        categoryBar.removeAllViews()
        categories.forEach { category ->
            val active = category == selectedCategory
            val chip = TextView(this).apply {
                text = category
                textSize = 12f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(if (active) bg else muted)
                gravity = Gravity.CENTER
                setPadding(15, 0, 15, 0)
                background = shape(if (active) gold else panel, if (active) gold else Color.rgb(42, 58, 78), 24f)
                isFocusable = true
                isClickable = true
                setOnClickListener {
                    selectedCategory = category
                    renderCategories()
                    renderApps()
                }
                onFocusChangeListener = View.OnFocusChangeListener { v, focused ->
                    if (focused && !active) v.background = shape(blue, gold, 24f)
                    else if (!focused && !active) v.background = shape(panel, Color.rgb(42, 58, 78), 24f)
                }
            }
            categoryBar.addView(chip, LinearLayout.LayoutParams(-2, 34).apply { rightMargin = 8 })
        }
    }

    @Suppress("DEPRECATION")
    private fun loadApps() {
        val pm = packageManager
        val found = LinkedHashMap<String, ResolveInfo>()
        val leanback = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        pm.queryIntentActivities(leanback, 0).forEach { found[it.activityInfo.packageName] = it }
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(launcher, 0).forEach { found.putIfAbsent(it.activityInfo.packageName, it) }
        apps.clear()
        apps.addAll(found.values.filter {
            it.activityInfo.packageName != packageName &&
                !hiddenPrefs.getBoolean(it.activityInfo.packageName, false)
        }.sortedWith(compareBy<ResolveInfo> { appPriority(it) }.thenBy { it.loadLabel(pm).toString().lowercase(Locale.ROOT) }))
        renderApps()
    }

    private fun categoryOf(info: ResolveInfo): String {
        val p = info.activityInfo.packageName.lowercase(Locale.ROOT)
        val n = info.loadLabel(packageManager).toString().lowercase(Locale.ROOT)
        return when {
            listOf("tv", "iptv", "live", "trans", "vidio", "vision", "tivimate").any { p.contains(it) || n.contains(it) } -> "TV & Live"
            listOf("youtube", "netflix", "movie", "video", "stream", "vlc", "player").any { p.contains(it) || n.contains(it) } -> "Video"
            listOf("music", "spotify", "audio", "radio", "sound").any { p.contains(it) || n.contains(it) } -> "Musik"
            listOf("browser", "chrome", "firefox", "webview", "opera").any { p.contains(it) || n.contains(it) } -> "Browser"
            listOf("setting", "manager", "remote", "keyboard", "launcher", "file", "system", "droid").any { p.contains(it) || n.contains(it) } -> "Sistem"
            else -> "Semua"
        }
    }

    private fun renderVideoApps() {
        videoRow.removeAllViews()
        val favourites = apps.filter { appPriority(it) < 4 }.distinctBy { it.activityInfo.packageName }.take(5)
        favourites.forEach { info ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(12, 8, 12, 8)
                background = shape(Color.argb(210, 35, 35, 48), Color.argb(90, 255, 222, 184), 14f)
                isFocusable = true; isClickable = true
                setOnClickListener { openApp(info) }
                setOnLongClickListener { showAppMenu(info); true }
                onFocusChangeListener = View.OnFocusChangeListener { v, focused ->
                    v.background = shape(if (focused) Color.rgb(88, 69, 76) else Color.argb(210, 35, 35, 48), if (focused) gold else Color.argb(90, 255, 222, 184), 14f)
                }
            }
            tile.addView(ImageView(this).apply { setImageDrawable(info.loadIcon(packageManager)); scaleType = ImageView.ScaleType.FIT_CENTER }, LinearLayout.LayoutParams(48, 48))
            tile.addView(TextView(this).apply { text = info.loadLabel(packageManager); textSize = 13f; setTextColor(white); setTypeface(typeface, Typeface.BOLD); gravity = Gravity.CENTER; maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END }, LinearLayout.LayoutParams(94, -2).apply { leftMargin = 8 })
            videoRow.addView(tile, LinearLayout.LayoutParams(156, 76).apply { rightMargin = 8 })
        }
    }
    private fun renderApps() {
        renderVideoApps()
        grid.removeAllViews()
        val visible = apps.filter { selectedCategory == "Semua" || categoryOf(it) == selectedCategory }
        count.text = "${visible.size} APLIKASI"
        visible.forEach { info ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(8, 10, 8, 8)
                background = shape(tileColor, Color.rgb(37, 57, 80), 18f)
                isFocusable = true
                isClickable = true
                onFocusChangeListener = View.OnFocusChangeListener { v, focused ->
                    v.background = shape(if (focused) blue else tileColor, if (focused) gold else Color.rgb(37, 57, 80), 18f)
                    v.scaleX = if (focused) 1.035f else 1f
                    v.scaleY = if (focused) 1.035f else 1f
                }
                setOnClickListener { openApp(info) }
                setOnLongClickListener {
                    showAppMenu(info)
                    true
                }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(info.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            tile.addView(icon, LinearLayout.LayoutParams(62, 62))
            tile.addView(TextView(this).apply {
                text = info.loadLabel(packageManager)
                textSize = 12f
                setTextColor(white)
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-1, 30))
            tile.setOnKeyListener { _, keyCode, event ->
                if ((keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER) && event.action == KeyEvent.ACTION_DOWN && event.repeatCount > 0) {
                    showAppMenu(info)
                    true
                } else false
            }
            val lp = GridLayout.LayoutParams().apply {
                width = 0
                height = 116
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(6, 6, 6, 6)
            }
            grid.addView(tile, lp)
        }
        if (visible.isEmpty()) {
            grid.addView(text("Tidak ada aplikasi di kategori ini.", 16f, muted))
        } else if (grid.childCount > 0) {
            grid.getChildAt(0).requestFocus()
        }
    }

    private fun openApp(info: ResolveInfo) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            component = ComponentName(info.activityInfo.packageName, info.activityInfo.name)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try { startActivity(intent) } catch (_: Exception) {
            Toast.makeText(this, "Aplikasi tidak dapat dibuka", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAppMenu(info: ResolveInfo) {
        val pkg = info.activityInfo.packageName
        val label = info.loadLabel(packageManager).toString()
        val options = mutableListOf("Buka aplikasi", "Info aplikasi", "Sembunyikan dari launcher")
        val isSystem = (info.activityInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
        if (!isSystem) options.add("Uninstall aplikasi")
        AlertDialog.Builder(this)
            .setTitle(label)
            .setItems(options.toTypedArray()) { _, which ->
                when (options[which]) {
                    "Buka aplikasi" -> openApp(info)
                    "Info aplikasi" -> openAppInfo(pkg)
                    "Sembunyikan dari launcher" -> {
                        hiddenPrefs.edit().putBoolean(pkg, true).apply()
                        loadApps()
                        Toast.makeText(this, "Aplikasi disembunyikan", Toast.LENGTH_SHORT).show()
                    }
                    "Uninstall aplikasi" -> confirmUninstall(pkg, label)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun openAppInfo(pkg: String) {
        try {
            startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg")))
        } catch (_: Exception) {
            Toast.makeText(this, "Info aplikasi tidak tersedia", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmUninstall(pkg: String, label: String) {
        AlertDialog.Builder(this)
            .setTitle("Hapus aplikasi?")
            .setMessage("Lanjutkan untuk membuka penghapus aplikasi Android. Jika penghapusan tidak tersedia, halaman Info Aplikasi akan dibuka.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Lanjutkan") { _, _ ->
                val packageUri = Uri.parse("package:$pkg")
                val uninstallIntent = Intent(Intent.ACTION_UNINSTALL_PACKAGE).apply {
                    data = packageUri
                    putExtra(Intent.EXTRA_RETURN_RESULT, true)
                }
                try {
                    startActivity(uninstallIntent)
                } catch (_: android.content.ActivityNotFoundException) {
                    try {
                        startActivity(Intent(Intent.ACTION_DELETE, packageUri))
                    } catch (_: Exception) {
                        openAppInfo(pkg)
                        Toast.makeText(this, "Gunakan tombol Copot pemasangan di Info Aplikasi jika tersedia", Toast.LENGTH_LONG).show()
                    }
                } catch (_: Exception) {
                    openAppInfo(pkg)
                    Toast.makeText(this, "Penghapusan langsung tidak tersedia. Periksa Info Aplikasi.", Toast.LENGTH_LONG).show()
                }
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        if (::grid.isInitialized) loadApps()
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (selectedCategory != "Semua") {
            selectedCategory = "Semua"
            renderCategories()
            renderApps()
        } else {
            if (::grid.isInitialized && grid.childCount > 0) grid.getChildAt(0).requestFocus()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (::grid.isInitialized) {
            selectedCategory = "Semua"
            renderCategories()
            loadApps()
        }
    }
}
