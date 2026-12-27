package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Immutable
private data class AmbientParticle(
    val baseX: Float,
    val baseY: Float,
    val radiusDp: Float,
    val alpha: Float,
    val driftX: Float,
    val driftY: Float,
    val phaseOffset: Float,
    val speedMultiplier: Float
)

/**
 * Battery-conscious, hardware-accelerated monochrome backdrop inspired by Apple & Nothing OS minimalism.
 * Uses pure black ground, ultra-subtle grayscale particle drift, hairline geometric rings,
 * and a breathing ambient light field. Zero color accents.
 */
@Composable
fun MonochromeBackdrop(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    showGeometry: Boolean = true,
    focusCenterYFraction: Float = 0.34f
) {
    val particles = remember {
        val count = 24
        List(count) { index ->
            // Deterministic golden-ratio-derived distribution for balanced negative space
            val seed = (index + 1) * 0.6180339887f
            val baseX = ((seed * 1.73f) % 1f)
            val baseY = (((index + 0.5f) / count) + ((seed * 0.31f) % 0.14f)).coerceIn(0.04f, 0.96f)
            val tier = index % 3
            AmbientParticle(
                baseX = baseX,
                baseY = baseY,
                radiusDp = when (tier) {
                    0 -> 1.15f
                    1 -> 1.65f
                    else -> 2.15f
                },
                alpha = when (tier) {
                    0 -> 0.10f
                    1 -> 0.18f
                    else -> 0.28f
                },
                driftX = 0.018f + (tier * 0.008f),
                driftY = 0.022f + ((index % 4) * 0.007f),
                phaseOffset = (seed * 2f * PI).toFloat(),
                speedMultiplier = if (index % 2 == 0) 1f else 2f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "monochrome_backdrop")

    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_drift"
    )

    val breath by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7_500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_breath"
    )

    val orbitDegrees by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 64_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "geometry_orbit"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@Canvas

        val clampedIntensity = intensity.coerceIn(0f, 1.5f)
        val centerX = width * 0.5f
        val centerY = height * focusCenterYFraction
        val minDim = minOf(width, height)

        // 1. Soft monochrome radial light pool (pure white low-alpha falloff on pure black)
        val haloRadius = minDim * (0.68f + 0.08f * breath)
        val haloAlpha = (0.075f + 0.025f * breath) * clampedIntensity
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    PureWhite.copy(alpha = haloAlpha),
                    PureWhite.copy(alpha = haloAlpha * 0.35f),
                    Color.Transparent
                ),
                center = Offset(
                    x = centerX + cos(driftPhase) * minDim * 0.025f,
                    y = centerY + sin(driftPhase) * minDim * 0.018f
                ),
                radius = haloRadius
            ),
            radius = haloRadius,
            center = Offset(
                x = centerX + cos(driftPhase) * minDim * 0.025f,
                y = centerY + sin(driftPhase) * minDim * 0.018f
            )
        )

        // 2. Minimal floating geometric arcs & precision hairline rings
        if (showGeometry) {
            val innerRingRadius = minDim * 0.34f
            val outerRingRadius = minDim * 0.49f

            drawCircle(
                color = PureWhite.copy(alpha = 0.045f * clampedIntensity),
                radius = innerRingRadius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 1.dp.toPx())
            )

            rotate(degrees = orbitDegrees, pivot = Offset(centerX, centerY)) {
                drawArc(
                    color = PureWhite.copy(alpha = 0.11f * clampedIntensity),
                    startAngle = -36f,
                    sweepAngle = 72f,
                    useCenter = false,
                    topLeft = Offset(centerX - outerRingRadius, centerY - outerRingRadius),
                    size = Size(outerRingRadius * 2f, outerRingRadius * 2f),
                    style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = PureWhite.copy(alpha = 0.06f * clampedIntensity),
                    startAngle = 148f,
                    sweepAngle = 52f,
                    useCenter = false,
                    topLeft = Offset(centerX - outerRingRadius, centerY - outerRingRadius),
                    size = Size(outerRingRadius * 2f, outerRingRadius * 2f),
                    style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                )

                // Tiny orbital node riding the outer ring
                val nodeAngleRad = (-36f) * (PI / 180.0)
                val nodeX = centerX + (cos(nodeAngleRad) * outerRingRadius).toFloat()
                val nodeY = centerY + (sin(nodeAngleRad) * outerRingRadius).toFloat()
                drawCircle(
                    color = PureWhite.copy(alpha = 0.28f * clampedIntensity),
                    radius = 2.dp.toPx(),
                    center = Offset(nodeX, nodeY)
                )
            }

            // Whisper-subtle Nothing OS dot matrix in top-right quadrant
            val dotSpacing = 18.dp.toPx()
            val startX = width - (dotSpacing * 5.2f)
            val startY = height * 0.09f
            for (row in 0 until 4) {
                for (col in 0 until 4) {
                    val distanceFade = 1f - ((3 - col) * 0.22f + row * 0.14f)
                    val twinkle = 0.72f + 0.28f * sin(driftPhase + row * 0.8f + col * 0.6f)
                    val dotAlpha = (0.09f * distanceFade * twinkle * clampedIntensity).coerceAtLeast(0f)
                    drawCircle(
                        color = PureWhite.copy(alpha = dotAlpha),
                        radius = 1.dp.toPx(),
                        center = Offset(
                            x = startX + col * dotSpacing,
                            y = startY + row * dotSpacing
                        )
                    )
                }
            }
        }

        // 3. Drifting grayscale dust particles
        particles.forEach { particle ->
            val t = driftPhase * particle.speedMultiplier + particle.phaseOffset
            val px = ((particle.baseX + sin(t) * particle.driftX) * width).coerceIn(0f, width)
            val py = ((particle.baseY + cos(t) * particle.driftY) * height).coerceIn(0f, height)
            val twinkle = 0.62f + 0.38f * sin(t * 1.5f)
            drawCircle(
                color = PureWhite.copy(alpha = particle.alpha * twinkle * clampedIntensity),
                radius = particle.radiusDp.dp.toPx(),
                center = Offset(px, py)
            )
        }
    }
}
