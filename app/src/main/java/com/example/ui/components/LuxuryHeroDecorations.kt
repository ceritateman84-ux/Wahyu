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
                // Subtle delicate cosmic orbit arcs (uncluttered so nebula artwork shines)
                for (arm in 0..1) {
                    val path = Path()
                    val baseAngle = angle * 0.25f + arm * PI.toFloat()
                    for (step in 0..16) {
                        val frac = step / 16f
                        val r = frac * minOf(w, h) * 0.44f
                        val a = baseAngle + frac * 1.9f
                        val px = cx + cos(a) * r
                        val py = cy + sin(a) * r
                        if (step == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    drawPath(
                        path,
                        color = (if (arm == 0) Color(0xFF67E8F9) else Color(0xFFC084FC)).copy(alpha = 0.16f),
                        style = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                drawRoyalCornerFiligree(w, h, Color(0xFF7DD3FC).copy(alpha = 0.62f))
            }

            HeroMotif.ROYAL_GOLDEN_EAGLE -> {
                val cx = w * 0.76f
                val cy = h * 0.48f
                // Refined golden hairline halo ring around eagle artwork
                drawCircle(
                    color = Color(0xFFFFD66B).copy(alpha = 0.20f),
                    radius = minOf(w, h) * 0.44f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawRoyalCornerFiligree(w, h, Color(0xFFFFD66B).copy(alpha = 0.76f))
                drawRoyalCornerFiligreeInner(w, h, Color(0xFF7DD3FC).copy(alpha = 0.36f))
            }

            HeroMotif.ROYAL_GOLDEN_THRONE -> {
                val cx = w * 0.76f
                val cy = h * 0.50f
                // Serene concentric gold arches echoing royal architecture
                for (r in listOf(minOf(w, h) * 0.36f, minOf(w, h) * 0.50f)) {
                    drawCircle(
                        color = Color(0xFFFFD166).copy(alpha = 0.14f),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 0.9.dp.toPx())
                    )
                }
                drawRoyalCornerFiligree(w, h, Color(0xFFFFD166).copy(alpha = 0.80f))
                drawRoyalCornerFiligreeInner(w, h, Color(0xFFFB7185).copy(alpha = 0.38f))
            }

            HeroMotif.IMPERIAL_KING_CROWN -> {
                val cx = w * 0.77f
                val cy = h * 0.50f
                // Twin understated royal ellipse frames around the crown
                for (i in 0..1) {
                    rotate(degrees = (i * 22f - 11f) + sin(angle * 0.6f + i) * 4f, pivot = Offset(cx, cy)) {
                        drawOval(
                            color = (if (i == 0) Color(0xFFFFD66B) else Color(0xFF60A5FA)).copy(alpha = 0.20f),
                            topLeft = Offset(cx - w * 0.27f, cy - h * (0.17f + i * 0.08f)),
                            size = Size(w * 0.54f, h * (0.34f + i * 0.16f)),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
                drawRoyalCornerFiligree(w, h, Color(0xFFFFD66B).copy(alpha = 0.84f))
                drawRoyalCornerFiligreeInner(w, h, Color(0xFF60A5FA).copy(alpha = 0.42f))
            }

            HeroMotif.SUPREME_QUEEN_CROWN -> {
                val cx = w * 0.77f
                val cy = h * 0.50f
                // Graceful twin iridescent pearl rings + delicate floating glints
                val cols = listOf(Color(0xFFFBCFE8), Color(0xFFD8B4FE), Color(0xFFFFE599))
                for (i in 0..1) {
                    rotate(degrees = i * 32f + angle * 8f, pivot = Offset(cx, cy)) {
                        drawOval(
                            color = cols[i].copy(alpha = 0.22f),
                            topLeft = Offset(cx - w * 0.27f, cy - h * (0.15f + i * 0.09f)),
                            size = Size(w * 0.54f, h * (0.30f + i * 0.18f)),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
                listOf(Offset(w * 0.62f, h * 0.22f), Offset(w * 0.88f, h * 0.28f), Offset(w * 0.70f, h * 0.78f)).forEachIndexed { s, pt ->
                    val tw = 0.45f + 0.55f * ((sin(angle * 2f + s * 2.1f) + 1f) / 2f)
                    drawDiamondStar(pt, 5.dp.toPx() * tw, cols[s].copy(alpha = 0.65f * tw))
                }
                drawRoyalCornerFiligree(w, h, Color(0xFFFBCFE8).copy(alpha = 0.86f))
                drawRoyalCornerFiligreeInner(w, h, Color(0xFF7DD3FC).copy(alpha = 0.45f))
            }

            HeroMotif.IMLEK_ROYAL_LANTERN -> {
                // Refined golden auspicious cloud curves + warm gilded corners
                val gold = Color(0xFFFFD166)
                val cloudPath = Path().apply {
                    moveTo(w * 0.55f, h * 0.84f)
                    cubicTo(w * 0.64f, h * 0.72f, w * 0.78f, h * 0.90f, w * 0.94f, h * 0.76f)
                }
                drawPath(cloudPath, color = gold.copy(alpha = 0.18f), style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round))
                listOf(Offset(w * 0.64f, h * 0.24f), Offset(w * 0.87f, h * 0.30f), Offset(w * 0.76f, h * 0.76f)).forEachIndexed { idx, pt ->
                    val tw = 0.42f + 0.58f * ((sin(angle * 1.8f + idx * 2.0f) + 1f) / 2f)
                    drawDiamondStar(pt, 4.8.dp.toPx() * tw, gold.copy(alpha = 0.62f * tw))
                }
                drawRoyalCornerFiligree(w, h, gold.copy(alpha = 0.88f))
                drawRoyalCornerFiligreeInner(w, h, Color(0xFFFB7185).copy(alpha = 0.45f))
            }

            HeroMotif.NEW_YEAR_GALA -> {
                // Symmetrical minimal champagne starburst rays + subtle floating sparks
                val champagne = Color(0xFFFDE68A)
                val cx = w * 0.78f
                val cy = h * 0.44f
                for (i in 0 until 8) {
                    val a = angle * 0.12f + (i.toFloat() / 8f) * 2f * PI.toFloat()
                    val rStart = 12.dp.toPx()
                    val rEnd = if (i % 2 == 0) 34.dp.toPx() else 22.dp.toPx()
                    drawLine(
                        color = champagne.copy(alpha = 0.18f),
                        start = Offset(cx + cos(a) * rStart, cy + sin(a) * rStart),
                        end = Offset(cx + cos(a) * rEnd, cy + sin(a) * rEnd),
                        strokeWidth = 0.9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                listOf(Offset(w * 0.60f, h * 0.26f), Offset(w * 0.90f, h * 0.22f), Offset(w * 0.68f, h * 0.76f), Offset(w * 0.89f, h * 0.74f)).forEachIndexed { idx, pt ->
                    val tw = 0.35f + 0.65f * ((sin(angle * 2.2f + idx * 1.6f) + 1f) / 2f)
                    drawDiamondStar(pt, 4.5.dp.toPx() * tw, (if (idx % 2 == 0) champagne else Color.White).copy(alpha = 0.65f * tw))
                }
                drawRoyalCornerFiligree(w, h, champagne.copy(alpha = 0.88f))
                drawRoyalCornerFiligreeInner(w, h, Color.White.copy(alpha = 0.38f))
            }

            HeroMotif.NATAL_ROYAL_EVE -> {
                // Calm falling crystal snowflakes + warm gilded cathedral corners
                val gold = Color(0xFFFFE599)
                for (i in 0..7) {
                    val baseX = w * (0.14f + i * 0.11f)
                    val sx = baseX + sin(angle + i * 1.1f) * 6.dp.toPx()
                    val sy = ((phase * 0.65f + i * 0.17f) % 1f) * h
                    val snowCol = (if (i % 3 == 0) gold else Color.White).copy(alpha = 0.45f)
                    drawDiamondStar(Offset(sx, sy), (2.8f + (i % 2) * 1.4f).dp.toPx(), snowCol)
                }
                drawRoyalCornerFiligree(w, h, gold.copy(alpha = 0.90f))
                drawRoyalCornerFiligreeInner(w, h, Color(0xFF6EE7B7).copy(alpha = 0.42f))
            }

            HeroMotif.VALENTINE_ROYAL_HEART -> {
                // Romantic delicate rose-gold filigree curves + soft floating rose-pearl sparkles
                val roseGold = Color(0xFFFDA4AF)
                val gold = Color(0xFFFFE599)
                val ribbon = Path().apply {
                    moveTo(w * 0.56f, h * 0.86f)
                    cubicTo(w * 0.68f, h * 0.68f, w * 0.80f, h * 0.92f, w * 0.96f, h * 0.72f)
                }
                drawPath(ribbon, color = roseGold.copy(alpha = 0.24f), style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round))
                listOf(
                    Offset(w * 0.62f, h * 0.22f),
                    Offset(w * 0.86f, h * 0.26f),
                    Offset(w * 0.72f, h * 0.78f),
                    Offset(w * 0.91f, h * 0.68f)
                ).forEachIndexed { idx, pt ->
                    val tw = 0.45f + 0.55f * ((sin(angle * 2f + idx * 1.55f) + 1f) / 2f)
                    drawDiamondStar(pt, (4.2f + (idx % 2) * 1.2f).dp.toPx() * tw, (if (idx % 2 == 0) Color(0xFFFBCFE8) else gold).copy(alpha = 0.68f * tw))
                }
                drawRoyalCornerFiligree(w, h, roseGold.copy(alpha = 0.90f))
                drawRoyalCornerFiligreeInner(w, h, gold.copy(alpha = 0.48f))
            }

            HeroMotif.NYEPI_SACRED_SILENCE -> {
                // Serene thin concentric moonlit halos + calm golden frangipani star motes
                val cx = w * 0.77f
                val cy = h * 0.48f
                val platinum = Color(0xFFE2E8F0)
                val gold = Color(0xFFFDE68A)
                val indigo = Color(0xFFA5B4FC)
                for (rFactor in listOf(0.30f, 0.42f, 0.54f)) {
                    drawCircle(
                        color = (if (rFactor == 0.42f) gold else platinum).copy(alpha = 0.16f),
                        radius = minOf(w, h) * rFactor,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.0.dp.toPx())
                    )
                }
                listOf(
                    Offset(w * 0.61f, h * 0.24f),
                    Offset(w * 0.89f, h * 0.20f),
                    Offset(w * 0.68f, h * 0.78f),
                    Offset(w * 0.90f, h * 0.74f)
                ).forEachIndexed { idx, pt ->
                    val tw = 0.40f + 0.60f * ((sin(angle * 1.5f + idx * 1.8f) + 1f) / 2f)
                    drawDiamondStar(pt, 4.4.dp.toPx() * tw, (if (idx % 2 == 0) gold else indigo).copy(alpha = 0.62f * tw))
                }
                drawRoyalCornerFiligree(w, h, gold.copy(alpha = 0.92f))
                drawRoyalCornerFiligreeInner(w, h, indigo.copy(alpha = 0.46f))
            }

            HeroMotif.IDUL_FITRI_ROYAL -> {
                // Subtle geometric Islamic 8-point ketupat/star diamond accents + emerald-gold double corners
                val gold = Color(0xFFFFD66B)
                val emerald = Color(0xFF6EE7B7)
                val cx = w * 0.77f
                val cy = h * 0.50f
                val r = minOf(w, h) * 0.40f
                rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                    drawRect(
                        color = gold.copy(alpha = 0.18f),
                        topLeft = Offset(cx - r * 0.62f, cy - r * 0.62f),
                        size = Size(r * 1.24f, r * 1.24f),
                        style = Stroke(width = 1.0.dp.toPx())
                    )
                }
                drawRect(
                    color = emerald.copy(alpha = 0.16f),
                    topLeft = Offset(cx - r * 0.62f, cy - r * 0.62f),
                    size = Size(r * 1.24f, r * 1.24f),
                    style = Stroke(width = 1.0.dp.toPx())
                )
                listOf(
                    Offset(w * 0.58f, h * 0.22f),
                    Offset(w * 0.90f, h * 0.24f),
                    Offset(w * 0.62f, h * 0.78f),
                    Offset(w * 0.88f, h * 0.78f)
                ).forEachIndexed { idx, pt ->
                    val tw = 0.45f + 0.55f * ((sin(angle * 2.0f + idx * 1.6f) + 1f) / 2f)
                    drawEightPointBling(pt, 4.6.dp.toPx() * tw, if (idx % 2 == 0) gold else emerald, Color.White)
                }
                drawRoyalCornerFiligree(w, h, gold.copy(alpha = 0.94f))
                drawRoyalCornerFiligreeInner(w, h, emerald.copy(alpha = 0.52f))
            }

            HeroMotif.IDUL_ADHA_SUPREME -> {
                // Imperial sanctuary double hairline arch halo + opulent inner & outer gilded corners
                val gold = Color(0xFFFFE599)
                val sapphire = Color(0xFF93C5FD)
                val cx = w * 0.77f
                val cy = h * 0.50f
                for ((scale, col) in listOf(0.36f to gold, 0.48f to sapphire, 0.60f to gold)) {
                    drawCircle(
                        color = col.copy(alpha = 0.18f),
                        radius = minOf(w, h) * scale,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.1.dp.toPx())
                    )
                }
                listOf(
                    Offset(w * 0.58f, h * 0.20f),
                    Offset(w * 0.91f, h * 0.20f),
                    Offset(w * 0.60f, h * 0.80f),
                    Offset(w * 0.90f, h * 0.80f)
                ).forEachIndexed { idx, pt ->
                    val tw = 0.48f + 0.52f * ((sin(angle * 2.1f + idx * 1.57f) + 1f) / 2f)
                    drawEightPointBling(pt, 5.2.dp.toPx() * tw, if (idx % 2 == 0) gold else sapphire, Color.White)
                }
                drawRoyalCornerFiligree(w, h, gold.copy(alpha = 0.96f))
                drawRoyalCornerFiligreeInner(w, h, sapphire.copy(alpha = 0.56f))
            }

            HeroMotif.LADY_JUSTICE_SOVEREIGN -> {
                // Dignified golden laurel halo breathing behind Lady Justice + classical hairline frame & soft glints
                val gold = Color(0xFFFFD66B)
                val ivory = Color(0xFFFFF3C4)
                val crimson = Color(0xFFFB7185)
                val cx = w * 0.78f
                val cy = h * 0.44f
                val breathe = 0.85f + 0.15f * sin(angle * 1.4f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            gold.copy(alpha = 0.18f * breathe),
                            crimson.copy(alpha = 0.08f * breathe),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = minOf(w, h) * 0.72f
                    ),
                    center = Offset(cx, cy),
                    radius = minOf(w, h) * 0.72f
                )
                for ((scale, col) in listOf(0.36f to gold, 0.50f to ivory)) {
                    drawCircle(
                        color = col.copy(alpha = 0.18f * breathe),
                        radius = minOf(w, h) * scale,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.0.dp.toPx())
                    )
                }
                // Subtle shimmering golden dust glints evoking judicial poise & authority
                listOf(
                    Offset(w * 0.57f, h * 0.24f),
                    Offset(w * 0.89f, h * 0.18f),
                    Offset(w * 0.63f, h * 0.76f),
                    Offset(w * 0.92f, h * 0.72f)
                ).forEachIndexed { idx, pt ->
                    val tw = 0.45f + 0.55f * ((sin(angle * 1.9f + idx * 1.55f) + 1f) / 2f)
                    drawEightPointBling(
                        center = pt,
                        radius = (4.6f + (idx % 2) * 1.2f).dp.toPx() * tw,
                        primary = if (idx % 3 == 0) ivory else gold,
                        core = Color.White
                    )
                }
                drawRoyalCornerFiligree(w, h, gold.copy(alpha = 0.98f))
                drawRoyalCornerFiligreeInner(w, h, crimson.copy(alpha = 0.54f))
            }

            HeroMotif.CELESTIAL_CONSTELLATION -> {
                // Animated connected starlight constellation nodes + rotating thin celestial ring arcs
                val cyan = Color(0xFF7DD3FC)
                val gold = Color(0xFFFFE599)
                val violet = Color(0xFFC084FC)
                val cx = w * 0.77f
                val cy = h * 0.49f
                val rRing = minOf(w, h) * 0.46f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(cyan.copy(alpha = 0.14f), violet.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = minOf(w, h) * 0.74f
                    ),
                    center = Offset(cx, cy),
                    radius = minOf(w, h) * 0.74f
                )
                drawCircle(
                    color = gold.copy(alpha = 0.22f),
                    radius = rRing,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.0.dp.toPx())
                )
                // Slowly drifting degree ticks along the outer celestial ring
                for (i in 0 until 16) {
                    val a = angle * 0.18f + (i.toFloat() / 16f) * 2f * PI.toFloat()
                    val tickInner = rRing * 0.94f
                    val tickOuter = if (i % 4 == 0) rRing * 1.08f else rRing * 1.03f
                    drawLine(
                        color = (if (i % 2 == 0) gold else cyan).copy(alpha = 0.34f),
                        start = Offset(cx + cos(a) * tickInner, cy + sin(a) * tickInner),
                        end = Offset(cx + cos(a) * tickOuter, cy + sin(a) * tickOuter),
                        strokeWidth = (if (i % 4 == 0) 1.2 else 0.8).dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                // Crisp connected constellation polygon across the dark-faded upper/lower margin
                val nodes = listOf(
                    Offset(w * 0.56f, h * 0.26f),
                    Offset(w * 0.65f, h * 0.15f),
                    Offset(w * 0.76f, h * 0.11f),
                    Offset(w * 0.90f, h * 0.22f),
                    Offset(w * 0.94f, h * 0.58f),
                    Offset(w * 0.86f, h * 0.82f),
                    Offset(w * 0.67f, h * 0.84f),
                    Offset(w * 0.54f, h * 0.68f)
                )
                val edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 6, 6 to 7, 7 to 0, 1 to 6)
                edges.forEachIndexed { idx, (aIdx, bIdx) ->
                    val pulseLine = 0.24f + 0.28f * ((sin(angle * 1.8f + idx * 0.9f) + 1f) / 2f)
                    drawLine(
                        color = (if (idx % 2 == 0) gold else cyan).copy(alpha = pulseLine),
                        start = nodes[aIdx],
                        end = nodes[bIdx],
                        strokeWidth = 0.9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                nodes.forEachIndexed { idx, pt ->
                    val tw = 0.45f + 0.55f * ((sin(angle * 2.2f + idx * 1.35f) + 1f) / 2f)
                    val starColor = when (idx % 3) {
                        0 -> cyan
                        1 -> gold
                        else -> violet
                    }
                    drawDiamondStar(pt, (3.6f + (idx % 2) * 1.5f).dp.toPx() * tw, starColor.copy(alpha = 0.82f * tw))
                    drawCircle(color = Color.White.copy(alpha = 0.90f * tw), radius = 1.2.dp.toPx(), center = pt)
                }
                drawRoyalCornerFiligree(w, h, gold.copy(alpha = 0.94f))
                drawRoyalCornerFiligreeInner(w, h, cyan.copy(alpha = 0.58f))
            }

            else -> {
                drawRoyalCornerFiligree(w, h, template.accentGlow.copy(alpha = if (template.level >= 11) 0.72f else 0.48f))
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
                    template.level >= 20 -> 9600
                    template.level >= 15 -> 9000
                    template.hasLibraScales || template.hasLionSupremeFx -> 8600
                    template.hasMovingDragon -> 7600
                    template.hasMovingButterfly -> 8200
                    else -> 10200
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
            animation = tween(durationMillis = 3800, easing = LinearEasing),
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
        val auraPulse = 0.78f + 0.22f * sin(pulseAngle)

        // 1. PROGRESSIVE PLUSH OUTER AURA (thicker, richer velvety layers up to 10 astral layers at Lv 28)
        if (template.hasOuterAura) {
            val auraPalette = when {
                template.hasConstellationFx -> listOf(Color(0xFF7DD3FC), Color(0xFFFFE599), Color(0xFFC084FC), Color(0xFF38BDF8), Color(0xFFFFFFFF))
                template.hasLadyJusticeFx -> listOf(Color(0xFFFFE599), Color(0xFFFB7185), Color(0xFFFFD66B), Color(0xFFFFF3C4), Color(0xFFD4AF37))
                template.hasIdulAdhaFx -> listOf(Color(0xFFFFE599), Color(0xFF93C5FD), Color(0xFFFFD66B), Color(0xFFFFFFFF))
                template.hasIdulFitriFx -> listOf(Color(0xFFFFD66B), Color(0xFF6EE7B7), Color(0xFFFFE599), Color(0xFF34D399))
                template.hasNyepiFx -> listOf(Color(0xFFFDE68A), Color(0xFFE2E8F0), Color(0xFFA5B4FC), Color(0xFFFFFFFF))
                template.hasValentineFx -> listOf(Color(0xFFFDA4AF), Color(0xFFFFE599), Color(0xFFFBCFE8), Color(0xFFFB7185))
                template.hasNatalFx -> listOf(Color(0xFFFFE599), Color(0xFF6EE7B7), Color(0xFFFFFFFF), Color(0xFFFDE68A))
                template.hasNewYearFx -> listOf(Color(0xFFFDE68A), Color(0xFFFFFFFF), Color(0xFFD97706), Color(0xFFE2E8F0))
                template.hasImlekFx -> listOf(Color(0xFFFFD166), Color(0xFFFB7185), Color(0xFFF59E0B), Color(0xFFFFE599))
                template.hasQueenCrown3DFx -> listOf(Color(0xFFFBCFE8), Color(0xFFD8B4FE), Color(0xFF7DD3FC), Color(0xFFFFE599))
                template.hasKingCrown3DFx -> listOf(Color(0xFFFFD66B), Color(0xFF60A5FA), Color(0xFF34D399), Color(0xFFFFE599))
                template.hasThrone3DFx -> listOf(Color(0xFFFFD166), Color(0xFFFB7185), Color(0xFFF59E0B), Color(0xFFFFE599))
                template.hasEagleSupremeFx -> listOf(Color(0xFFFFD66B), Color(0xFF7DD3FC), Color(0xFFF59E0B))
                template.hasGalaxyOrbitFx -> listOf(Color(0xFF67E8F9), Color(0xFFC084FC), Color(0xFFFFE599))
                template.hasLionSupremeFx -> listOf(Color(0xFFFFD166), Color(0xFFFF6B6B), Color(0xFFFFE599))
                template.hasLibraScales -> listOf(Color(0xFFFFE599), Color(0xFFC084FC), Color(0xFF7DD3FC))
                else -> listOf(template.accentGlow, template.particleSecondary)
            }
            val isExclusive = template.isExclusiveCalendarEvent
            val outerLayers = when {
                isMiniPreview -> when {
                    template.level >= 28 || isExclusive -> 7
                    template.level >= 27 -> 6
                    template.level >= 26 -> 5
                    template.level >= 24 -> 4
                    else -> 3
                }
                template.level >= 28 -> 10
                isExclusive -> 10
                template.level >= 27 -> 9
                template.level >= 26 -> 8
                template.level >= 25 -> 7
                template.level >= 24 -> 6
                template.level >= 20 -> 5
                template.level >= 15 -> 4
                template.level >= 11 -> 3
                else -> 2
            }
            val stepDp = when {
                isMiniPreview -> 1.6f
                isExclusive || template.level >= 28 -> 1.95f
                template.level >= 27 -> 2.0f
                template.level >= 25 -> 2.15f
                template.level >= 23 -> 2.3f
                else -> 2.6f
            }
            val strokeScale = when {
                isExclusive -> 2.0f
                template.level >= 28 -> 1.92f
                template.level >= 27 -> 1.85f
                template.level >= 25 -> 1.75f
                template.level >= 23 -> 1.65f
                else -> 1.55f
            }
            for (i in outerLayers downTo 1) {
                val expand = (i * stepDp).dp.toPx()
                val col = auraPalette[(i - 1) % auraPalette.size]
                val baseAlpha = when {
                    isExclusive -> 0.36f
                    template.level >= 28 -> 0.32f
                    template.level >= 27 -> 0.30f
                    template.level >= 25 -> 0.28f
                    template.level >= 23 -> 0.25f
                    template.level >= 17 -> 0.22f
                    template.level >= 13 -> 0.19f
                    else -> 0.15f
                }
                val alpha = (baseAlpha * auraPulse / (i * 0.56f)).coerceIn(0.04f, 0.36f)
                drawRoundRect(
                    color = col.copy(alpha = alpha),
                    topLeft = Offset(inset - expand, inset - expand),
                    size = Size(rectW + expand * 2f, rectH + expand * 2f),
                    cornerRadius = CornerRadius(corner + expand, corner + expand),
                    style = Stroke(width = (expand * strokeScale).coerceAtLeast(3.0f))
                )
            }
        }

        // 2. RESTRAINED GRACEFUL COMET RIBBONS (max 2 calm opposing ribbons so card stays clean & regal)
        if (template.hasPrismaticBling) {
            val cometCount = 2
            val trailSteps = if (isMiniPreview) 10 else 16
            val trailLen = 0.13f
            val cometColors = when {
                template.hasConstellationFx -> listOf(Color(0xFF7DD3FC), Color(0xFFFFE599))
                template.hasLadyJusticeFx -> listOf(Color(0xFFFFE599), Color(0xFFFB7185))
                template.hasIdulAdhaFx -> listOf(Color(0xFFFFE599), Color(0xFF93C5FD))
                template.hasIdulFitriFx -> listOf(Color(0xFFFFD66B), Color(0xFF6EE7B7))
                template.hasNyepiFx -> listOf(Color(0xFFFDE68A), Color(0xFFE2E8F0))
                template.hasValentineFx -> listOf(Color(0xFFFDA4AF), Color(0xFFFFE599))
                template.hasNatalFx -> listOf(Color(0xFFFFE599), Color(0xFF6EE7B7))
                template.hasNewYearFx -> listOf(Color(0xFFFDE68A), Color(0xFFFFFFFF))
                template.hasImlekFx -> listOf(Color(0xFFFFD166), Color(0xFFFB7185))
                template.hasQueenCrown3DFx -> listOf(Color(0xFFFBCFE8), Color(0xFFD8B4FE))
                template.hasKingCrown3DFx -> listOf(Color(0xFFFFD66B), Color(0xFF7DD3FC))
                template.hasThrone3DFx -> listOf(Color(0xFFFFD166), Color(0xFFFB7185))
                template.hasEagleSupremeFx -> listOf(Color(0xFFFFD66B), Color(0xFF7DD3FC))
                template.hasGalaxyOrbitFx -> listOf(Color(0xFF67E8F9), Color(0xFFC084FC))
                template.hasLionSupremeFx -> listOf(Color(0xFFFFD166), Color(0xFFFF6B6B))
                else -> listOf(Color(0xFFFFE599), Color(0xFF7DD3FC))
            }
            for (c in 0 until cometCount) {
                val headT = if (c == 0) orbitProgress else ((1f - orbitProgress) + 0.5f) % 1f
                val cometColor = cometColors[c % cometColors.size]
                for (s in trailSteps downTo 0) {
                    val frac = s.toFloat() / trailSteps.toFloat()
                    val t = if (c == 0) {
                        ((headT - frac * trailLen) % 1f + 1f) % 1f
                    } else {
                        ((headT + frac * trailLen) % 1f + 1f) % 1f
                    }
                    val (pt, _) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, t)
                    val radius = (if (isMiniPreview) 1.9f else 2.8f).dp.toPx() * (1f - frac * 0.80f)
                    drawCircle(
                        color = cometColor.copy(alpha = (0.46f * (1f - frac)).coerceIn(0.03f, 0.46f)),
                        radius = radius,
                        center = pt
                    )
                }
                val (headPt, _) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, headT)
                drawEightPointBling(
                    center = headPt,
                    radius = (if (isMiniPreview) 4.2f else 6.8f).dp.toPx() * auraPulse,
                    primary = cometColor,
                    core = Color.White
                )
            }
        }

        // 3. DELICATE ORBITING DIAMOND GLINTS (clean & sharp, max 4–6 glints)
        if (template.hasOrbitingDiamonds) {
            val diamondCount = when {
                template.level >= 25 -> 6
                template.level >= 23 -> 5
                template.level >= 20 -> 4
                template.level >= 15 -> 4
                template.hasLibraScales || template.hasLionSupremeFx -> 4
                template.level >= 11 -> 3
                else -> 2
            }
            for (i in 0 until diamondCount) {
                val t = (orbitProgress * 0.85f + i.toFloat() / diamondCount) % 1f
                val (pos, _) = sampleRoundedRectPoint(inset, inset, rectW, rectH, corner, t)
                val tw = 0.45f + 0.55f * ((sin(pulseAngle * 1.8f + i * 1.6f) + 1f) / 2f)
                val sz = (if (isMiniPreview) 3.8f else 6.4f).dp.toPx() * (0.72f + 0.30f * tw)
                val tint = when {
                    template.hasConstellationFx -> when (i % 3) {
                        0 -> Color(0xFF7DD3FC)
                        1 -> Color(0xFFFFE599)
                        else -> Color(0xFFC084FC)
                    }
                    template.hasLadyJusticeFx -> if (i % 2 == 0) Color(0xFFFFE599) else Color(0xFFFB7185)
                    template.hasIdulAdhaFx -> if (i % 2 == 0) Color(0xFFFFE599) else Color(0xFF93C5FD)
                    template.hasIdulFitriFx -> if (i % 2 == 0) Color(0xFFFFD66B) else Color(0xFF6EE7B7)
                    template.hasNyepiFx -> if (i % 2 == 0) Color(0xFFFDE68A) else Color(0xFFE2E8F0)
                    template.hasValentineFx -> if (i % 2 == 0) Color(0xFFFDA4AF) else Color(0xFFFFE599)
                    template.hasNatalFx -> if (i % 2 == 0) Color(0xFFFFE599) else Color.White
                    template.hasNewYearFx -> if (i % 2 == 0) Color(0xFFFDE68A) else Color.White
                    template.hasImlekFx -> if (i % 2 == 0) Color(0xFFFFD166) else Color(0xFFFB7185)
                    template.hasQueenCrown3DFx -> if (i % 2 == 0) Color(0xFFFBCFE8) else Color(0xFFD8B4FE)
                    template.hasKingCrown3DFx -> if (i % 2 == 0) Color(0xFFFFD66B) else Color(0xFF7DD3FC)
                    template.hasThrone3DFx -> if (i % 2 == 0) Color(0xFFFFD166) else Color(0xFFFB7185)
                    template.hasEagleSupremeFx -> if (i % 2 == 0) Color(0xFFFFD66B) else Color(0xFF7DD3FC)
                    template.hasGalaxyOrbitFx -> if (i % 2 == 0) Color(0xFF67E8F9) else Color(0xFFC084FC)
                    template.hasLionSupremeFx -> if (i % 2 == 0) Color(0xFFFFD166) else Color(0xFFFF6B6B)
                    template.hasLibraScales -> if (i % 2 == 0) Color(0xFFFFE599) else Color(0xFFD8B4FE)
                    else -> template.particleSecondary
                }
                drawDiamondStar(pos, sz, tint.copy(alpha = 0.85f * tw))
                drawDiamondStar(pos, sz * 0.48f, Color.White.copy(alpha = 0.90f * tw))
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

        // 9. CALM SOARING GOLDEN ROYAL EAGLE CREST (Lvl 16 Elang Emas Maharaja)
        if (template.hasEagleSupremeFx) {
            val eagleSize = (if (isMiniPreview) 9.5f else 15.5f).dp.toPx()
            val anchor = Offset(inset + rectW * 0.50f, inset + 0.5.dp.toPx())
            val hoverY = sin(pulseAngle) * (if (isMiniPreview) 1.2f else 2.2f).dp.toPx()
            val wingFlap = 0.72f + 0.22f * sin(pulseAngle * 2f)
            drawSoaringRoyalEagleCrest(
                center = Offset(anchor.x, anchor.y + hoverY),
                sizePx = eagleSize,
                wingFlap = wingFlap,
                pulse = auraPulse
            )
        }

        // 10. REFINED FLOATING CRESTS FOR LVL 17–28 (Throne .. Dewi Keadilan .. Rasi Bintang Celestial)
        if (template.hasThrone3DFx || template.hasKingCrown3DFx || template.hasQueenCrown3DFx ||
            template.hasImlekFx || template.hasNewYearFx || template.hasNatalFx ||
            template.hasValentineFx || template.hasNyepiFx || template.hasIdulFitriFx ||
            template.hasIdulAdhaFx || template.hasLadyJusticeFx || template.hasConstellationFx
        ) {
            val anchor = Offset(inset + rectW * 0.50f, inset + 0.5.dp.toPx())
            val floatY = sin(pulseAngle) * (if (isMiniPreview) 1.2f else 2.2f).dp.toPx()
            val crestSize = when {
                template.hasConstellationFx -> (if (isMiniPreview) 11.4f else 18.5f).dp.toPx()
                template.hasLadyJusticeFx -> (if (isMiniPreview) 11.4f else 18.5f).dp.toPx()
                else -> (if (isMiniPreview) 9.8f else 15.8f).dp.toPx()
            }

            when {
                template.hasConstellationFx -> drawConstellationAstrolabeCrest(
                    center = Offset(anchor.x, anchor.y + floatY * 0.5f),
                    sizePx = crestSize,
                    spinDeg = orbitProgress * 360f,
                    pulse = auraPulse
                )
                template.hasLadyJusticeFx -> drawLadyJusticeMovingScalesCrest(
                    center = Offset(anchor.x, anchor.y + floatY * 0.45f),
                    sizePx = crestSize,
                    tiltDeg = sin(pulseAngle) * 11.5f,
                    pulse = auraPulse
                )
                template.hasIdulAdhaFx -> drawIdulAdhaSanctuaryCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
                template.hasIdulFitriFx -> drawIdulFitriLanternCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
                template.hasNyepiFx -> drawNyepiCrescentCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
                template.hasValentineFx -> drawValentineHeartCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
                template.hasNatalFx -> drawNatalBethlehemStarCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
                template.hasNewYearFx -> drawNewYearStarburstCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
                template.hasImlekFx -> drawImlekLanternCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
                template.hasQueenCrown3DFx -> drawQueenTiara3DCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
                template.hasKingCrown3DFx -> drawKingCrown3DCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
                else -> drawThroneRubyCrest(Offset(anchor.x, anchor.y + floatY), crestSize, auraPulse)
            }

            // Paired top corners for Lv 17–24; balanced 4 symmetrical corners for Lv 25–28
            val blingCorners = if (template.hasIdulFitriFx || template.hasIdulAdhaFx || template.hasLadyJusticeFx || template.hasConstellationFx) {
                listOf(
                    Offset(inset + 2.dp.toPx(), inset + 2.dp.toPx()),
                    Offset(inset + rectW - 2.dp.toPx(), inset + 2.dp.toPx()),
                    Offset(inset + 2.dp.toPx(), inset + rectH - 2.dp.toPx()),
                    Offset(inset + rectW - 2.dp.toPx(), inset + rectH - 2.dp.toPx())
                )
            } else {
                listOf(
                    Offset(inset + 2.dp.toPx(), inset + 2.dp.toPx()),
                    Offset(inset + rectW - 2.dp.toPx(), inset + 2.dp.toPx())
                )
            }
            val cornerTint = when {
                template.hasConstellationFx -> Color(0xFF7DD3FC)
                template.hasLadyJusticeFx -> Color(0xFFFFE599)
                template.hasIdulAdhaFx -> Color(0xFFFFE599)
                template.hasIdulFitriFx -> Color(0xFF6EE7B7)
                template.hasNyepiFx -> Color(0xFFFDE68A)
                template.hasValentineFx -> Color(0xFFFDA4AF)
                template.hasNatalFx -> Color(0xFFFFE599)
                template.hasNewYearFx -> Color(0xFFFDE68A)
                template.hasImlekFx -> Color(0xFFFFD166)
                template.hasQueenCrown3DFx -> Color(0xFFFBCFE8)
                else -> Color(0xFFFFD66B)
            }
            val cornerSecondary = when {
                template.hasConstellationFx -> Color(0xFFFFE599)
                template.hasLadyJusticeFx -> Color(0xFFFB7185)
                template.hasIdulAdhaFx -> Color(0xFF93C5FD)
                template.hasIdulFitriFx -> Color(0xFFFFD66B)
                else -> cornerTint
            }
            blingCorners.forEachIndexed { idx, pt ->
                val tw = 0.62f + 0.38f * ((sin(pulseAngle * 1.8f + idx * 1.57f) + 1f) / 2f)
                drawEightPointBling(
                    center = pt,
                    radius = (if (isMiniPreview) 4.8f else 8.6f).dp.toPx() * tw,
                    primary = if (idx % 2 == 0) cornerTint else cornerSecondary,
                    core = Color.White
                )
            }
        }
    }
}

/**
 * Animated celestial astrolabe & mini-constellation crest for Level 28 Rasi Bintang Celestial.
 */
private fun DrawScope.drawConstellationAstrolabeCrest(
    center: Offset,
    sizePx: Float,
    spinDeg: Float,
    pulse: Float
) {
    val cyan = Color(0xFF7DD3FC)
    val gold = Color(0xFFFFE599)
    val violet = Color(0xFFC084FC)
    val white = Color(0xFFFFFFFF)

    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                white.copy(alpha = 0.90f * pulse),
                cyan.copy(alpha = 0.52f * pulse),
                violet.copy(alpha = 0.30f),
                gold.copy(alpha = 0.16f),
                Color.Transparent
            ),
            center = center,
            radius = sizePx * 2.5f
        ),
        center = center,
        radius = sizePx * 2.5f
    )

    // Outer engraved golden astrolabe ring
    drawCircle(
        color = gold,
        radius = sizePx * 0.92f,
        center = center,
        style = Stroke(width = (sizePx * 0.09f).coerceAtLeast(1.3f))
    )
    // Slowly counter-rotating intersecting meridian ellipses
    rotate(degrees = spinDeg * 0.5f, pivot = center) {
        drawOval(
            color = cyan.copy(alpha = 0.78f),
            topLeft = Offset(center.x - sizePx * 0.88f, center.y - sizePx * 0.40f),
            size = Size(sizePx * 1.76f, sizePx * 0.80f),
            style = Stroke(width = 1.1.dp.toPx())
        )
    }
    rotate(degrees = -spinDeg * 0.35f + 60f, pivot = center) {
        drawOval(
            color = violet.copy(alpha = 0.72f),
            topLeft = Offset(center.x - sizePx * 0.82f, center.y - sizePx * 0.34f),
            size = Size(sizePx * 1.64f, sizePx * 0.68f),
            style = Stroke(width = 1.dp.toPx())
        )
    }

    // 4 orbiting mini-constellation star nodes joined by fine gold threads
    val orbitingPts = List(4) { i ->
        val a = (spinDeg * 0.4f + i * 90f) * (PI.toFloat() / 180f)
        Offset(center.x + cos(a) * sizePx * 0.92f, center.y + sin(a) * sizePx * 0.92f)
    }
    for (i in orbitingPts.indices) {
        val next = orbitingPts[(i + 1) % orbitingPts.size]
        drawLine(
            color = gold.copy(alpha = 0.48f),
            start = orbitingPts[i],
            end = next,
            strokeWidth = 0.8.dp.toPx()
        )
        drawDiamondStar(
            center = orbitingPts[i],
            radius = sizePx * 0.22f * pulse,
            color = if (i % 2 == 0) cyan else gold
        )
    }

    // Radiant central 8-point Polaris star
    drawEightPointBling(center, sizePx * 0.56f * pulse, gold, white)
}

/**
 * Sovereign animated Lady Justice Scales crest:
 * Beam smoothly tilts left/right while golden chains & weighing pans remain gravitationally plumb.
 */
private fun DrawScope.drawLadyJusticeMovingScalesCrest(
    center: Offset,
    sizePx: Float,
    tiltDeg: Float,
    pulse: Float
) {
    val gold = Color(0xFFFFD66B)
    val brightGold = Color(0xFFFFF3C4)
    val crimson = Color(0xFFFB7185)
    val deepGold = Color(0xFFB8860B)

    // Radiant sovereign halo behind the scales
    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                brightGold.copy(alpha = 0.90f * pulse),
                gold.copy(alpha = 0.50f * pulse),
                crimson.copy(alpha = 0.24f),
                Color.Transparent
            ),
            center = center,
            radius = sizePx * 2.35f
        ),
        center = center,
        radius = sizePx * 2.35f
    )

    // Subtle open golden laurel wreath framing the scales
    val wreathRadius = sizePx * 1.15f
    drawArc(
        color = gold.copy(alpha = 0.55f),
        startAngle = 128f,
        sweepAngle = 76f,
        useCenter = false,
        topLeft = Offset(center.x - wreathRadius, center.y - wreathRadius * 0.85f),
        size = Size(wreathRadius * 2f, wreathRadius * 1.7f),
        style = Stroke(width = (sizePx * 0.08f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
    )
    drawArc(
        color = gold.copy(alpha = 0.55f),
        startAngle = -24f,
        sweepAngle = 76f,
        useCenter = false,
        topLeft = Offset(center.x - wreathRadius, center.y - wreathRadius * 0.85f),
        size = Size(wreathRadius * 2f, wreathRadius * 1.7f),
        style = Stroke(width = (sizePx * 0.08f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
    )

    // Central sovereign sword-pillar & pedestal base
    val pivot = Offset(center.x, center.y - sizePx * 0.40f)
    drawLine(
        color = gold,
        start = Offset(center.x, center.y - sizePx * 0.82f),
        end = Offset(center.x, center.y + sizePx * 0.68f),
        strokeWidth = (sizePx * 0.13f).coerceAtLeast(1.8f),
        cap = StrokeCap.Round
    )
    // Ornate base bar
    drawLine(
        color = brightGold,
        start = Offset(center.x - sizePx * 0.42f, center.y + sizePx * 0.68f),
        end = Offset(center.x + sizePx * 0.42f, center.y + sizePx * 0.68f),
        strokeWidth = (sizePx * 0.12f).coerceAtLeast(1.6f),
        cap = StrokeCap.Round
    )

    // Compute tilted beam endpoints in world space so hanging chains stay straight vertically (plumb)
    val rad = tiltDeg * (PI.toFloat() / 180f)
    val span = sizePx * 1.18f
    val leftTip = Offset(pivot.x - cos(rad) * span, pivot.y - sin(rad) * span)
    val rightTip = Offset(pivot.x + cos(rad) * span, pivot.y + sin(rad) * span)

    // Ornate arched beam
    val beamPath = Path().apply {
        moveTo(leftTip.x, leftTip.y)
        quadraticTo(pivot.x, pivot.y - sizePx * 0.22f, rightTip.x, rightTip.y)
    }
    drawPath(beamPath, color = deepGold, style = Stroke(width = (sizePx * 0.17f).coerceAtLeast(2.2f), cap = StrokeCap.Round))
    drawPath(beamPath, color = gold, style = Stroke(width = (sizePx * 0.11f).coerceAtLeast(1.5f), cap = StrokeCap.Round))

    // Plumb vertical chains & gleaming weighing pans (gravity-accurate motion!)
    val chainLen = sizePx * 0.72f
    val panHalfW = sizePx * 0.38f
    listOf(leftTip to true, rightTip to false).forEach { (tip, isLeft) ->
        val panY = tip.y + chainLen
        val panLeft = Offset(tip.x - panHalfW, panY)
        val panRight = Offset(tip.x + panHalfW, panY)
        drawLine(color = brightGold.copy(alpha = 0.90f), start = tip, end = panLeft, strokeWidth = 1.05.dp.toPx())
        drawLine(color = brightGold.copy(alpha = 0.90f), start = tip, end = panRight, strokeWidth = 1.05.dp.toPx())
        drawLine(color = gold.copy(alpha = 0.70f), start = tip, end = Offset(tip.x, panY + sizePx * 0.04f), strokeWidth = 0.9.dp.toPx())

        val panBowl = Path().apply {
            moveTo(panLeft.x, panY)
            quadraticTo(tip.x, panY + sizePx * 0.32f, panRight.x, panY)
            close()
        }
        drawPath(panBowl, color = if (isLeft) gold else brightGold)
        drawPath(panBowl, color = deepGold, style = Stroke(width = 1.dp.toPx()))
        // Subtle gleaming highlight inside each swaying pan
        drawCircle(
            color = if (isLeft) crimson.copy(alpha = 0.65f * pulse) else Color.White.copy(alpha = 0.80f * pulse),
            radius = sizePx * 0.09f,
            center = Offset(tip.x, panY + sizePx * 0.04f)
        )
        // Beam tip gold finials
        drawCircle(color = brightGold, radius = sizePx * 0.09f, center = tip)
    }

    // Center radiant ruby-gold fulcrum & summit diamond star
    drawDiamondStar(pivot, sizePx * 0.36f * pulse, Color.White)
    drawCircle(color = crimson, radius = sizePx * 0.14f, center = pivot)
    drawEightPointBling(Offset(center.x, center.y - sizePx * 0.88f), sizePx * 0.32f * pulse, gold, Color.White)
}

private fun DrawScope.drawValentineHeartCrest(center: Offset, sizePx: Float, pulse: Float) {
    val rose = Color(0xFFFB7185)
    val pink = Color(0xFFFBCFE8)
    val gold = Color(0xFFFFE599)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(pink.copy(alpha = 0.78f * pulse), rose.copy(alpha = 0.44f * pulse), gold.copy(alpha = 0.22f), Color.Transparent),
            center = center,
            radius = sizePx * 2.15f
        ),
        center = center,
        radius = sizePx * 2.15f
    )
    val heart = Path().apply {
        moveTo(center.x, center.y + sizePx * 0.72f)
        cubicTo(
            center.x - sizePx * 1.05f, center.y + sizePx * 0.10f,
            center.x - sizePx * 0.96f, center.y - sizePx * 0.85f,
            center.x, center.y - sizePx * 0.28f
        )
        cubicTo(
            center.x + sizePx * 0.96f, center.y - sizePx * 0.85f,
            center.x + sizePx * 1.05f, center.y + sizePx * 0.10f,
            center.x, center.y + sizePx * 0.72f
        )
        close()
    }
    drawPath(heart, color = Color(0xFF9F1239))
    drawPath(heart, color = gold, style = Stroke(width = (sizePx * 0.12f).coerceAtLeast(1.6f)))
    drawDiamondStar(Offset(center.x, center.y - sizePx * 0.08f), sizePx * 0.30f * pulse, pink)
    drawEightPointBling(Offset(center.x - sizePx * 0.32f, center.y - sizePx * 0.30f), sizePx * 0.24f * pulse, gold, Color.White)
}

private fun DrawScope.drawNyepiCrescentCrest(center: Offset, sizePx: Float, pulse: Float) {
    val gold = Color(0xFFFDE68A)
    val platinum = Color(0xFFF1F5F9)
    val indigo = Color(0xFFA5B4FC)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(platinum.copy(alpha = 0.78f * pulse), gold.copy(alpha = 0.42f * pulse), indigo.copy(alpha = 0.26f), Color.Transparent),
            center = center,
            radius = sizePx * 2.25f
        ),
        center = center,
        radius = sizePx * 2.25f
    )
    // Graceful crescent cradling a serene golden frangipani/star emblem
    val crescent = Path().apply {
        moveTo(center.x + sizePx * 0.15f, center.y - sizePx * 0.80f)
        cubicTo(
            center.x - sizePx * 0.95f, center.y - sizePx * 0.58f,
            center.x - sizePx * 0.95f, center.y + sizePx * 0.58f,
            center.x + sizePx * 0.15f, center.y + sizePx * 0.80f
        )
        cubicTo(
            center.x - sizePx * 0.42f, center.y + sizePx * 0.42f,
            center.x - sizePx * 0.42f, center.y - sizePx * 0.42f,
            center.x + sizePx * 0.15f, center.y - sizePx * 0.80f
        )
        close()
    }
    drawPath(crescent, color = gold)
    drawPath(crescent, color = platinum, style = Stroke(width = 1.dp.toPx()))
    drawEightPointBling(Offset(center.x + sizePx * 0.34f, center.y - sizePx * 0.08f), sizePx * 0.42f * pulse, indigo, Color.White)
}

