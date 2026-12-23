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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppTemplate
import com.example.ui.theme.HeroMotif
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Menggambar ukiran mewah (engraved filigree) di dalam kartu untuk setiap level (terutama Lvl 2–6)
 * agar tidak pernah terlihat polos warna saja.
 */
@Composable
fun CardEngravingOverlay(
    template: AppTemplate,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "engraving_${template.id}")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "engraving_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val lineCol = template.particleSecondary.copy(alpha = 0.22f)
        val goldCol = template.accentGlow.copy(alpha = 0.34f)
        val angle = phase * 2f * PI.toFloat()

        when (template.motif) {
            HeroMotif.STANDARD_EMERALD -> Unit

            HeroMotif.WAVE_FILIGREE -> {
                for (i in 0..4) {
                    val path = Path()
                    val baseY = h * (0.28f + i * 0.16f)
                    path.moveTo(w * 0.38f, baseY)
                    path.cubicTo(
                        w * 0.56f, baseY - 22.dp.toPx() * sin(angle + i),
                        w * 0.78f, baseY + 22.dp.toPx() * cos(angle + i),
                        w + 8.dp.toPx(), baseY - 8.dp.toPx()
                    )
                    drawPath(path, color = lineCol, style = Stroke(width = 1.4.dp.toPx()))
                }
                drawDiamondStar(Offset(w * 0.88f, h * 0.22f), 8.dp.toPx(), goldCol)
            }

            HeroMotif.MANDALA_ARCH -> {
                val center = Offset(w * 0.92f, h * 0.5f)
                for (i in 1..4) {
                    val r = i * h * 0.24f
                    drawCircle(
                        color = if (i % 2 == 0) goldCol else lineCol,
                        radius = r,
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    // Scallop dots around each mandala ring
                    val dotCount = 8 + i * 4
                    for (d in 0 until dotCount) {
                        val a = angle * 0.3f + (d.toFloat() / dotCount) * 2f * PI.toFloat()
                        drawCircle(
                            color = goldCol.copy(alpha = 0.45f),
                            radius = 1.8.dp.toPx(),
                            center = Offset(center.x + cos(a) * r, center.y + sin(a) * r)
                        )
                    }
                }
                drawDiamondStar(Offset(w * 0.76f, h * 0.22f), 7.dp.toPx() * (0.75f + 0.25f * sin(angle * 2f)), goldCol.copy(alpha = 0.7f))
            }

            HeroMotif.BOTANICAL_FILIGREE -> {
                // Carved curved vine + ornamental leaves on the right side
                val vine = Path().apply {
                    moveTo(w * 0.58f, h * 1.05f)
                    cubicTo(w * 0.68f, h * 0.55f, w * 0.86f, h * 0.48f, w * 0.98f, h * 0.05f)
                }
                drawPath(vine, color = goldCol, style = Stroke(width = 1.6.dp.toPx()))
                val leafPoints = listOf(
                    Offset(w * 0.69f, h * 0.72f) to -35f,
                    Offset(w * 0.79f, h * 0.52f) to 28f,
                    Offset(w * 0.89f, h * 0.31f) to -24f,
                    Offset(w * 0.83f, h * 0.74f) to 45f
                )
                leafPoints.forEachIndexed { idx, (pt, rot) ->
                    rotate(degrees = rot + sin(angle + idx) * 4f, pivot = pt) {
                        val leaf = Path().apply {
                            moveTo(pt.x, pt.y)
                            quadraticTo(pt.x + 14.dp.toPx(), pt.y - 16.dp.toPx(), pt.x + 28.dp.toPx(), pt.y - 4.dp.toPx())
                            quadraticTo(pt.x + 14.dp.toPx(), pt.y + 8.dp.toPx(), pt.x, pt.y)
                            close()
                        }
                        drawPath(leaf, color = lineCol.copy(alpha = 0.16f))
                        drawPath(leaf, color = goldCol.copy(alpha = 0.4f), style = Stroke(width = 1.1.dp.toPx()))
                    }
                }
                drawDiamondStar(Offset(w * 0.76f, h * 0.24f), 6.dp.toPx(), goldCol.copy(alpha = 0.65f))
            }

            HeroMotif.WATCH_GUILLOCHE -> {
                // Luxury Swiss watch guilloché sunburst + concentric rings
                val cx = w * 0.86f
                val cy = h * 0.5f
                val rays = 24
                for (i in 0 until rays) {
                    val a = angle * 0.15f + (i.toFloat() / rays) * 2f * PI.toFloat()
                    drawLine(
                        color = lineCol.copy(alpha = 0.24f),
                        start = Offset(cx + cos(a) * 14.dp.toPx(), cy + sin(a) * 14.dp.toPx()),
                        end = Offset(cx + cos(a) * w * 0.42f, cy + sin(a) * w * 0.42f),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                for (r in listOf(22.dp.toPx(), 42.dp.toPx(), 64.dp.toPx(), 86.dp.toPx())) {
                    drawCircle(color = goldCol.copy(alpha = 0.28f), radius = r, center = Offset(cx, cy), style = Stroke(1.dp.toPx()))
                }
            }

            HeroMotif.AURORA_RIBBON -> {
                for (i in 0..2) {
                    val ribbon = Path()
                    val yBase = h * (0.25f + i * 0.24f)
                    ribbon.moveTo(w * 0.2f, yBase + sin(angle + i) * 12.dp.toPx())
                    ribbon.cubicTo(
                        w * 0.45f, yBase - 26.dp.toPx() * cos(angle + i),
                        w * 0.75f, yBase + 26.dp.toPx() * sin(angle + i * 1.4f),
                        w + 8.dp.toPx(), yBase - 14.dp.toPx()
                    )
                    drawPath(
                        ribbon,
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, template.particlePrimary.copy(alpha = 0.35f), template.particleSecondary.copy(alpha = 0.35f))
                        ),
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                listOf(Offset(w * 0.72f, h * 0.2f), Offset(w * 0.88f, h * 0.38f), Offset(w * 0.78f, h * 0.72f)).forEachIndexed { idx, p ->
                    val tw = 0.45f + 0.55f * ((sin(angle * 3f + idx * 1.7f) + 1f) / 2f)
                    drawDiamondStar(p, 7.dp.toPx() * tw, Color.White.copy(alpha = 0.75f * tw))
                }
            }

            else -> {
                // High-level ornate corner filigree brackets (Lvls 7-12) over artwork
                drawRoyalCornerFiligree(w, h, template.accentGlow.copy(alpha = if (template.level >= 11) 0.8f else 0.52f))
            }
        }
    }
}

/**
 * Menggambar AURA KELUAR di luar kotak kartu + animasi NAGA EMAS/KRISTAL, KUPU-KUPU,
 * dan BERLIAN BLING-BLING yang bergerak mengelilingi garis tepi kotak!
 */
@Composable
fun LuxuryOuterAuraAndCreatures(
    template: AppTemplate,
    insetDp: Dp,
    cornerRadiusDp: Dp,
    isMiniPreview: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "luxury_aura_${template.id}")
    val orbitProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when {
                    template.hasMovingDragon -> 7600
                    template.hasMovingButterfly -> 6800
                    else -> 8200
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_progress"
    )
    val pulseProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val inset = insetDp.toPx()
        val rectW = (size.width - inset * 2f).coerceAtLeast(10f)
        val rectH = (size.height - inset * 2f).coerceAtLeast(10f)
        val corner = cornerRadiusDp.toPx()
        val pulseAngle = pulseProgress * 2f * PI.toFloat()
        val auraPulse = 0.72f + 0.28f * sin(pulseAngle)

        // 1. AURA KELUAR (outer radiating glow outside the card border)
        if (template.hasOuterAura) {
            val glowColor = template.accentGlow
            val outerLayers = if (template.level >= 11) 4 else 2
            for (i in outerLayers downTo 1) {
                val expand = (i * if (isMiniPreview) 2.2f else 3.4f).dp.toPx()
                val alpha = (if (template.level >= 11) 0.19f else 0.13f) * auraPulse / (i * 0.65f)
                drawRoundRect(
                    color = glowColor.copy(alpha = alpha.coerceIn(0.03f, 0.28f)),
                    topLeft = Offset(inset - expand, inset - expand),
                    size = Size(rectW + expand * 2f, rectH + expand * 2f),
                    cornerRadius = CornerRadius(corner + expand, corner + expand),
                    style = Stroke(width = (expand * 1.4f).coerceAtLeast(2f))
                )
            }
        }

        // 2. ORBITING DIAMOND BLING-BLING around perimeter (Lvl 8, 9, 10, 11, 12)
        if (template.hasOrbitingDiamonds) {
            val diamondCount = if (template.level >= 11) 4 else 2
            for (i in 0 until diamondCount) {
                val t = (orbitProgress + i.toFloat() / diamondCount) % 1f
                val (pos, _) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, t)
                val tw = 0.5f + 0.5f * ((sin(pulseAngle * 2f + i * 1.9f) + 1f) / 2f)
                val sz = (if (isMiniPreview) 4.5f else 7.5f).dp.toPx() * (0.75f + 0.35f * tw)
                drawDiamondStar(pos, sz, template.particleSecondary.copy(alpha = 0.92f * tw))
                drawDiamondStar(pos, sz * 0.55f, Color.White.copy(alpha = 0.95f * tw))
            }
        }

        // 3. ANIMATED FLAPPING BUTTERFLY gliding near the box corners (Lvl 7 & 10)
        if (template.hasMovingButterfly) {
            val count = if (template.level >= 10) 2 else 1
            for (b in 0 until count) {
                val bt = (orbitProgress * 0.85f + b * 0.48f) % 1f
                val (pos, tangent) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, bt)
                val wingFlap = 0.45f + 0.55f * ((sin(pulseAngle * 6f + b * 2.1f) + 1f) / 2f)
                val angleDeg = (atan2(tangent.y, tangent.x) * (180f / PI.toFloat())) + 90f
                val bSize = (if (isMiniPreview) 7.5f else 12.5f).dp.toPx()
                drawAnimatedButterfly(
                    center = pos,
                    sizePx = bSize,
                    wingOpenFactor = wingFlap,
                    rotationDeg = angleDeg,
                    primary = if (b == 0) template.accentGlow else template.particlePrimary,
                    secondary = template.particleSecondary
                )
            }
        }

        // 4. ANIMATED SERPENTINE DRAGON moving continuously AROUND the box perimeter (Lvl 11 Crystal Dragon & Lvl 12 24K Golden Dragon!)
        if (template.hasMovingDragon) {
            val segments = if (isMiniPreview) 18 else 26
            val trailLength = if (template.level == 12) 0.24f else 0.19f
            val bodyBase = if (template.level == 12) Color(0xFFFFD66B) else Color(0xFF7DD3FC)
            val coreBright = if (template.level == 12) Color(0xFFFFF7D1) else Color(0xFFFFFFFF)
            val emberColor = if (template.level == 12) Color(0xFFFF9F1C) else Color(0xFF38BDF8)

            // Draw dragon tail -> neck undulating serpentine spine
            for (s in segments downTo 1) {
                val frac = s.toFloat() / segments.toFloat() // 1 = tail, 0 = head
                val t = ((orbitProgress - frac * trailLength) % 1f + 1f) % 1f
                val (basePos, tangent) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, t)
                // Normal perpendicular to perimeter for smooth slithering S-wave
                val nx = -tangent.y
                val ny = tangent.x
                val wave = sin(frac * 12f - pulseAngle * 2f) * (if (isMiniPreview) 2.2f else 4.2f).dp.toPx() * (1f - frac * 0.4f)
                val segPos = Offset(basePos.x + nx * wave, basePos.y + ny * wave)

                val bodyRadius = ((if (isMiniPreview) 3.4f else 5.8f).dp.toPx()) * (1f - frac * 0.72f)
                // Outer fire/energy aura around segment
                drawCircle(
                    color = emberColor.copy(alpha = 0.26f * (1f - frac * 0.5f)),
                    radius = bodyRadius * 2.15f,
                    center = segPos
                )
                // Main golden/crystal scale body
                drawCircle(
                    color = bodyBase.copy(alpha = 0.92f - frac * 0.35f),
                    radius = bodyRadius,
                    center = segPos
                )
                // Specular bright ridge on spine
                if (s % 2 == 0) {
                    drawCircle(
                        color = coreBright.copy(alpha = 0.85f * (1f - frac * 0.6f)),
                        radius = bodyRadius * 0.42f,
                        center = segPos
                    )
                }
            }

            // Draw articulated DRAGON HEAD (snout + horns + fiery glowing eyes + flowing whiskers)
            val (headPos, headTan) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, orbitProgress)
            val headAngleDeg = atan2(headTan.y, headTan.x) * (180f / PI.toFloat())
            val headScale = (if (isMiniPreview) 5.5f else 9.5f).dp.toPx()

            rotate(degrees = headAngleDeg, pivot = headPos) {
                // Intense head aura halo
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(coreBright.copy(alpha = 0.8f), emberColor.copy(alpha = 0.35f), Color.Transparent),
                        center = headPos,
                        radius = headScale * 2.2f
                    ),
                    center = headPos,
                    radius = headScale * 2.2f
                )
                // Swept-back majestic horns
                val hornL = Path().apply {
                    moveTo(headPos.x - headScale * 0.2f, headPos.y - headScale * 0.42f)
                    quadraticTo(headPos.x - headScale * 1.1f, headPos.y - headScale * 0.95f, headPos.x - headScale * 1.75f, headPos.y - headScale * 0.55f)
                }
                val hornR = Path().apply {
                    moveTo(headPos.x - headScale * 0.2f, headPos.y + headScale * 0.42f)
                    quadraticTo(headPos.x - headScale * 1.1f, headPos.y + headScale * 0.95f, headPos.x - headScale * 1.75f, headPos.y + headScale * 0.55f)
                }
                drawPath(hornL, color = coreBright, style = Stroke(width = headScale * 0.22f, cap = StrokeCap.Round))
                drawPath(hornR, color = coreBright, style = Stroke(width = headScale * 0.22f, cap = StrokeCap.Round))

                // Flowing golden whiskers trailing out of snout
                val wWave = sin(pulseAngle * 3f) * headScale * 0.22f
                val wTop = Path().apply {
                    moveTo(headPos.x + headScale * 0.7f, headPos.y - headScale * 0.25f)
                    quadraticTo(headPos.x + headScale * 0.2f, headPos.y - headScale * 1.1f + wWave, headPos.x - headScale * 0.9f, headPos.y - headScale * 1.25f - wWave)
                }
                val wBot = Path().apply {
                    moveTo(headPos.x + headScale * 0.7f, headPos.y + headScale * 0.25f)
                    quadraticTo(headPos.x + headScale * 0.2f, headPos.y + headScale * 1.1f - wWave, headPos.x - headScale * 0.9f, headPos.y + headScale * 1.25f + wWave)
                }
                drawPath(wTop, color = bodyBase.copy(alpha = 0.85f), style = Stroke(width = headScale * 0.12f, cap = StrokeCap.Round))
                drawPath(wBot, color = bodyBase.copy(alpha = 0.85f), style = Stroke(width = headScale * 0.12f, cap = StrokeCap.Round))

                // Sculpted snout & crown shape
                val headShape = Path().apply {
                    moveTo(headPos.x + headScale * 1.15f, headPos.y)
                    quadraticTo(headPos.x + headScale * 0.5f, headPos.y - headScale * 0.72f, headPos.x - headScale * 0.7f, headPos.y - headScale * 0.55f)
                    lineTo(headPos.x - headScale * 0.45f, headPos.y)
                    lineTo(headPos.x - headScale * 0.7f, headPos.y + headScale * 0.55f)
                    quadraticTo(headPos.x + headScale * 0.5f, headPos.y + headScale * 0.72f, headPos.x + headScale * 1.15f, headPos.y)
                    close()
                }
                drawPath(headShape, color = bodyBase)
                drawPath(headShape, color = coreBright.copy(alpha = 0.85f), style = Stroke(width = headScale * 0.12f))

                // Glowing fierce amber/white eyes
                val eyeColor = if (template.level == 12) Color(0xFFFF4500) else Color(0xFFFFFFFF)
                drawCircle(color = eyeColor, radius = headScale * 0.18f, center = Offset(headPos.x + headScale * 0.22f, headPos.y - headScale * 0.26f))
                drawCircle(color = eyeColor, radius = headScale * 0.18f, center = Offset(headPos.x + headScale * 0.22f, headPos.y + headScale * 0.26f))
                drawCircle(color = Color.White, radius = headScale * 0.08f, center = Offset(headPos.x + headScale * 0.25f, headPos.y - headScale * 0.26f))
                drawCircle(color = Color.White, radius = headScale * 0.08f, center = Offset(headPos.x + headScale * 0.25f, headPos.y + headScale * 0.26f))
            }
        }
    }
}

