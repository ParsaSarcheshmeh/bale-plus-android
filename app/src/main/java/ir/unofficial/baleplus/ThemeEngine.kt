package ir.unofficial.baleplus

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class PlusPalette(
    val id: String,
    val labelFa: String,
    val isLight: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceGlass: Color,
    val border: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentGlow: Color,
    val bubbleOutTop: Color,
    val bubbleOutBottom: Color,
    val bubbleIn: Color,
    val bubbleOutText: Color,
    val danger: Color,
    val success: Color,
    val warning: Color,
)

val ACCENT_SWATCHES = listOf(
    "#00A884" to "زمرد بله",
    "#0EA5E9" to "آسمانی",
    "#4F6EF7" to "کبالت روبیکا",
    "#EA6A2A" to "کهربایی ایتا",
    "#8B5CF6" to "یاسی",
    "#E11D48" to "یاقوتی",
    "#D97706" to "طلایی",
    "#10B981" to "نعنایی",
)

object ThemeEngine {
    val skins: List<PlusPalette> = listOf(
        PlusPalette(
            id = "bale_pine_dark",
            labelFa = "سبز شبانه بله",
            isLight = false,
            bg = Color(0xFF0E1413),
            surface = Color(0xFF151D1C),
            surfaceElevated = Color(0xFF1C2725),
            surfaceGlass = Color(0xF2151D1C),
            border = Color(0xFF23312E),
            textPrimary = Color(0xFFF3F6F5),
            textMuted = Color(0xFF93A6A1),
            accent = Color(0xFF00A884),
            accentSoft = Color(0xFF11352E),
            accentGlow = Color(0xFF2DD4BF),
            bubbleOutTop = Color(0xFF0B6E5B),
            bubbleOutBottom = Color(0xFF095B4B),
            bubbleIn = Color(0xFF192220),
            bubbleOutText = Color(0xFFF6FFFC),
            danger = Color(0xFFF43F5E),
            success = Color(0xFF10B981),
            warning = Color(0xFFF59E0B),
        ),
        PlusPalette(
            id = "bale_ivory_light",
            labelFa = "عاجی روشن",
            isLight = true,
            bg = Color(0xFFF6F7F6),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFEEF2F0),
            surfaceGlass = Color(0xFAFFFFFF),
            border = Color(0xFFE0E6E3),
            textPrimary = Color(0xFF121C1A),
            textMuted = Color(0xFF5D706B),
            accent = Color(0xFF008F6F),
            accentSoft = Color(0xFFE1F5EF),
            accentGlow = Color(0xFF00A884),
            bubbleOutTop = Color(0xFF008F6F),
            bubbleOutBottom = Color(0xFF007A5E),
            bubbleIn = Color(0xFFFFFFFF),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFDC2626),
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
        ),
        PlusPalette(
            id = "oled_pure",
            labelFa = "مشکی مطلق OLED",
            isLight = false,
            bg = Color(0xFF000000),
            surface = Color(0xFF0B0B0E),
            surfaceElevated = Color(0xFF15151A),
            surfaceGlass = Color(0xF50B0B0E),
            border = Color(0xFF1E1E26),
            textPrimary = Color(0xFFF8FAFC),
            textMuted = Color(0xFF8C919E),
            accent = Color(0xFF00A884),
            accentSoft = Color(0xFF0F2D27),
            accentGlow = Color(0xFF34D399),
            bubbleOutTop = Color(0xFF0F6B57),
            bubbleOutBottom = Color(0xFF0B5243),
            bubbleIn = Color(0xFF141418),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFFB7185),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
        ),
        PlusPalette(
            id = "warm_paper",
            labelFa = "کاغذ گرم مطالعه",
            isLight = true,
            bg = Color(0xFFF5F0E6),
            surface = Color(0xFFFFFCF7),
            surfaceElevated = Color(0xFFECE4D6),
            surfaceGlass = Color(0xFAFFFCF7),
            border = Color(0xFFDED4C3),
            textPrimary = Color(0xFF1F1A15),
            textMuted = Color(0xFF6B6053),
            accent = Color(0xFF0F766E),
            accentSoft = Color(0xFFE0F2EE),
            accentGlow = Color(0xFF0D9488),
            bubbleOutTop = Color(0xFF0F766E),
            bubbleOutBottom = Color(0xFF115E59),
            bubbleIn = Color(0xFFFFFFFF),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFDC2626),
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
        ),
        PlusPalette(
            id = "slate_nordic",
            labelFa = "نوردیک ملایم",
            isLight = false,
            bg = Color(0xFF11161D),
            surface = Color(0xFF18202A),
            surfaceElevated = Color(0xFF212B38),
            surfaceGlass = Color(0xF518202A),
            border = Color(0xFF2A3646),
            textPrimary = Color(0xFFF1F5F9),
            textMuted = Color(0xFF94A3B8),
            accent = Color(0xFF0EA5E9),
            accentSoft = Color(0xFF133348),
            accentGlow = Color(0xFF38BDF8),
            bubbleOutTop = Color(0xFF0284C7),
            bubbleOutBottom = Color(0xFF0369A1),
            bubbleIn = Color(0xFF1E2835),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFF43F5E),
            success = Color(0xFF10B981),
            warning = Color(0xFFF59E0B),
        ),
    )

    fun paletteFor(id: String, accentHex: String = ""): PlusPalette {
        val mapped = when (id) {
            "atelier", "liquid_glass" -> "bale_pine_dark"
            "noir_oled" -> "oled_pure"
            "editorial_paper" -> "warm_paper"
            "nordic_frost" -> "bale_ivory_light"
            else -> id
        }
        val base = skins.find { it.id == mapped } ?: skins.first()
        if (accentHex.isBlank()) return base
        val acc = parseHexColor(accentHex, base.accent)
        val soft = if (base.isLight) acc.copy(alpha = 0.13f) else acc.copy(alpha = 0.20f)
        val outTop = if (base.isLight) acc else Color(
            red = (acc.red * 0.62f).coerceIn(0.05f, 0.9f),
            green = (acc.green * 0.62f).coerceIn(0.05f, 0.9f),
            blue = (acc.blue * 0.62f).coerceIn(0.05f, 0.9f),
        )
        val outBottom = if (base.isLight) Color(
            red = (acc.red * 0.85f).coerceIn(0.05f, 0.9f),
            green = (acc.green * 0.85f).coerceIn(0.05f, 0.9f),
            blue = (acc.blue * 0.85f).coerceIn(0.05f, 0.9f),
        ) else Color(
            red = (acc.red * 0.48f).coerceIn(0.04f, 0.85f),
            green = (acc.green * 0.48f).coerceIn(0.04f, 0.85f),
            blue = (acc.blue * 0.48f).coerceIn(0.04f, 0.85f),
        )
        return base.copy(
            accent = acc,
            accentSoft = soft,
            accentGlow = acc,
            bubbleOutTop = outTop,
            bubbleOutBottom = outBottom,
        )
    }

    fun <T> fastSpring(fastMotion: Boolean) = spring<T>(
        dampingRatio = if (fastMotion) 0.84f else Spring.DampingRatioNoBouncy,
        stiffness = if (fastMotion) 620f else 380f,
    )

    fun parseHexColor(hex: String, fallback: Color = Color(0xFF00A884)): Color {
        return try {
            val cleaned = hex.removePrefix("#")
            val value = cleaned.toLong(16)
            if (cleaned.length == 6) Color(0xFF000000 or value) else Color(value)
        } catch (_: Throwable) {
            fallback
        }
    }
}

