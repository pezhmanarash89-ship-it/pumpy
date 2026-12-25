package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CopperTertiary
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.SuccessTeal
import com.example.ui.theme.WarningAmber
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Interactive animated centrifugal pump impeller cutaway drawn via Canvas.
 * Rotation speed responds to rpmRatio (0.4f..1.4f).
 */
@Composable
fun AnimatedImpellerCanvas(
    rpmRatio: Float,
    modifier: Modifier = Modifier,
) {
    val safeDuration = (1800f / rpmRatio.coerceIn(0.35f, 1.5f)).toInt().coerceIn(550, 4500)
    val transition = rememberInfiniteTransition(label = "impeller_spin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = safeDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "impeller_angle",
    )

    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onSurface = MaterialTheme.colorScheme.onSurface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val accent = MaterialTheme.colorScheme.tertiary

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val minDim = min(w, h)
        val cx = w * 0.45f
        val cy = h * 0.54f
        val casingRadius = minDim * 0.36f
        val impellerRadius = casingRadius * 0.72f

        // Discharge pipe upward
        val pipeWidth = casingRadius * 0.46f
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(primary.copy(alpha = 0.25f), primary.copy(alpha = 0.55f)),
            ),
            topLeft = Offset(cx + casingRadius * 0.32f, cy - casingRadius * 1.25f),
            size = Size(pipeWidth, casingRadius * 1.05f),
        )
        drawRect(
            color = primary,
            topLeft = Offset(cx + casingRadius * 0.32f, cy - casingRadius * 1.25f),
            size = Size(pipeWidth, casingRadius * 1.05f),
            style = Stroke(width = 4f),
        )

        // Volute casing outer circle
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryContainer.copy(alpha = 0.55f), primary.copy(alpha = 0.22f)),
                center = Offset(cx, cy),
                radius = casingRadius * 1.1f,
            ),
            radius = casingRadius,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = primary,
            radius = casingRadius,
            center = Offset(cx, cy),
            style = Stroke(width = 6f),
        )

        // Animated discharge flow particles moving upward
        val particleCount = 5
        for (i in 0 until particleCount) {
            val phase = ((angle / 360f) + i.toFloat() / particleCount) % 1f
            val py = (cy - casingRadius * 0.22f) - phase * (casingRadius * 0.98f)
            val px = cx + casingRadius * 0.32f + pipeWidth * (0.28f + 0.44f * (i % 2))
            drawCircle(
                color = primary.copy(alpha = 0.9f * (1f - phase * 0.4f)),
                radius = minDim * 0.022f,
                center = Offset(px, py),
            )
        }

        // Swirling fluid ring inside volute
        val swirlCount = 12
        for (i in 0 until swirlCount) {
            val rad = Math.toRadians((angle + i * (360f / swirlCount)).toDouble())
            val r = impellerRadius * 1.16f
            val px = cx + (r * cos(rad)).toFloat()
            val py = cy + (r * sin(rad)).toFloat()
            drawCircle(
                color = primary.copy(alpha = 0.55f),
                radius = minDim * 0.017f,
                center = Offset(px, py),
            )
        }

        // Rotating impeller hub + 6 curved backward-swept blades
        rotate(degrees = angle, pivot = Offset(cx, cy)) {
            val bladeCount = 6
            for (i in 0 until bladeCount) {
                rotate(degrees = i * (360f / bladeCount), pivot = Offset(cx, cy)) {
                    val bladePath = Path().apply {
                        moveTo(cx, cy - impellerRadius * 0.26f)
                        quadraticTo(
                            cx + impellerRadius * 0.42f,
                            cy - impellerRadius * 0.48f,
                            cx + impellerRadius * 0.12f,
                            cy - impellerRadius * 0.96f,
                        )
                    }
                    drawPath(
                        path = bladePath,
                        color = accent,
                        style = Stroke(width = minDim * 0.048f, cap = StrokeCap.Round),
                    )
                }
            }
            drawCircle(
                color = onSurface.copy(alpha = 0.85f),
                radius = impellerRadius * 0.28f,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = surfaceVariant,
                radius = impellerRadius * 0.13f,
                center = Offset(cx, cy),
            )
        }

        // Suction eye indicator arrow from left
        val suctionY = cy
        val startX = cx - casingRadius * 1.55f
        val endX = cx - casingRadius * 0.5f
        if (startX > 8f) {
            drawLine(
                color = primary,
                start = Offset(startX, suctionY),
                end = Offset(endX, suctionY),
                strokeWidth = 6f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), phase = -angle * 0.6f),
            )
        }
    }
}

