package com.sarnoetics.matricmass.presentation.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarnoetics.matricmass.ui.theme.*

// --- PREMIUM CARD ---
@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = CardDark,
    borderColor: Color = Color(0xFFE2E8F0),
    borderWidth: Dp = 1.dp,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .border(borderWidth, borderColor, shape),
        shape = shape,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            content()
        }
    }
}

// --- GLOWING LINE CHART ---
@Composable
fun GlowingLineChart(
    points: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    lineGradient: Brush = Brush.horizontalGradient(listOf(PrimaryPurple, PrimaryBlue)),
    glowColor: Color = PrimaryPurple.copy(alpha = 0.5f)
) {
    if (points.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("No data available", color = TextSecondary, fontSize = 14.sp)
        }
        return
    }

    val maxVal = points.maxOrNull() ?: 100f
    val minVal = points.minOrNull() ?: 0f
    val range = if (maxVal - minVal == 0f) 100f else maxVal - minVal

    Column(modifier = modifier) {
        Canvas(modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(vertical = 8.dp)
        ) {
            val width = size.width
            val height = size.height
            val spacing = width / (points.size - 1).coerceAtLeast(1)

            val pathPoints = points.mapIndexed { idx, p ->
                val x = idx * spacing
                val ratio = (p - minVal) / range
                val y = height - (ratio * (height - 60f) + 30f)
                Offset(x, y)
            }

            // Draw area gradient under line
            val areaPath = Path().apply {
                if (pathPoints.isNotEmpty()) {
                    moveTo(pathPoints.first().x, height)
                    pathPoints.forEach { point ->
                        lineTo(point.x, point.y)
                    }
                    lineTo(pathPoints.last().x, height)
                    close()
                }
            }

            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(glowColor.copy(alpha = 0.3f), Color.Transparent),
                    startY = 0f,
                    endY = height
                )
            )

            // Draw line
            val linePath = Path().apply {
                if (pathPoints.isNotEmpty()) {
                    moveTo(pathPoints.first().x, pathPoints.first().y)
                    for (i in 1 until pathPoints.size) {
                        val p0 = pathPoints[i - 1]
                        val p1 = pathPoints[i]
                        val controlX = (p0.x + p1.x) / 2
                        quadraticTo(controlX, p0.y, controlX, p1.y)
                        lineTo(p1.x, p1.y)
                    }
                }
            }

            drawPath(
                path = linePath,
                brush = lineGradient,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw Glowing Dots
            pathPoints.forEachIndexed { idx, offset ->
                drawCircle(
                    color = glowColor.copy(alpha = 0.4f),
                    radius = 8.dp.toPx(),
                    center = offset
                )
                drawCircle(
                    color = Color.White,
                    radius = 4.dp.toPx(),
                    center = offset
                )
            }
        }

        // Labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// --- GLOWING BAR CHART ---
@Composable
fun GlowingBarChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    barGradient: Brush = Brush.verticalGradient(listOf(PrimaryBlue, PrimaryCyan)),
    glowColor: Color = PrimaryBlue.copy(alpha = 0.4f)
) {
    if (values.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("No data available", color = TextSecondary, fontSize = 14.sp)
        }
        return
    }

    val maxVal = values.maxOrNull() ?: 100f
    val normalizedValues = values.map { if (maxVal == 0f) 0f else it / maxVal }

    Column(modifier = modifier) {
        Canvas(modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(vertical = 8.dp)
        ) {
            val width = size.width
            val height = size.height
            val barCount = values.size
            val barSpacing = 16.dp.toPx()
            val totalSpacingWidth = barSpacing * (barCount - 1)
            val barWidth = (width - totalSpacingWidth) / barCount

            for (i in 0 until barCount) {
                val x = i * (barWidth + barSpacing)
                val barHeight = normalizedValues[i] * (height - 20f)
                val y = height - barHeight

                val rectPath = Path().apply {
                    val rect = Rect(x, y, x + barWidth, height)
                    val radius = CornerRadius(8.dp.toPx())
                    addRoundRect(
                        RoundRect(
                            rect = rect,
                            topLeft = radius,
                            topRight = radius,
                            bottomLeft = CornerRadius.Zero,
                            bottomRight = CornerRadius.Zero
                        )
                    )
                }

                drawPath(
                    path = rectPath,
                    brush = barGradient
                )

                drawRect(
                    color = glowColor.copy(alpha = 0.1f * normalizedValues[i]),
                    topLeft = Offset(x - 2.dp.toPx(), y - 2.dp.toPx()),
                    size = Size(barWidth + 4.dp.toPx(), barHeight + 2.dp.toPx())
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.width(36.dp),
                    color = TextSecondary,
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// --- PREMIUM PROGRESS RING ---
@Composable
fun PremiumProgressRing(
    progress: Float,
    targetText: String,
    consumedText: String,
    modifier: Modifier = Modifier,
    ringColor: Color = SuccessGreen,
    ringSize: Dp = 120.dp,
    strokeWidth: Dp = 10.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(1000),
        label = "progress"
    )

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val size = this.size
            val strokeWidthPx = strokeWidth.toPx()
            val diameter = size.minDimension - strokeWidthPx
            val topLeft = Offset(
                (size.width - diameter) / 2,
                (size.height - diameter) / 2
            )

            // Background Track
            drawArc(
                color = ringColor.copy(alpha = 0.12f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )

            // Active Progress Arch
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )
        }

        // Texts
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = consumedText,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "/ $targetText",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// --- FILTER SELECTOR ROW ---
@Composable
fun FilterSelector(
    filters: List<String>,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = CardLight,
    selectedColor: Color = PrimaryPurple
) {
    Row(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        filters.forEach { filter ->
            val isSelected = filter == selectedFilter
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        color = if (isSelected) selectedColor else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onFilterSelected(filter) }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = filter,
                    color = if (isSelected) Color.White else TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}
