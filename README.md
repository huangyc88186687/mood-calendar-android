# 情绪日历

每天记一句心情，月底看清自己的情绪规律。

不是鸡汤式打卡，是一个观察工具：记下今天的情绪、影响它的因素、一句话原因。月底回看热力图和触发因素分析，你会发现什么人、什么事最常让你崩，什么最能治愈你。

**这是纯原生 Android 应用**——Java + Android 原生控件 + SQLite，没有 WebView，没有一行 HTML/JS。

## 下载

已构建的 APK：[Releases](https://github.com/huangyc88186687/mood-calendar-android/releases/latest)

也可以 clone 后自行构建，见下方「构建」。

## 界面

液态玻璃材质：半透明玻璃卡片 + 顶部反光 + 高亮描边；背后是缓慢流动的柔光渐变，玻璃因此能透出底色而不是变成白块。所有尺寸走 dp 网格，不同屏幕密度下比例一致。

v1.1.0 起重做视觉与布局基线（此前版本用裸像素排版，在 2.75x 密度屏幕上整体比例被压缩到三分之一）。

## 功能

- **快速记录**：5 档情绪 + 10 个常见标签 + 一句话备注，支持补记历史日期
- **情绪日历**：月视图热力图（自绘 View），一眼看出哪几天是红的、哪几天是绿的
- **月度分析**：情绪分布、触发因素排行、整月趋势折线图（自绘 View）、一句自动洞察
- **全部记录**：按日期倒序，点日期跳回修改，可删除

## 技术说明

- 原生实现，无第三方依赖、无网络权限
- 数据存 SQLite（`mood.db`），不上传任何服务器
- 绘图用自定义 View（Canvas），不引入图表库
- minSdk 24 / targetSdk 36 / JDK 17+

## 构建

```bash
cd android
./gradlew assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

Windows 用 `gradlew.bat assembleDebug`。用 Android Studio 打开 `android/` 目录也能直接运行。

## 隐私

无账号、无网络权限、无数据采集。卸载应用会丢失数据，重要记录请自行截图备份。

## 许可证

MIT
