package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.IndustrialYellow
import com.example.ui.theme.IndustrialYellowDeep
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom industrial gear + hydro droplet PumpYar brand emblem drawn via Canvas.
 */
@Composable
fun PumpYarLogoIcon(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val outerR = w * 0.44f
        val innerR = w * 0.34f

        // Industrial yellow gear ring
        val teethCount = 12
        for (i in 0 until teethCount) {
            val angleDeg = i * (360f / teethCount)
            rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
                val toothPath = Path().apply {
                    moveTo(cx - w * 0.055f, cy - innerR)
                    lineTo(cx - w * 0.042f, cy - outerR)
                    lineTo(cx + w * 0.042f, cy - outerR)
                    lineTo(cx + w * 0.055f, cy - innerR)
                    close()
                }
                drawPath(
                    path = toothPath,
                    brush = Brush.verticalGradient(listOf(IndustrialYellow, IndustrialYellowDeep)),
                )
            }
        }

        drawCircle(
            brush = Brush.linearGradient(listOf(IndustrialYellow, IndustrialYellowDeep)),
            radius = innerR,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.075f),
        )

        // Inner dark navy core for high contrast
        drawCircle(
            color = Color(0xFF041428),
            radius = innerR * 0.86f,
            center = Offset(cx, cy),
        )

        // Luminous electric blue & cyan water droplet
        val dropTopY = cy - innerR * 0.60f
        val dropBotY = cy + innerR * 0.56f
        val dropW = innerR * 0.54f
        val dropPath = Path().apply {
            moveTo(cx, dropTopY)
            cubicTo(
                cx + dropW * 1.15f,
                cy - innerR * 0.05f,
                cx + dropW,
                dropBotY,
                cx,
                dropBotY,
            )
            cubicTo(
                cx - dropW,
                dropBotY,
                cx - dropW * 1.15f,
                cy - innerR * 0.05f,
                cx,
                dropTopY,
            )
            close()
        }
        drawPath(
            path = dropPath,
            brush = Brush.verticalGradient(listOf(HydroCyan, ElectricBlue)),
        )

        // Crisp droplet highlight arc
        val glintPath = Path().apply {
            moveTo(cx - dropW * 0.30f, cy + innerR * 0.14f)
            quadraticTo(cx - dropW * 0.25f, cy + innerR * 0.34f, cx - dropW * 0.05f, cy + innerR * 0.38f)
        }
        drawPath(
            path = glintPath,
            color = Color.White.copy(alpha = 0.82f),
            style = Stroke(width = w * 0.04f, cap = StrokeCap.Round),
        )
    }
}

/**
 * Full horizontal PumpYar wordmark matching the reference header style:
 * yellow gear-droplet logo + «پمپ» (white) + «یار» (industrial yellow) + "PumpYar" subtitle.
 */
@Composable
fun PumpYarWordmark(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "پمپ",
                    style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = "یار",
                    style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = IndustrialYellow,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(if (compact) 12.dp else 18.dp)
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.55f)),
                )
                Text(
                    text = "PumpYar",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = if (compact) 10.sp else 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                )
                Box(
                    modifier = Modifier
                        .width(if (compact) 12.dp else 18.dp)
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.55f)),
                )
            }
        }
        Spacer(Modifier.width(if (compact) 6.dp else 10.dp))
        PumpYarLogoIcon(size = if (compact) 36.dp else 48.dp)
    }
}

/**
 * Curved yellow industrial swoosh accent placed along the bottom edge of the hero banner.
 */
@Composable
fun HeroGoldenSwoosh(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val swoosh = Path().apply {
            moveTo(0f, h * 0.15f)
            quadraticTo(w * 0.35f, h * 0.95f, w * 0.85f, h * 0.85f)
            lineTo(w * 0.72f, h)
            quadraticTo(w * 0.25f, h, 0f, h * 0.78f)
            close()
        }
        drawPath(
            path = swoosh,
            brush = Brush.horizontalGradient(
                colors = listOf(IndustrialYellow, IndustrialYellowDeep.copy(alpha = 0.7f), Color.Transparent),
            ),
        )
        val blueRim = Path().apply {
            moveTo(0f, h * 0.78f)
            quadraticTo(w * 0.48f, h * 1.15f, w, h * 0.1f)
        }
        drawPath(
            path = blueRim,
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, ElectricBlueBright, HydroCyan, Color.Transparent),
            ),
            style = Stroke(width = 4f, cap = StrokeCap.Round),
        )
    }
}
