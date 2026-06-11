package cn.jixinletter.xiansheng.widget

import android.content.Context
import androidx.glance.GlanceModifier
import androidx.glance.GlanceId
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.ContentScale
import cn.jixinletter.xiansheng.MainActivity
import cn.jixinletter.xiansheng.data.SayingRepository

/**
 * 桌面小组件：静态展示当前已解锁的最新一条「双句体」。
 *
 * Glance 的 TextStyle 不支持 fontFamily，无法直接用手写体。
 * 所以这里把整张卡片用 Canvas + Typeface 画成 Bitmap，再用 Glance 的 Image 显示，
 * 从而用上 assets 里的手写字体。逐字浮现动画仍只在 App 内播放（RemoteViews 不支持）。
 *
 * 展示的是「此刻最新已解锁」那条：每天 10 点 WidgetRefreshWorker 触发 updateAll，
 * provideGlance 重新跑一遍 latestUnlocked，于是小组件就换成当天这条。点击整张卡片打开 App。
 */
class XianshengWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val latest = SayingRepository.latestUnlocked(context)
        val bmp = renderWidgetCard(context, latest)
        provideContent {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(actionStartActivity<MainActivity>())
            ) {
                Image(
                    provider = ImageProvider(bmp),
                    contentDescription = "先生说",
                    modifier = GlanceModifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

class XianshengWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = XianshengWidget()
}
