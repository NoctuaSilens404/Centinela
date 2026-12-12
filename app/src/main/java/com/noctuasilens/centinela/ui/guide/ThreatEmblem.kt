package com.noctuasilens.centinela.ui.guide

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

/**
 * Emblema vectorial minimalista propio para cada una de las 13 amenazas reales.
 * Usa exclusivamente APIs de Compose 1.6.x y se adapta a los 7 temas de Centinela.
 */
@Composable
fun ThreatEmblem(
    threatId: String,
    accentColor: Color,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val fgColor = colors.textPrimary
    val mutedColor = colors.textMuted
    val dangerColor = colors.securityRed

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.46f
        val s = r * 0.56f
        val strokeW = (r * 0.11f).coerceAtLeast(2.2f)
        val stroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val thinStroke = Stroke(width = (strokeW * 0.72f).coerceAtLeast(1.6f), cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Base circular badge
        drawCircle(
            color = accentColor.copy(alpha = 0.15f),
            radius = r,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.75f),
            radius = r,
            center = Offset(cx, cy),
            style = thinStroke
        )

        when (threatId) {
            "phishing" -> {
                // Fishhook + mini envelope
                drawLine(accentColor, Offset(cx - s * 0.1f, cy - s * 0.85f), Offset(cx - s * 0.1f, cy + s * 0.35f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawArc(
                    color = accentColor,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - s * 0.7f, cy - s * 0.05f),
                    size = Size(s * 0.6f, s * 0.85f),
                    style = stroke
                )
                drawRoundRect(
                    color = fgColor,
                    topLeft = Offset(cx + s * 0.08f, cy - s * 0.25f),
                    size = Size(s * 0.72f, s * 0.5f),
                    cornerRadius = CornerRadius(3f, 3f),
                    style = thinStroke
                )
                val envPath = Path().apply {
                    moveTo(cx + s * 0.08f, cy - s * 0.22f)
                    lineTo(cx + s * 0.44f, cy + s * 0.05f)
                    lineTo(cx + s * 0.8f, cy - s * 0.22f)
                }
                drawPath(envPath, color = fgColor, style = thinStroke)
            }

            "sim_swapping" -> {
                val simPath = Path().apply {
                    moveTo(cx - s * 0.62f, cy - s * 0.8f)
                    lineTo(cx + s * 0.22f, cy - s * 0.8f)
                    lineTo(cx + s * 0.62f, cy - s * 0.4f)
                    lineTo(cx + s * 0.62f, cy + s * 0.8f)
                    lineTo(cx - s * 0.62f, cy + s * 0.8f)
                    close()
                }
                drawPath(simPath, color = fgColor, style = thinStroke)
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(cx - s * 0.34f, cy - s * 0.12f),
                    size = Size(s * 0.68f, s * 0.6f),
                    cornerRadius = CornerRadius(3f, 3f),
                    style = thinStroke
                )
                drawLine(dangerColor, Offset(cx - s * 0.72f, cy + s * 0.72f), Offset(cx + s * 0.72f, cy - s * 0.72f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }

            "malware" -> {
                drawOval(
                    color = accentColor.copy(alpha = 0.28f),
                    topLeft = Offset(cx - s * 0.44f, cy - s * 0.25f),
                    size = Size(s * 0.88f, s * 1.02f)
                )
                drawOval(
                    color = accentColor,
                    topLeft = Offset(cx - s * 0.44f, cy - s * 0.25f),
                    size = Size(s * 0.88f, s * 1.02f),
                    style = stroke
                )
                drawArc(
                    color = fgColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - s * 0.3f, cy - s * 0.68f),
                    size = Size(s * 0.6f, s * 0.56f),
                    style = thinStroke
                )
                drawLine(fgColor, Offset(cx, cy - s * 0.25f), Offset(cx, cy + s * 0.75f), strokeWidth = strokeW * 0.75f)
                listOf(-0.02f, 0.28f, 0.55f).forEach { dy ->
                    drawLine(fgColor, Offset(cx - s * 0.44f, cy + s * dy), Offset(cx - s * 0.82f, cy + s * (dy - 0.12f)), strokeWidth = strokeW * 0.7f, cap = StrokeCap.Round)
                    drawLine(fgColor, Offset(cx + s * 0.44f, cy + s * dy), Offset(cx + s * 0.82f, cy + s * (dy - 0.12f)), strokeWidth = strokeW * 0.7f, cap = StrokeCap.Round)
                }
            }

            "ransomware" -> {
                drawArc(
                    color = fgColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - s * 0.4f, cy - s * 0.82f),
                    size = Size(s * 0.8f, s * 0.78f),
                    style = stroke
                )
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.25f),
                    topLeft = Offset(cx - s * 0.62f, cy - s * 0.12f),
                    size = Size(s * 1.24f, s * 0.92f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(cx - s * 0.62f, cy - s * 0.12f),
                    size = Size(s * 1.24f, s * 0.92f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = stroke
                )
                drawCircle(fgColor, radius = s * 0.14f, center = Offset(cx, cy + s * 0.24f))
                drawLine(fgColor, Offset(cx, cy + s * 0.32f), Offset(cx, cy + s * 0.56f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }

            "apnd" -> {
                // Grid of apps + warning triangle
                val boxSize = Size(s * 0.62f, s * 0.62f)
                drawRoundRect(mutedColor, Offset(cx - s * 0.72f, cy - s * 0.68f), boxSize, CornerRadius(4f, 4f), style = thinStroke)
                drawRoundRect(mutedColor, Offset(cx + s * 0.08f, cy - s * 0.68f), boxSize, CornerRadius(4f, 4f), style = thinStroke)
                drawRoundRect(mutedColor, Offset(cx - s * 0.72f, cy + s * 0.1f), boxSize, CornerRadius(4f, 4f), style = thinStroke)
                val tri = Path().apply {
                    moveTo(cx + s * 0.4f, cy + s * 0.05f)
                    lineTo(cx + s * 0.82f, cy + s * 0.78f)
                    lineTo(cx - s * 0.02f, cy + s * 0.78f)
                    close()
                }
                drawPath(tri, color = accentColor.copy(alpha = 0.3f))
                drawPath(tri, color = accentColor, style = stroke)
                drawLine(fgColor, Offset(cx + s * 0.4f, cy + s * 0.3f), Offset(cx + s * 0.4f, cy + s * 0.52f), strokeWidth = strokeW * 0.8f, cap = StrokeCap.Round)
                drawCircle(fgColor, radius = strokeW * 0.42f, center = Offset(cx + s * 0.4f, cy + s * 0.66f))
            }

            "adware" -> {
                drawRoundRect(mutedColor, Offset(cx - s * 0.78f, cy - s * 0.68f), Size(s * 1.15f, s * 0.9f), CornerRadius(5f, 5f), style = thinStroke)
                drawRoundRect(accentColor.copy(alpha = 0.22f), Offset(cx - s * 0.4f, cy - s * 0.28f), Size(s * 1.18f, s * 0.96f), CornerRadius(5f, 5f))
                drawRoundRect(accentColor, Offset(cx - s * 0.4f, cy - s * 0.28f), Size(s * 1.18f, s * 0.96f), CornerRadius(5f, 5f), style = stroke)
                drawLine(accentColor, Offset(cx - s * 0.4f, cy), Offset(cx + s * 0.78f, cy), strokeWidth = strokeW * 0.7f)
                drawLine(fgColor, Offset(cx + s * 0.19f, cy + s * 0.14f), Offset(cx + s * 0.19f, cy + s * 0.42f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawCircle(fgColor, radius = strokeW * 0.45f, center = Offset(cx + s * 0.19f, cy + s * 0.56f))
            }

            "monitorizacion" -> {
                val eyeTop = Path().apply {
                    moveTo(cx - s * 0.85f, cy)
                    quadraticBezierTo(cx, cy - s * 0.85f, cx + s * 0.85f, cy)
                    quadraticBezierTo(cx, cy + s * 0.85f, cx - s * 0.85f, cy)
                    close()
                }
                drawPath(eyeTop, color = fgColor, style = stroke)
                drawCircle(accentColor.copy(alpha = 0.3f), radius = s * 0.34f, center = Offset(cx, cy))
                drawCircle(accentColor, radius = s * 0.34f, center = Offset(cx, cy), style = stroke)
                drawCircle(fgColor, radius = s * 0.13f, center = Offset(cx, cy))
            }

            "ofuscacion" -> {
                val leftBr = Path().apply {
                    moveTo(cx - s * 0.4f, cy - s * 0.48f)
                    lineTo(cx - s * 0.8f, cy)
                    lineTo(cx - s * 0.4f, cy + s * 0.48f)
                }
                val rightBr = Path().apply {
                    moveTo(cx + s * 0.4f, cy - s * 0.48f)
                    lineTo(cx + s * 0.8f, cy)
                    lineTo(cx + s * 0.4f, cy + s * 0.48f)
                }
                drawPath(leftBr, color = accentColor, style = stroke)
                drawPath(rightBr, color = accentColor, style = stroke)
                drawArc(
                    color = fgColor,
                    startAngle = 190f,
                    sweepAngle = 220f,
                    useCenter = false,
                    topLeft = Offset(cx - s * 0.24f, cy - s * 0.46f),
                    size = Size(s * 0.48f, s * 0.46f),
                    style = stroke
                )
                drawLine(fgColor, Offset(cx, cy + s * 0.02f), Offset(cx, cy + s * 0.24f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawCircle(fgColor, radius = strokeW * 0.48f, center = Offset(cx, cy + s * 0.44f))
            }

            "fraude_bancario" -> {
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.2f),
                    topLeft = Offset(cx - s * 0.82f, cy - s * 0.52f),
                    size = Size(s * 1.64f, s * 1.06f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = fgColor,
                    topLeft = Offset(cx - s * 0.82f, cy - s * 0.52f),
                    size = Size(s * 1.64f, s * 1.06f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = stroke
                )
                drawRect(accentColor, Offset(cx - s * 0.82f, cy - s * 0.22f), Size(s * 1.64f, s * 0.24f))
                drawLine(fgColor, Offset(cx - s * 0.56f, cy + s * 0.26f), Offset(cx + s * 0.06f, cy + s * 0.26f), strokeWidth = strokeW * 0.8f, cap = StrokeCap.Round)
                drawCircle(dangerColor, radius = s * 0.16f, center = Offset(cx + s * 0.46f, cy + s * 0.26f), style = thinStroke)
            }

            "mineria" -> {
                drawRoundRect(accentColor.copy(alpha = 0.24f), Offset(cx - s * 0.48f, cy - s * 0.48f), Size(s * 0.96f, s * 0.96f), CornerRadius(5f, 5f))
                drawRoundRect(accentColor, Offset(cx - s * 0.48f, cy - s * 0.48f), Size(s * 0.96f, s * 0.96f), CornerRadius(5f, 5f), style = stroke)
                listOf(-0.26f, 0f, 0.26f).forEach { d ->
                    drawLine(fgColor, Offset(cx + s * d, cy - s * 0.48f), Offset(cx + s * d, cy - s * 0.78f), strokeWidth = strokeW * 0.7f, cap = StrokeCap.Round)
                    drawLine(fgColor, Offset(cx + s * d, cy + s * 0.48f), Offset(cx + s * d, cy + s * 0.78f), strokeWidth = strokeW * 0.7f, cap = StrokeCap.Round)
                    drawLine(fgColor, Offset(cx - s * 0.48f, cy + s * d), Offset(cx - s * 0.78f, cy + s * d), strokeWidth = strokeW * 0.7f, cap = StrokeCap.Round)
                    drawLine(fgColor, Offset(cx + s * 0.48f, cy + s * d), Offset(cx + s * 0.78f, cy + s * d), strokeWidth = strokeW * 0.7f, cap = StrokeCap.Round)
                }
                drawCircle(fgColor, radius = s * 0.22f, center = Offset(cx, cy), style = thinStroke)
            }

            "apps_ocultas" -> {
                val p = s * 0.58f
                val seg = s * 0.36f
                drawLine(accentColor, Offset(cx - p, cy - p), Offset(cx - p + seg, cy - p), strokeW, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx + p - seg, cy - p), Offset(cx + p, cy - p), strokeW, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx - p, cy + p), Offset(cx - p + seg, cy + p), strokeW, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx + p - seg, cy + p), Offset(cx + p, cy + p), strokeW, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx - p, cy - p), Offset(cx - p, cy - p + seg), strokeW, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx - p, cy + p - seg), Offset(cx - p, cy + p), strokeW, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx + p, cy - p), Offset(cx + p, cy - p + seg), strokeW, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx + p, cy + p - seg), Offset(cx + p, cy + p), strokeW, cap = StrokeCap.Round)
                drawLine(fgColor, Offset(cx - p * 0.85f, cy + p * 0.85f), Offset(cx + p * 0.85f, cy - p * 0.85f), strokeW, cap = StrokeCap.Round)
            }

            "apps_inseguras" -> {
                val shield = Path().apply {
                    moveTo(cx, cy - s * 0.82f)
                    lineTo(cx + s * 0.68f, cy - s * 0.5f)
                    lineTo(cx + s * 0.6f, cy + s * 0.22f)
                    lineTo(cx, cy + s * 0.82f)
                    lineTo(cx - s * 0.6f, cy + s * 0.22f)
                    lineTo(cx - s * 0.68f, cy - s * 0.5f)
                    close()
                }
                drawPath(shield, color = accentColor.copy(alpha = 0.22f))
                drawPath(shield, color = accentColor, style = stroke)
                val crack = Path().apply {
                    moveTo(cx + s * 0.08f, cy - s * 0.48f)
                    lineTo(cx - s * 0.14f, cy - s * 0.04f)
                    lineTo(cx + s * 0.14f, cy + s * 0.18f)
                    lineTo(cx - s * 0.08f, cy + s * 0.52f)
                }
                drawPath(crack, color = fgColor, style = stroke)
            }

            else -> { // copias_no_oficiales
                drawRoundRect(mutedColor, Offset(cx - s * 0.7f, cy - s * 0.7f), Size(s * 0.9f, s * 0.9f), CornerRadius(6f, 6f), style = thinStroke)
                drawRoundRect(accentColor.copy(alpha = 0.26f), Offset(cx - s * 0.2f, cy - s * 0.2f), Size(s * 0.9f, s * 0.9f), CornerRadius(6f, 6f))
                drawRoundRect(accentColor, Offset(cx - s * 0.2f, cy - s * 0.2f), Size(s * 0.9f, s * 0.9f), CornerRadius(6f, 6f), style = stroke)
                drawLine(fgColor, Offset(cx + s * 0.25f, cy + s * 0.02f), Offset(cx + s * 0.25f, cy + s * 0.32f), strokeW, cap = StrokeCap.Round)
                drawCircle(fgColor, radius = strokeW * 0.45f, center = Offset(cx + s * 0.25f, cy + s * 0.48f))
            }
        }
    }
}
