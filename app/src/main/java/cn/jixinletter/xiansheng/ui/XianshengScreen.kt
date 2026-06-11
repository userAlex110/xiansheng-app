package cn.jixinletter.xiansheng.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import cn.jixinletter.xiansheng.data.Saying
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import kotlin.math.absoluteValue

/**
 * 主界面：纸张背景 + 先生冷句子逐字浮现 + 朱笔批注 + 印章落款。
 * 左右滑动翻看历史（最右 = 最新；滑不到未来）。
 */
@Composable
fun XianshengScreen(
    sayings: List<Saying>,            // 已解锁、按日期升序
    onShare: (Saying) -> Unit         // 点「存成图片」回调
) {
    if (sayings.isEmpty()) {
        EmptyState()
        return
    }

    val brush = Fonts.brush()
    val note = Fonts.note()
    val sign = Fonts.sign()

    // HorizontalPager：一次滑动只翻一页，自带翻书般的平滑滑动动画。初始停在最新一条（最右）。
    val pagerState = rememberPagerState(
        initialPage = sayings.lastIndex,
        pageCount = { sayings.size }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(Paper, Paper2), radius = 1600f))
    ) {
        // flingBehavior 限制：一次滑动最多翻 1 页（默认会因惯性连翻多页）。
        val flingBehavior = PagerDefaults.flingBehavior(
            state = pagerState,
            pagerSnapDistance = PagerSnapDistance.atMost(1)
        )

        HorizontalPager(
            state = pagerState,
            flingBehavior = flingBehavior,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val current = sayings[page]
            val offset = (pagerState.currentPage - page) +
                pagerState.currentPageOffsetFraction
            // 只有正对屏幕、已停稳的那一页才播放逐字动画
            val isSettled = page == pagerState.currentPage &&
                pagerState.currentPageOffsetFraction.absoluteValue < 0.05f

            SayingPage(
                saying = current,
                page = page,
                isActive = isSettled,
                pageOffset = offset,
                isEarliest = page == 0,
                isLatest = page == sayings.lastIndex,
                brush = brush, note = note, sign = sign
            )
        }

        // 右上角：常驻分享图标（避开系统状态栏）
        ShareIcon(
            fontFamily = sign,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 8.dp, end = 18.dp)
        ) { onShare(sayings[pagerState.currentPage]) }
    }
}

