package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.R

val UrduNastaliqFontFamily = FontFamily(
    Font(R.font.noto_nastaliq_urdu, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Bold),
)

val UrduSansFontFamily = FontFamily(
    Font(R.font.noto_sans_arabic, FontWeight.Normal),
    Font(R.font.noto_sans_arabic, FontWeight.Bold),
)

val AmiriFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold),
)

val PlayfairDisplayFontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Bold),
)

val PacificoFontFamily = FontFamily(
    Font(R.font.pacifico, FontWeight.Normal),
    Font(R.font.pacifico, FontWeight.Bold),
)

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Bold),
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Bold),
)

data class StoryFontOption(
    val id: String,
    val label: String,
    val previewSample: String,
    val fontFamily: FontFamily,
    val supportsRtlHint: Boolean = false,
)

object StoryTypographyCatalog {
    val fonts: List<StoryFontOption> = listOf(
        StoryFontOption(
            id = "modern",
            label = "Modern",
            previewSample = "Aa / اردو",
            fontFamily = DisplayFontFamily
        ),
        StoryFontOption(
            id = "urdu_nastaliq",
            label = "نستعلیق",
            previewSample = "نستعلیق",
            fontFamily = UrduNastaliqFontFamily,
            supportsRtlHint = true
        ),
        StoryFontOption(
            id = "urdu_sans",
            label = "اردو Sans",
            previewSample = "اردو Aa",
            fontFamily = UrduSansFontFamily,
            supportsRtlHint = true
        ),
        StoryFontOption(
            id = "amiri",
            label = "امیری Amiri",
            previewSample = "امیری Aa",
            fontFamily = AmiriFontFamily,
            supportsRtlHint = true
        ),
        StoryFontOption(
            id = "serif",
            label = "Classic",
            previewSample = "Serif",
            fontFamily = PlayfairDisplayFontFamily
        ),
        StoryFontOption(
            id = "script",
            label = "Script",
            previewSample = "Script",
            fontFamily = PacificoFontFamily
        ),
        StoryFontOption(
            id = "geometric",
            label = "Bold Geo",
            previewSample = "Space",
            fontFamily = SpaceGroteskFontFamily
        ),
        StoryFontOption(
            id = "mono",
            label = "Typewriter",
            previewSample = "Mono",
            fontFamily = JetBrainsMonoFontFamily
        )
    )

    val colorHexOptions: List<String> = listOf(
        "#FFFFFF",
        "#000000",
        "#1D9BF0",
        "#10B981",
        "#F59E0B",
        "#EC4899",
        "#EF4444",
    )

    fun fontFamilyFor(id: String): FontFamily =
        fonts.firstOrNull { it.id == id }?.fontFamily ?: DisplayFontFamily

    fun parseColorOrDefault(hex: String, fallback: Color = Color.White): Color {
        return try {
            Color(android.graphics.Color.parseColor(hex))
        } catch (_: Exception) {
            fallback
        }
    }
}