/**
 * Interactive H-Q performance curve with Affinity Law scaling (rpmRatio)
 * and a draggable/slider operating point indicator.
 */
@Composable
fun PumpCurveCanvas(
    shutoffHead: Float,
    ratedFlow: Float,
    ratedHead: Float,
    rpmRatio: Float,
    operatingFlowFraction: Float,
    isPositiveDisplacement: Boolean = false,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(210.dp),
) {
    val curveColor = MaterialTheme.colorScheme.primary
    val baseCurveColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val pointColor = CopperTertiary
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val bepColor = SuccessTeal

    Canvas(modifier = modifier) {
        val padLeft = 36f
        val padRight = 24f
        val padTop = 24f
        val padBottom = 34f
        val plotW = (size.width - padLeft - padRight).coerceAtLeast(10f)
        val plotH = (size.height - padTop - padBottom).coerceAtLeast(10f)

        val maxFlowRef = ratedFlow * 1.75f
        val maxHeadRef = shutoffHead * 1.65f

        fun xOf(q: Float): Float = padLeft + (q / maxFlowRef).coerceIn(0f, 1f) * plotW
        fun yOf(h: Float): Float = padTop + plotH - (h / maxHeadRef).coerceIn(0f, 1f) * plotH

        // Grid lines
        for (i in 0..4) {
            val gy = padTop + plotH * (i / 4f)
            drawLine(gridColor, Offset(padLeft, gy), Offset(padLeft + plotW, gy), strokeWidth = 2f)
            val gx = padLeft + plotW * (i / 4f)
            drawLine(gridColor, Offset(gx, padTop), Offset(gx, padTop + plotH), strokeWidth = 2f)
        }

        // Axes
        drawLine(curveColor.copy(alpha = 0.6f), Offset(padLeft, padTop), Offset(padLeft, padTop + plotH), strokeWidth = 3f)
        drawLine(curveColor.copy(alpha = 0.6f), Offset(padLeft, padTop + plotH), Offset(padLeft + plotW, padTop + plotH), strokeWidth = 3f)

        fun headAt(flow: Float, speed: Float): Float {
            val qScaled = flow / speed
            val baseHead = if (isPositiveDisplacement) {
                (shutoffHead - (qScaled / ratedFlow) * 3.5f).coerceAtLeast(0f)
            } else {
                val coeff = (shutoffHead - ratedHead) / (ratedFlow * ratedFlow).coerceAtLeast(1f)
                (shutoffHead - coeff * qScaled * qScaled).coerceAtLeast(0f)
            }
            return baseHead * speed * speed
        }

        // Reference curve at 100% RPM (dashed)
        if (kotlin.math.abs(rpmRatio - 1f) > 0.02f) {
            val refPath = Path()
            val steps = 40
            for (i in 0..steps) {
                val q = (maxFlowRef * 0.85f) * (i.toFloat() / steps)
                val h = headAt(q, 1f)
                val px = xOf(q)
                val py = yOf(h)
                if (i == 0) refPath.moveTo(px, py) else refPath.lineTo(px, py)
            }
            drawPath(
                path = refPath,
                color = baseCurveColor,
                style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
            )
        }

        // Active H-Q curve scaled by Affinity Law
        val activePath = Path()
        val fillPath = Path()
        val steps = 48
        val maxActiveQ = (maxFlowRef * 0.92f).coerceAtMost(ratedFlow * 1.48f * rpmRatio)
        for (i in 0..steps) {
            val q = maxActiveQ * (i.toFloat() / steps)
            val h = headAt(q, rpmRatio)
            val px = xOf(q)
            val py = yOf(h)
            if (i == 0) {
                activePath.moveTo(px, py)
                fillPath.moveTo(px, padTop + plotH)
                fillPath.lineTo(px, py)
            } else {
                activePath.lineTo(px, py)
                fillPath.lineTo(px, py)
            }
        }
        fillPath.lineTo(xOf(maxActiveQ), padTop + plotH)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(curveColor.copy(alpha = 0.25f), Color.Transparent),
                startY = padTop,
                endY = padTop + plotH,
            ),
        )
        drawPath(
            path = activePath,
            color = curveColor,
            style = Stroke(width = 7f, cap = StrokeCap.Round),
        )

        // BEP marker
        val bepQ = ratedFlow * rpmRatio
        val bepH = headAt(bepQ, rpmRatio)
        drawCircle(
            color = bepColor.copy(alpha = 0.25f),
            radius = 18f,
            center = Offset(xOf(bepQ), yOf(bepH)),
        )
        drawCircle(
            color = bepColor,
            radius = 7f,
            center = Offset(xOf(bepQ), yOf(bepH)),
        )

        // Active operating point
        val opQ = (maxActiveQ * operatingFlowFraction.coerceIn(0.05f, 0.98f))
        val opH = headAt(opQ, rpmRatio)
        val opX = xOf(opQ)
        val opY = yOf(opH)
        drawLine(
            color = pointColor.copy(alpha = 0.6f),
            start = Offset(opX, opY),
            end = Offset(opX, padTop + plotH),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
        )
        drawLine(
            color = pointColor.copy(alpha = 0.6f),
            start = Offset(padLeft, opY),
            end = Offset(opX, opY),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
        )
        drawCircle(color = pointColor.copy(alpha = 0.28f), radius = 22f, center = Offset(opX, opY))
        drawCircle(color = pointColor, radius = 10f, center = Offset(opX, opY))
        drawCircle(color = Color.White, radius = 4f, center = Offset(opX, opY))
    }
}

