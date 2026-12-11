package com.example.ui.theme

import android.content.Context
import androidx.compose.ui.graphics.Color

data class CustomColorOption(
    val id: String,
    val name: String,
    val color: Color,
)

object ProfileColorPalette {
    val options = listOf(
        CustomColorOption("default_black", "Pure Black", Color(0xFF000000)),
        CustomColorOption("neon_blue", "Neon Blue", Color(0xFF00F0FF)),
        CustomColorOption("electric_purple", "Electric Purple", Color(0xFF8B5CF6)),
        CustomColorOption("hot_pink", "Hot Pink", Color(0xFFEC4899)),
        CustomColorOption("neon_green", "Neon Green", Color(0xFF10B981)),
        CustomColorOption("vibrant_amber", "Vibrant Amber", Color(0xFFF59E0B)),
        CustomColorOption("crimson_red", "Crimson Red", Color(0xFFDC2626)),
        CustomColorOption("indigo_glow", "Indigo Glow", Color(0xFF4F46E5)),
        CustomColorOption("teal_cyan", "Teal Cyan", Color(0xFF06B6D4)),
        CustomColorOption("lime_spark", "Lime Spark", Color(0xFF84CC16)),
        CustomColorOption("fuchsia_rose", "Fuchsia Rose", Color(0xFFD946EF)),
        CustomColorOption("sunset_orange", "Sunset Orange", Color(0xFFF97316)),
        CustomColorOption("royal_blue", "Royal Blue", Color(0xFF2563EB)),
        CustomColorOption("emerald_mint", "Emerald Mint", Color(0xFF059669)),
        CustomColorOption("violet_plum", "Violet Plum", Color(0xFF7C3AED)),
        CustomColorOption("coral_peach", "Coral Peach", Color(0xFFFB7185)),
        CustomColorOption("sky_azure", "Sky Azure", Color(0xFF38BDF8)),
        CustomColorOption("neon_gold", "Neon Gold", Color(0xFFFACC15)),
        CustomColorOption("slate_charcoal", "Charcoal", Color(0xFF334155)),
        CustomColorOption("pure_white", "Pure White", Color(0xFFFFFFFF)),
    )

    fun colorForId(id: String): Color {
        return options.firstOrNull { it.id == id }?.color ?: Color(0xFF000000)
    }
}

object ProfileCustomizationStore {
    private const val PREFS_NAME = "neon_chat_profile_custom_prefs"
    private const val KEY_QR_COLOR = "qr_color"
    private const val KEY_BIO_COLOR = "bio_color"
    private const val KEY_DOB_COLOR = "dob_color"
    private const val KEY_ACTION_COLOR = "action_color"
    private const val KEY_NAV_COLOR = "nav_color"

    fun getCustomColor(context: Context, key: String, defaultId: String): String {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(key, defaultId) ?: defaultId
    }

    fun setCustomColor(context: Context, key: String, colorId: String) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(key, colorId)
            .apply()
    }

    val qrColorKey = KEY_QR_COLOR
    val bioColorKey = KEY_BIO_COLOR
    val dobColorKey = KEY_DOB_COLOR
    val actionColorKey = KEY_ACTION_COLOR
    val navColorKey = KEY_NAV_COLOR

    private const val KEY_CALL_SCREEN_WHITE = "call_screen_white"

    fun isCallScreenWhiteTheme(context: Context): Boolean {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_CALL_SCREEN_WHITE, false)
    }

    fun setCallScreenWhiteTheme(context: Context, isWhite: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_CALL_SCREEN_WHITE, isWhite)
            .apply()
    }
}
