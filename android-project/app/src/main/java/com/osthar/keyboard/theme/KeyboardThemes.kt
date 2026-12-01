package com.osthar.keyboard.theme

import android.graphics.Color
import android.graphics.Typeface
import com.osthar.keyboard.perf.KeyboardCache

data class ThemePalette(
    val id: String,
    val name: String,
    val backgroundColor: Int,
    val backgroundGradientEnd: Int,
    val keyBgColor: Int,
    val keyPressedColor: Int,
    val specialKeyBgColor: Int,
    val enterKeyBgColor: Int,
    val enterIconColor: Int,
    val keyTextColor: Int,
    val secondaryTextColor: Int,
    val suggestionBgColor: Int,
    val suggestionTextColor: Int,
    val toolbarBgColor: Int,
    val toolbarIconColor: Int,
    val keyShadowColor: Int,
    val keyBorderColor: Int,
    val cornerRadiusDp: Float,
    val keyElevationDp: Float,
    val typefaceName: String,
    val is3DBevel: Boolean = false,
    val hasNeonGlow: Boolean = false,
    val hasGradientBg: Boolean = false
) {
    fun getTypeface(): Typeface = KeyboardCache.getTypeface(typefaceName)
}

/**
 * Supports all 4 Layouts (White/Green, Black, Pink, Dark) and all 7 Themes
 * (Serif, BUTTONS, Medieval, GUMMY, Dark Mode, Neon, Gradient).
 */
object KeyboardThemes {

    val layouts = listOf(
        LayoutPreset("white_green", "White / Green", Color.parseColor("#ECEFF1"), Color.parseColor("#FFFFFF"), Color.parseColor("#16A34A"), Color.parseColor("#111827")),
        LayoutPreset("black", "Black", Color.parseColor("#000000"), Color.parseColor("#18181B"), Color.parseColor("#10B981"), Color.parseColor("#F9FAFB")),
        LayoutPreset("pink", "Pink", Color.parseColor("#FDF2F8"), Color.parseColor("#FFFFFF"), Color.parseColor("#DB2777"), Color.parseColor("#831843")),
        LayoutPreset("dark", "Dark", Color.parseColor("#111827"), Color.parseColor("#1F2937"), Color.parseColor("#22C55E"), Color.parseColor("#F3F4F6"))
    )

    data class LayoutPreset(
        val id: String,
        val title: String,
        val bgColor: Int,
        val keyColor: Int,
        val accentColor: Int,
        val textColor: Int
    )

    val themes = listOf(
        "serif",
        "buttons",
        "medieval",
        "gummy",
        "dark_mode",
        "neon",
        "gradient"
    )

    fun preload(layoutId: String, themeId: String) {
        resolve(layoutId, themeId)
    }

