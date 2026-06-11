# 先生说（xiansheng-app）

> 迅之先生 · 每日一句

一个原生 Android App。每天早上 10 点，迅之先生讲一条「双句体」：

- **上句**：看透世事的冷句子，在主界面**逐字浮现**，像有人一笔一笔写给你。
- **下句**：憨憨的大白话「先生批注」，朱红色，短、白、戳心——这是用来分享传播的钩子。

往回可以翻看历史，未来的看不到；一键存成图片分享，还带一个能放桌面的小组件。

<p align="center">
  <img src="design/xiansheng_avatar_source.png" width="160" alt="迅之先生" />
</p>

---

## 它长什么样

- **逐字浮现**：上句像手写一样一个字一个字显现，写完才落朱批。
- **翻书式翻页**：左右滑动翻看往日，一次一页，带翻页动效。
- **存图分享**：导出一张正方形卡片，纸色背景 + 墨字 + 朱批 + 落款，跟桌面小组件同款样式。
- **桌面小组件**：一张静态卡片显示当天那条，点一下打开 App，每天 10 点自动换新。
- **手写味道**：内置三款开源手写体（毛笔楷书 / 行书 / 龙藏体），上句、批注、落款各用其一。

---

## 安装体验

直接装 APK 即可（无需电脑、无需开发环境）：

1. 拿到 `app-release.apk`（见仓库 Releases，或自己构建，下方有说明）。
2. 传到安卓手机，点开安装。首次安装系统会提示「允许安装未知来源应用」，同意即可。
3. 打开「先生说」，长按桌面空白处 → 添加小组件 → 找到「先生说」。

> iOS 没有，这是原生安卓 App。

---

## 以后怎么加句子 / 改解锁时间

### 加句子

编辑 `app/src/main/assets/sentences.json`，按日期顺序加一条：

```json
{ "date": "2026-06-21", "say": "上句\n可以换行", "note": "下句大白话批注" }
```

- `date` 是这条的**解锁日期**，到那天早上 10 点自动出现。
- `say` 里用 `\n` 换行。
- 可以一次把未来一两周的都排好日期，App 会自己按天解锁，不用每天管。

改完重新打包即可（这是离线内置数据）。

### 改解锁时间

打开 `app/src/main/java/cn/jixinletter/xiansheng/data/Saying.kt`，改这一行：

```kotlin
val UNLOCK_TIME: LocalTime = LocalTime.of(10, 0)   // 想凌晨0点就改成 LocalTime.MIDNIGHT
```

---

## 项目结构速览

```
xiansheng-app/
├─ app/src/main/
│  ├─ assets/sentences.json          # 句子内容（以后主要改这里）
│  ├─ assets/*.ttf                    # 三款内置手写体（OFL 可商用）
│  ├─ java/cn/jixinletter/xiansheng/
│  │  ├─ MainActivity.kt             # 入口 + 存图分享（正方形卡片）
│  │  ├─ data/Saying.kt              # 句子模型 + 每天10点解锁逻辑（核心）
│  │  ├─ ui/XianshengScreen.kt       # 主界面：逐字浮现 + 批注 + 翻书翻页
│  │  ├─ ui/Fonts.kt                 # 手写字体加载（缺失则降级）
│  │  ├─ ui/Colors.kt                # 纸张/墨/朱批 配色
│  │  └─ widget/                     # 桌面小组件（点击开App）+ 每天10点刷新
│  └─ res/                           # 图标、主题、小组件配置
├─ design/                           # 设计源文件（图标原图等，不打进 APK）
└─ build.gradle / settings.gradle    # Gradle 配置
```

技术栈：Kotlin + Jetpack Compose（主界面）+ Glance（桌面小组件）+ WorkManager（每天 10 点刷新）。minSdk 26（Android 8.0+）。

---

## 自己构建（可选）

用 Android Studio 打开本文件夹，点 ▶ Run；或命令行：

```bash
./gradlew assembleDebug      # 调试包
./gradlew assembleRelease    # 发布包（输出 app/build/outputs/apk/release/）
```

## 关于小组件的一点说明

Android 桌面小组件用系统 RemoteViews，**不能跑动画、不能用 WebView**。所以小组件是一张静态卡片（用 Canvas 把手写体卡片画成图片显示），那个「逐字写出来」的动画留在点开 App 时播放。小组件每天 10 点由后台任务刷新成当天那条。