private fun DrawScope.drawIdulFitriLanternCrest(center: Offset, sizePx: Float, pulse: Float) {
    val gold = Color(0xFFFFD66B)
    val emerald = Color(0xFF34D399)
    val bright = Color(0xFFFFF7D1)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(bright.copy(alpha = 0.84f * pulse), gold.copy(alpha = 0.48f * pulse), emerald.copy(alpha = 0.28f), Color.Transparent),
            center = center,
            radius = sizePx * 2.35f
        ),
        center = center,
        radius = sizePx * 2.35f
    )
    // Golden crescent moon above tiny emerald-gold fanous lantern diamond
    val crescent = Path().apply {
        moveTo(center.x + sizePx * 0.22f, center.y - sizePx * 0.86f)
        cubicTo(
            center.x - sizePx * 0.78f, center.y - sizePx * 0.72f,
            center.x - sizePx * 0.78f, center.y + sizePx * 0.22f,
            center.x + sizePx * 0.22f, center.y + sizePx * 0.34f
        )
        cubicTo(
            center.x - sizePx * 0.30f, center.y + sizePx * 0.04f,
            center.x - sizePx * 0.30f, center.y - sizePx * 0.56f,
            center.x + sizePx * 0.22f, center.y - sizePx * 0.86f
        )
        close()
    }
    drawPath(crescent, color = gold)
    val lantern = Path().apply {
        moveTo(center.x + sizePx * 0.28f, center.y - sizePx * 0.22f)
        lineTo(center.x + sizePx * 0.62f, center.y + sizePx * 0.20f)
        lineTo(center.x + sizePx * 0.28f, center.y + sizePx * 0.68f)
        lineTo(center.x - sizePx * 0.06f, center.y + sizePx * 0.20f)
        close()
    }
    drawPath(lantern, color = emerald)
    drawPath(lantern, color = gold, style = Stroke(width = (sizePx * 0.10f).coerceAtLeast(1.4f)))
    drawEightPointBling(Offset(center.x + sizePx * 0.28f, center.y + sizePx * 0.20f), sizePx * 0.30f * pulse, bright, Color.White)
}

