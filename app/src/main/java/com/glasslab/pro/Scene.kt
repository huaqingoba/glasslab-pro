package com.glasslab.pro

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * 全屏演示背景：远山 / 湖面 / 天空 / 柔光。所有玻璃表面都从这层采样。
 */
fun DrawScope.drawPhoto(w: Float, h: Float) {
    if (w <= 0f || h <= 0f) return

    // 天空
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFBFD8EE), Color(0xFFE7D9C4), Color(0xFFD9C3A6)),
            startY = 0f, endY = h * 0.30f
        ),
        topLeft = Offset.Zero, size = Size(w, h * 0.30f)
    )

    // 远山（暖棕，圆润山脊 + 雪顶）
    val far = Path().apply {
        moveTo(0f, h * 0.25f)
        cubicTo(w * 0.06f, h * 0.22f, w * 0.12f, h * 0.13f, w * 0.20f, h * 0.13f)
        cubicTo(w * 0.27f, h * 0.13f, w * 0.30f, h * 0.20f, w * 0.38f, h * 0.20f)
        cubicTo(w * 0.46f, h * 0.20f, w * 0.50f, h * 0.08f, w * 0.58f, h * 0.08f)
        cubicTo(w * 0.66f, h * 0.08f, w * 0.70f, h * 0.19f, w * 0.78f, h * 0.19f)
        cubicTo(w * 0.86f, h * 0.19f, w * 0.90f, h * 0.11f, w * 0.97f, h * 0.11f)
        lineTo(w, h * 0.13f)
        lineTo(w, h * 0.32f)
        lineTo(0f, h * 0.32f)
        close()
    }
    drawPath(far, Brush.verticalGradient(listOf(Color(0xFFC7A27C), Color(0xFFA17E5C)), startY = h * 0.08f, endY = h * 0.32f))

    // 雪顶（主峰）
    val snow = Path().apply {
        moveTo(w * 0.50f, h * 0.125f)
        cubicTo(w * 0.53f, h * 0.095f, w * 0.55f, h * 0.08f, w * 0.58f, h * 0.08f)
        cubicTo(w * 0.62f, h * 0.08f, w * 0.65f, h * 0.115f, w * 0.67f, h * 0.135f)
        cubicTo(w * 0.63f, h * 0.125f, w * 0.60f, h * 0.15f, w * 0.57f, h * 0.135f)
        cubicTo(w * 0.545f, h * 0.15f, w * 0.52f, h * 0.135f, w * 0.50f, h * 0.125f)
        close()
    }
    drawPath(snow, Color.White.copy(alpha = 0.85f))

    // 近山（灰褐）
    val near = Path().apply {
        moveTo(0f, h * 0.31f)
        cubicTo(w * 0.08f, h * 0.28f, w * 0.14f, h * 0.20f, w * 0.23f, h * 0.20f)
        cubicTo(w * 0.31f, h * 0.20f, w * 0.35f, h * 0.27f, w * 0.43f, h * 0.27f)
        cubicTo(w * 0.52f, h * 0.27f, w * 0.56f, h * 0.17f, w * 0.63f, h * 0.17f)
        cubicTo(w * 0.71f, h * 0.17f, w * 0.76f, h * 0.26f, w * 0.84f, h * 0.26f)
        cubicTo(w * 0.92f, h * 0.26f, w * 0.96f, h * 0.22f, w, h * 0.21f)
        lineTo(w, h * 0.36f)
        lineTo(0f, h * 0.36f)
        close()
    }
    drawPath(near, Brush.verticalGradient(listOf(Color(0xFF8B7565), Color(0xFF6B5A4E)), startY = h * 0.17f, endY = h * 0.36f))

    // 湖面
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF3E6FA8), Color(0xFF2F5D93), Color(0xFF4A7CB4)),
            startY = h * 0.34f, endY = h * 0.56f
        ),
        topLeft = Offset(0f, h * 0.34f), size = Size(w, h * 0.22f)
    )
    // 湖面波光
    for (i in 0 until 16) {
        val y = h * (0.355f + i * 0.012f)
        val alpha = 0.10f + (i % 3) * 0.04f
        drawLine(
            color = Color.White.copy(alpha = alpha),
            start = Offset(w * (0.05f + (i * 0.13f) % 0.5f), y),
            end = Offset(w * (0.45f + (i * 0.17f) % 0.5f), y),
            strokeWidth = 2f
        )
    }

    // 下半屏：柔和浅色（列表可读性）
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0x00DCE6F2), Color(0xE6DCE6F2), Color(0xFFD8E3F0)),
            startY = h * 0.46f, endY = h * 0.62f
        ),
        topLeft = Offset(0f, h * 0.46f), size = Size(w, h * 0.54f)
    )
    drawRect(color = Color(0xFFD8E3F0), topLeft = Offset(0f, h * 0.62f), size = Size(w, h * 0.38f))

    // 近岸暗色坡地
    val bank = Path().apply {
        moveTo(0f, h * 0.52f)
        lineTo(w * 0.25f, h * 0.50f)
        lineTo(w * 0.55f, h * 0.53f)
        lineTo(w * 0.80f, h * 0.50f)
        lineTo(w, h * 0.52f)
        lineTo(w, h * 0.56f)
        lineTo(0f, h * 0.56f)
        close()
    }
    drawPath(bank, Color(0xFF5C6E86).copy(alpha = 0.35f))

    // 柔光
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
            center = Offset(w * 0.15f, h * 0.05f), radius = w * 0.5f
        ),
        radius = w * 0.5f, center = Offset(w * 0.15f, h * 0.05f)
    )
}

/** 封面占位图：斜向渐变 + 高光圆 */
fun DrawScope.drawCover(colors: List<Color>, radius: Float = 0f) {
    val w = size.width
    val h = size.height
    drawRect(brush = Brush.linearGradient(colors, start = Offset(0f, 0f), end = Offset(w, h)))
    drawCircle(
        color = Color.White.copy(alpha = 0.28f),
        radius = w * 0.42f,
        center = Offset(w * 0.72f, h * 0.26f)
    )
    drawCircle(
        color = Color.Black.copy(alpha = 0.12f),
        radius = w * 0.30f,
        center = Offset(w * 0.22f, h * 0.82f)
    )
    if (radius > 0f) {
        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius),
            style = Stroke(width = 0.01f)
        )
    }
}
