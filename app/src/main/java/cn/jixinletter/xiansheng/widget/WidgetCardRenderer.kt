package cn.jixinletter.xiansheng.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.Color as AndroidColor
import cn.jixinletter.xiansheng.data.Saying

/**
 * 把一条「双句体」用手写体画成一张【正方形】卡片 Bitmap。
 * 纸色背景 + 墨色上句 + 朱批下句 + 落款，自动按宽度折行。
 *
 * 同一套绘制同时用于：桌面小组件（size≈600）和分享存图（size≈1080，更清晰）。
 * 所有尺寸都按 size 等比缩放，保证两处观感一致 —— 这正是用户要的「分享图和小组件一个样式」。
 */
fun renderWidgetCard(context: Context, s: Saying?, size: Int = 600): Bitmap {
    val w = size
    val h = size
    val k = size / 600f                    // 缩放系数：以 600 为基准
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.drawColor(AndroidColor.parseColor("#F4F0E6"))

    val brush = runCatching {
        Typeface.createFromAsset(context.assets, "xiansheng_brush.ttf")
    }.getOrDefault(Typeface.SERIF)
    val noteFont = runCatching {
        Typeface.createFromAsset(context.assets, "xiansheng_note.ttf")
    }.getOrDefault(Typeface.SERIF)
    val signFont = runCatching {
        Typeface.createFromAsset(context.assets, "xiansheng_sign.ttf")
    }.getOrDefault(Typeface.SERIF)

    val pad = 48f * k
    val maxW = w - pad * 2

    if (s == null) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#6F6A5D")
            textSize = 40f * k; typeface = brush; textAlign = Paint.Align.CENTER
        }
        canvas.drawText("明日十时", w / 2f, h / 2f - 20f * k, p)
        canvas.drawText("先生自有话说", w / 2f, h / 2f + 40f * k, p)
        return bmp
    }

    // 上句（墨色）
    val pSay = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#2B2A26")
        textSize = 46f * k; typeface = brush; textAlign = Paint.Align.CENTER
    }
    // 下句（朱批）
    val pNote = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#A23B2E")
        textSize = 34f * k; typeface = noteFont; textAlign = Paint.Align.CENTER
    }

    // 先排版上句（手动换行符 + 超宽自动折行）
    val sayLines = wrapLines(s.say, pSay, maxW)
    val noteLines = wrapLines(s.note, pNote, maxW)

    val sayLineH = 64f * k
    val noteLineH = 48f * k
    val gap = 56f * k
    val totalH = sayLines.size * sayLineH + gap + noteLines.size * noteLineH
    var y = (h - totalH) / 2f + sayLineH / 2f

    sayLines.forEach { line ->
        canvas.drawText(line, w / 2f, y, pSay)
        y += sayLineH
    }

    // 分隔点
    y += gap / 2f
    val pDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#D8D0BD"); textSize = 36f * k
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("·", w / 2f, y, pDot)
    y += gap / 2f + noteLineH / 2f

    noteLines.forEach { line ->
        canvas.drawText(line, w / 2f, y, pNote)
        y += noteLineH
    }

    // 落款（右下角）
    val pSign = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#6F6A5D")
        textSize = 30f * k; typeface = signFont; textAlign = Paint.Align.RIGHT
    }
    canvas.drawText("— 迅之先生", w - pad, h - pad, pSign)

    return bmp
}

/** 不能出现在行首的标点（中文避头点）：换行时若落到行首，须拉回上一行行尾。 */
private const val NO_LINE_START = "，。、；：！？）】》」』,.;:!?)]}…"

/** 不能出现在行尾的标点（避尾点）：如左括号/引号，须连同下一字一起移到下一行。 */
private const val NO_LINE_END = "（【《「『([{"

/**
 * 按手动换行符切分，再对超出 maxWidth 的行做自动折行。
 * 遵守中文排版「避头点」：逗号、句号等标点不会落到行首，
 * 一旦折行后行首是这类标点，就把它收回到上一行末尾（宁可上一行略超宽）。
 */
private fun wrapLines(text: String, paint: Paint, maxWidth: Float): List<String> {
    val out = ArrayList<String>()
    text.split("\n").forEach { raw ->
        if (paint.measureText(raw) <= maxWidth) {
            out.add(raw)
        } else {
            val sb = StringBuilder()
            raw.forEach { c ->
                if (paint.measureText(sb.toString() + c) > maxWidth && sb.isNotEmpty()) {
                    if (c in NO_LINE_START) {
                        // 避头点：这个标点不另起一行，跟着上一行一起断（上一行多容它一个字）
                        sb.append(c)
                        out.add(sb.toString())
                        sb.clear()
                        return@forEach
                    }
                    // 避尾点：上一行末尾若是左括号/引号，把它挪到新行行首，别让它孤悬行尾
                    if (sb.isNotEmpty() && sb.last() in NO_LINE_END) {
                        val moved = sb.last()
                        sb.deleteCharAt(sb.length - 1)
                        if (sb.isNotEmpty()) out.add(sb.toString())
                        sb.clear()
                        sb.append(moved)
                    } else {
                        out.add(sb.toString())
                        sb.clear()
                    }
                }
                sb.append(c)
            }
            if (sb.isNotEmpty()) out.add(sb.toString())
        }
    }
    return out
}
