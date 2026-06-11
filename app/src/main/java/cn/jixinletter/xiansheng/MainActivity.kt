package cn.jixinletter.xiansheng

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.FileProvider
import cn.jixinletter.xiansheng.data.Saying
import cn.jixinletter.xiansheng.data.SayingRepository
import cn.jixinletter.xiansheng.ui.XianshengScreen
import cn.jixinletter.xiansheng.widget.WidgetRefreshWorker
import cn.jixinletter.xiansheng.widget.renderWidgetCard
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 开启 edge-to-edge：让 statusBarsPadding() 拿到真实的状态栏高度，
        // 分享按钮才能正确避开顶部状态栏，不被遮住。
        enableEdgeToEdge()

        val sayings = SayingRepository.unlockedSayings(this)

        // 排定每天 10 点刷新桌面小组件
        WidgetRefreshWorker.schedule(this)

        setContent {
            XianshengScreen(
                sayings = sayings,
                onShare = { shareAsImage(it) }
            )
        }
    }

    /**
     * 把当前句子画成一张【正方形】卡片图片，调起系统分享。
     * 复用桌面小组件同一套绘制（renderWidgetCard），只是用更大的尺寸导出，
     * 保证分享图与小组件长得一模一样 —— 正方形、同配色、同排版。
     */
    private fun shareAsImage(s: Saying) {
        val bmp = renderWidgetCard(this, s, size = 1080)
        val file = File(cacheDir, "xiansheng_share.png")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }

        val uri: Uri = FileProvider.getUriForFile(
            this, "$packageName.fileprovider", file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "分享先生说"))
    }
}
