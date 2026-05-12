package ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.*
import model.MonthlyBar
import model.Sentiment
import model.WeeklySummary
import kotlin.math.*

// ─────────────────────────────────────────────
//  ANIMATED BAR CHART  (Income vs Expense)
// ─────────────────────────────────────────────
@Composable
fun BarChart(
    bars: List<MonthlyBar>,
    modifier: Modifier = Modifier
) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animProgress.animateTo(1f, tween(1200, easing = EaseOutCubic))
    }

    val incomeColor  = Color(0xFF43A047)
    val expenseColor = Color(0xFFE53935)
    val savingColor  = Color(0xFF1E88E5)
    val gridColor    = Color(0x1AFFFFFF)
    val textColor    = Color(0xFFB0BEC5)

    val maxValue = bars.maxOf { maxOf(it.income, it.expense) } * 1.15

    val textMeasurer = rememberTextMeasurer()

    Column(modifier) {
        // Legend
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            LegendDot("Income",  incomeColor)
            LegendDot("Expense", expenseColor)
            LegendDot("Savings", savingColor)
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val leftPad  = 60.dp.toPx()
            val botPad   = 40.dp.toPx()
            val chartW   = size.width - leftPad
            val chartH   = size.height - botPad

            // Horizontal grid lines
            val gridLines = 5
            repeat(gridLines + 1) { i ->
                val y = chartH - (chartH * i / gridLines)
                drawLine(gridColor, Offset(leftPad, y), Offset(size.width, y), strokeWidth = 1f)

                val label = ((maxValue * i / gridLines) / 1000).toInt().toString() + "k"
                val labelLayout = textMeasurer.measure(
                    text = label,
                    style = TextStyle(color = textColor, fontSize = 10.sp)
                )
                drawText(
                    textMeasurer = textMeasurer,
                    text = label,
                    topLeft = Offset(
                        leftPad - labelLayout.size.width - 8f,
                        y - labelLayout.size.height / 2f
                    ),
                    style = TextStyle(color = textColor, fontSize = 10.sp)
                )
            }

            val groupCount = bars.size
            val groupW     = chartW / groupCount
            val barW       = groupW * 0.22f
            val gap        = barW * 0.3f

            bars.forEachIndexed { i, bar ->
                val cx    = leftPad + groupW * i + groupW / 2
                val incH  = (chartH * (bar.income  / maxValue) * animProgress.value).toFloat()
                val expH  = (chartH * (bar.expense / maxValue) * animProgress.value).toFloat()
                val savH  = (chartH * (maxOf(0.0, bar.savings) / maxValue) * animProgress.value).toFloat()

                // Income bar
                drawRoundRect(
                    color = incomeColor,
                    topLeft = Offset(cx - barW * 1.5f - gap, chartH - incH),
                    size = Size(barW, incH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Expense bar
                drawRoundRect(
                    color = expenseColor,
                    topLeft = Offset(cx - barW / 2f, chartH - expH),
                    size = Size(barW, expH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Savings bar
                drawRoundRect(
                    color = savingColor,
                    topLeft = Offset(cx + barW / 2f + gap, chartH - savH),
                    size = Size(barW, savH),
                    cornerRadius = CornerRadius(6f, 6f)
                )

                // Month label (centered)
                val monthLayout = textMeasurer.measure(
                    text = bar.month,
                    style = TextStyle(color = textColor, fontSize = 10.sp)
                )
                drawText(
                    textMeasurer = textMeasurer,
                    text = bar.month,
                    topLeft = Offset(
                        cx - monthLayout.size.width / 2f,
                        size.height - monthLayout.size.height - 4f
                    ),
                    style = TextStyle(color = textColor, fontSize = 10.sp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
//  DONUT CHART  (Category Breakdown)
// ─────────────────────────────────────────────
@Composable
fun DonutChart(
    data: Map<String, Double>,
    modifier: Modifier = Modifier
) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animProgress.animateTo(1f, tween(1400, easing = EaseOutCubic))
    }

    val palette = listOf(
        Color(0xFF1E88E5), Color(0xFFE53935), Color(0xFF43A047),
        Color(0xFFFB8C00), Color(0xFF8E24AA), Color(0xFF00ACC1),
        Color(0xFFE91E63), Color(0xFF78909C)
    )
    val total  = data.values.sum()
    val slices = data.entries.toList()

    val textMeasurer = rememberTextMeasurer()

    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        // Donut
        Canvas(Modifier.size(180.dp)) {
            val stroke    = 48.dp.toPx()
            val diameter  = size.minDimension - stroke
            val topLeft   = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
            var startAngle = -90f

            slices.forEachIndexed { i, (_, value) ->
                val sweep = (value / total * 360f * animProgress.value).toFloat()
                drawArc(
                    color      = palette[i % palette.size],
                    startAngle = startAngle + 1f,
                    sweepAngle = sweep - 2f,
                    useCenter  = false,
                    topLeft    = Offset(topLeft.x, topLeft.y),
                    size       = Size(diameter, diameter),
                    style      = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                startAngle += sweep
            }

            // "Expenses" label (centered)
            val expLabel = "Expenses"
            val expLayout = textMeasurer.measure(
                text = expLabel,
                style = TextStyle(color = Color(0xFFB0BEC5), fontSize = 11.sp)
            )
            drawText(
                textMeasurer = textMeasurer,
                text = expLabel,
                topLeft = Offset(
                    size.width / 2 - expLayout.size.width / 2f,
                    size.height / 2 - expLayout.size.height - 4f
                ),
                style = TextStyle(color = Color(0xFFB0BEC5), fontSize = 11.sp)
            )

            // Total amount label (centered, bold)
            val totalLabel = "$${"%,.0f".format(total)}"
            val totalLayout = textMeasurer.measure(
                text = totalLabel,
                style = TextStyle(
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            drawText(
                textMeasurer = textMeasurer,
                text = totalLabel,
                topLeft = Offset(
                    size.width / 2 - totalLayout.size.width / 2f,
                    size.height / 2 + 4f
                ),
                style = TextStyle(
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(Modifier.width(20.dp))

        // Legend
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            slices.forEachIndexed { i, (label, value) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(10.dp).clip(CircleShape)
                            .background(palette[i % palette.size])
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text  = "$label  ${"%.0f".format(value / total * 100)}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF90A4AE)
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
//  STACKED SENTIMENT BAR CHART  (Weekly)
// ─────────────────────────────────────────────
@Composable
fun SentimentStackedBar(
    weekly: List<WeeklySummary>,
    modifier: Modifier = Modifier
) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animProgress.animateTo(1f, tween(1000, easing = EaseOutCubic))
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        weekly.forEach { w ->
            val total = w.total.toFloat().coerceAtLeast(1f)
            Column {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(w.week, style = MaterialTheme.typography.labelMedium, color = Color(0xFFB0BEC5))
                    Text(
                        "${w.positiveCount}✅  ${w.neutralCount}⚪  ${w.negativeCount}🔴",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF90A4AE)
                    )
                }
                Spacer(Modifier.height(4.dp))
                // Stacked bar row
                Row(
                    Modifier.fillMaxWidth().height(22.dp).clip(RoundedCornerShape(11.dp))
                ) {
                    val posW = (w.positiveCount / total * animProgress.value)
                    val neuW = (w.neutralCount  / total * animProgress.value)
                    val negW = (w.negativeCount / total * animProgress.value)

                    if (posW > 0) Box(Modifier.weight(posW.coerceAtLeast(0.001f)).fillMaxHeight().background(Color(0xFF43A047)))
                    if (neuW > 0) Box(Modifier.weight(neuW.coerceAtLeast(0.001f)).fillMaxHeight().background(Color(0xFF616161)))
                    if (negW > 0) Box(Modifier.weight(negW.coerceAtLeast(0.001f)).fillMaxHeight().background(Color(0xFFE53935)))
                    val rem = 1f - posW - neuW - negW
                    if (rem > 0) Box(Modifier.weight(rem.coerceAtLeast(0.001f)).fillMaxHeight().background(Color(0xFF263238)))
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
//  HEALTH GAUGE  (Positive Ratio Arc)
// ─────────────────────────────────────────────
@Composable
fun HealthGauge(
    score: Float,          // 0f – 1f
    modifier: Modifier = Modifier
) {
    val animScore = remember { Animatable(0f) }
    LaunchedEffect(score) {
        animScore.animateTo(score, spring(dampingRatio = 0.5f, stiffness = 100f))
    }
    val gaugeColor = lerp(Color(0xFFE53935), Color(0xFF43A047), animScore.value)

    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier.size(160.dp)) {
        val stroke    = 20.dp.toPx()
        val padding   = stroke / 2
        val arcRect   = Rect(padding, padding, size.width - padding, size.height - padding)

        // Background track
        drawArc(
            color      = Color(0xFF37474F),
            startAngle = 150f,
            sweepAngle = 240f,
            useCenter  = false,
            topLeft    = arcRect.topLeft,
            size       = arcRect.size,
            style      = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        // Filled arc
        drawArc(
            color      = gaugeColor,
            startAngle = 150f,
            sweepAngle = 240f * animScore.value,
            useCenter  = false,
            topLeft    = arcRect.topLeft,
            size       = arcRect.size,
            style      = Stroke(width = stroke, cap = StrokeCap.Round)
        )

        // Score % text (centered, bold)
        val scoreText = "${(animScore.value * 100).toInt()}%"
        val scoreLayout = textMeasurer.measure(
            text = scoreText,
            style = TextStyle(
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        )
        drawText(
            textMeasurer = textMeasurer,
            text = scoreText,
            topLeft = Offset(
                size.width / 2 - scoreLayout.size.width / 2f,
                size.height * 0.55f
            ),
            style = TextStyle(
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        )

        // "Health Score" label (centered)
        val labelText = "Health Score"
        val labelLayout = textMeasurer.measure(
            text = labelText,
            style = TextStyle(color = Color(0xFF90A4AE), fontSize = 10.sp)
        )
        drawText(
            textMeasurer = textMeasurer,
            text = labelText,
            topLeft = Offset(
                size.width / 2 - labelLayout.size.width / 2f,
                size.height * 0.73f
            ),
            style = TextStyle(color = Color(0xFF90A4AE), fontSize = 10.sp)
        )
    }
}

// ─────────────────────────────────────────────
//  LINE CHART  (Income trend)
// ─────────────────────────────────────────────
@Composable
fun LineChart(
    bars: List<MonthlyBar>,
    modifier: Modifier = Modifier
) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animProgress.animateTo(1f, tween(1600, easing = EaseInOutCubic))
    }

    val incomeColor  = Color(0xFF43A047)
    val expenseColor = Color(0xFFE53935)

    Canvas(modifier) {
        val leftPad  = 20.dp.toPx()
        val botPad   = 10.dp.toPx()
        val chartW   = size.width - leftPad
        val chartH   = size.height - botPad
        val maxVal   = bars.maxOf { maxOf(it.income, it.expense) } * 1.1
        val step     = chartW / (bars.size - 1).coerceAtLeast(1)

        fun xAt(i: Int) = leftPad + i * step
        fun yAt(v: Double) = (chartH - chartH * (v / maxVal)).toFloat()

        // Gradient fill under income line
        val incomePath = Path()
        incomePath.moveTo(xAt(0), yAt(bars[0].income))
        bars.forEachIndexed { i, b -> if (i > 0) incomePath.lineTo(xAt(i), yAt(b.income)) }
        incomePath.lineTo(xAt(bars.lastIndex), chartH)
        incomePath.lineTo(xAt(0), chartH)
        incomePath.close()
        drawPath(
            incomePath,
            Brush.verticalGradient(listOf(incomeColor.copy(alpha = 0.35f), Color.Transparent))
        )

        // Draw income line
        val pts = bars.mapIndexed { i, b -> Offset(xAt(i), yAt(b.income)) }
        val maxIdx = (pts.size * animProgress.value).toInt().coerceIn(1, pts.size)
        for (i in 1 until maxIdx) {
            drawLine(incomeColor, pts[i - 1], pts[i], strokeWidth = 3f, cap = StrokeCap.Round)
        }

        // Draw expense line
        val epts = bars.mapIndexed { i, b -> Offset(xAt(i), yAt(b.expense)) }
        for (i in 1 until maxIdx) {
            drawLine(
                expenseColor, epts[i - 1], epts[i],
                strokeWidth = 3f, cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f))
            )
        }

        // Dots
        for (i in 0 until maxIdx) {
            drawCircle(incomeColor,  radius = 6f, center = pts[i])
            drawCircle(Color(0xFF1B2A35), radius = 3f, center = pts[i])
            drawCircle(expenseColor, radius = 6f, center = epts[i])
            drawCircle(Color(0xFF1B2A35), radius = 3f, center = epts[i])
        }
    }
}

// ─────────────────────────────────────────────
//  MINI HELPERS
// ─────────────────────────────────────────────
@Composable
fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF90A4AE))
    }
}

private fun EaseOutElastic() = springSpec(dampingRatio = 0.5f, stiffness = 100f)
private fun springSpec(dampingRatio: Float, stiffness: Float) =
    SpringSpec<Float>(dampingRatio = dampingRatio, stiffness = stiffness)

private val EaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
private val EaseInOutCubic = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)