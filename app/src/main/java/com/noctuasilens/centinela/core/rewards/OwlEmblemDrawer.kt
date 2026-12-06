package com.noctuasilens.centinela.core.rewards

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Dibuja el emblema oficial de Centinela sobre un android.graphics.Canvas (para Wallpapers y
 * Tarjetas de Rango descargables), incluyendo de 1 a 5 plumas laterales según el rango.
 */
object OwlEmblemDrawer {

    fun accentColorForRank(@Suppress("UNUSED_PARAMETER") rank: UserRank): Int =
        Color.parseColor("#38BDF8")

    fun draw(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        size: Float,
        rank: UserRank,
        accentColor: Int = accentColorForRank(rank),
        drawAura: Boolean = true
    ) {
        val level = rank.levelNumber
        val left = centerX - size / 2f
        val top = centerY - size / 2f

        val strokeFine = size * 0.022f
        val strokeBase = size * 0.032f
        val strokeBold = size * 0.040f

        if (drawAura) {
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    centerX, centerY, size * 0.65f,
                    intArrayOf(
                        Color.argb(46, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(centerX, centerY, size * 0.65f, glowPaint)
        }

        val shieldFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1928")
            style = Paint.Style.FILL
        }
        val accentFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(45, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
            style = Paint.Style.FILL
        }
        val accentStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = if (level >= 4) strokeBold else strokeBase
            strokeJoin = Paint.Join.MITER
            strokeCap = Paint.Cap.ROUND
        }
        val accentFineStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = strokeFine
            strokeJoin = Paint.Join.MITER
            strokeCap = Paint.Cap.ROUND
        }
        val brightStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1F5F9")
            style = Paint.Style.STROKE
            strokeWidth = strokeBase * 0.85f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.MITER
        }
        val brightFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1F5F9")
            style = Paint.Style.FILL
        }

        // 0. Plumas laterales progresivas (1 por lado en Polluelo ... 5 por lado en Gran Búho)
        drawSideFeathers(
            canvas = canvas,
            left = left,
            top = top,
            size = size,
            count = level.coerceIn(1, 5),
            fillPaint = accentFill,
            strokePaint = accentFineStroke
        )

        // 1. Escudo anguloso principal
        val outerShield = Path().apply {
            moveTo(left + size * 0.50f, top + size * 0.10f)
            lineTo(left + size * 0.80f, top + size * 0.21f)
            lineTo(left + size * 0.79f, top + size * 0.50f)
            cubicTo(
                left + size * 0.78f, top + size * 0.69f,
                left + size * 0.65f, top + size * 0.83f,
                left + size * 0.50f, top + size * 0.91f
            )
            cubicTo(
                left + size * 0.35f, top + size * 0.83f,
                left + size * 0.22f, top + size * 0.69f,
                left + size * 0.21f, top + size * 0.50f
            )
            lineTo(left + size * 0.20f, top + size * 0.21f)
            close()
        }
        canvas.drawPath(outerShield, shieldFill)
        canvas.drawPath(outerShield, accentStroke)

        // Doble marco interior (Nivel 2+)
        if (level >= 2) {
            val innerShield = Path().apply {
                moveTo(left + size * 0.50f, top + size * 0.15f)
                lineTo(left + size * 0.75f, top + size * 0.245f)
                lineTo(left + size * 0.74f, top + size * 0.50f)
                cubicTo(
                    left + size * 0.73f, top + size * 0.66f,
                    left + size * 0.62f, top + size * 0.78f,
                    left + size * 0.50f, top + size * 0.85f
                )
                cubicTo(
                    left + size * 0.38f, top + size * 0.78f,
                    left + size * 0.27f, top + size * 0.66f,
                    left + size * 0.26f, top + size * 0.50f
                )
                lineTo(left + size * 0.25f, top + size * 0.245f)
                close()
            }
            canvas.drawPath(innerShield, accentFineStroke)
        }

        // 2. Ojos y pico
        val eyeY = top + size * 0.42f
        val leftEyeX = left + size * 0.40f
        val rightEyeX = left + size * 0.60f
        canvas.drawCircle(leftEyeX, eyeY, size * 0.078f, brightStroke)
        canvas.drawCircle(rightEyeX, eyeY, size * 0.078f, brightStroke)
        canvas.drawCircle(leftEyeX, eyeY, size * 0.045f, accentFineStroke)
        canvas.drawCircle(rightEyeX, eyeY, size * 0.045f, accentFineStroke)
        canvas.drawCircle(leftEyeX, eyeY, size * 0.022f, brightFill)
        canvas.drawCircle(rightEyeX, eyeY, size * 0.022f, brightFill)

        val beak = Path().apply {
            moveTo(left + size * 0.50f, top + size * 0.45f)
            lineTo(left + size * 0.46f, top + size * 0.51f)
            lineTo(left + size * 0.50f, top + size * 0.58f)
            lineTo(left + size * 0.54f, top + size * 0.51f)
            close()
        }
        canvas.drawPath(beak, brightFill)

        // 3. Penachos imponentes (Nivel 2+)
        if (level >= 2) {
            val brows = Path().apply {
                moveTo(left + size * 0.22f, top + size * 0.23f)
                lineTo(left + size * 0.47f, top + size * 0.38f)
                lineTo(left + size * 0.50f, top + size * 0.35f)
                lineTo(left + size * 0.53f, top + size * 0.38f)
                lineTo(left + size * 0.78f, top + size * 0.23f)
            }
            canvas.drawPath(brows, brightStroke)
        }

        // 4. Alas cruzadas interiores (Nivel 3+)
        if (level >= 3) {
            val leftWing = Path().apply {
                moveTo(left + size * 0.23f, top + size * 0.47f)
                quadTo(left + size * 0.30f, top + size * 0.65f, left + size * 0.49f, top + size * 0.79f)
                quadTo(left + size * 0.40f, top + size * 0.63f, left + size * 0.33f, top + size * 0.53f)
                close()
            }
            val rightWing = Path().apply {
                moveTo(left + size * 0.77f, top + size * 0.47f)
                quadTo(left + size * 0.70f, top + size * 0.65f, left + size * 0.51f, top + size * 0.79f)
                quadTo(left + size * 0.60f, top + size * 0.63f, left + size * 0.67f, top + size * 0.53f)
                close()
            }
            canvas.drawPath(leftWing, accentFill)
            canvas.drawPath(rightWing, accentFill)
            canvas.drawPath(leftWing, brightStroke)
            canvas.drawPath(rightWing, brightStroke)
        }

        // 5. Nervaduras de plumas interiores (Nivel 4+)
        if (level >= 4) {
            val ribs = Path().apply {
                moveTo(left + size * 0.28f, top + size * 0.57f)
                lineTo(left + size * 0.39f, top + size * 0.63f)
                moveTo(left + size * 0.31f, top + size * 0.64f)
                lineTo(left + size * 0.43f, top + size * 0.70f)
                moveTo(left + size * 0.72f, top + size * 0.57f)
                lineTo(left + size * 0.61f, top + size * 0.63f)
                moveTo(left + size * 0.69f, top + size * 0.64f)
                lineTo(left + size * 0.57f, top + size * 0.70f)
            }
            canvas.drawPath(ribs, accentFineStroke)
        }

        // 6. Corona de sabiduría (Nivel 5)
        if (level >= 5) {
            val crown = Path().apply {
                moveTo(left + size * 0.39f, top + size * 0.16f)
                lineTo(left + size * 0.44f, top + size * 0.085f)
                lineTo(left + size * 0.50f, top + size * 0.13f)
                lineTo(left + size * 0.56f, top + size * 0.085f)
                lineTo(left + size * 0.61f, top + size * 0.16f)
            }
            canvas.drawPath(crown, accentStroke)
        }
    }

    private fun drawSideFeathers(
        canvas: Canvas,
        left: Float,
        top: Float,
        size: Float,
        count: Int,
        fillPaint: Paint,
        strokePaint: Paint
    ) {
        val startY = 0.32f
        val stepY = 0.095f

        for (i in 0 until count) {
            val baseY = top + size * (startY + i * stepY)
            val tipY = baseY - size * 0.055f
            val lengthFactor = 0.145f - (i * 0.008f)

            // Pluma izquierda
            val leftAttachX = left + size * (0.205f + i * 0.008f)
            val leftTipX = leftAttachX - size * lengthFactor
            val leftFeather = Path().apply {
                moveTo(leftAttachX, baseY)
                quadTo(leftTipX + size * 0.04f, baseY - size * 0.04f, leftTipX, tipY)
                quadTo(leftTipX + size * 0.03f, baseY + size * 0.035f, leftAttachX + size * 0.01f, baseY + size * 0.045f)
                close()
            }
            canvas.drawPath(leftFeather, fillPaint)
            canvas.drawPath(leftFeather, strokePaint)

            // Pluma derecha (simétrica)
            val rightAttachX = left + size * (0.795f - i * 0.008f)
            val rightTipX = rightAttachX + size * lengthFactor
            val rightFeather = Path().apply {
                moveTo(rightAttachX, baseY)
                quadTo(rightTipX - size * 0.04f, baseY - size * 0.04f, rightTipX, tipY)
                quadTo(rightTipX - size * 0.03f, baseY + size * 0.035f, rightAttachX - size * 0.01f, baseY + size * 0.045f)
                close()
            }
            canvas.drawPath(rightFeather, fillPaint)
            canvas.drawPath(rightFeather, strokePaint)
        }
    }
}
