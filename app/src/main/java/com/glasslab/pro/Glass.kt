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
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.SurfaceProfile
import dev.chrisbanes.haze.glass.hazeGlass
import androidx.compose.foundation.shape.CornerSize

/**
 * 按当前 token 生成 Haze 模糊样式。
 */
@Composable
fun rememberGlassStyle(tokens: GlassTokens): HazeBlurStyle = remember(tokens) {
    HazeBlurStyle {
        blurEnabled(true)
        blurRadius(tokens.blurRadius.dp)
        backgroundColor(Color.White.copy(alpha = tokens.tintAlpha))
        noiseFactor(0.03f)
    }
}

/** Haze Glass 2 折射风格：从内置 Regular 出发，按 token 改折射/模糊/色散/高光。 */
@Composable
fun rememberHazeGlassStyle(tokens: GlassTokens, round: Boolean): GlassStyle = remember(tokens, round) {
    GlassStyle.regular.then {
        shape(RoundedCornerShape(if (round) 999.dp else tokens.radius.dp))
        surfaceProfile(if (round) SurfaceProfile.Circle else SurfaceProfile.Squircle)
        optics(
            GlassOptics.regular.copy(
                refractionStrength = (0.25f + 0.55f * (tokens.refraction / 100f)).coerceIn(0f, 1f),
                refractionHeightFraction = (0.12f + 0.20f * (tokens.thickness / 100f)).coerceIn(0f, 1f),
                blurRadius = OpticalSizeValue.Fixed(tokens.blurRadius.dp),
            )
        )
        chromaticAberrationStrength(if (tokens.dispersion) 0.6f else 0f)
        specularIntensity((0.5f + 0.5f * tokens.rimAlpha).coerceIn(0f, 1f))
        tint(Color.White.copy(alpha = (tokens.tintAlpha * 0.6f).coerceIn(0f, 1f)))
        backgroundColor(Color.White.copy(alpha = (tokens.tintAlpha * 0.45f).coerceIn(0f, 1f)))
        edgeSoftness(1.dp)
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
    sourcesMode: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val style = rememberGlassStyle(tokens)
    val glassStyle = rememberHazeGlassStyle(tokens, round = shape is RoundedCornerShape && shape.topStart == CornerSize(50))
    Box(modifier.clip(shape)) {
        // 材质采样：折射玻璃（haze-glass）或纯模糊
        if (tokens.useRefraction) {
            Box(
                Modifier
                    .matchParentSize()
                    .hazeGlass(
                        input = if (sourcesMode) HazeInput.Sources(state) else HazeInput.Backdrop(state),
                        style = glassStyle
                    )
            )
        } else {
            Box(
                Modifier
                    .matchParentSize()
                    .hazeBlur(
                        input = if (sourcesMode) HazeInput.Sources(state) else HazeInput.Backdrop(state),
                        style = style
                    )
            )
        }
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
