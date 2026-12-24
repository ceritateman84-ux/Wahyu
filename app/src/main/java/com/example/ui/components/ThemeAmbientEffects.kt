package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppTemplate
import com.example.ui.theme.EffectTier
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class AmbientParticle(
    val xFrac: Float,
    val yFrac: Float,
    val speed: Float,
    val radiusDp: Float,
    val phase: Float,
    val isStar: Boolean,
    val useSecondary: Boolean
)

/**
 * Lapisan efek & animasi ambient 100% OFFLINE yang semakin mewah sesuai level tampilan (Lvl 1 -> 12).
 * Dirancang ringan agar tetap mulus di HP spek menengah.
 */
@Composable
fun ThemeAmbientBackground(
    template: AppTemplate,
    modifier: Modifier = Modifier
) {
    if (template.effectTier == EffectTier.NONE) return

    val infiniteTransition = rememberInfiniteTransition(label = "ambient_${template.id}")
    val t by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (template.effectTier == EffectTier.SULTAN_PARTICLES) 14000 else 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )

    val particles = remember(template.id) {
        val count = when (template.effectTier) {
            EffectTier.SULTAN_PARTICLES -> if (template.level >= 20) 14 else if (template.level >= 13) 12 else 10
            EffectTier.METALLIC_SWEEP -> 8
            EffectTier.NEON_PULSE -> 6
            else -> 0
        }
        val rng = Random(template.level * 1031)
        List(count) { i ->
            AmbientParticle(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                speed = 0.25f + rng.nextFloat() * 0.65f,
                radiusDp = if (template.effectTier == EffectTier.NEON_PULSE) 18f + rng.nextFloat() * 34f else 1.8f + rng.nextFloat() * 3.4f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                isStar = template.effectTier == EffectTier.SULTAN_PARTICLES && i % 4 == 0,
                useSecondary = i % 2 == 1
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val angle = t * 2f * PI.toFloat()

        when (template.effectTier) {
            EffectTier.NONE -> Unit

            EffectTier.CORNER_GLOW -> {
                val pulse = 0.8f + 0.2f * sin(angle)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(template.accentGlow.copy(alpha = 0.14f * pulse), Color.Transparent),
                        center = Offset(w * 0.9f, h * 0.08f),
                        radius = w * 0.65f
                    ),
                    center = Offset(w * 0.9f, h * 0.08f),
                    radius = w * 0.65f
                )
            }

            EffectTier.AURORA_WAVE -> {
                val shiftX = sin(angle) * w * 0.18f
                val shiftY = cos(angle) * h * 0.08f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(template.particlePrimary.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(w * 0.25f + shiftX, h * 0.15f + shiftY),
                        radius = w * 0.7f
                    ),
                    center = Offset(w * 0.25f + shiftX, h * 0.15f + shiftY),
                    radius = w * 0.7f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(template.particleSecondary.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(w * 0.82f - shiftX, h * 0.35f - shiftY),
                        radius = w * 0.65f
                    ),
                    center = Offset(w * 0.82f - shiftX, h * 0.35f - shiftY),
                    radius = w * 0.65f
                )
            }

            EffectTier.NEON_PULSE -> {
                particles.forEach { p ->
                    val cx = p.xFrac * w + sin(angle + p.phase) * 28.dp.toPx()
                    val cy = p.yFrac * h + cos(angle + p.phase) * 24.dp.toPx()
                    val base = if (p.useSecondary) template.particleSecondary else template.particlePrimary
                    val radius = p.radiusDp.dp.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(base.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = radius * 2.2f
                        ),
                        center = Offset(cx, cy),
                        radius = radius * 2.2f
                    )
                }
            }

            EffectTier.METALLIC_SWEEP -> {
                // Diagonal luxury metallic sheen sweep across the background
                val sweepPos = (t * 1.8f - 0.4f) * (w + h)
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            template.accentGlow.copy(alpha = 0.09f),
                            template.particleSecondary.copy(alpha = 0.13f),
                            Color.Transparent
                        ),
                        start = Offset(sweepPos - 140.dp.toPx(), 0f),
                        end = Offset(sweepPos + 140.dp.toPx(), 140.dp.toPx())
                    ),
                    start = Offset(sweepPos, -100f),
                    end = Offset(sweepPos - h * 0.55f, h + 100f),
                    strokeWidth = 110.dp.toPx()
                )
                particles.forEach { p ->
                    val twinkle = (0.35f + 0.65f * ((sin(angle * 2f + p.phase) + 1f) / 2f))
                    val c = if (p.useSecondary) template.particleSecondary else template.particlePrimary
                    drawCircle(
                        color = c.copy(alpha = 0.42f * twinkle),
                        radius = p.radiusDp.dp.toPx(),
                        center = Offset(p.xFrac * w, p.yFrac * h)
                    )
                }
            }

            EffectTier.SULTAN_PARTICLES -> {
                // Soft ambient corner aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(template.accentGlow.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(w * 0.86f, h * 0.08f),
                        radius = w * 0.68f
                    ),
                    center = Offset(w * 0.86f, h * 0.08f),
                    radius = w * 0.68f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(template.particlePrimary.copy(alpha = 0.06f), Color.Transparent),
                        center = Offset(w * 0.14f, h * 0.80f),
                        radius = w * 0.55f
                    ),
                    center = Offset(w * 0.14f, h * 0.80f),
                    radius = w * 0.55f
                )
                // Gentle refined metallic sheen
                val sweepPos = (t * 1.6f - 0.3f) * (w + h)
                drawLine(
                    color = template.particlePrimary.copy(alpha = 0.035f),
                    start = Offset(sweepPos, -120f),
                    end = Offset(sweepPos - h * 0.5f, h + 120f),
                    strokeWidth = 88.dp.toPx()
                )
                // Calm drifting glints & delicate 4-point stars
                particles.forEach { p ->
                    val yLoop = ((p.yFrac - t * p.speed * 0.55f) % 1f + 1f) % 1f
                    val xSway = p.xFrac * w + sin(angle + p.phase) * 9.dp.toPx()
                    val yPos = yLoop * h
                    val twinkle = (0.28f + 0.72f * ((sin(angle * 2f + p.phase) + 1f) / 2f))
                    val color = (if (p.useSecondary) template.particleSecondary else template.particlePrimary)
                        .copy(alpha = 0.45f * twinkle)
                    val r = (p.radiusDp * 0.82f).dp.toPx()

                    if (p.isStar) {
                        val path = Path().apply {
                            val outer = r * 2.4f
                            val inner = r * 0.55f
                            moveTo(xSway, yPos - outer)
                            lineTo(xSway + inner, yPos - inner)
                            lineTo(xSway + outer, yPos)
                            lineTo(xSway + inner, yPos + inner)
                            lineTo(xSway, yPos + outer)
                            lineTo(xSway - inner, yPos + inner)
                            lineTo(xSway - outer, yPos)
                            lineTo(xSway - inner, yPos - inner)
                            close()
                        }
                        drawPath(path, color = color)
                    } else {
                        drawCircle(color = color, radius = r, center = Offset(xSway, yPos))
                    }
                }
            }
        }
    }
}

/**
 * Animasi kilau tipis pada border kartu hero untuk tampilan Level 9-12.
 */
@Composable
fun rememberHeroShimmerBrush(template: AppTemplate): Brush {
    if (template.level < 7) {
        return Brush.linearGradient(
            listOf(template.accentGlow.copy(alpha = 0.25f), Color.Transparent)
        )
    }
    val infinite = rememberInfiniteTransition(label = "hero_border_${template.id}")
    val offset by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    return Brush.linearGradient(
        colors = listOf(
            template.particlePrimary.copy(alpha = 0.2f),
            template.accentGlow.copy(alpha = if (template.level >= 11) 0.95f else 0.65f),
            template.particleSecondary.copy(alpha = 0.8f),
            template.particlePrimary.copy(alpha = 0.2f)
        ),
        start = Offset(offset - 300f, 0f),
        end = Offset(offset + 200f, 260f)
    )
}
