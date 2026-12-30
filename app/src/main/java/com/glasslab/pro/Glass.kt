package com.glasslab.pro

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * 按当前 token 生成 Haze 模糊样式。
 */
@Composable
fun rememberGlassStyle(tokens: GlassTokens): HazeBlurStyle = remember(tokens) {
    HazeBlurStyle {
        blurRadius(tokens.blurRadius.dp)
        backgroundColor(Color.White.copy(alpha = tokens.tintAlpha))
        noiseFactor(0.03f)
    }
}

/**
 * 液态玻璃容器（Haze 2）：
 * - 背后内容先标 `hazeSource`，这里用 `hazeBlur(HazeInput.Backdrop(state))` 采样模糊；
 * - 再叠白色染色、镜面高光与边缘环。
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    state: HazeState,
    tokens: GlassTokens,
    content: @Composable BoxScope.() -> Unit,
) {
    val style = rememberGlassStyle(tokens)
    Box(modifier.clip(shape)) {
        // 模糊采样
        Box(
            Modifier
                .matchParentSize()
                .hazeBlur(input = HazeInput.Backdrop(state), style = style)
        )
        // 镜面高光
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.22f * tokens.rimAlpha),
                        Color.Transparent
                    )
                )
            )
        )
        // 边缘环
        Box(
            Modifier.matchParentSize().border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = tokens.rimAlpha),
                        Color.White.copy(alpha = tokens.rimAlpha * 0.45f)
                    )
                ),
                shape = shape
            )
        )
        Box(Modifier.matchParentSize(), content = content)
    }
}