private fun DrawScope.drawIdulAdhaSanctuaryCrest(center: Offset, sizePx: Float, pulse: Float) {
    val gold = Color(0xFFFFE599)
    val sapphire = Color(0xFF93C5FD)
    val white = Color(0xFFFFFFFF)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(white.copy(alpha = 0.88f * pulse), gold.copy(alpha = 0.52f * pulse), sapphire.copy(alpha = 0.30f), Color.Transparent),
            center = center,
            radius = sizePx * 2.5f
        ),
        center = center,
        radius = sizePx * 2.5f
    )
    // Imperial radiant crescent framing a glowing 8-point sanctuary star
    val crescent = Path().apply {
        moveTo(center.x + sizePx * 0.12f, center.y - sizePx * 0.94f)
        cubicTo(
            center.x - sizePx * 1.12f, center.y - sizePx * 0.72f,
            center.x - sizePx * 1.12f, center.y + sizePx * 0.72f,
            center.x + sizePx * 0.12f, center.y + sizePx * 0.94f
        )
        cubicTo(
            center.x - sizePx * 0.48f, center.y + sizePx * 0.48f,
            center.x - sizePx * 0.48f, center.y - sizePx * 0.48f,
            center.x + sizePx * 0.12f, center.y - sizePx * 0.94f
        )
        close()
    }
    drawPath(crescent, color = gold)
    drawPath(crescent, color = white.copy(alpha = 0.9f), style = Stroke(width = 1.1.dp.toPx()))
    drawEightPointBling(Offset(center.x + sizePx * 0.28f, center.y), sizePx * 0.52f * pulse, sapphire, white)
    drawDiamondStar(Offset(center.x + sizePx * 0.28f, center.y - sizePx * 0.72f), sizePx * 0.22f * pulse, gold)
}

