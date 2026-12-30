package com.glasslab.pro

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/** 皮肤：配色 / 圆角 / 玻璃默认观感 */
enum class Skin(val title: String, val accent: Long, val defaultRadius: Int) {
    ColorOS("ColorOS 凝光", 0xFF0A59F7L, 28),
    HyperOS("HyperOS", 0xFFFF6900L, 22),
    Ios("iOS 26", 0xFF007AFFL, 24),
    Nothing("Nothing", 0xFFD71921L, 16),
    Material("Material You", 0xFF6750A4L, 30);

    val accentColor: Color get() = Color(accent)
}

/** 材质参数（全局） */
data class GlassTokens(
    val blurRadius: Float = 30f,   // dp
    val tintAlpha: Float = 0.55f,  // 背景白染色 0..1
    val rimAlpha: Float = 0.85f,   // 边缘高光 0..1
    val radius: Float = 28f,       // 卡片圆角 dp
    val refraction: Float = 55f,   // 折射强度 0..100
    val thickness: Float = 60f,    // 玻璃厚度 0..100
    val useRefraction: Boolean = false, // 是否用 haze-glass 折射（默认纯模糊，折射为实验开关）
    val dispersion: Boolean = false,    // 色散
)

data class Song(val title: String, val artist: String, val vip: Boolean, val colors: List<Color>)

class AppState {
    var skin by mutableStateOf(Skin.ColorOS)
    var tokens by mutableStateOf(GlassTokens())
    var navIndex by mutableStateOf(0)
    var settingsOpen by mutableStateOf(false)
    var playing by mutableStateOf(false)
    var floatTab by mutableStateOf(0)
    var progress by mutableStateOf(0.18f)   // 播放进度 0..1
    val durationSec = 214                   // 3:34
    val positionSec: Int get() = (progress * durationSec).toInt()

    fun advance(dt: Float) {
        progress += dt / durationSec
        if (progress >= 1f) { progress = 0f; playing = false }
    }

    val songs = mutableStateListOf(
        Song("差三岁", "Jam", false, listOf(Color(0xFF5B8DEF), Color(0xFF9BC4FF))),
        Song("致爱 Your Song", "鹿晗", true, listOf(Color(0xFF2F6B4F), Color(0xFF7FBF8E))),
        Song("丹青客（Cover 小曲儿 / HITA）", "漆柚 / 晨光。", false, listOf(Color(0xFFE8C48A), Color(0xFF8C6B3F))),
        Song("海金心", "金海心", true, listOf(Color(0xFF3B4A8C), Color(0xFF8A9BE0))),
        Song("夜曲", "周杰伦", false, listOf(Color(0xFF2B2B3A), Color(0xFF6C6C8E))),
        Song("泡沫", "G.E.M. 邓紫棋", false, listOf(Color(0xFF9B5CFF), Color(0xFFFF7A59))),
    )

    fun selectSkin(s: Skin) {
        skin = s
        tokens = tokens.copy(radius = s.defaultRadius.toFloat())
    }
}