private fun DrawScope.drawDiamondStar(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawAnimatedButterfly(
    center: Offset,
    sizePx: Float,
    wingOpenFactor: Float,
    rotationDeg: Float,
    primary: Color,
    secondary: Color
) {
    rotate(degrees = rotationDeg, pivot = center) {
        val w = sizePx * wingOpenFactor
        // Soft aura
        drawCircle(color = primary.copy(alpha = 0.28f), radius = sizePx * 1.4f, center = center)
        // Upper wings
        val leftUp = Path().apply {
            moveTo(center.x, center.y)
            cubicTo(center.x - w * 1.15f, center.y - sizePx * 1.1f, center.x - w * 1.45f, center.y - sizePx * 0.05f, center.x, center.y + sizePx * 0.1f)
            close()
        }
        val rightUp = Path().apply {
            moveTo(center.x, center.y)
            cubicTo(center.x + w * 1.15f, center.y - sizePx * 1.1f, center.x + w * 1.45f, center.y - sizePx * 0.05f, center.x, center.y + sizePx * 0.1f)
            close()
        }
        // Lower wings
        val leftLow = Path().apply {
            moveTo(center.x, center.y + sizePx * 0.1f)
            cubicTo(center.x - w * 0.9f, center.y + sizePx * 0.3f, center.x - w * 0.7f, center.y + sizePx * 0.95f, center.x, center.y + sizePx * 0.35f)
            close()
        }
        val rightLow = Path().apply {
            moveTo(center.x, center.y + sizePx * 0.1f)
            cubicTo(center.x + w * 0.9f, center.y + sizePx * 0.3f, center.x + w * 0.7f, center.y + sizePx * 0.95f, center.x, center.y + sizePx * 0.35f)
            close()
        }
        drawPath(leftUp, color = primary.copy(alpha = 0.9f))
        drawPath(rightUp, color = primary.copy(alpha = 0.9f))
        drawPath(leftLow, color = secondary.copy(alpha = 0.85f))
        drawPath(rightLow, color = secondary.copy(alpha = 0.85f))
        // Body
        drawLine(
            color = Color.White,
            start = Offset(center.x, center.y - sizePx * 0.4f),
            end = Offset(center.x, center.y + sizePx * 0.5f),
            strokeWidth = (sizePx * 0.14f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawRoyalCornerFiligree(w: Float, h: Float, color: Color) {
    val len = 24.dp.toPx()
    val pad = 8.dp.toPx()
    val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)

    val corners = listOf(
        Triple(Offset(pad, pad), 1f, 1f),
        Triple(Offset(w - pad, pad), -1f, 1f),
        Triple(Offset(pad, h - pad), 1f, -1f),
        Triple(Offset(w - pad, h - pad), -1f, -1f)
    )
    corners.forEach { (origin, dx, dy) ->
        val path = Path().apply {
            moveTo(origin.x + dx * len, origin.y)
            lineTo(origin.x + dx * 6.dp.toPx(), origin.y)
            quadraticTo(origin.x, origin.y, origin.x, origin.y + dy * 6.dp.toPx())
            lineTo(origin.x, origin.y + dy * len)
        }
        drawPath(path, color = color, style = stroke)
        drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(origin.x + dx * 5.dp.toPx(), origin.y + dy * 5.dp.toPx()))
    }
}

/**
 * Mengembalikan posisi (x, y) dan arah tangen unit (tx, ty) di sepanjang keliling persegi panjang membulat
 * untuk parameter t in [0..1). Dipakai oleh animasi Naga, Kupu-kupu, & Berlian yang bergerak mengitari kotak!
 */
private fun sampleRoundedRectPoint(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    radius: Float,
    tRaw: Float
): Pair<Offset, Offset> {
    val r = radius.coerceAtMost(minOf(width, height) / 2f)
    val t = ((tRaw % 1f) + 1f) % 1f
    val straightW = (width - 2f * r).coerceAtLeast(0f)
    val straightH = (height - 2f * r).coerceAtLeast(0f)
    val arcLen = (PI.toFloat() * r) / 2f
    val totalLen = 2f * straightW + 2f * straightH + 4f * arcLen
    var d = t * totalLen

    // 1. Top edge (left -> right)
    if (d <= straightW) {
        return Offset(left + r + d, top) to Offset(1f, 0f)
    }
    d -= straightW
    // 2. Top-right arc (-90deg -> 0deg)
    if (d <= arcLen) {
        val a = -PI.toFloat() / 2f + (d / arcLen) * (PI.toFloat() / 2f)
        val cx = left + width - r
        val cy = top + r
        return Offset(cx + cos(a) * r, cy + sin(a) * r) to Offset(-sin(a), cos(a))
    }
    d -= arcLen
    // 3. Right edge (top -> bottom)
    if (d <= straightH) {
        return Offset(left + width, top + r + d) to Offset(0f, 1f)
    }
    d -= straightH
    // 4. Bottom-right arc (0deg -> 90deg)
    if (d <= arcLen) {
        val a = (d / arcLen) * (PI.toFloat() / 2f)
        val cx = left + width - r
        val cy = top + height - r
        return Offset(cx + cos(a) * r, cy + sin(a) * r) to Offset(-sin(a), cos(a))
    }
    d -= arcLen
    // 5. Bottom edge (right -> left)
    if (d <= straightW) {
        return Offset(left + width - r - d, top + height) to Offset(-1f, 0f)
    }
    d -= straightW
    // 6. Bottom-left arc (90deg -> 180deg)
    if (d <= arcLen) {
        val a = PI.toFloat() / 2f + (d / arcLen) * (PI.toFloat() / 2f)
        val cx = left + r
        val cy = top + height - r
        return Offset(cx + cos(a) * r, cy + sin(a) * r) to Offset(-sin(a), cos(a))
    }
    d -= arcLen
    // 7. Left edge (bottom -> top)
    if (d <= straightH) {
        return Offset(left, top + height - r - d) to Offset(0f, -1f)
    }
    d -= straightH
    // 8. Top-left arc (180deg -> 270deg)
    val a = PI.toFloat() + (d / arcLen.coerceAtLeast(1f)) * (PI.toFloat() / 2f)
    val cx = left + r
    val cy = top + r
    return Offset(cx + cos(a) * r, cy + sin(a) * r) to Offset(-sin(a), cos(a))
}