/**
 * Radial safety gauge comparing NPSHa vs NPSHr.
 */
@Composable
fun NpshGaugeCanvas(
    npsha: Float,
    npshr: Float,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(148.dp),
) {
    val margin = npsha - npshr
    val statusColor = when {
        margin >= 1.0f -> SuccessTeal
        margin >= 0.0f -> WarningAmber
        else -> DangerCrimson
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val ratio = ((npsha / (npshr * 2.2f).coerceAtLeast(2f))).coerceIn(0f, 1f)

    Canvas(modifier = modifier) {
        val diameter = min(size.width * 0.62f, size.height * 1.42f)
        val topLeft = Offset((size.width - diameter) / 2f, size.height * 0.14f)
        val stroke = 26f

        drawArc(
            color = trackColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = topLeft,
            size = Size(diameter, diameter),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
            color = statusColor,
            startAngle = 180f,
            sweepAngle = 180f * ratio,
            useCenter = false,
            topLeft = topLeft,
            size = Size(diameter, diameter),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )

        // Marker for minimum safe threshold (NPSHr)
        val safeFraction = (npshr / (npshr * 2.2f).coerceAtLeast(2f)).coerceIn(0f, 1f)
        val rad = Math.toRadians((180f + 180f * safeFraction).toDouble())
        val cx = size.width / 2f
        val cy = topLeft.y + diameter / 2f
        val r = diameter / 2f
        val inner = Offset(cx + ((r - 22f) * cos(rad)).toFloat(), cy + ((r - 22f) * sin(rad)).toFloat())
        val outer = Offset(cx + ((r + 22f) * cos(rad)).toFloat(), cy + ((r + 22f) * sin(rad)).toFloat())
        drawLine(color = DangerCrimson, start = inner, end = outer, strokeWidth = 5f, cap = StrokeCap.Round)
    }
}
