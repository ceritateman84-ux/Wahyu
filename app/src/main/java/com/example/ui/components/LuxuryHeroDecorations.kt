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
 * Menggambar ukiran mewah (engraved filigree) di dalam kartu untuk setiap level (Lvl 1 -> Lvl 14)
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

            HeroMotif.CELESTIAL_LIBRA_SCALES -> {
                // Rotating astronomical zodiac rings + diamond corner brackets over the Libra artwork
                val cx = w * 0.76f
                val cy = h * 0.5f
                val rOuter = minOf(w, h) * 0.44f
                drawCircle(
                    color = Color(0xFFD8B4FE).copy(alpha = 0.24f),
                    radius = rOuter,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFFFFE599).copy(alpha = 0.20f),
                    radius = rOuter * 0.74f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 0.9.dp.toPx())
                )
                for (i in 0 until 12) {
                    val a = angle * 0.35f + (i.toFloat() / 12f) * 2f * PI.toFloat()
                    val innerPt = Offset(cx + cos(a) * rOuter * 0.88f, cy + sin(a) * rOuter * 0.88f)
                    val outerPt = Offset(cx + cos(a) * rOuter * 1.06f, cy + sin(a) * rOuter * 1.06f)
                    drawLine(
                        color = if (i % 2 == 0) Color(0xFFFFE599).copy(alpha = 0.38f) else Color(0xFF7DD3FC).copy(alpha = 0.30f),
                        start = innerPt,
                        end = outerPt,
                        strokeWidth = 1.1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                drawRoyalCornerFiligree(w, h, Color(0xFFE9D5FF).copy(alpha = 0.78f))
                drawDiamondStar(Offset(w * 0.14f, h * 0.16f), 5.5.dp.toPx() * (0.6f + 0.4f * sin(angle * 3f)), Color.White.copy(alpha = 0.65f))
            }

            HeroMotif.SUPREME_SOLAR_LION -> {
                // Explosive golden sunburst halo + royal crimson-gold corner crest engraving
                val cx = w * 0.77f
                val cy = h * 0.48f
                val rays = 20
                for (i in 0 until rays) {
                    val a = angle * 0.22f + (i.toFloat() / rays) * 2f * PI.toFloat()
                    val rayLen = if (i % 2 == 0) w * 0.34f else w * 0.22f
                    drawLine(
                        color = if (i % 2 == 0) Color(0xFFFFD166).copy(alpha = 0.22f) else Color(0xFFFF4D6D).copy(alpha = 0.16f),
                        start = Offset(cx + cos(a) * 16.dp.toPx(), cy + sin(a) * 16.dp.toPx()),
                        end = Offset(cx + cos(a) * rayLen, cy + sin(a) * rayLen),
                        strokeWidth = (if (i % 2 == 0) 1.5 else 0.9).dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(
                    color = Color(0xFFFFD166).copy(alpha = 0.28f),
                    radius = minOf(w, h) * 0.46f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.2.dp.toPx())
                )
                drawRoyalCornerFiligree(w, h, Color(0xFFFFD166).copy(alpha = 0.92f))
                drawRoyalCornerFiligreeInner(w, h, Color(0xFFFF6B6B).copy(alpha = 0.48f))
            }

            HeroMotif.GALAXY_SPIRAL_NEBULA -> {
                val cx = w * 0.77f
                val cy = h * 0.50f
                // Subtle rotating spiral constellation arms inside card
                for (arm in 0..2) {
                    val path = Path()
                    val baseAngle = angle * 0.5f + arm * (2f * PI.toFloat() / 3f)
                    for (step in 0..18) {
                        val frac = step / 18f
                        val r = frac * minOf(w, h) * 0.48f
                        val a = baseAngle + frac * 2.5f
                        val px = cx + cos(a) * r
                        val py = cy + sin(a) * r
                        if (step == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    drawPath(
                        path,
                        color = listOf(Color(0xFF67E8F9), Color(0xFFC084FC), Color(0xFFFFE599))[arm].copy(alpha = 0.28f),
                        style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                // Diagonal shooting star streak
                val sx = (phase * 1.4f - 0.2f) * w
                val sy = (phase * 0.7f) * h
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(Color.Transparent, Color(0xFF67E8F9).copy(alpha = 0.65f), Color.White),
                        start = Offset(sx - 34.dp.toPx(), sy - 14.dp.toPx()),
                        end = Offset(sx, sy)
                    ),
                    start = Offset(sx - 34.dp.toPx(), sy - 14.dp.toPx()),
                    end = Offset(sx, sy),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawRoyalCornerFiligree(w, h, Color(0xFF7DD3FC).copy(alpha = 0.85f))
                drawRoyalCornerFiligreeInner(w, h, Color(0xFFC084FC).copy(alpha = 0.55f))
            }

            HeroMotif.ROYAL_GOLDEN_EAGLE -> {
                val cx = w * 0.76f
                val cy = h * 0.48f
                // Twin concentric royal halo rings + sharp golden-sapphire feather rays
                for (r in listOf(minOf(w, h) * 0.34f, minOf(w, h) * 0.47f)) {
                    drawCircle(
                        color = Color(0xFFFFD66B).copy(alpha = 0.28f),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
                val rays = 24
                for (i in 0 until rays) {
                    val a = angle * 0.28f + (i.toFloat() / rays) * 2f * PI.toFloat()
                    val len = if (i % 3 == 0) w * 0.38f else w * 0.24f
                    drawLine(
                        color = if (i % 2 == 0) Color(0xFFFFD66B).copy(alpha = 0.24f) else Color(0xFF7DD3FC).copy(alpha = 0.20f),
                        start = Offset(cx + cos(a) * 14.dp.toPx(), cy + sin(a) * 14.dp.toPx()),
                        end = Offset(cx + cos(a) * len, cy + sin(a) * len),
                        strokeWidth = (if (i % 3 == 0) 1.5 else 0.9).dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                drawRoyalCornerFiligree(w, h, Color(0xFFFFD66B).copy(alpha = 0.95f))
                drawRoyalCornerFiligreeInner(w, h, Color(0xFF7DD3FC).copy(alpha = 0.70f))
            }

            HeroMotif.ROYAL_GOLDEN_THRONE -> {
                val cx = w * 0.76f
                val cy = h * 0.50f
                // Majestic radiating throne god-rays + ruby-gold concentric arches
                for (r in listOf(minOf(w, h) * 0.30f, minOf(w, h) * 0.44f, minOf(w, h) * 0.58f)) {
                    drawCircle(
                        color = Color(0xFFFFD166).copy(alpha = 0.24f),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
                for (i in 0 until 20) {
                    val a = angle * 0.25f + (i.toFloat() / 20f) * 2f * PI.toFloat()
                    val len = if (i % 2 == 0) w * 0.42f else w * 0.25f
                    drawLine(
                        color = if (i % 2 == 0) Color(0xFFFFD166).copy(alpha = 0.24f) else Color(0xFFFB7185).copy(alpha = 0.18f),
                        start = Offset(cx + cos(a) * 14.dp.toPx(), cy + sin(a) * 14.dp.toPx()),
                        end = Offset(cx + cos(a) * len, cy + sin(a) * len),
                        strokeWidth = 1.3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                drawRoyalCornerFiligree(w, h, Color(0xFFFFD166).copy(alpha = 0.96f))
                drawRoyalCornerFiligreeInner(w, h, Color(0xFFFB7185).copy(alpha = 0.75f))
            }

            HeroMotif.IMPERIAL_KING_CROWN -> {
                val cx = w * 0.77f
                val cy = h * 0.50f
                // 3D-foreshortened rotating tilted gold & sapphire royal orbit rings
                for (i in 0..2) {
                    rotate(degrees = (i * 28f - 28f) + sin(angle + i) * 12f, pivot = Offset(cx, cy)) {
                        drawOval(
                            color = listOf(Color(0xFFFFD66B), Color(0xFF60A5FA), Color(0xFF34D399))[i].copy(alpha = 0.34f),
                            topLeft = Offset(cx - w * 0.28f, cy - h * (0.14f + i * 0.06f)),
                            size = Size(w * 0.56f, h * (0.28f + i * 0.12f)),
                            style = Stroke(width = 1.3.dp.toPx())
                        )
                    }
                }
                drawRoyalCornerFiligree(w, h, Color(0xFFFFD66B).copy(alpha = 0.98f))
                drawRoyalCornerFiligreeInner(w, h, Color(0xFF60A5FA).copy(alpha = 0.80f))
            }

            HeroMotif.SUPREME_QUEEN_CROWN -> {
                val cx = w * 0.77f
                val cy = h * 0.50f
                // Holographic 4-ring iridescent 3D aura gyroscope + cascading pink diamond stardust
                val cols = listOf(Color(0xFFFBCFE8), Color(0xFFD8B4FE), Color(0xFF7DD3FC), Color(0xFFFFE599))
                for (i in 0..3) {
                    rotate(degrees = i * 42f + angle * (18f + i * 6f), pivot = Offset(cx, cy)) {
                        drawOval(
                            color = cols[i].copy(alpha = 0.38f),
                            topLeft = Offset(cx - w * 0.29f, cy - h * (0.11f + i * 0.055f)),
                            size = Size(w * 0.58f, h * (0.22f + i * 0.11f)),
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                    }
                }
                for (s in 0..7) {
                    val sx = w * (0.15f + (s * 0.11f))
                    val sy = ((phase * 1.1f + s * 0.19f) % 1f) * h
                    drawDiamondStar(Offset(sx, sy), (4.5f + (s % 3) * 1.8f).dp.toPx(), cols[s % 4].copy(alpha = 0.72f))
                }
                drawRoyalCornerFiligree(w, h, Color(0xFFFBCFE8).copy(alpha = 1f))
                drawRoyalCornerFiligreeInner(w, h, Color(0xFF7DD3FC).copy(alpha = 0.82f))
            }

            else -> {
                drawRoyalCornerFiligree(w, h, template.accentGlow.copy(alpha = if (template.level >= 11) 0.8f else 0.52f))
            }
        }
    }
}

/**
 * Menggambar AURA KELUAR di luar kotak kartu + animasi NAGA, KUPU-KUPU, BERLIAN BLING-BLING,
 * TIMBANGAN LIBRA ASTRAL (Lvl 13), & MAHKOTA SINGA RAJA SUPREME (Lvl 14)!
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
                    template.hasQueenCrown3DFx -> 4200
                    template.hasKingCrown3DFx -> 4500
                    template.hasThrone3DFx -> 4800
                    template.hasEagleSupremeFx -> 4900
                    template.hasGalaxyOrbitFx -> 5400
                    template.hasLionSupremeFx -> 5600
                    template.hasLibraScales -> 6400
                    template.hasMovingDragon -> 5800
                    template.hasMovingButterfly -> 6200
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
            animation = tween(durationMillis = if (template.hasLionSupremeFx) 1900 else 2400, easing = LinearEasing),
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
            when {
                template.hasQueenCrown3DFx -> {
                    // Lvl 19: 10-layer iridescent rose-gold, pink diamond, amethyst, pearl & rainbow 3D aura!
                    val palette = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFFBCFE8),
                        Color(0xFFD8B4FE),
                        Color(0xFF7DD3FC),
                        Color(0xFFFFE599),
                        Color(0xFFF472B6),
                        Color(0xFFC084FC),
                        Color(0xFF67E8F9),
                        Color(0xFFFDE68A),
                        Color(0xFFF9A8D4)
                    )
                    val outerLayers = if (isMiniPreview) 6 else 10
                    for (i in outerLayers downTo 1) {
                        val expand = (i * if (isMiniPreview) 1.55f else 1.85f).dp.toPx()
                        val col = palette[(i - 1) % palette.size]
                        val alpha = (0.36f * auraPulse / (i * 0.50f)).coerceIn(0.06f, 0.42f)
                        drawRoundRect(
                            color = col.copy(alpha = alpha),
                            topLeft = Offset(inset - expand, inset - expand),
                            size = Size(rectW + expand * 2f, rectH + expand * 2f),
                            cornerRadius = CornerRadius(corner + expand, corner + expand),
                            style = Stroke(width = (expand * 1.4f).coerceAtLeast(2.4f))
                        )
                    }
                }

                template.hasKingCrown3DFx -> {
                    // Lvl 18: 9-layer imperial 24K gold + sapphire + emerald + ruby + white diamond aura!
                    val palette = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFFFD66B),
                        Color(0xFF60A5FA),
                        Color(0xFF34D399),
                        Color(0xFFFB7185),
                        Color(0xFFFFE599),
                        Color(0xFF3B82F6),
                        Color(0xFF10B981),
                        Color(0xFFF59E0B)
                    )
                    val outerLayers = if (isMiniPreview) 6 else 9
                    for (i in outerLayers downTo 1) {
                        val expand = (i * if (isMiniPreview) 1.6f else 1.95f).dp.toPx()
                        val col = palette[(i - 1) % palette.size]
                        val alpha = (0.34f * auraPulse / (i * 0.52f)).coerceIn(0.06f, 0.40f)
                        drawRoundRect(
                            color = col.copy(alpha = alpha),
                            topLeft = Offset(inset - expand, inset - expand),
                            size = Size(rectW + expand * 2f, rectH + expand * 2f),
                            cornerRadius = CornerRadius(corner + expand, corner + expand),
                            style = Stroke(width = (expand * 1.4f).coerceAtLeast(2.3f))
                        )
                    }
                }

                template.hasThrone3DFx -> {
                    // Lvl 17: 8-layer obsidian-ruby-24K liquid gold throne aura!
                    val palette = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFFFD166),
                        Color(0xFFFB7185),
                        Color(0xFFF59E0B),
                        Color(0xFFE11D48),
                        Color(0xFFFFE599),
                        Color(0xFFBE123C),
                        Color(0xFFD97706)
                    )
                    val outerLayers = if (isMiniPreview) 5 else 8
                    for (i in outerLayers downTo 1) {
                        val expand = (i * if (isMiniPreview) 1.65f else 2.05f).dp.toPx()
                        val col = palette[(i - 1) % palette.size]
                        val alpha = (0.32f * auraPulse / (i * 0.54f)).coerceIn(0.06f, 0.38f)
                        drawRoundRect(
                            color = col.copy(alpha = alpha),
                            topLeft = Offset(inset - expand, inset - expand),
                            size = Size(rectW + expand * 2f, rectH + expand * 2f),
                            cornerRadius = CornerRadius(corner + expand, corner + expand),
                            style = Stroke(width = (expand * 1.4f).coerceAtLeast(2.2f))
                        )
                    }
                }

                template.hasEagleSupremeFx -> {
                    // Lvl 16: 7-layer explosive 24K liquid gold + sapphire lightning + pearl aura bursting outward!
                    val palette = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFFFD66B),
                        Color(0xFF7DD3FC),
                        Color(0xFFF59E0B),
                        Color(0xFF60A5FA),
                        Color(0xFFFFE599),
                        Color(0xFF38BDF8)
                    )
                    val outerLayers = if (isMiniPreview) 5 else 7
                    for (i in outerLayers downTo 1) {
                        val expand = (i * if (isMiniPreview) 1.75f else 2.3f).dp.toPx()
                        val col = palette[(i - 1) % palette.size]
                        val alpha = (0.31f * auraPulse / (i * 0.55f)).coerceIn(0.05f, 0.36f)
                        drawRoundRect(
                            color = col.copy(alpha = alpha),
                            topLeft = Offset(inset - expand, inset - expand),
                            size = Size(rectW + expand * 2f, rectH + expand * 2f),
                            cornerRadius = CornerRadius(corner + expand, corner + expand),
                            style = Stroke(width = (expand * 1.45f).coerceAtLeast(2.2f))
                        )
                    }
                }

                template.hasGalaxyOrbitFx -> {
                    // Lvl 15: 6-layer cosmic nebula sapphire + amethyst + teal + stardust gold aura!
                    val palette = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFF67E8F9),
                        Color(0xFFC084FC),
                        Color(0xFF2DD4BF),
                        Color(0xFFFFE599),
                        Color(0xFF6366F1)
                    )
                    val outerLayers = if (isMiniPreview) 4 else 6
                    for (i in outerLayers downTo 1) {
                        val expand = (i * if (isMiniPreview) 1.9f else 2.4f).dp.toPx()
                        val col = palette[(i - 1) % palette.size]
                        val alpha = (0.27f * auraPulse / (i * 0.58f)).coerceIn(0.05f, 0.32f)
                        drawRoundRect(
                            color = col.copy(alpha = alpha),
                            topLeft = Offset(inset - expand, inset - expand),
                            size = Size(rectW + expand * 2f, rectH + expand * 2f),
                            cornerRadius = CornerRadius(corner + expand, corner + expand),
                            style = Stroke(width = (expand * 1.45f).coerceAtLeast(2.2f))
                        )
                    }
                }

                template.hasLionSupremeFx -> {
                    // Lvl 14: 6-layer explosive solar gold + crimson + diamond-white aura bursting outside frame!
                    val palette = listOf(
                        Color(0xFFFFF3C4),
                        Color(0xFFFFD166),
                        Color(0xFFFF9F1C),
                        Color(0xFFFF4D6D),
                        Color(0xFFB5179E),
                        Color(0xFFFFB703)
                    )
                    val outerLayers = if (isMiniPreview) 4 else 6
                    for (i in outerLayers downTo 1) {
                        val expand = (i * if (isMiniPreview) 1.9f else 2.5f).dp.toPx()
                        val col = palette[(i - 1) % palette.size]
                        val alpha = (0.28f * auraPulse / (i * 0.58f)).coerceIn(0.05f, 0.34f)
                        drawRoundRect(
                            color = col.copy(alpha = alpha),
                            topLeft = Offset(inset - expand, inset - expand),
                            size = Size(rectW + expand * 2f, rectH + expand * 2f),
                            cornerRadius = CornerRadius(corner + expand, corner + expand),
                            style = Stroke(width = (expand * 1.45f).coerceAtLeast(2.2f))
                        )
                    }
                }

                template.hasLibraScales -> {
                    // Lvl 13: 5-layer prismatic celestial gold + violet + cyan + pearl aura!
                    val palette = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFFFE599),
                        Color(0xFFC084FC),
                        Color(0xFF38BDF8),
                        Color(0xFFA855F7)
                    )
                    val outerLayers = if (isMiniPreview) 4 else 5
                    for (i in outerLayers downTo 1) {
                        val expand = (i * if (isMiniPreview) 2.0f else 2.6f).dp.toPx()
                        val col = palette[(i - 1) % palette.size]
                        val alpha = (0.24f * auraPulse / (i * 0.62f)).coerceIn(0.04f, 0.28f)
                        drawRoundRect(
                            color = col.copy(alpha = alpha),
                            topLeft = Offset(inset - expand, inset - expand),
                            size = Size(rectW + expand * 2f, rectH + expand * 2f),
                            cornerRadius = CornerRadius(corner + expand, corner + expand),
                            style = Stroke(width = (expand * 1.4f).coerceAtLeast(2f))
                        )
                    }
                }

                else -> {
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
            }
        }

        // 2. RACING PRISMATIC / SOLAR / GALAXY / LIGHTNING COMET RIBBONS (Lvl 13 -> 16!)
        if (template.hasPrismaticBling) {
            val cometCount = when {
                template.hasQueenCrown3DFx -> 6
                template.hasKingCrown3DFx -> 5
                template.hasThrone3DFx -> 4
                template.hasEagleSupremeFx -> 4
                template.hasGalaxyOrbitFx -> 3
                template.hasLionSupremeFx -> 3
                else -> 2
            }
            val trailSteps = if (isMiniPreview) 14 else 22
            val trailLen = if (template.level >= 17) 0.21f else if (template.hasEagleSupremeFx) 0.19f else if (template.hasLionSupremeFx || template.hasGalaxyOrbitFx) 0.18f else 0.15f
            for (c in 0 until cometCount) {
                val headT = if (c % 2 == 0) {
                    (orbitProgress + c.toFloat() / cometCount) % 1f
                } else {
                    ((1f - orbitProgress) + c.toFloat() / cometCount) % 1f
                }
                val cometColor = when {
                    template.hasQueenCrown3DFx -> listOf(Color(0xFFFBCFE8), Color(0xFFFFFFFF), Color(0xFF7DD3FC), Color(0xFFD8B4FE), Color(0xFFFFE599), Color(0xFFF472B6))[c % 6]
                    template.hasKingCrown3DFx -> listOf(Color(0xFFFFD66B), Color(0xFF60A5FA), Color(0xFF34D399), Color(0xFFFB7185), Color(0xFFFFFFFF))[c % 5]
                    template.hasThrone3DFx -> listOf(Color(0xFFFFD166), Color(0xFFFB7185), Color(0xFFFFFFFF), Color(0xFFF59E0B))[c % 4]
                    template.hasEagleSupremeFx -> listOf(Color(0xFFFFD66B), Color(0xFF7DD3FC), Color(0xFFFFFFFF), Color(0xFFF59E0B))[c % 4]
                    template.hasGalaxyOrbitFx -> listOf(Color(0xFF67E8F9), Color(0xFFC084FC), Color(0xFFFFE599))[c % 3]
                    template.hasLionSupremeFx -> listOf(Color(0xFFFFD166), Color(0xFFFF4D6D), Color(0xFFFFF3C4))[c % 3]
                    else -> listOf(Color(0xFFFFE599), Color(0xFF7DD3FC))[c % 2]
                }
                for (s in trailSteps downTo 0) {
                    val frac = s.toFloat() / trailSteps.toFloat()
                    val t = if (c % 2 == 0) {
                        ((headT - frac * trailLen) % 1f + 1f) % 1f
                    } else {
                        ((headT + frac * trailLen) % 1f + 1f) % 1f
                    }
                    val (pt, _) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, t)
                    val radius = (if (isMiniPreview) 2.5f else 4.2f).dp.toPx() * (1f - frac * 0.78f)
                    drawCircle(
                        color = cometColor.copy(alpha = (0.72f * (1f - frac)).coerceIn(0.05f, 0.72f)),
                        radius = radius,
                        center = pt
                    )
                }
                val (headPt, _) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, headT)
                drawEightPointBling(
                    center = headPt,
                    radius = (if (isMiniPreview) 5.5f else 9.5f).dp.toPx() * auraPulse,
                    primary = cometColor,
                    core = Color.White
                )
            }
        }

        // 3. ORBITING DIAMOND BLING-BLING around perimeter (Lvl 8 -> 16)
        if (template.hasOrbitingDiamonds) {
            val diamondCount = when {
                template.hasQueenCrown3DFx -> 14
                template.hasKingCrown3DFx -> 12
                template.hasThrone3DFx -> 11
                template.hasEagleSupremeFx -> 10
                template.hasGalaxyOrbitFx -> 8
                template.hasLionSupremeFx -> 8
                template.hasLibraScales -> 6
                template.level >= 11 -> 4
                else -> 2
            }
            for (i in 0 until diamondCount) {
                val speedMul = if (template.hasPrismaticBling) 1.15f else 1f
                val t = (orbitProgress * speedMul + i.toFloat() / diamondCount) % 1f
                val (pos, _) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, t)
                val tw = 0.45f + 0.55f * ((sin(pulseAngle * 2.5f + i * 1.6f) + 1f) / 2f)
                val sz = (if (isMiniPreview) 4.8f else 8.8f).dp.toPx() * (0.72f + 0.38f * tw)
                val tint = when {
                    template.hasQueenCrown3DFx -> listOf(Color(0xFFFBCFE8), Color(0xFFFFFFFF), Color(0xFFD8B4FE), Color(0xFF7DD3FC), Color(0xFFFFE599))[i % 5]
                    template.hasKingCrown3DFx -> listOf(Color(0xFFFFD66B), Color(0xFF60A5FA), Color(0xFF34D399), Color(0xFFFB7185), Color.White)[i % 5]
                    template.hasThrone3DFx -> if (i % 3 == 0) Color(0xFFFB7185) else if (i % 3 == 1) Color(0xFFFFD166) else Color.White
                    template.hasEagleSupremeFx -> if (i % 3 == 0) Color(0xFF7DD3FC) else if (i % 3 == 1) Color(0xFFFFD66B) else Color.White
                    template.hasGalaxyOrbitFx -> listOf(Color(0xFF67E8F9), Color(0xFFC084FC), Color(0xFFFFE599))[i % 3]
                    template.hasLionSupremeFx -> if (i % 3 == 0) Color(0xFFFF4D6D) else Color(0xFFFFE599)
                    template.hasLibraScales -> when (i % 3) {
                        0 -> Color(0xFFFFE599)
                        1 -> Color(0xFF7DD3FC)
                        else -> Color(0xFFD8B4FE)
                    }
                    else -> template.particleSecondary
                }
                if (template.hasPrismaticBling && i % 2 == 0) {
                    drawEightPointBling(pos, sz, tint.copy(alpha = 0.94f * tw), Color.White.copy(alpha = 0.98f * tw))
                } else {
                    drawDiamondStar(pos, sz, tint.copy(alpha = 0.92f * tw))
                    drawDiamondStar(pos, sz * 0.55f, Color.White.copy(alpha = 0.95f * tw))
                }
            }
        }

        // 4. ANIMATED FLAPPING BUTTERFLY (Lvl 7 & 10)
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

        // 5. ANIMATED SERPENTINE DRAGON (Lvl 11 Crystal & Lvl 12 24K Golden Dragon)
        if (template.hasMovingDragon) {
            val segments = if (isMiniPreview) 18 else 26
            val trailLength = if (template.level == 12) 0.24f else 0.19f
            val bodyBase = if (template.level == 12) Color(0xFFFFD66B) else Color(0xFF7DD3FC)
            val coreBright = if (template.level == 12) Color(0xFFFFF7D1) else Color(0xFFFFFFFF)
            val emberColor = if (template.level == 12) Color(0xFFFF9F1C) else Color(0xFF38BDF8)

            for (s in segments downTo 1) {
                val frac = s.toFloat() / segments.toFloat()
                val t = ((orbitProgress - frac * trailLength) % 1f + 1f) % 1f
                val (basePos, tangent) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, t)
                val nx = -tangent.y
                val ny = tangent.x
                val wave = sin(frac * 12f - pulseAngle * 2f) * (if (isMiniPreview) 2.2f else 4.2f).dp.toPx() * (1f - frac * 0.4f)
                val segPos = Offset(basePos.x + nx * wave, basePos.y + ny * wave)

                val bodyRadius = ((if (isMiniPreview) 3.4f else 5.8f).dp.toPx()) * (1f - frac * 0.72f)
                drawCircle(
                    color = emberColor.copy(alpha = 0.26f * (1f - frac * 0.5f)),
                    radius = bodyRadius * 2.15f,
                    center = segPos
                )
                drawCircle(
                    color = bodyBase.copy(alpha = 0.92f - frac * 0.35f),
                    radius = bodyRadius,
                    center = segPos
                )
                if (s % 2 == 0) {
                    drawCircle(
                        color = coreBright.copy(alpha = 0.85f * (1f - frac * 0.6f)),
                        radius = bodyRadius * 0.42f,
                        center = segPos
                    )
                }
            }

            val (headPos, headTan) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, orbitProgress)
            val headAngleDeg = atan2(headTan.y, headTan.x) * (180f / PI.toFloat())
            val headScale = (if (isMiniPreview) 5.5f else 9.5f).dp.toPx()

            rotate(degrees = headAngleDeg, pivot = headPos) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(coreBright.copy(alpha = 0.8f), emberColor.copy(alpha = 0.35f), Color.Transparent),
                        center = headPos,
                        radius = headScale * 2.2f
                    ),
                    center = headPos,
                    radius = headScale * 2.2f
                )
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

                val eyeColor = if (template.level == 12) Color(0xFFFF4500) else Color(0xFFFFFFFF)
                drawCircle(color = eyeColor, radius = headScale * 0.18f, center = Offset(headPos.x + headScale * 0.22f, headPos.y - headScale * 0.26f))
                drawCircle(color = eyeColor, radius = headScale * 0.18f, center = Offset(headPos.x + headScale * 0.22f, headPos.y + headScale * 0.26f))
                drawCircle(color = Color.White, radius = headScale * 0.08f, center = Offset(headPos.x + headScale * 0.25f, headPos.y - headScale * 0.26f))
                drawCircle(color = Color.White, radius = headScale * 0.08f, center = Offset(headPos.x + headScale * 0.25f, headPos.y + headScale * 0.26f))
            }
        }

        // 6. ANIMATED CELESTIAL LIBRA SCALES CREST (Lvl 13 Mythic!)
        if (template.hasLibraScales) {
            val scaleSize = (if (isMiniPreview) 8.5f else 14.5f).dp.toPx()
            val anchor = Offset(inset + rectW * 0.50f, inset + 1.dp.toPx())
            val swayDeg = sin(pulseAngle) * 7.5f
            drawCelestialLibraCrest(
                center = anchor,
                sizePx = scaleSize,
                tiltDeg = swayDeg,
                pulse = auraPulse
            )
        }

        // 7. ANIMATED SUPREME ROYAL CROWN & SOLAR EMBLEM (Lvl 14 Lion King Supreme!)
        if (template.hasLionSupremeFx) {
            val crownSize = (if (isMiniPreview) 8.5f else 14.5f).dp.toPx()
            val anchor = Offset(inset + rectW * 0.50f, inset + 0.5.dp.toPx())
            val floatY = sin(pulseAngle * 1.4f) * (if (isMiniPreview) 1.5f else 2.6f).dp.toPx()
            drawSupremeRoyalCrownCrest(
                center = Offset(anchor.x, anchor.y + floatY),
                sizePx = crownSize,
                pulse = auraPulse
            )
            val corners = listOf(
                Offset(inset + 4.dp.toPx(), inset + 4.dp.toPx()),
                Offset(inset + rectW - 4.dp.toPx(), inset + 4.dp.toPx()),
                Offset(inset + 4.dp.toPx(), inset + rectH - 4.dp.toPx()),
                Offset(inset + rectW - 4.dp.toPx(), inset + rectH - 4.dp.toPx())
            )
            corners.forEachIndexed { idx, pt ->
                val tw = 0.55f + 0.45f * ((sin(pulseAngle * 3f + idx * 1.57f) + 1f) / 2f)
                drawEightPointBling(
                    center = pt,
                    radius = (if (isMiniPreview) 5.5f else 10f).dp.toPx() * tw,
                    primary = if (idx % 2 == 0) Color(0xFFFFD166) else Color(0xFFFF4D6D),
                    core = Color.White
                )
            }
        }

        // 8. ANIMATED RINGED GALAXY PLANET & COSMIC CONSTELLATION ORBIT (Lvl 15 Galaksi Nebula!)
        if (template.hasGalaxyOrbitFx) {
            val (planetPos, _) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, (orbitProgress + 0.12f) % 1f)
            val pRadius = (if (isMiniPreview) 4.2f else 6.8f).dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFFFFF).copy(alpha = 0.8f), Color(0xFFC084FC).copy(alpha = 0.45f), Color.Transparent),
                    center = planetPos,
                    radius = pRadius * 2.5f
                ),
                center = planetPos,
                radius = pRadius * 2.5f
            )
            rotate(degrees = -22f + sin(pulseAngle) * 6f, pivot = planetPos) {
                drawOval(
                    color = Color(0xFFFFE599).copy(alpha = 0.85f),
                    topLeft = Offset(planetPos.x - pRadius * 1.9f, planetPos.y - pRadius * 0.55f),
                    size = Size(pRadius * 3.8f, pRadius * 1.1f),
                    style = Stroke(width = (if (isMiniPreview) 1.2f else 1.8f).dp.toPx())
                )
            }
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF67E8F9), Color(0xFF6366F1), Color(0xFF312E81)),
                    center = Offset(planetPos.x - pRadius * 0.25f, planetPos.y - pRadius * 0.25f),
                    radius = pRadius * 1.3f
                ),
                center = planetPos,
                radius = pRadius
            )
        }

        // 9. ANIMATED SOARING GOLDEN ROYAL EAGLE CREST + LIGHTNING ARCS (Lvl 16 Elang Emas Maharaja!)
        if (template.hasEagleSupremeFx) {
            val eagleSize = (if (isMiniPreview) 10.5f else 18f).dp.toPx()
            val anchor = Offset(inset + rectW * 0.50f, inset + 0.5.dp.toPx())
            val hoverY = sin(pulseAngle * 1.8f) * (if (isMiniPreview) 1.6f else 3f).dp.toPx()
            val wingFlap = 0.58f + 0.42f * sin(pulseAngle * 4.5f)
            drawSoaringRoyalEagleCrest(
                center = Offset(anchor.x, anchor.y + hoverY),
                sizePx = eagleSize,
                wingFlap = wingFlap,
                pulse = auraPulse
            )
            // Crackling sapphire-gold lightning arcs dancing near top-left and bottom-right border edges
            val arcs = listOf(
                Pair(Offset(inset + 6.dp.toPx(), inset + 12.dp.toPx()), Offset(inset + rectW * 0.22f, inset - 3.dp.toPx())),
                Pair(Offset(inset + rectW - 6.dp.toPx(), inset + rectH - 12.dp.toPx()), Offset(inset + rectW * 0.78f, inset + rectH + 3.dp.toPx()))
            )
            arcs.forEachIndexed { idx, (start, end) ->
                val jitter = sin(pulseAngle * 9f + idx * 2.5f) * 3.5.dp.toPx()
                val mid = Offset((start.x + end.x) / 2f + jitter, (start.y + end.y) / 2f - jitter * 0.6f)
                val bolt = Path().apply {
                    moveTo(start.x, start.y)
                    lineTo(mid.x, mid.y)
                    lineTo(end.x, end.y)
                }
                drawPath(
                    bolt,
                    color = if (idx == 0) Color(0xFF7DD3FC).copy(alpha = 0.85f * auraPulse) else Color(0xFFFFD66B).copy(alpha = 0.88f * auraPulse),
                    style = Stroke(width = (if (isMiniPreview) 1.1f else 1.7f).dp.toPx(), cap = StrokeCap.Round)
                )
            }
            val corners = listOf(
                Offset(inset + 3.dp.toPx(), inset + 3.dp.toPx()),
                Offset(inset + rectW - 3.dp.toPx(), inset + 3.dp.toPx()),
                Offset(inset + 3.dp.toPx(), inset + rectH - 3.dp.toPx()),
                Offset(inset + rectW - 3.dp.toPx(), inset + rectH - 3.dp.toPx())
            )
            corners.forEachIndexed { idx, pt ->
                val tw = 0.60f + 0.40f * ((sin(pulseAngle * 3.8f + idx * 1.57f) + 1f) / 2f)
                drawEightPointBling(
                    center = pt,
                    radius = (if (isMiniPreview) 6.2f else 11f).dp.toPx() * tw,
                    primary = if (idx % 2 == 0) Color(0xFFFFD66B) else Color(0xFF7DD3FC),
                    core = Color.White
                )
            }
        }

        // 10. ANIMATED 3D THRONE / KING CROWN / QUEEN TIARA CRESTS + Z-DEPTH RINGS (Lvl 17 -> 19!)
        if (template.hasThrone3DFx || template.hasKingCrown3DFx || template.hasQueenCrown3DFx) {
            val anchor = Offset(inset + rectW * 0.50f, inset + 0.5.dp.toPx())
            val floatY = sin(pulseAngle * 1.6f) * (if (isMiniPreview) 1.8f else 3.2f).dp.toPx()
            val crestSize = (if (isMiniPreview) 10.5f else 17f).dp.toPx()

            // True 3D orbiting jewels with Z-depth foreshortening (scale + alpha change smoothly front/back!)
            val centerOrb = Offset(inset + rectW * 0.77f, inset + rectH * 0.50f)
            val rx = rectW * 0.25f
            val ry = rectH * 0.16f
            val orbCount = when {
                template.hasQueenCrown3DFx -> 6
                template.hasKingCrown3DFx -> 4
                else -> 3
            }
            val orbColors = when {
                template.hasQueenCrown3DFx -> listOf(Color(0xFFFBCFE8), Color(0xFFD8B4FE), Color(0xFF7DD3FC), Color(0xFFFFE599), Color.White, Color(0xFFF472B6))
                template.hasKingCrown3DFx -> listOf(Color(0xFFFFD66B), Color(0xFF60A5FA), Color(0xFF34D399), Color(0xFFFB7185))
                else -> listOf(Color(0xFFFFD166), Color(0xFFFB7185), Color(0xFFFFF3C4))
            }
            for (o in 0 until orbCount) {
                val theta = orbitProgress * 2f * PI.toFloat() + (o.toFloat() / orbCount) * 2f * PI.toFloat()
                val zDepth = (sin(theta) + 1f) / 2f // 0 = far back, 1 = close front
                val ox = centerOrb.x + cos(theta) * rx
                val oy = centerOrb.y + sin(theta) * ry
                val rad = ((if (isMiniPreview) 3.5f else 6.0f).dp.toPx()) * (0.55f + 0.75f * zDepth)
                drawEightPointBling(
                    center = Offset(ox, oy),
                    radius = rad,
                    primary = orbColors[o % orbColors.size].copy(alpha = 0.35f + 0.65f * zDepth),
                    core = Color.White.copy(alpha = 0.45f + 0.55f * zDepth)
                )
            }

            when {
                template.hasQueenCrown3DFx -> drawQueenTiara3DCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
                template.hasKingCrown3DFx -> drawKingCrown3DCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
                else -> drawThroneRubyCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
            }

            val corners = listOf(
                Offset(inset + 2.dp.toPx(), inset + 2.dp.toPx()),
                Offset(inset + rectW - 2.dp.toPx(), inset + 2.dp.toPx()),
                Offset(inset + 2.dp.toPx(), inset + rectH - 2.dp.toPx()),
                Offset(inset + rectW - 2.dp.toPx(), inset + rectH - 2.dp.toPx())
            )
            corners.forEachIndexed { idx, pt ->
                val tw = 0.65f + 0.35f * ((sin(pulseAngle * 4f + idx * 1.57f) + 1f) / 2f)
                drawEightPointBling(
                    center = pt,
                    radius = (if (isMiniPreview) 6.6f else 12.5f).dp.toPx() * tw,
                    primary = orbColors[idx % orbColors.size],
                    core = Color.White
                )
            }
        }
    }
}

private fun DrawScope.drawThroneRubyCrest(center: Offset, sizePx: Float, pulse: Float) {
    val gold = Color(0xFFFFD166)
    val ruby = Color(0xFFE11D48)
    val bright = Color(0xFFFFF3C4)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(bright.copy(alpha = 0.85f * pulse), ruby.copy(alpha = 0.48f * pulse), gold.copy(alpha = 0.25f), Color.Transparent),
            center = center,
            radius = sizePx * 2.1f
        ),
        center = center,
        radius = sizePx * 2.1f
    )
    // Ornate royal throne backrest arch silhouette + ruby diamond gem
    val arch = Path().apply {
        moveTo(center.x - sizePx * 0.72f, center.y + sizePx * 0.45f)
        lineTo(center.x - sizePx * 0.82f, center.y - sizePx * 0.15f)
        quadraticTo(center.x, center.y - sizePx * 1.15f, center.x + sizePx * 0.82f, center.y - sizePx * 0.15f)
        lineTo(center.x + sizePx * 0.72f, center.y + sizePx * 0.45f)
        close()
    }
    drawPath(arch, color = ruby)
    drawPath(arch, color = gold, style = Stroke(width = (sizePx * 0.14f).coerceAtLeast(1.8f)))
    drawDiamondStar(Offset(center.x, center.y - sizePx * 0.18f), sizePx * 0.36f * pulse, bright)
    drawEightPointBling(Offset(center.x, center.y - sizePx * 0.78f), sizePx * 0.34f * pulse, gold, Color.White)
}

private fun DrawScope.drawKingCrown3DCrest(center: Offset, sizePx: Float, pulse: Float) {
    val gold = Color(0xFFFFD66B)
    val sapphire = Color(0xFF60A5FA)
    val emerald = Color(0xFF34D399)
    val ruby = Color(0xFFFB7185)
    val bright = Color(0xFFFFF7D1)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(bright.copy(alpha = 0.90f * pulse), gold.copy(alpha = 0.55f * pulse), sapphire.copy(alpha = 0.30f), Color.Transparent),
            center = center,
            radius = sizePx * 2.2f
        ),
        center = center,
        radius = sizePx * 2.2f
    )
    // Imperial domed arches
    val base = Path().apply {
        moveTo(center.x - sizePx * 1.1f, center.y + sizePx * 0.38f)
        cubicTo(center.x - sizePx * 1.25f, center.y - sizePx * 0.65f, center.x - sizePx * 0.35f, center.y - sizePx * 0.85f, center.x, center.y - sizePx * 0.92f)
        cubicTo(center.x + sizePx * 0.35f, center.y - sizePx * 0.85f, center.x + sizePx * 1.25f, center.y - sizePx * 0.65f, center.x + sizePx * 1.1f, center.y + sizePx * 0.38f)
        close()
    }
    drawPath(base, color = gold)
    drawPath(base, color = bright, style = Stroke(width = (sizePx * 0.12f).coerceAtLeast(1.6f)))
    // Sapphire, Ruby & Emerald jewels along the band
    drawCircle(color = sapphire, radius = sizePx * 0.18f, center = Offset(center.x - sizePx * 0.52f, center.y + sizePx * 0.08f))
    drawCircle(color = ruby, radius = sizePx * 0.22f, center = Offset(center.x, center.y + sizePx * 0.06f))
    drawCircle(color = emerald, radius = sizePx * 0.18f, center = Offset(center.x + sizePx * 0.52f, center.y + sizePx * 0.08f))
    // Summit radiant diamond orb
    drawEightPointBling(Offset(center.x, center.y - sizePx * 0.96f), sizePx * 0.44f * pulse, sapphire, Color.White)
}

private fun DrawScope.drawQueenTiara3DCrest(center: Offset, sizePx: Float, pulse: Float) {
    val roseGold = Color(0xFFFBCFE8)
    val platinum = Color(0xFFFFFFFF)
    val amethyst = Color(0xFFD8B4FE)
    val cyan = Color(0xFF7DD3FC)
    val pink = Color(0xFFF472B6)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(platinum.copy(alpha = 0.95f * pulse), roseGold.copy(alpha = 0.58f * pulse), amethyst.copy(alpha = 0.34f), cyan.copy(alpha = 0.20f), Color.Transparent),
            center = center,
            radius = sizePx * 2.4f
        ),
        center = center,
        radius = sizePx * 2.4f
    )
    val tiara = Path().apply {
        moveTo(center.x - sizePx * 1.25f, center.y + sizePx * 0.36f)
        lineTo(center.x - sizePx * 1.1f, center.y - sizePx * 0.25f)
        lineTo(center.x - sizePx * 0.65f, center.y + sizePx * 0.04f)
        lineTo(center.x - sizePx * 0.48f, center.y - sizePx * 0.52f)
        lineTo(center.x - sizePx * 0.22f, center.y - sizePx * 0.10f)
        lineTo(center.x, center.y - sizePx * 1.02f)
        lineTo(center.x + sizePx * 0.22f, center.y - sizePx * 0.10f)
        lineTo(center.x + sizePx * 0.48f, center.y - sizePx * 0.52f)
        lineTo(center.x + sizePx * 0.65f, center.y + sizePx * 0.04f)
        lineTo(center.x + sizePx * 1.1f, center.y - sizePx * 0.25f)
        lineTo(center.x + sizePx * 1.25f, center.y + sizePx * 0.36f)
        close()
    }
    drawPath(tiara, color = roseGold)
    drawPath(tiara, color = platinum, style = Stroke(width = (sizePx * 0.11f).coerceAtLeast(1.6f)))
    // Pearls, pink diamond & amethyst jewels
    drawCircle(color = pink, radius = sizePx * 0.21f, center = Offset(center.x, center.y - sizePx * 0.08f))
    drawCircle(color = amethyst, radius = sizePx * 0.15f, center = Offset(center.x - sizePx * 0.55f, center.y + sizePx * 0.08f))
    drawCircle(color = cyan, radius = sizePx * 0.15f, center = Offset(center.x + sizePx * 0.55f, center.y + sizePx * 0.08f))
    // Summit holographic starlight diamond
    drawEightPointBling(Offset(center.x, center.y - sizePx * 1.06f), sizePx * 0.50f * pulse, pink, Color.White)
    drawEightPointBling(Offset(center.x - sizePx * 0.48f, center.y - sizePx * 0.54f), sizePx * 0.26f * pulse, cyan, Color.White)
    drawEightPointBling(Offset(center.x + sizePx * 0.48f, center.y - sizePx * 0.54f), sizePx * 0.26f * pulse, amethyst, Color.White)
}

private fun DrawScope.drawSoaringRoyalEagleCrest(
    center: Offset,
    sizePx: Float,
    wingFlap: Float,
    pulse: Float
) {
    val gold = Color(0xFFFFD66B)
    val bright = Color(0xFFFFF7D1)
    val sapphire = Color(0xFF7DD3FC)

    // Radiant aura behind soaring eagle
    drawCircle(
        brush = Brush.radialGradient(
            listOf(bright.copy(alpha = 0.90f * pulse), gold.copy(alpha = 0.55f * pulse), sapphire.copy(alpha = 0.28f), Color.Transparent),
            center = center,
            radius = sizePx * 2.0f
        ),
        center = center,
        radius = sizePx * 2.0f
    )
    val lift = wingFlap * sizePx * 0.55f
    // Sculpted left & right soaring eagle wings with diamond wingtips
    val leftWing = Path().apply {
        moveTo(center.x, center.y)
        cubicTo(
            center.x - sizePx * 0.65f, center.y - sizePx * 0.95f * wingFlap,
            center.x - sizePx * 1.45f, center.y - lift * 1.1f,
            center.x - sizePx * 1.75f, center.y - lift * 0.45f
        )
        lineTo(center.x - sizePx * 1.15f, center.y + sizePx * 0.08f)
        lineTo(center.x - sizePx * 0.55f, center.y + sizePx * 0.20f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(center.x, center.y)
        cubicTo(
            center.x + sizePx * 0.65f, center.y - sizePx * 0.95f * wingFlap,
            center.x + sizePx * 1.45f, center.y - lift * 1.1f,
            center.x + sizePx * 1.75f, center.y - lift * 0.45f
        )
        lineTo(center.x + sizePx * 1.15f, center.y + sizePx * 0.08f)
        lineTo(center.x + sizePx * 0.55f, center.y + sizePx * 0.20f)
        close()
    }
    drawPath(leftWing, color = gold)
    drawPath(rightWing, color = gold)
    drawPath(leftWing, color = sapphire.copy(alpha = 0.8f), style = Stroke(width = (sizePx * 0.08f).coerceAtLeast(1.2f)))
    drawPath(rightWing, color = sapphire.copy(alpha = 0.8f), style = Stroke(width = (sizePx * 0.08f).coerceAtLeast(1.2f)))

    // Tail fan + royal head core
    val tail = Path().apply {
        moveTo(center.x, center.y + sizePx * 0.08f)
        lineTo(center.x - sizePx * 0.28f, center.y + sizePx * 0.62f)
        lineTo(center.x, center.y + sizePx * 0.48f)
        lineTo(center.x + sizePx * 0.28f, center.y + sizePx * 0.62f)
        close()
    }
    drawPath(tail, color = bright)
    drawCircle(color = gold, radius = sizePx * 0.24f, center = Offset(center.x, center.y - sizePx * 0.04f))
    drawEightPointBling(Offset(center.x, center.y - sizePx * 0.14f), sizePx * 0.34f * pulse, sapphire, Color.White)
}

private fun DrawScope.drawCelestialLibraCrest(
    center: Offset,
    sizePx: Float,
    tiltDeg: Float,
    pulse: Float
) {
    val gold = Color(0xFFFFE599)
    val violet = Color(0xFFC084FC)
    val cyan = Color(0xFF7DD3FC)

    // Radiating halo behind crest
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.White.copy(alpha = 0.72f * pulse), violet.copy(alpha = 0.42f * pulse), cyan.copy(alpha = 0.22f), Color.Transparent),
            center = center,
            radius = sizePx * 1.95f
        ),
        center = center,
        radius = sizePx * 1.95f
    )
    // Pillar
    drawLine(
        color = gold,
        start = Offset(center.x, center.y - sizePx * 0.85f),
        end = Offset(center.x, center.y + sizePx * 0.72f),
        strokeWidth = (sizePx * 0.14f).coerceAtLeast(1.8f),
        cap = StrokeCap.Round
    )
    // Tilting beam + crystal weighing pans
    rotate(degrees = tiltDeg, pivot = Offset(center.x, center.y - sizePx * 0.42f)) {
        val beamY = center.y - sizePx * 0.42f
        val span = sizePx * 1.15f
        drawLine(
            color = gold,
            start = Offset(center.x - span, beamY),
            end = Offset(center.x + span, beamY),
            strokeWidth = (sizePx * 0.13f).coerceAtLeast(1.6f),
            cap = StrokeCap.Round
        )
        listOf(-span, span).forEachIndexed { idx, dx ->
            val topPt = Offset(center.x + dx, beamY)
            val panY = beamY + sizePx * 0.72f
            drawLine(color = Color.White.copy(alpha = 0.85f), start = topPt, end = Offset(topPt.x - sizePx * 0.34f, panY), strokeWidth = 1.dp.toPx())
            drawLine(color = Color.White.copy(alpha = 0.85f), start = topPt, end = Offset(topPt.x + sizePx * 0.34f, panY), strokeWidth = 1.dp.toPx())
            val panPath = Path().apply {
                moveTo(topPt.x - sizePx * 0.38f, panY)
                quadraticTo(topPt.x, panY + sizePx * 0.32f, topPt.x + sizePx * 0.38f, panY)
                close()
            }
            drawPath(panPath, color = if (idx == 0) cyan else gold)
        }
    }
    // Central glowing gem fulcrum
    drawDiamondStar(Offset(center.x, center.y - sizePx * 0.42f), sizePx * 0.38f, Color.White)
    drawCircle(color = violet, radius = sizePx * 0.16f, center = Offset(center.x, center.y - sizePx * 0.42f))
}

private fun DrawScope.drawSupremeRoyalCrownCrest(
    center: Offset,
    sizePx: Float,
    pulse: Float
) {
    val gold = Color(0xFFFFD166)
    val ruby = Color(0xFFFF4D6D)
    val bright = Color(0xFFFFF7D1)

    // Blazing royal halo behind crown
    drawCircle(
        brush = Brush.radialGradient(
            listOf(bright.copy(alpha = 0.88f * pulse), gold.copy(alpha = 0.50f * pulse), ruby.copy(alpha = 0.25f), Color.Transparent),
            center = center,
            radius = sizePx * 2.15f
        ),
        center = center,
        radius = sizePx * 2.15f
    )
    // Crown silhouette
    val crown = Path().apply {
        moveTo(center.x - sizePx * 1.1f, center.y + sizePx * 0.35f)
        lineTo(center.x - sizePx * 1.25f, center.y - sizePx * 0.42f)
        lineTo(center.x - sizePx * 0.55f, center.y - sizePx * 0.02f)
        lineTo(center.x, center.y - sizePx * 0.88f)
        lineTo(center.x + sizePx * 0.55f, center.y - sizePx * 0.02f)
        lineTo(center.x + sizePx * 1.25f, center.y - sizePx * 0.42f)
        lineTo(center.x + sizePx * 1.1f, center.y + sizePx * 0.35f)
        close()
    }
    drawPath(crown, color = gold)
    drawPath(crown, color = bright, style = Stroke(width = (sizePx * 0.11f).coerceAtLeast(1.4f)))
    // Glowing ruby & white diamonds studded across the crown
    drawCircle(color = ruby, radius = sizePx * 0.20f, center = Offset(center.x, center.y + sizePx * 0.02f))
    drawCircle(color = Color.White, radius = sizePx * 0.08f, center = Offset(center.x - sizePx * 0.04f, center.y - sizePx * 0.03f))
    drawEightPointBling(Offset(center.x, center.y - sizePx * 0.90f), sizePx * 0.36f * pulse, gold, Color.White)
    drawCircle(color = bright, radius = sizePx * 0.13f, center = Offset(center.x - sizePx * 1.22f, center.y - sizePx * 0.42f))
    drawCircle(color = bright, radius = sizePx * 0.13f, center = Offset(center.x + sizePx * 1.22f, center.y - sizePx * 0.42f))
}

private fun DrawScope.drawEightPointBling(
    center: Offset,
    radius: Float,
    primary: Color,
    core: Color
) {
    drawDiamondStar(center, radius, primary)
    rotate(degrees = 45f, pivot = center) {
        drawDiamondStar(center, radius * 0.72f, primary.copy(alpha = 0.85f))
    }
    drawCircle(color = core, radius = radius * 0.22f, center = center)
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
        drawCircle(color = primary.copy(alpha = 0.28f), radius = sizePx * 1.4f, center = center)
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

private fun DrawScope.drawRoyalCornerFiligreeInner(w: Float, h: Float, color: Color) {
    val len = 14.dp.toPx()
    val pad = 13.dp.toPx()
    val stroke = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)

    val corners = listOf(
        Triple(Offset(pad, pad), 1f, 1f),
        Triple(Offset(w - pad, pad), -1f, 1f),
        Triple(Offset(pad, h - pad), 1f, -1f),
        Triple(Offset(w - pad, h - pad), -1f, -1f)
    )
    corners.forEach { (origin, dx, dy) ->
        val path = Path().apply {
            moveTo(origin.x + dx * len, origin.y)
            lineTo(origin.x, origin.y)
            lineTo(origin.x, origin.y + dy * len)
        }
        drawPath(path, color = color, style = stroke)
    }
}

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

    if (d <= straightW) return Offset(left + r + d, top) to Offset(1f, 0f)
    d -= straightW
    if (d <= arcLen) {
        val a = -PI.toFloat() / 2f + (d / arcLen) * (PI.toFloat() / 2f)
        val cx = left + width - r
        val cy = top + r
        return Offset(cx + cos(a) * r, cy + sin(a) * r) to Offset(-sin(a), cos(a))
    }
    d -= arcLen
    if (d <= straightH) return Offset(left + width, top + r + d) to Offset(0f, 1f)
    d -= straightH
    if (d <= arcLen) {
        val a = (d / arcLen) * (PI.toFloat() / 2f)
        val cx = left + width - r
        val cy = top + height - r
        return Offset(cx + cos(a) * r, cy + sin(a) * r) to Offset(-sin(a), cos(a))
    }
    d -= arcLen
    if (d <= straightW) return Offset(left + width - r - d, top + height) to Offset(-1f, 0f)
    d -= straightW
    if (d <= arcLen) {
        val a = PI.toFloat() / 2f + (d / arcLen) * (PI.toFloat() / 2f)
        val cx = left + r
        val cy = top + height - r
        return Offset(cx + cos(a) * r, cy + sin(a) * r) to Offset(-sin(a), cos(a))
    }
    d -= arcLen
    if (d <= straightH) return Offset(left, top + height - r - d) to Offset(0f, -1f)
    d -= straightH
    val a = PI.toFloat() + (d / arcLen.coerceAtLeast(1f)) * (PI.toFloat() / 2f)
    val cx = left + r
    val cy = top + r
    return Offset(cx + cos(a) * r, cy + sin(a) * r) to Offset(-sin(a), cos(a))
}
