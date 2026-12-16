package com.rupoque.wallpaper

import android.content.Context

object Prefs {
    private const val FILE = "rupoque_prefs"

    val COLOR_NAMES = listOf("Red", "Cyan", "Green", "Purple", "Gold", "Multi-Color")
    val COLOR_VALUES = listOf(
        0xFFFF2D55.toInt(),
        0xFF00E5FF.toInt(),
        0xFF39FF14.toInt(),
        0xFFB44CFF.toInt(),
        0xFFFFC400.toInt(),
        0xFFFF2D55.toInt() // Accent fallback for Multi-Color mode
    )

    val TEXT_COLOR_NAMES = listOf("White", "Cyan", "Green", "Gold", "Pink", "Theme")
    val TEXT_COLOR_VALUES = listOf(
        0xFFFFFFFF.toInt(),
        0xFF00E5FF.toInt(),
        0xFF39FF14.toInt(),
        0xFFFFC400.toInt(),
        0xFFFF5CA8.toInt(),
        0xFFFF2D55.toInt() // Resolved dynamically to active theme accent when selected
    )

    val STYLE_NAMES = listOf("Classic", "Cyber", "Script", "Serif")

    val SPEED_NAMES = listOf("Fast", "Normal", "Slow")
    val SPEED_VALUES = listOf(3000L, 4200L, 8000L)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun color(ctx: Context): Int = prefs(ctx).getInt("color", 5).coerceIn(0, COLOR_NAMES.size - 1)
    fun textColor(ctx: Context): Int = prefs(ctx).getInt("text_color", 0).coerceIn(0, TEXT_COLOR_NAMES.size - 1)
    fun style(ctx: Context): Int = prefs(ctx).getInt("style", 0).coerceIn(0, STYLE_NAMES.size - 1)
    fun speed(ctx: Context): Int = prefs(ctx).getInt("speed", 1).coerceIn(0, SPEED_NAMES.size - 1)
    fun showClock(ctx: Context): Boolean = prefs(ctx).getBoolean("show_clock", true)
    fun showPhoto(ctx: Context): Boolean = prefs(ctx).getBoolean("show_photo", true)

    fun setColor(ctx: Context, v: Int) = prefs(ctx).edit().putInt("color", v).apply()
    fun setTextColor(ctx: Context, v: Int) = prefs(ctx).edit().putInt("text_color", v).apply()
    fun setStyle(ctx: Context, v: Int) = prefs(ctx).edit().putInt("style", v).apply()
    fun setSpeed(ctx: Context, v: Int) = prefs(ctx).edit().putInt("speed", v).apply()
    fun setShowClock(ctx: Context, v: Boolean) = prefs(ctx).edit().putBoolean("show_clock", v).apply()
    fun setShowPhoto(ctx: Context, v: Boolean) = prefs(ctx).edit().putBoolean("show_photo", v).apply()
}