val APP_ICON_OPTIONS = listOf(
    "jewel" to "زمرد اصلی",
    "obsidian" to "مشکی مات",
    "gold" to "طلایی",
    "glass" to "آبی روشن",
    "aurora" to "شفق",
    "mono" to "تک‌رنگ",
)

val WALLPAPER_OPTIONS = listOf(
    "clean_solid" to "ساده و تمیز",
    "soft_gradient" to "گرادیانت نرم",
    "dot_grid" to "نقطه‌چین مینیمال",
    "persian_girih" to "گره‌چینی ظریف",
)

@Composable
fun BrandEmblem(
    iconStyle: String,
    palette: PlusPalette,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
) {
    val (bgStart, bgEnd, strokeColor) = when (iconStyle) {
        "obsidian" -> Triple(Color(0xFF181C20), Color(0xFF0D1013), Color(0xFF2DD4BF))
        "gold" -> Triple(Color(0xFFD97706), Color(0xFFB45309), Color(0xFFFFFBEB))
        "glass" -> Triple(Color(0xFF0284C7), Color(0xFF2563EB), Color(0xFFFFFFFF))
        "aurora" -> Triple(Color(0xFF059669), Color(0xFF0D9488), Color(0xFFECFDF5))
        "mono" -> Triple(Color(0xFF334155), Color(0xFF1E293B), Color(0xFFE2E8F0))
        else -> Triple(palette.accent, palette.bubbleOutTop, Color(0xFFFFFFFF))
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.28f

        drawRoundRect(
            brush = Brush.linearGradient(listOf(bgStart, bgEnd), Offset.Zero, Offset(w, h)),
            cornerRadius = CornerRadius(radius, radius),
            size = Size(w, h),
        )

        val path = Path().apply {
            moveTo(w * 0.50f, h * 0.22f)
            lineTo(w * 0.76f, h * 0.34f)
            lineTo(w * 0.72f, h * 0.64f)
            lineTo(w * 0.50f, h * 0.80f)
            lineTo(w * 0.28f, h * 0.64f)
            lineTo(w * 0.24f, h * 0.34f)
            close()
        }
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = w * 0.068f, cap = StrokeCap.Round),
        )
        drawLine(
            color = strokeColor,
            start = Offset(w * 0.40f, h * 0.50f),
            end = Offset(w * 0.48f, h * 0.58f),
            strokeWidth = w * 0.068f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = strokeColor,
            start = Offset(w * 0.48f, h * 0.58f),
            end = Offset(w * 0.62f, h * 0.42f),
            strokeWidth = w * 0.068f,
            cap = StrokeCap.Round,
        )
    }
}
