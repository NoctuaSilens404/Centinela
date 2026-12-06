package com.noctuasilens.centinela.ui.ranks.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

/**
 * Emblema geométrico de Centinela que evoluciona en presencia, detalle y autoridad
 * desde Polluelo (Nivel 1) hasta Gran Búho (Nivel 5).
 */
@Composable
fun RankEmblem(
    rank: UserRank,
    isActive: Boolean,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    // El escudo activo mantiene fondo marino profundo en ambos temas para preservar
    // los trazos luminosos del búho; los rangos inactivos se adaptan al tema claro/oscuro.
    val primaryStroke = if (isActive) Color(0xFF38BDF8) else colors.textMuted
    val brightStroke = when {
        isActive -> Color(0xFFF1F5F9)
        colors.isDark -> colors.textMuted.copy(alpha = 0.78f)
        else -> colors.textSecondary
    }
    val midStroke = when {
        isActive -> Color(0xFF94A3B8)
        else -> colors.textMuted.copy(alpha = 0.55f)
    }
    val deepFill = if (isActive) Color(0xFF0B1928) else colors.surfaceElevated

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val level = rank.levelNumber

        val strokeFine = w * 0.022f
        val strokeBase = w * 0.034f
        val strokeBold = w * 0.044f

        // Aura sutil de fondo para rangos activos (más marcada en niveles altos)
        if (isActive) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryStroke.copy(alpha = if (level >= 4) 0.22f else 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.50f
                ),
                radius = w * 0.50f,
                center = Offset(w * 0.5f, h * 0.5f)
            )
        }

        // 1. Escudo anguloso principal (inspirado en el emblema oficial de Centinela)
        val outerShield = Path().apply {
            moveTo(w * 0.50f, h * 0.09f)
            lineTo(w * 0.85f, h * 0.20f)
            lineTo(w * 0.84f, h * 0.50f)
            cubicTo(
                w * 0.83f, h * 0.70f,
                w * 0.68f, h * 0.84f,
                w * 0.50f, h * 0.92f
            )
            cubicTo(
                w * 0.32f, h * 0.84f,
                w * 0.17f, h * 0.70f,
                w * 0.16f, h * 0.50f
            )
            lineTo(w * 0.15f, h * 0.20f)
            close()
        }

        drawPath(path = outerShield, color = deepFill)
        drawPath(
            path = outerShield,
            color = primaryStroke,
            style = Stroke(
                width = if (level >= 4) strokeBold else strokeBase,
                join = StrokeJoin.Miter
            )
        )

        // Doble marco interior del escudo (desde Nivel 2+)
        if (level >= 2) {
            val innerShield = Path().apply {
                moveTo(w * 0.50f, h * 0.14f)
                lineTo(w * 0.79f, h * 0.235f)
                lineTo(w * 0.78f, h * 0.50f)
                cubicTo(
                    w * 0.77f, h * 0.67f,
                    w * 0.65f, h * 0.79f,
                    w * 0.50f, h * 0.86f
                )
                cubicTo(
                    w * 0.35f, h * 0.79f,
                    w * 0.23f, h * 0.67f,
                    w * 0.22f, h * 0.50f
                )
                lineTo(w * 0.21f, h * 0.235f)
                close()
            }
            drawPath(
                path = innerShield,
                color = if (level >= 4) primaryStroke.copy(alpha = 0.75f) else midStroke,
                style = Stroke(width = strokeFine, join = StrokeJoin.Miter)
            )
        }

        // 2. Silueta de cabeza y discos faciales del búho
        val headArc = Path().apply {
            moveTo(w * 0.29f, h * 0.36f)
            quadraticBezierTo(w * 0.50f, h * 0.23f, w * 0.71f, h * 0.36f)
        }
        drawPath(
            path = headArc,
            color = brightStroke,
            style = Stroke(width = strokeFine, cap = StrokeCap.Round)
        )

        // Discos faciales / anillos oculares penetrantes
        val eyeY = h * 0.415f
        val leftEye = Offset(w * 0.385f, eyeY)
        val rightEye = Offset(w * 0.615f, eyeY)
        val outerEyeR = w * 0.088f
        val innerEyeR = w * 0.052f

        // Aro exterior blanco/plata y aro interior cian
        drawCircle(
            color = brightStroke,
            radius = outerEyeR,
            center = leftEye,
            style = Stroke(width = strokeBase * 0.85f)
        )
        drawCircle(
            color = brightStroke,
            radius = outerEyeR,
            center = rightEye,
            style = Stroke(width = strokeBase * 0.85f)
        )

        drawCircle(
            color = primaryStroke,
            radius = innerEyeR,
            center = leftEye,
            style = Stroke(width = strokeFine * 1.1f)
        )
        drawCircle(
            color = primaryStroke,
            radius = innerEyeR,
            center = rightEye,
            style = Stroke(width = strokeFine * 1.1f)
        )

        // Pupila fija y penetrante
        drawCircle(color = brightStroke, radius = w * 0.024f, center = leftEye)
        drawCircle(color = brightStroke, radius = w * 0.024f, center = rightEye)

        // Pico afilado en diamante
        val beak = Path().apply {
            moveTo(w * 0.50f, h * 0.44f)
            lineTo(w * 0.455f, h * 0.505f)
            lineTo(w * 0.50f, h * 0.585f)
            lineTo(w * 0.545f, h * 0.505f)
            close()
        }
        drawPath(path = beak, color = brightStroke)

        // 3. Cejas / penachos imponentes (Nivel 2+: proyectan autoridad)
        if (level >= 2) {
            val browExtension = if (level >= 4) 0.14f else 0.19f
            val brows = Path().apply {
                // Izquierda
                moveTo(w * browExtension, h * 0.21f)
                lineTo(w * 0.34f, h * 0.31f)
                lineTo(w * 0.47f, h * 0.38f)
                lineTo(w * 0.50f, h * 0.35f)
                lineTo(w * 0.53f, h * 0.38f)
                lineTo(w * 0.66f, h * 0.31f)
                lineTo(w * (1f - browExtension), h * 0.21f)
            }
            drawPath(
                path = brows,
                color = brightStroke,
                style = Stroke(width = strokeBase, cap = StrokeCap.Square, join = StrokeJoin.Miter)
            )
            // Línea interna cian en los penachos para mayor fuerza visual
            val innerBrows = Path().apply {
                moveTo(w * (browExtension + 0.03f), h * 0.235f)
                lineTo(w * 0.45f, h * 0.365f)
                moveTo(w * (1f - browExtension - 0.03f), h * 0.235f)
                lineTo(w * 0.55f, h * 0.365f)
            }
            drawPath(
                path = innerBrows,
                color = primaryStroke,
                style = Stroke(width = strokeFine, cap = StrokeCap.Round)
            )
        }

        // 4. Alas envolventes y plumas principales (Nivel 3+: Vigilante)
        if (level >= 3) {
            // Ala izquierda cruzada hacia el centro inferior
            val leftWing = Path().apply {
                moveTo(w * 0.18f, h * 0.46f)
                quadraticBezierTo(w * 0.26f, h * 0.66f, w * 0.49f, h * 0.80f)
                quadraticBezierTo(w * 0.39f, h * 0.64f, w * 0.30f, h * 0.52f)
                close()
            }
            // Ala derecha superpuesta
            val rightWing = Path().apply {
                moveTo(w * 0.82f, h * 0.46f)
                quadraticBezierTo(w * 0.74f, h * 0.66f, w * 0.51f, h * 0.80f)
                quadraticBezierTo(w * 0.61f, h * 0.64f, w * 0.70f, h * 0.52f)
                close()
            }
            drawPath(
                path = leftWing,
                color = primaryStroke.copy(alpha = 0.16f)
            )
            drawPath(
                path = rightWing,
                color = primaryStroke.copy(alpha = 0.16f)
            )
            drawPath(
                path = leftWing,
                color = brightStroke,
                style = Stroke(width = strokeFine * 1.15f, join = StrokeJoin.Miter)
            )
            drawPath(
                path = rightWing,
                color = brightStroke,
                style = Stroke(width = strokeFine * 1.15f, join = StrokeJoin.Miter)
            )
        }

        // 5. Plumaje secundario en capas y refuerzo lateral (Nivel 4+: Centinela)
        if (level >= 4) {
            val featherRibs = Path().apply {
                // Nervaduras de plumas izquierda
                moveTo(w * 0.24f, h * 0.56f)
                lineTo(w * 0.37f, h * 0.63f)
                moveTo(w * 0.27f, h * 0.63f)
                lineTo(w * 0.41f, h * 0.70f)
                moveTo(w * 0.32f, h * 0.70f)
                lineTo(w * 0.45f, h * 0.76f)
                // Nervaduras de plumas derecha
                moveTo(w * 0.76f, h * 0.56f)
                lineTo(w * 0.63f, h * 0.63f)
                moveTo(w * 0.73f, h * 0.63f)
                lineTo(w * 0.59f, h * 0.70f)
                moveTo(w * 0.68f, h * 0.70f)
                lineTo(w * 0.55f, h * 0.76f)
            }
            drawPath(
                path = featherRibs,
                color = primaryStroke,
                style = Stroke(width = strokeFine, cap = StrokeCap.Round)
            )

            // Remaches/hombros angulosos del escudo
            val shoulderLeft = Path().apply {
                moveTo(w * 0.12f, h * 0.27f)
                lineTo(w * 0.16f, h * 0.35f)
                lineTo(w * 0.16f, h * 0.45f)
            }
            val shoulderRight = Path().apply {
                moveTo(w * 0.88f, h * 0.27f)
                lineTo(w * 0.84f, h * 0.35f)
                lineTo(w * 0.84f, h * 0.45f)
            }
            drawPath(
                path = shoulderLeft,
                color = primaryStroke,
                style = Stroke(width = strokeFine * 1.1f, cap = StrokeCap.Round)
            )
            drawPath(
                path = shoulderRight,
                color = primaryStroke,
                style = Stroke(width = strokeFine * 1.1f, cap = StrokeCap.Round)
            )
        }

        // 6. Corona de sabiduría y vértice supremo (Nivel 5: Gran Búho)
        if (level >= 5) {
            val crown = Path().apply {
                moveTo(w * 0.38f, h * 0.16f)
                lineTo(w * 0.44f, h * 0.08f)
                lineTo(w * 0.50f, h * 0.13f)
                lineTo(w * 0.56f, h * 0.08f)
                lineTo(w * 0.62f, h * 0.16f)
            }
            drawPath(
                path = crown,
                color = primaryStroke,
                style = Stroke(width = strokeBase * 0.9f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
            )
            // Eje central de pluma en el pecho
            drawLine(
                color = primaryStroke,
                start = Offset(w * 0.50f, h * 0.60f),
                end = Offset(w * 0.50f, h * 0.84f),
                strokeWidth = strokeFine * 1.1f,
                cap = StrokeCap.Round
            )
        }
    }
}