/** 单页：一条双句体的完整呈现（日期/上句/批注/落款/底栏）。 */
@Composable
private fun SayingPage(
    saying: Saying,
    page: Int,
    isActive: Boolean,
    pageOffset: Float,
    isEarliest: Boolean,
    isLatest: Boolean,
    brush: FontFamily,
    note: FontFamily,
    sign: FontFamily
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .graphicsLayer {
                // 翻书效果：以页面一侧为轴做 Y 轴旋转，配合景深与淡出，像纸页翻动。
                val off = pageOffset.coerceIn(-1f, 1f)
                cameraDistance = 14f * density
                // 离开屏幕的方向决定绕哪侧翻：向左滑(off>0)右页进来，反之亦然
                transformOrigin = TransformOrigin(if (off > 0f) 1f else 0f, 0.5f)
                rotationY = -off * 28f
                // 轻微缩放 + 透明度，强化纵深感
                val scale = 1f - 0.12f * off.absoluteValue
                scaleX = scale
                scaleY = scale
                alpha = (1f - off.absoluteValue.coerceIn(0f, 1f)) * 0.7f + 0.3f
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(Modifier.weight(1f))

        Text(
            text = saying.date.format(DateTimeFormatter.ofPattern("yyyy年 M月 d日")) +
                " · 周" + weekdayCn(saying.date.dayOfWeek),
            fontFamily = sign, color = InkSoft, fontSize = 19.sp,
            letterSpacing = 0.1.em
        )

        Spacer(Modifier.height(34.dp))

        // —— 动画时序：上句 → 分隔点 → 批注标签 → 下句 → 落款 ——
        val sayLen = saying.say.count { it != '\n' }
        val noteLen = saying.note.count { it != '\n' }
        val sayStart = 300
        val sayEnd = sayStart + sayLen * 150
        val dotAt = sayEnd + 300
        val labelAt = sayEnd + 500
        val noteStart = sayEnd + 800
        val noteEnd = noteStart + noteLen * 70
        val signAt = noteEnd + 500

        // 动画 key：本页成为当前页时触发从头播放；非当前页直接静态显示
        val animKey = if (isActive) "on$page" else "off$page"

        TypewriterText(
            key = animKey,
            fullText = saying.say,
            fontFamily = brush, color = Ink, fontSize = 32.sp,
            perCharMs = 150, startDelayMs = sayStart,
            letterSpacing = 0.12.em,
            instant = !isActive
        )

        Spacer(Modifier.height(26.dp))
        FadeInAt(key = animKey, delayMs = dotAt, instant = !isActive) {
            Text("·", color = LineColor, fontSize = 22.sp)
        }
        Spacer(Modifier.height(18.dp))

        FadeInAt(key = animKey, delayMs = labelAt, instant = !isActive) {
            Text(
                text = "先生批注",
                fontFamily = sign, color = Accent, fontSize = 15.sp,
                modifier = Modifier
                    .rotate(-3f)
                    .border(1.dp, Accent, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        Spacer(Modifier.height(12.dp))

        TypewriterText(
            key = animKey,
            fullText = saying.note,
            fontFamily = note, color = Accent, fontSize = 22.sp,
            perCharMs = 70,
            startDelayMs = noteStart,
            letterSpacing = 0.06.em,
            instant = !isActive
        )

        Spacer(Modifier.height(40.dp))
        FadeInAt(key = animKey, delayMs = signAt, instant = !isActive) {
            SealSignature(sealFont = brush, signFont = sign)
        }
        Spacer(Modifier.weight(1f))

        // 底栏：先生的当日状态（按星期，一周不重样）+ 可翻页方向箭头
        Text(
            text = buildString {
                if (!isEarliest) append("← ")
                append("周${weekdayCn(saying.date.dayOfWeek)} · 先生今日")
                append(xianshengMood(saying.date.dayOfWeek))
                if (!isLatest) append(" →")
            },
            fontFamily = sign, color = InkSoft, fontSize = 15.sp,
            letterSpacing = 0.05.em
        )
    }
}

/**
 * 逐字浮现文本：每个字依次淡入，像一笔一笔写出来。key 变化时重播。
 */
@Composable
private fun TypewriterText(
    key: Any,
    fullText: String,
    fontFamily: FontFamily,
    color: Color,
    fontSize: TextUnit,
    perCharMs: Int,
    startDelayMs: Int,
    letterSpacing: TextUnit = 0.1.em,
    instant: Boolean = false        // true=直接全显（非当前页），false=逐字浮现
) {
    val total = fullText.count { it != '\n' }
    val progress = remember(key) { Animatable(0f) }

    LaunchedEffect(key) {
        if (instant) {
            progress.snapTo(total.toFloat())   // 历史页/翻页中：整句直接呈现，不重播动画
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        delay(startDelayMs.toLong())
        if (total > 0) {
            progress.animateTo(
                targetValue = total.toFloat(),
                animationSpec = tween(durationMillis = total * perCharMs)
            )
        }
    }

    // 整行用一个 Text 渲染（让字体自己处理中文标点的位置与间距），
    // 用 AnnotatedString 给每个字单独设 alpha 实现逐字浮现，避免子串增长导致的重排抖动。
    val p = progress.value
    val annotated = buildAnnotatedString {
        var visibleIndex = 0
        fullText.forEach { c ->
            if (c == '\n') {
                append('\n')
            } else {
                val t = (p - visibleIndex).coerceIn(0f, 1f)
                withStyle(SpanStyle(color = color.copy(alpha = color.alpha * t))) {
                    append(c)
                }
                visibleIndex++
            }
        }
    }

    Text(
        text = annotated,
        fontFamily = fontFamily,
        fontSize = fontSize,
        textAlign = TextAlign.Center,
        letterSpacing = letterSpacing,
        lineHeight = fontSize * 1.6f
    )
}

@Composable
private fun SealSignature(sealFont: FontFamily, signFont: FontFamily) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 8.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .rotate(-4f)
                .size(36.dp)
                .border(2.dp, Accent, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("迅", fontFamily = sealFont, color = Accent, fontSize = 20.sp)
        }
        Spacer(Modifier.width(10.dp))
        Text("迅之先生", fontFamily = signFont, color = InkSoft, fontSize = 21.sp)
    }
}

@Composable
private fun ShareIcon(
    fontFamily: FontFamily,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .border(1.dp, LineColor, RoundedCornerShape(999.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "存图",
            fontFamily = fontFamily,
            color = InkSoft,
            fontSize = 15.sp
        )
    }
}

/** 延时后淡入（轻微上移），key 变化时重播。用于分隔点/批注标签/落款的依次出现。 */
@Composable
private fun FadeInAt(
    key: Any,
    delayMs: Int,
    instant: Boolean = false,       // true=直接全显（非当前页），false=延时淡入
    content: @Composable () -> Unit
) {
    val anim = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        if (instant) {
            anim.snapTo(1f)
            return@LaunchedEffect
        }
        anim.snapTo(0f)
        delay(delayMs.toLong())
        anim.animateTo(1f, animationSpec = tween(durationMillis = 600))
    }
    Box(
        modifier = Modifier
            .alpha(anim.value)
            .offset(y = ((1f - anim.value) * 8).dp)
    ) {
        content()
    }
}

/** 星期数字转中文：MONDAY→一 … SUNDAY→日 */
private fun weekdayCn(day: DayOfWeek): String = when (day) {
    DayOfWeek.MONDAY -> "一"
    DayOfWeek.TUESDAY -> "二"
    DayOfWeek.WEDNESDAY -> "三"
    DayOfWeek.THURSDAY -> "四"
    DayOfWeek.FRIDAY -> "五"
    DayOfWeek.SATURDAY -> "六"
    DayOfWeek.SUNDAY -> "日"
}

/**
 * 先生一周七天的「今日状态」——按星期循环，保证一周不重样。
 * 跟着底栏走，给页面添点人味和幽默。结尾不带句号，接在「先生今日」后面。
 */
private fun xianshengMood(day: DayOfWeek): String = when (day) {
    DayOfWeek.MONDAY -> "上工，骂骂咧咧"
    DayOfWeek.TUESDAY -> "啃书，假装上进"
    DayOfWeek.WEDNESDAY -> "熬着，过一半了"
    DayOfWeek.THURSDAY -> "摸鱼，喝茶看戏"
    DayOfWeek.FRIDAY -> "盼着，下班跑路"
    DayOfWeek.SATURDAY -> "出游，懒得正经"
    DayOfWeek.SUNDAY -> "躺平，谁也别叫"
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "明日十时\n先生自有话说",
            fontFamily = Fonts.brush(),
            color = InkSoft,
            fontSize = 26.sp,
            textAlign = TextAlign.Center,
            lineHeight = 40.sp
        )
    }
}