private fun DrawScope.drawImlekLanternCrest(center: Offset, sizePx: Float, pulse: Float) {
    val gold = Color(0xFFFFD166)
    val crimson = Color(0xFFBE123C)
    val bright = Color(0xFFFFF3C4)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(bright.copy(alpha = 0.70f * pulse), gold.copy(alpha = 0.35f * pulse), crimson.copy(alpha = 0.16f), Color.Transparent),
            center = center,
            radius = sizePx * 2.0f
        ),
        center = center,
        radius = sizePx * 2.0f
    )
    // Elegant imperial oval lantern silhouette with golden caps & tassel
    drawLine(color = gold, start = Offset(center.x, center.y - sizePx * 0.9f), end = Offset(center.x, center.y - sizePx * 0.55f), strokeWidth = 1.6.dp.toPx())
    drawOval(
        color = crimson,
        topLeft = Offset(center.x - sizePx * 0.62f, center.y - sizePx * 0.56f),
        size = Size(sizePx * 1.24f, sizePx * 1.02f)
    )
    drawOval(
        color = gold,
        topLeft = Offset(center.x - sizePx * 0.62f, center.y - sizePx * 0.56f),
        size = Size(sizePx * 1.24f, sizePx * 1.02f),
        style = Stroke(width = (sizePx * 0.11f).coerceAtLeast(1.4f))
    )
    drawOval(
        color = gold.copy(alpha = 0.6f),
        topLeft = Offset(center.x - sizePx * 0.28f, center.y - sizePx * 0.56f),
        size = Size(sizePx * 0.56f, sizePx * 1.02f),
        style = Stroke(width = 1.dp.toPx())
    )
    // Top & bottom gold caps + tassel
    drawLine(color = gold, start = Offset(center.x - sizePx * 0.34f, center.y - sizePx * 0.56f), end = Offset(center.x + sizePx * 0.34f, center.y - sizePx * 0.56f), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
    drawLine(color = gold, start = Offset(center.x - sizePx * 0.32f, center.y + sizePx * 0.46f), end = Offset(center.x + sizePx * 0.32f, center.y + sizePx * 0.46f), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
    drawLine(color = gold, start = Offset(center.x, center.y + sizePx * 0.46f), end = Offset(center.x, center.y + sizePx * 0.96f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
    drawDiamondStar(Offset(center.x, center.y - sizePx * 0.04f), sizePx * 0.28f * pulse, bright)
}

private fun DrawScope.drawNewYearStarburstCrest(center: Offset, sizePx: Float, pulse: Float) {
    val champagne = Color(0xFFFDE68A)
    val white = Color(0xFFFFFFFF)
    val amber = Color(0xFFD97706)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(white.copy(alpha = 0.80f * pulse), champagne.copy(alpha = 0.42f * pulse), amber.copy(alpha = 0.14f), Color.Transparent),
            center = center,
            radius = sizePx * 2.1f
        ),
        center = center,
        radius = sizePx * 2.1f
    )
    drawEightPointBling(center, sizePx * 1.05f * pulse, champagne, white)
    rotate(degrees = 22.5f, pivot = center) {
        drawDiamondStar(center, sizePx * 0.62f * pulse, white.copy(alpha = 0.85f))
    }
}

private fun DrawScope.drawNatalBethlehemStarCrest(center: Offset, sizePx: Float, pulse: Float) {
    val gold = Color(0xFFFFE599)
    val emerald = Color(0xFF34D399)
    val white = Color(0xFFFFFFFF)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(white.copy(alpha = 0.85f * pulse), gold.copy(alpha = 0.46f * pulse), emerald.copy(alpha = 0.16f), Color.Transparent),
            center = center,
            radius = sizePx * 2.2f
        ),
        center = center,
        radius = sizePx * 2.2f
    )
    // Elongated graceful Star of Bethlehem cross rays
    val star = Path().apply {
        moveTo(center.x, center.y - sizePx * 1.02f)
        lineTo(center.x + sizePx * 0.18f, center.y - sizePx * 0.18f)
        lineTo(center.x + sizePx * 1.15f, center.y)
        lineTo(center.x + sizePx * 0.18f, center.y + sizePx * 0.18f)
        lineTo(center.x, center.y + sizePx * 1.28f)
        lineTo(center.x - sizePx * 0.18f, center.y + sizePx * 0.18f)
        lineTo(center.x - sizePx * 1.15f, center.y)
        lineTo(center.x - sizePx * 0.18f, center.y - sizePx * 0.18f)
        close()
    }
    drawPath(star, color = gold)
    drawDiamondStar(center, sizePx * 0.56f * pulse, white)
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
