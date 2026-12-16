package com.rupoque.wallpaper

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val groups = ArrayList<Group>()
    private lateinit var setButton: Button

    private class Group(
        val buttons: List<Button>,
        val selected: () -> Int
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val d = resources.displayMetrics.density
        val pad = (20 * d).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(Color.BLACK)
        }
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(root)
        }

        root.addView(label("Bondhon Theme", 26f, Color.WHITE, true))
        root.addView(label("Jet black live wallpaper with BD digital clock, date & day, portrait, and masked shooter.", 14f, 0xFFB0B0BC.toInt(), false))

        addSection(root, "Name & theme color", Prefs.COLOR_NAMES, { Prefs.color(this) }) { Prefs.setColor(this, it) }
        addSection(root, "Clock, date & day text color", Prefs.TEXT_COLOR_NAMES, { Prefs.textColor(this) }) { Prefs.setTextColor(this, it) }
        addSection(root, "Name font style", Prefs.STYLE_NAMES, { Prefs.style(this) }) { Prefs.setStyle(this, it) }
        addSection(root, "Shot speed", Prefs.SPEED_NAMES, { Prefs.speed(this) }) { Prefs.setSpeed(this, it) }
        addSection(root, "BD Digital Clock & Date (UTC+6)", listOf("On", "Off"), { if (Prefs.showClock(this)) 0 else 1 }) {
            Prefs.setShowClock(this, it == 0)
        }
        addSection(root, "Portrait Photo", listOf("On", "Off"), { if (Prefs.showPhoto(this)) 0 else 1 }) {
            Prefs.setShowPhoto(this, it == 0)
        }

        setButton = Button(this).apply {
            text = "Set as wallpaper"
            setTextColor(Color.WHITE)
            setBackgroundColor(Prefs.COLOR_VALUES[Prefs.color(this@MainActivity)])
            setOnClickListener { openWallpaperPicker() }
        }
        val setParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        setParams.topMargin = (28 * d).toInt()
        root.addView(setButton, setParams)

        root.addView(label("Tip: tap the wallpaper on your home screen to make him fire. Changes apply automatically when you return to your home screen.", 13f, 0xFFB0B0BC.toInt(), false).apply {
            setPadding(0, (14 * d).toInt(), 0, 0)
        })

        setContentView(scroll)
        refresh()
    }

    private fun openWallpaperPicker() {
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(
            WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
            ComponentName(this, RupoqueWallpaperService::class.java)
        )
        try {
            startActivity(intent)
        } catch (e: Exception) {
            startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
        }
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = size
        t.setTextColor(color)
        if (bold) t.setTypeface(t.typeface, android.graphics.Typeface.BOLD)
        t.setPadding(0, (6 * resources.displayMetrics.density).toInt(), 0, 0)
        return t
    }

    private fun addSection(
        root: LinearLayout,
        title: String,
        names: List<String>,
        selected: () -> Int,
        onPick: (Int) -> Unit
    ) {
        val d = resources.displayMetrics.density
        root.addView(label(title, 15f, Color.WHITE, true).apply {
            setPadding(0, (22 * d).toInt(), 0, (6 * d).toInt())
        })

        val buttons = ArrayList<Button>()
        var row: LinearLayout? = null
        names.forEachIndexed { index, name ->
            if (index % 3 == 0) {
                row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                root.addView(row)
            }
            val b = Button(this).apply {
                text = name
                isAllCaps = false
                gravity = Gravity.CENTER
                setOnClickListener {
                    onPick(index)
                    refresh()
                }
            }
            val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            lp.setMargins((3 * d).toInt(), (3 * d).toInt(), (3 * d).toInt(), (3 * d).toInt())
            row!!.addView(b, lp)
            buttons.add(b)
        }
        groups.add(Group(buttons, selected))
    }

    private fun refresh() {
        val selIdx = Prefs.color(this)
        val neon = Prefs.COLOR_VALUES[selIdx]
        if (::setButton.isInitialized) {
            setButton.setBackgroundColor(neon)
            setButton.setTextColor(if (selIdx == 1 || selIdx == 2 || selIdx == 4) Color.BLACK else Color.WHITE)
        }
        for (g in groups) {
            val sel = g.selected()
            g.buttons.forEachIndexed { i, b ->
                if (i == sel) {
                    b.setBackgroundColor(neon)
                    b.setTextColor(Color.BLACK)
                } else {
                    b.setBackgroundColor(0xFF22222C.toInt())
                    b.setTextColor(Color.WHITE)
                }
            }
        }
    }
}
