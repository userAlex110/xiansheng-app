# 先生说（xiansheng-app）

迅之先生 · 每日一句。一个原生 Android App：每天早上 10 点解锁一条「双句体」——上句是先生看透世事的冷句子（逐字浮现，像有人一笔一笔写给你），下句是憨憨的大白话批注。可往回翻历史、看不到未来、一键存图分享，还带一个桌面小组件。

跟 myLetter 寄信服务**完全独立**，不碰那 4 个云函数和 `letters` 集合，放在同一个仓库里也互不影响。

---

## 一、在电脑上跑起来（你需要做的）

这个项目的代码已经写好了，但**编译成手机能装的 App 需要 Android Studio**（这一步我在云端做不了）。

### 1. 安装 Android Studio（你想装到外置硬盘）

去 https://developer.android.com/studio 下载。安装时注意两处可以指向外置硬盘，省内置空间：

- **安装目录**：安装过程里可以自定义 Android Studio 程序的位置。
- **SDK 目录（占空间大头，几个 G）**：首次启动会让你选 Android SDK Location，把它指到外置硬盘上的一个文件夹，比如 `/Volumes/你的硬盘/AndroidSdk`。
- **Gradle 缓存**（可选，也很占空间）：在 Settings → Build Tools → Gradle，或设置环境变量 `GRADLE_USER_HOME` 指到外置硬盘。

注意：外置硬盘平时要插着，拔了就编译不了。

### 2. 打开项目

Android Studio → Open → 选中 `xiansheng-app` 这个文件夹（不是它的上一层）。第一次打开会自动下载 Gradle 和依赖，需要联网、耐心等几分钟。

### 3. 跑起来

插上安卓手机（开开发者模式 + USB 调试），或用 Studio 内置模拟器，点绿色三角 ▶ Run。装上后就能看到「先生说」。

---

## 二、手写字体（已内置）

仓库里已经放好了三款开源可商用手写体（Google Fonts，SIL OFL 协议），App 会自动加载，观感就是手写的味道：

- `app/src/main/assets/xiansheng_brush.ttf` —— 上句（先生的话，毛笔楷书 Ma Shan Zheng）
- `app/src/main/assets/xiansheng_note.ttf` —— 下句（朱批，行书 Zhi Mang Xing）
- `app/src/main/assets/xiansheng_sign.ttf` —— 日期/落款（龙藏体 Long Cang）

想换字体就替换同名文件即可。代码里做了优雅降级：哪个文件缺失就自动退回系统衬线体，不会报错（见 `ui/Fonts.kt`）。

---

## 三、以后怎么加句子 / 改解锁时间

### 加句子

编辑 `app/src/main/assets/sentences.json`，按格式加一行（按日期排好）：

```json
{ "date": "2026-06-21", "say": "上句\n可以换行", "note": "下句大白话批注" }
```

- `date` 是这条的**解锁日期**，到那天早上 10 点自动出现。
- `say` 里用 `\n` 换行。
- 一次可以把未来一两周的都写好排上日期，App 会自己按天解锁，你不用每天管。

改完重新打包 App 即可（这是离线内置数据；如果以后想做成「不重新发版也能更新句子」，可以改成从你的服务器拉 JSON，到时候再说）。

### 改解锁时间

打开 `app/.../data/Saying.kt`，改这一行：

```kotlin
val UNLOCK_TIME: LocalTime = LocalTime.of(10, 0)   // 想凌晨0点就改成 LocalTime.MIDNIGHT
```

---

## 四、项目结构速览

```
xiansheng-app/
├─ app/src/main/
│  ├─ assets/sentences.json          # 句子内容（你以后主要改这里）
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

## 关于小组件的一个说明

Android 桌面小组件用的是系统 RemoteViews，**不能跑动画、不能用 WebView**，所以小组件是一张静态卡片（显示当天那条），那个「逐字写出来」的动画留在点开 App 时播放。小组件每天 10 点由后台任务刷新。