    fun resolve(layoutId: String, themeId: String): ThemePalette {
        val cacheKey = "${layoutId}_$themeId"
        KeyboardCache.getTheme(cacheKey)?.let { return it }

        val layout = layouts.firstOrNull { it.id == layoutId } ?: layouts.first()
        val isDarkLayout = layoutId == "black" || layoutId == "dark"

        val palette = when (themeId) {
            "serif" -> ThemePalette(
                id = "serif",
                name = "Serif",
                backgroundColor = layout.bgColor,
                backgroundGradientEnd = layout.bgColor,
                keyBgColor = layout.keyColor,
                keyPressedColor = if (isDarkLayout) Color.parseColor("#374151") else Color.parseColor("#D1D5DB"),
                specialKeyBgColor = if (isDarkLayout) Color.parseColor("#27272A") else Color.parseColor("#D7DCE0"),
                enterKeyBgColor = layout.accentColor,
                enterIconColor = Color.WHITE,
                keyTextColor = layout.textColor,
                secondaryTextColor = if (isDarkLayout) Color.parseColor("#9CA3AF") else Color.parseColor("#6B7280"),
                suggestionBgColor = layout.bgColor,
                suggestionTextColor = layout.textColor,
                toolbarBgColor = layout.bgColor,
                toolbarIconColor = layout.textColor,
                keyShadowColor = Color.parseColor("#26000000"),
                keyBorderColor = Color.TRANSPARENT,
                cornerRadiusDp = 8f,
                keyElevationDp = 1.5f,
                typefaceName = "serif"
            )

            "medieval" -> ThemePalette(
                id = "medieval",
                name = "Medieval",
                backgroundColor = Color.parseColor("#2B2118"),
                backgroundGradientEnd = Color.parseColor("#1E1610"),
                keyBgColor = Color.parseColor("#3E2F23"),
                keyPressedColor = Color.parseColor("#544030"),
                specialKeyBgColor = Color.parseColor("#231A13"),
                enterKeyBgColor = Color.parseColor("#B45309"),
                enterIconColor = Color.parseColor("#FEF3C7"),
                keyTextColor = Color.parseColor("#FDE68A"),
                secondaryTextColor = Color.parseColor("#D97706"),
                suggestionBgColor = Color.parseColor("#231A13"),
                suggestionTextColor = Color.parseColor("#FDE68A"),
                toolbarBgColor = Color.parseColor("#1E1610"),
                toolbarIconColor = Color.parseColor("#FBBF24"),
                keyShadowColor = Color.parseColor("#66000000"),
                keyBorderColor = Color.parseColor("#78350F"),
                cornerRadiusDp = 6f,
                keyElevationDp = 2f,
                typefaceName = "medieval"
            )

            "gummy" -> ThemePalette(
                id = "gummy",
                name = "GUMMY",
                backgroundColor = if (layoutId == "pink") Color.parseColor("#FCE7F3") else Color.parseColor("#E0F2FE"),
                backgroundGradientEnd = Color.parseColor("#F0FDF4"),
                keyBgColor = Color.WHITE,
                keyPressedColor = Color.parseColor("#BAE6FD"),
                specialKeyBgColor = if (layoutId == "pink") Color.parseColor("#FBCFE8") else Color.parseColor("#BAE6FD"),
                enterKeyBgColor = Color.parseColor("#10B981"),
                enterIconColor = Color.WHITE,
                keyTextColor = Color.parseColor("#0F172A"),
                secondaryTextColor = Color.parseColor("#64748B"),
                suggestionBgColor = Color.parseColor("#F8FAFC"),
                suggestionTextColor = Color.parseColor("#0F172A"),
                toolbarBgColor = Color.parseColor("#F8FAFC"),
                toolbarIconColor = Color.parseColor("#0284C7"),
                keyShadowColor = Color.parseColor("#330EA5E9"),
                keyBorderColor = Color.parseColor("#E2E8F0"),
                cornerRadiusDp = 14f,
                keyElevationDp = 3f,
                typefaceName = "bold"
            )

            "dark_mode" -> ThemePalette(
                id = "dark_mode",
                name = "Dark Mode",
                backgroundColor = Color.parseColor("#0F172A"),
                backgroundGradientEnd = Color.parseColor("#0F172A"),
                keyBgColor = Color.parseColor("#1E293B"),
                keyPressedColor = Color.parseColor("#334155"),
                specialKeyBgColor = Color.parseColor("#020617"),
                enterKeyBgColor = Color.parseColor("#16A34A"),
                enterIconColor = Color.WHITE,
                keyTextColor = Color.parseColor("#F8FAFC"),
                secondaryTextColor = Color.parseColor("#94A3B8"),
                suggestionBgColor = Color.parseColor("#0F172A"),
                suggestionTextColor = Color.parseColor("#E2E8F0"),
                toolbarBgColor = Color.parseColor("#0F172A"),
                toolbarIconColor = Color.parseColor("#CBD5E1"),
                keyShadowColor = Color.parseColor("#55000000"),
                keyBorderColor = Color.parseColor("#334155"),
                cornerRadiusDp = 8f,
                keyElevationDp = 1.5f,
                typefaceName = "sans"
            )

            "neon" -> ThemePalette(
                id = "neon",
                name = "Neon",
                backgroundColor = Color.parseColor("#09090B"),
                backgroundGradientEnd = Color.parseColor("#09090B"),
                keyBgColor = Color.parseColor("#18181B"),
                keyPressedColor = Color.parseColor("#064E3B"),
                specialKeyBgColor = Color.parseColor("#111827"),
                enterKeyBgColor = Color.parseColor("#00E676"),
                enterIconColor = Color.parseColor("#052E16"),
                keyTextColor = Color.parseColor("#34D399"),
                secondaryTextColor = Color.parseColor("#22D3EE"),
                suggestionBgColor = Color.parseColor("#09090B"),
                suggestionTextColor = Color.parseColor("#34D399"),
                toolbarBgColor = Color.parseColor("#09090B"),
                toolbarIconColor = Color.parseColor("#22D3EE"),
                keyShadowColor = Color.parseColor("#8010B981"),
                keyBorderColor = Color.parseColor("#10B981"),
                cornerRadiusDp = 8f,
                keyElevationDp = 0f,
                typefaceName = "mono",
                hasNeonGlow = true
            )

            "gradient" -> ThemePalette(
                id = "gradient",
                name = "Gradient",
                backgroundColor = Color.parseColor("#064E3B"),
                backgroundGradientEnd = Color.parseColor("#0F172A"),
                keyBgColor = Color.parseColor("#26FFFFFF"),
                keyPressedColor = Color.parseColor("#4DFFFFFF"),
                specialKeyBgColor = Color.parseColor("#1A000000"),
                enterKeyBgColor = Color.parseColor("#10B981"),
                enterIconColor = Color.WHITE,
                keyTextColor = Color.WHITE,
                secondaryTextColor = Color.parseColor("#A7F3D0"),
                suggestionBgColor = Color.parseColor("#064E3B"),
                suggestionTextColor = Color.WHITE,
                toolbarBgColor = Color.parseColor("#064E3B"),
                toolbarIconColor = Color.parseColor("#D1FAE5"),
                keyShadowColor = Color.TRANSPARENT,
                keyBorderColor = Color.parseColor("#33FFFFFF"),
                cornerRadiusDp = 10f,
                keyElevationDp = 0f,
                typefaceName = "sans",
                hasGradientBg = true
            )

            else -> ThemePalette( // "buttons" default (Desh-inspired crisp light grey + green enter)
                id = "buttons",
                name = "BUTTONS",
                backgroundColor = layout.bgColor,
                backgroundGradientEnd = layout.bgColor,
                keyBgColor = if (layoutId == "white_green") Color.parseColor("#F3F4F6") else layout.keyColor,
                keyPressedColor = if (isDarkLayout) Color.parseColor("#3F3F46") else Color.parseColor("#D1D5DB"),
                specialKeyBgColor = if (isDarkLayout) Color.parseColor("#27272A") else Color.parseColor("#DCE1E6"),
                enterKeyBgColor = layout.accentColor,
                enterIconColor = Color.WHITE,
                keyTextColor = layout.textColor,
                secondaryTextColor = if (isDarkLayout) Color.parseColor("#9CA3AF") else Color.parseColor("#6B7280"),
                suggestionBgColor = layout.bgColor,
                suggestionTextColor = layout.textColor,
                toolbarBgColor = layout.bgColor,
                toolbarIconColor = layout.textColor,
                keyShadowColor = Color.parseColor("#30000000"),
                keyBorderColor = Color.TRANSPARENT,
                cornerRadiusDp = 8f,
                keyElevationDp = 2.5f,
                typefaceName = "sans",
                is3DBevel = true
            )
        }

        KeyboardCache.putTheme(cacheKey, palette)
        return palette
    }
}
