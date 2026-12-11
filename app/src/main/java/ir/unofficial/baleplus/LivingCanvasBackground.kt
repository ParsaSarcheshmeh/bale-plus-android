package ir.unofficial.baleplus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LivingCanvasBackground(
    wallpaper: String,
    palette: PlusPalette,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(color = palette.bg)

        if (wallpaper == "clean_solid" || wallpaper == "liquid_minimal") {
            return@Canvas
        }

        if (wallpaper == "soft_gradient" || wallpaper == "caspian_aurora") {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = if (palette.isLight) 0.06f else 0.09f),
                        Color.Transparent,
                        palette.accent.copy(alpha = if (palette.isLight) 0.03f else 0.04f),
                    ),
                ),
            )
            return@Canvas
        }

        val ink = if (palette.isLight) {
            palette.textMuted.copy(alpha = 0.09f)
        } else {
            palette.textMuted.copy(alpha = 0.06f)
        }

        when (wallpaper) {
            "dot_grid" -> {
                val step = 42f
                var y = 24f
                while (y < h) {
                    var x = 24f
                    while (x < w) {
                        drawCircle(color = ink, radius = 1.6f, center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
            }
            else -> {
                // Subtle low-opacity geometric Girih pattern (never distracting)
                val step = (w / 4.5f).coerceAtLeast(140f)
                var y = -step * 0.4f
                var row = 0
                while (y < h + step) {
                    var x = if (row % 2 == 0) 0f else step * 0.5f
                    while (x < w + step) {
                        val r = step * 0.25f
                        val star = Path()
                        for (i in 0 until 8) {
                            val ang = (i * PI / 4.0).toFloat()
                            val px = x + cos(ang) * r
                            val py = y + sin(ang) * r
                            if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
                        }
                        star.close()
                        drawPath(star, color = ink, style = Stroke(width = 1.1f))
                        x += step
                    }
                    y += step * 0.86f
                    row++
                }
            }
        }
    }
}
