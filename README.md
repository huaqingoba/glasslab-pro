# GlassLab Pro

按推荐组合做的 Android 液态玻璃风格音乐 App Demo：

- **材质**：Haze 2（`hazeSource` + `hazeBlur` + `HazeBlurStyle`）——照片层与列表层分别采样，欢迎卡、推荐卡、迷你播放条、底栏、搜索按钮全部磨砂玻璃 + 白色边缘环。
- **组件/动效**：Compose 官方（滑动选中胶囊、按压回弹、底部弹层滑入）。
- **拖拽排序**：Calvin-LL/Reorderable（列表行右侧 ≡ 把手拖动排序 + 触感）。
- **皮肤**：ColorOS / HyperOS / iOS 26 / Nothing / Material You，右上角六边形按钮打开外观面板，可调模糊度、背景不透明度、圆角、边缘高光。

## 构建

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug
```

minSdk 31，compileSdk 37.2，AGP 9.5.3，Kotlin 2.5.0，Compose 1.13.0。

## 更新

- v1.1.0：迷你播放条新增播放进度条与时间显示（可播放/暂停计时，下一首快进）；修复 Haze 模糊（blurEnabled）；列表视口避开底部 Dock；`haze-glass` 折射作为实验开关放在外观面板。

- v1.2.0：haze-glass 折射玻璃默认开启（外观面板仍可关），修好折射与模糊叠加。
