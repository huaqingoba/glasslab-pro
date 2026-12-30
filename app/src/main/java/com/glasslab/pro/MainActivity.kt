package com.glasslab.pro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { GlassProApp() }
    }
}

@Composable
fun GlassProApp() {
    val state = remember { AppState() }
    LaunchedEffect(state.playing) {
        while (state.playing) {
            delay(100)
            state.advance(0.1f)
        }
    }
    val photoState = rememberHazeState()
    val listState = rememberHazeState()
    val tokens = state.tokens
    val radius = tokens.radius.dp
    val shape = RoundedCornerShape(radius)

    Box(Modifier.fillMaxSize().background(Color(0xFFD8E3F0))) {

        // ——— 背景照片（Haze 采样源 A） ———
        Box(Modifier.fillMaxSize().hazeSource(photoState)) {
            Canvas(Modifier.fillMaxSize()) { drawPhoto(size.width, size.height) }
        }

        // ——— 可滚动歌曲列表（Haze 采样源 B，从 552dp 开始） ———
        SongList(
            state = state,
            hazeState = listState,
            modifier = Modifier.fillMaxSize().padding(bottom = 184.dp).clipToBounds()
        )

        // ——— 顶栏图标（压在照片上） ———
        Row(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconGlyph("menu", Color(0xFF1D1D22), Modifier.size(26.dp))
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(36.dp).clip(CircleShape).clickable { state.settingsOpen = true },
                contentAlignment = Alignment.Center
            ) { IconGlyph("settings", Color(0xFF1D1D22), Modifier.size(26.dp)) }
        }

        // ——— 欢迎卡（玻璃，采样照片） ———
        GlassCard(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 196.dp, start = 16.dp, end = 16.dp)
                .fillMaxWidth()
                .height(86.dp),
            shape = shape,
            state = photoState,
            tokens = tokens
        ) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(52.dp).clip(CircleShape).background(Color(0xFF3E4A5C)),
                    contentAlignment = Alignment.Center
                ) { Canvas(Modifier.fillMaxSize()) { drawCover(listOf(Color(0xFF2F3B4E), Color(0xFF8C6B3F))) } }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("欢迎，", color = Color(0xFF1D1D22), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("今天也要网抑", color = Color(0xFF111111), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // ——— 横向推荐卡 ———
        Row(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 292.dp)
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FeatureCard(
                state = state, photoState = photoState,
                kicker = "今日精选", title = "每日推荐",
                colors = listOf(Color(0xFF5AA9E6), Color(0xFF1F5FA8)),
                coverColors = listOf(Color(0xFF7EC8FF), Color(0xFF2F6DB5)),
                shape = shape
            )
            FeatureCard(
                state = state, photoState = photoState,
                kicker = "漫游模式", title = "简简单单",
                colors = listOf(Color(0xFFB5622A), Color(0xFF7A3D12)),
                coverColors = listOf(Color(0xFFE8A23C), Color(0xFF8C3B12)),
                shape = shape
            )
            FeatureCard(
                state = state, photoState = photoState,
                kicker = "私人电台", title = "夜间漫游",
                colors = listOf(Color(0xFF5C3FA8), Color(0xFF2A1A5E)),
                coverColors = listOf(Color(0xFF9B7BFF), Color(0xFF3B2A8C)),
                shape = shape
            )
        }

        // ——— 区块标题 ———
        Row(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 504.dp, start = 22.dp, end = 22.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "为你推荐的单曲", color = Color(0xFF111111), fontSize = 20.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconGlyph("refresh", Color(0xFF3E4654), Modifier.size(22.dp))
        }

        // ——— 底部 Dock（玻璃，采样列表） ———
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 迷你播放条
            GlassCard(
                modifier = Modifier.fillMaxWidth().height(74.dp),
                shape = RoundedCornerShape(999.dp),
                state = photoState,
                tokens = tokens
            ) {
                Box(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxSize().padding(horizontal = 10.dp).padding(bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(50.dp).clip(CircleShape).background(Color(0xFF22303F)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(Modifier.fillMaxSize()) {
                                drawCover(listOf(Color(0xFF22303F), Color(0xFF6C4A2A)))
                                drawCircle(Color(0xFF111111), radius = size.width * 0.10f)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("盛夏", color = Color(0xFF111111), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${fmtTime(state.positionSec)} / ${fmtTime(state.durationSec)}",
                                color = Color(0xFF3E4654), fontSize = 11.sp
                            )
                        }
                        Pressable(onClick = { state.playing = !state.playing }, modifier = Modifier.size(44.dp)) {
                            IconGlyph(if (state.playing) "pause" else "play", Color(0xFF111111), Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Pressable(onClick = { state.progress = (state.progress + 0.1f).coerceAtMost(0.99f) }, modifier = Modifier.size(44.dp)) {
                            IconGlyph("next", Color(0xFF111111), Modifier.size(24.dp))
                        }
                    }
                    // 播放进度条（细线，位于胶囊底部）
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(start = 22.dp, end = 22.dp, bottom = 9.dp)
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0x33111111))
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(state.progress)
                                .height(3.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(state.skin.accentColor)
                        )
                    }
                }
            }
            // 底栏 + 搜索
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCard(
                    modifier = Modifier.weight(1f).height(76.dp),
                    shape = RoundedCornerShape(999.dp),
                    state = photoState,
                    tokens = tokens
                ) {
                    BoxWithConstraints(Modifier.fillMaxSize().padding(6.dp)) {
                        val itemW = maxWidth / 3
                        val pillOffset by animateDpAsState(
                            targetValue = itemW * state.navIndex,
                            animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
                            label = "navPill"
                        )
                        // 选中胶囊
                        Box(
                            Modifier
                                .offset(x = pillOffset)
                                .width(itemW)
                                .height(64.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(state.skin.accentColor.copy(alpha = 0.16f))
                        )
                        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                            val items = listOf("首页" to "home", "云端" to "cloud", "本地" to "music")
                            items.forEachIndexed { i, (label, icon) ->
                                val on = state.navIndex == i
                                val tint = if (on) state.skin.accentColor else Color(0xFF1D1D22)
                                Column(
                                    Modifier.weight(1f).height(64.dp).clickable { state.navIndex = i },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    IconGlyph(icon, tint, Modifier.size(22.dp))
                                    Spacer(Modifier.height(3.dp))
                                    Text(label, color = tint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
                GlassCard(
                    modifier = Modifier.size(76.dp),
                    shape = CircleShape,
                    state = photoState,
                    tokens = tokens
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        IconGlyph("search", Color(0xFF111111), Modifier.size(26.dp))
                    }
                }
            }
        }

        // ——— 外观设置面板 ———
        AnimatedVisibility(
            visible = state.settingsOpen,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                Modifier.fillMaxSize().background(Color(0x55000000)).clickable { state.settingsOpen = false }
            ) {
                AnimatedVisibility(
                    visible = state.settingsOpen,
                    enter = slideInVertically(tween(260)) { it } + fadeIn(tween(200)),
                    exit = slideOutVertically(tween(220)) { it } + fadeOut(tween(150)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    SettingsPanel(state = state)
                }
            }
        }
    }
}

private fun fmtTime(sec: Int): String = "%d:%02d".format(sec / 60, sec % 60)

/* ————————————————————— 列表 ————————————————————— */

@Composable
private fun SongList(state: AppState, hazeState: dev.chrisbanes.haze.HazeState, modifier: Modifier = Modifier) {
    val lazyListState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    val reorderState = rememberReorderableLazyListState(lazyListState) { from, to ->
        state.songs.add(to.index, state.songs.removeAt(from.index))
        haptic.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
    }
    LazyColumn(
        state = lazyListState,
        modifier = modifier.hazeSource(hazeState),
        contentPadding = PaddingValues(top = 540.dp, bottom = 24.dp, start = 20.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(state.songs, key = { it.title }) { song ->
            ReorderableItem(reorderState, key = song.title) { isDragging ->
                val scale by animateFloatAsState(
                    targetValue = if (isDragging) 1.03f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                    label = "dragScale"
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isDragging) Color.White.copy(alpha = 0.55f) else Color.Transparent)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(52.dp).clip(RoundedCornerShape(14.dp))
                    ) { Canvas(Modifier.fillMaxSize()) { drawCover(song.colors) } }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            song.title, color = Color(0xFF111111), fontSize = 17.sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (song.vip) {
                                Box(
                                    Modifier.clip(RoundedCornerShape(5.dp))
                                        .border(1.dp, Color(0xFF5B6577), RoundedCornerShape(5.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) { Text("VIP", color = Color(0xFF5B6577), fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(song.artist, color = Color(0xFF5B6577), fontSize = 13.sp)
                        }
                    }
                    Text(
                        "≡",
                        color = Color(0xFF5B6577), fontSize = 22.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .draggableHandle(
                                onDragStarted = { haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate) },
                                onDragStopped = { haptic.performHapticFeedback(HapticFeedbackType.GestureEnd) }
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                    Text("···", color = Color(0xFF5B6577), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/* ————————————————————— 组件 ————————————————————— */

@Composable
private fun FeatureCard(
    state: AppState,
    photoState: dev.chrisbanes.haze.HazeState,
    kicker: String,
    title: String,
    colors: List<Color>,
    coverColors: List<Color>,
    shape: RoundedCornerShape,
) {
    val tokens = state.tokens
    GlassCard(
        modifier = Modifier.width(188.dp).height(196.dp),
        shape = shape,
        state = photoState,
        tokens = tokens
    ) {
        Column(Modifier.fillMaxSize().padding(10.dp)) {
            Box(
                Modifier.fillMaxWidth().height(128.dp).clip(RoundedCornerShape(16.dp))
            ) { Canvas(Modifier.fillMaxSize()) { drawCover(coverColors) } }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(kicker, color = Color(0xFF5B6577), fontSize = 11.sp)
                    Text(title, color = Color(0xFF111111), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(state.skin.accentColor.copy(alpha = 0.85f))
                        .clickable { state.playing = !state.playing },
                    contentAlignment = Alignment.Center
                ) { IconGlyph("play", Color.White, Modifier.size(20.dp)) }
            }
        }
    }
}

@Composable
private fun Pressable(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
        label = "press"
    )
    Box(
        modifier
            .clip(CircleShape)
            .clickable(interactionSource = interaction, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) { content() }
}

/* ————————————————————— 设置面板 ————————————————————— */

@Composable
private fun SettingsPanel(state: AppState) {
    val t = state.tokens
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
            .background(Color(0xFFEEF2F9))
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("外观与材质", color = Color(0xFF111111), fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box(
                Modifier.clip(RoundedCornerShape(999.dp)).background(Color(0xFFD7E0F1))
                    .clickable { state.settingsOpen = false }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) { Text("完成", color = Color(0xFF2F4568), fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        }
        Spacer(Modifier.height(12.dp))

        Text("皮肤", color = Color(0xFF5B6577), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Skin.entries.forEach { s ->
                val on = state.skin == s
                Box(
                    Modifier.clip(RoundedCornerShape(999.dp))
                        .background(if (on) s.accentColor else Color.Transparent)
                        .border(1.dp, s.accentColor.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                        .clickable { state.selectSkin(s) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) { Text(s.title, color = if (on) Color.White else Color(0xFF39414F), fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
        Spacer(Modifier.height(10.dp))

        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xFFE4EAF5))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            SliderRow("模糊度", t.blurRadius.roundToInt(), 0..40) {
                state.tokens = state.tokens.copy(blurRadius = it.toFloat())
            }
            SliderRow("背景不透明度", (t.tintAlpha * 100).roundToInt(), 0..100) {
                state.tokens = state.tokens.copy(tintAlpha = it / 100f)
            }
            SliderRow("圆角", t.radius.roundToInt(), 8..36) {
                state.tokens = state.tokens.copy(radius = it.toFloat())
            }
            SliderRow("边缘高光", (t.rimAlpha * 100).roundToInt(), 0..100) {
                state.tokens = state.tokens.copy(rimAlpha = it / 100f)
            }
            SliderRow("折射强度", t.refraction.roundToInt(), 0..100) {
                state.tokens = state.tokens.copy(refraction = it.toFloat())
            }
            SliderRow("玻璃厚度", t.thickness.roundToInt(), 0..100) {
                state.tokens = state.tokens.copy(thickness = it.toFloat())
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("折射玻璃（haze-glass 实验）", color = Color(0xFF111111), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Switch(checked = t.useRefraction, onCheckedChange = { state.tokens = state.tokens.copy(useRefraction = it) })
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("色散", color = Color(0xFF111111), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Switch(checked = t.dispersion, onCheckedChange = { state.tokens = state.tokens.copy(dispersion = it) })
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "材质由 Haze 2 实现：列表与照片层分别标 hazeSource，顶栏、卡片、底栏、迷你条用 hazeBlur 采样背后的内容并叠白染色与边缘环。拖动列表右侧 ≡ 可排序（Reorderable）。",
            color = Color(0xFF5B6577), fontSize = 11.sp, lineHeight = 16.sp
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun SliderRow(title: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Column(Modifier.padding(vertical = 2.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Color(0xFF111111), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(value.toString(), color = Color(0xFF3C4960), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/* ————————————————————— 图标 ————————————————————— */

@Composable
private fun IconGlyph(kind: String, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        when (kind) {
            "menu" -> {
                listOf(0.24f, 0.5f, 0.76f).forEach { y ->
                    drawLine(tint, Offset(w * 0.10f, h * y), Offset(w * 0.90f, h * y), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
                }
            }
            "settings" -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.05f)
                    lineTo(w * 0.90f, h * 0.27f)
                    lineTo(w * 0.90f, h * 0.73f)
                    lineTo(w * 0.50f, h * 0.95f)
                    lineTo(w * 0.10f, h * 0.73f)
                    lineTo(w * 0.10f, h * 0.27f)
                    close()
                }
                drawPath(p, tint, style = Stroke(width = w * 0.09f))
                drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.50f))
            }
            "home" -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.06f)
                    lineTo(w * 0.04f, h * 0.46f)
                    lineTo(w * 0.18f, h * 0.46f)
                    lineTo(w * 0.18f, h * 0.94f)
                    lineTo(w * 0.43f, h * 0.94f)
                    lineTo(w * 0.43f, h * 0.62f)
                    lineTo(w * 0.57f, h * 0.62f)
                    lineTo(w * 0.57f, h * 0.94f)
                    lineTo(w * 0.82f, h * 0.94f)
                    lineTo(w * 0.82f, h * 0.46f)
                    lineTo(w * 0.96f, h * 0.46f)
                    close()
                }
                drawPath(p, tint)
            }
            "cloud" -> {
                drawCircle(tint, radius = w * 0.20f, center = Offset(w * 0.34f, h * 0.52f))
                drawCircle(tint, radius = w * 0.26f, center = Offset(w * 0.56f, h * 0.44f))
                drawCircle(tint, radius = w * 0.18f, center = Offset(w * 0.76f, h * 0.58f))
                drawRect(tint, topLeft = Offset(w * 0.30f, h * 0.58f), size = Size(w * 0.50f, h * 0.26f))
            }
            "music" -> {
                drawCircle(tint, radius = w * 0.15f, center = Offset(w * 0.30f, h * 0.78f))
                drawRect(tint, topLeft = Offset(w * 0.41f, h * 0.14f), size = Size(w * 0.09f, h * 0.66f))
                drawRect(tint, topLeft = Offset(w * 0.41f, h * 0.14f), size = Size(w * 0.36f, h * 0.10f))
                drawRect(tint, topLeft = Offset(w * 0.68f, h * 0.14f), size = Size(w * 0.09f, h * 0.24f))
            }
            "search" -> {
                drawCircle(tint, radius = w * 0.28f, center = Offset(w * 0.44f, h * 0.44f), style = Stroke(width = w * 0.10f))
                drawLine(tint, Offset(w * 0.66f, h * 0.66f), Offset(w * 0.92f, h * 0.92f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
            }
            "play" -> {
                val p = Path().apply {
                    moveTo(w * 0.24f, h * 0.10f)
                    lineTo(w * 0.88f, h * 0.50f)
                    lineTo(w * 0.24f, h * 0.90f)
                    close()
                }
                drawPath(p, tint)
            }
            "pause" -> {
                drawRect(tint, topLeft = Offset(w * 0.22f, h * 0.14f), size = Size(w * 0.20f, h * 0.72f))
                drawRect(tint, topLeft = Offset(w * 0.58f, h * 0.14f), size = Size(w * 0.20f, h * 0.72f))
            }
            "next" -> {
                val p = Path().apply {
                    moveTo(w * 0.14f, h * 0.14f)
                    lineTo(w * 0.62f, h * 0.50f)
                    lineTo(w * 0.14f, h * 0.86f)
                    close()
                }
                drawPath(p, tint)
                drawRect(tint, topLeft = Offset(w * 0.68f, h * 0.14f), size = Size(w * 0.12f, h * 0.72f))
            }
            "refresh" -> {
                drawArc(
                    color = tint,
                    startAngle = -60f, sweepAngle = 280f, useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.12f), size = Size(w * 0.76f, h * 0.76f),
                    style = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
                )
                val p = Path().apply {
                    moveTo(w * 0.82f, h * 0.06f)
                    lineTo(w * 0.90f, h * 0.40f)
                    lineTo(w * 0.56f, h * 0.30f)
                    close()
                }
                drawPath(p, tint)
            }
        }
    }
}
