package com.expensemanager.ui.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable fun PieChart(
    values: List<Float>, colors: List<Color>, modifier: Modifier = Modifier,
    strokeWidth: Float = 30f, donut: Boolean = true
) {
    val total = values.sum().takeIf { it > 0 } ?: 1f
    Canvas(modifier) {
        var startAngle = -90f
        val radius = minOf(size.width, size.height) / 2 - strokeWidth / 2
        val center = Offset(size.width / 2, size.height / 2)
        values.forEachIndexed { i, v ->
            val sweep = (v / total) * 360f
            drawArc(
                color = colors.getOrElse(i) { Color.Gray },
                startAngle = startAngle, sweepAngle = sweep, useCenter = !donut,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = if (donut) Stroke(width = strokeWidth, cap = StrokeCap.Butt) else androidx.compose.ui.graphics.drawscope.Fill
            )
            startAngle += sweep
        }
    }
}

@Composable fun BarChart(
    labels: List<String>, values: List<Float>, color: Color, modifier: Modifier = Modifier
) {
    val maxV = values.maxOrNull()?.takeIf { it > 0 } ?: 1f
    Canvas(modifier) {
        val barW = size.width / (values.size * 2).coerceAtLeast(1)
        values.forEachIndexed { i, v ->
            val h = (v / maxV) * size.height
            val x = i * barW * 2 + barW / 2
            drawRoundRect(
                color = color,
                topLeft = Offset(x, size.height - h),
                size = Size(barW, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )
        }
    }
}

@Composable fun LineChart(
    values: List<Float>, color: Color, modifier: Modifier = Modifier
) {
    if (values.size < 2) { Box(modifier); return }
    val maxV = values.maxOrNull()?.takeIf { it > 0 } ?: 1f
    Canvas(modifier) {
        val stepX = size.width / (values.size - 1)
        val path = Path()
        values.forEachIndexed { i, v ->
            val x = i * stepX
            val y = size.height - (v / maxV) * size.height
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(width = 4f, cap = StrokeCap.Round))
    }
}