# HANDOFF — 给本地 Claude Code 的交接备注

> 这份文件是给在本机（macOS）用 Claude Code 接手本项目的助手看的。
> 上一段工作在云端沙盒完成（写好了全部代码，但**无 Android SDK，未能真正编译**）。
> 你（本地 Claude Code）的优势：够得到外置盘的 Android SDK、模拟器、android CLI，可以真编译真运行真调试。

## 这是什么项目

「先生说」——原生 Android 每日一句 App。原创角色「迅之先生」每天讲一条**双句体**：
- 上句：看透世事的冷句子（鲁迅式），主界面**逐字浮现**动画，像一笔一笔手写。
- 下句：憨憨大白话「先生批注」（grug 式，短/白/好笑/戳心），朱红色。这是**分享传播的钩子**，内容功夫主要花在它上面。

灵感来自 Apple Developer 报道的 grug app。这是用户的**娱乐项目**（用户在考研），原则是「先做出自己每天想打开的体验」。

## 当前状态（截至 2026-06-11）

**已在本机编译通过，并在模拟器（Pixel API36）上真机验证。** Gradle Wrapper、手写字体、App 图标都已就位。

技术栈：Kotlin + Jetpack Compose（主界面）+ Glance（桌面小组件）+ WorkManager（每天10点刷新）。
- Android Gradle Plugin 8.5.2 / Kotlin 2.0.21 / Compose BOM 2024.09.02 / Glance 1.1.0 / minSdk 26 / targetSdk 36 / JDK 17（编译用 Android Studio 自带 JBR）。

构建命令（SDK 与 JDK 在外置盘 `/Volumes/goto`）：
```bash
JAVA_HOME="/Volumes/goto/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
ANDROID_HOME="/Volumes/goto/Android/sdk" \
./gradlew :app:assembleDebug
```

## 已解决的历史坑（留档）

1. ~~缺 Gradle Wrapper 二进制~~ —— 已补全 `gradlew` / `gradle-wrapper.jar`。
2. JDK：用 Android Studio 自带 JBR（21，向下兼容编译 JVM17 字节码）即可，系统 PATH 上的 JDK11 不行。
3. ~~手写字体未放~~ —— 三款 OFL 手写体已入库 `app/src/main/assets/`。
4. App 图标 = 迅之先生头像（自适应图标，前景 PNG 见各 `mipmap-*`，原图存 `design/`）。

## 关键文件地图

- `app/src/main/assets/sentences.json` — 句子内容（双句体 + 解锁日期）。**加句子改这里**。
- `app/src/main/java/cn/jixinletter/xiansheng/data/Saying.kt` — 数据模型 + **每天10点解锁逻辑核心**（`SayingRepository`，`UNLOCK_TIME`）。
- `.../ui/XianshengScreen.kt` — 主界面：逐字浮现（`TypewriterText`）、批注、印章、左右滑翻历史、分享按钮。
- `.../ui/Fonts.kt` — 手写字体加载（可选 TTF，缺失则降级）。
- `.../ui/Colors.kt` — 纸张/墨/朱批配色。
- `.../MainActivity.kt` — 入口 + 存图分享（Canvas 画卡片→FileProvider→系统分享）。
- `.../widget/XianshengWidget.kt` — Glance 桌面小组件（静态卡片）。
- `.../widget/WidgetRefreshWorker.kt` — 每天10点刷新小组件的 WorkManager 任务。

## 设计约束（请勿擅自改动方向）

- 坚持**原生 Android**，不要改成网页/PWA（用户明确要一致性体验 + 未来可持续更新）。
- 解锁规则是**纯前端按本地时间判断**，娱乐项目不需要防作弊后端。
- 小组件是**静态卡片**：Android RemoteViews 不支持动画/WebView，逐字浮现动画只能在 App 内播放——这是系统限制，不是 bug。
- 本项目与同仓库的 myLetter 寄信服务（4 个腾讯云函数 + `letters` 集合）**完全独立**，互不影响。

## 建议的第一步

1. 在 `xiansheng-app/` 下补全 Gradle Wrapper（或用 Studio 打开自动补）。
2. 确认 JDK 17、SDK path（在外置盘）。
3. `./gradlew assembleDebug` 或 Studio Run，把首次编译跑通；按报错逐个修。
4. 装到模拟器/真机，确认：逐字浮现动画、左右滑翻历史、存图分享、小组件添加。
5. 引导用户放手写字体 TTF，观感会质变。
