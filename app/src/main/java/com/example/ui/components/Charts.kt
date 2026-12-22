package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChartPalette
import com.example.ui.theme.DompetKuThemeExtras
import com.example.util.Formatters
import com.example.viewmodel.MonthlySummary

@Composable
fun DonutBreakdownChart(
    data: Map<String, Long>,
    centerLabel: String,
    masked: Boolean,
    modifier: Modifier = Modifier,
    colors: List<Color> = ChartPalette
) {
    val total = data.values.sum().coerceAtLeast(1L)
    val progress = remember(data) { Animatable(0f) }
    LaunchedEffect(data) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
    }

    val entries = data.entries.sortedByDescending { it.value }
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(136.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(132.dp)) {
                val stroke = 18.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2f, stroke / 2f)

                if (entries.isEmpty()) {
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke)
                    )
                } else {
                    var start = -90f
                    entries.forEachIndexed { idx, entry ->
                        val rawSweep = (entry.value.toFloat() / total.toFloat()) * 360f
                        val sweep = (rawSweep * progress.value - 2f).coerceAtLeast(0.5f)
                        drawArc(
                            color = colors[idx % colors.size],
                            startAngle = start,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Butt)
                        )
                        start += rawSweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = centerLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (entries.isEmpty()) "0" else Formatters.rupiahCompact(total, masked),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            entries.take(5).forEachIndexed { idx, entry ->
                val pct = (entry.value.toDouble() / total.toDouble()) * 100.0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(colors[idx % colors.size])
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = entry.key,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = Formatters.percent(pct),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (entries.size > 5) {
                Text(
                    text = "+${entries.size - 5} kategori lain",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MonthlyCashflowBarChart(
    history: List<MonthlySummary>,
    masked: Boolean,
    modifier: Modifier = Modifier
) {
    val wealth = DompetKuThemeExtras.wealth
    val maxVal = history.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(1L) ?: 1L
    val progress = remember(history) { Animatable(0f) }
    LaunchedEffect(history) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
    }
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            LegendDot("Pemasukan", wealth.income)
            LegendDot("Pengeluaran", wealth.expense)
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
        ) {
            // Subtle baseline & mid gridline
            val baselineY = size.height - 4.dp.toPx()
            drawLine(gridColor, Offset(0f, baselineY), Offset(size.width, baselineY), 1.dp.toPx())
            drawLine(gridColor.copy(alpha = 0.5f), Offset(0f, baselineY / 2f), Offset(size.width, baselineY / 2f), 1.dp.toPx())

            if (history.isEmpty()) return@Canvas
            val slotWidth = size.width / history.size
            val barWidth = (slotWidth * 0.28f).coerceAtMost(20.dp.toPx())
            val gap = 4.dp.toPx()
            val maxBarHeight = baselineY - 8.dp.toPx()

            history.forEachIndexed { idx, item ->
                val centerX = slotWidth * idx + slotWidth / 2f
                val incHeight = ((item.income.toFloat() / maxVal.toFloat()) * maxBarHeight * progress.value)
                    .coerceAtLeast(if (item.income > 0) 4.dp.toPx() else 0f)
                val expHeight = ((item.expense.toFloat() / maxVal.toFloat()) * maxBarHeight * progress.value)
                    .coerceAtLeast(if (item.expense > 0) 4.dp.toPx() else 0f)

                if (incHeight > 0f) {
                    drawRoundRect(
                        color = wealth.income,
                        topLeft = Offset(centerX - barWidth - gap / 2f, baselineY - incHeight),
                        size = Size(barWidth, incHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
                if (expHeight > 0f) {
                    drawRoundRect(
                        color = wealth.expense,
                        topLeft = Offset(centerX + gap / 2f, baselineY - expHeight),
                        size = Size(barWidth, expHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            history.forEach { item ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!masked && (item.income > 0 || item.expense > 0)) {
                        val diff = item.income - item.expense
                        Text(
                            text = (if (diff >= 0) "+" else "") + Formatters.rupiahCompact(diff),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (diff >= 0) wealth.income else wealth.expense,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun HealthScoreGauge(
    score: Int,
    grade: String,
    size: Dp = 128.dp
) {
    val wealth = DompetKuThemeExtras.wealth
    val clamped = score.coerceIn(0, 100)
    val animated = remember(clamped) { Animatable(0f) }
    LaunchedEffect(clamped) {
        animated.animateTo(clamped / 100f, animationSpec = tween(800, easing = FastOutSlowInEasing))
    }

    val arcColor = when {
        clamped >= 80 -> wealth.income
        clamped >= 60 -> wealth.gold
        else -> wealth.expense
    }
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = 12.dp.toPx()
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)

            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(arcColor.copy(alpha = 0.7f), arcColor)),
                startAngle = 140f,
                sweepAngle = 260f * animated.value,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$clamped",
                style = MaterialTheme.typography.displayMedium,
                color = arcColor
            )
            Text(
                text = grade,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun CompoundGrowthMiniChart(
    points: List<Pair<Int, Long>>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return
    val maxVal = points.maxOf { it.second }.coerceAtLeast(1L)
    val primary = MaterialTheme.colorScheme.primary
    val gold = DompetKuThemeExtras.wealth.gold

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            val sampled = if (points.size > 12) {
                points.filterIndexed { i, _ -> i % ((points.size + 11) / 12) == 0 || i == points.lastIndex }
            } else points

            sampled.forEachIndexed { idx, (year, value) ->
                val frac = (value.toFloat() / maxVal.toFloat()).coerceIn(0.06f, 1f)
                val barColor = if (idx == sampled.lastIndex) gold else primary
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((68 * frac).dp)
                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                            .background(barColor.copy(alpha = 0.2f + 0.8f * frac))
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${year}t",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
