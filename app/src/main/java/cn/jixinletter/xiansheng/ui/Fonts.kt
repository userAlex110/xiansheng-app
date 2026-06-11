package cn.jixinletter.xiansheng.ui

import android.content.Context
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily

/**
 * 手写字体加载器。
 *
 * 设计成「可选」：如果 assets 里放了手写体 TTF（见下方文件名），就用它；
 * 没放也能正常编译运行，自动退回系统衬线体。
 *
 * 想要手写味道：把一个 .ttf 放到 app/src/main/assets/ 下，命名为
 *   - xiansheng_brush.ttf   （上句：先生的话，毛笔楷书 = Ma Shan Zheng）
 *   - xiansheng_note.ttf     （下句：朱批，志莽行书 = Zhi Mang Xing）
 *   - xiansheng_sign.ttf     （日期/标签/落款，龙藏体 = Long Cang）
 * 字体来自 Google Fonts，SIL OFL 协议，可商用。
 */
object Fonts {

    private fun loadFromAssets(context: Context, fileName: String): FontFamily {
        return try {
            val tf = Typeface.createFromAsset(context.assets, fileName)
            FontFamily(tf)
        } catch (e: Exception) {
            FontFamily.Serif   // 没有该字体文件时优雅降级
        }
    }

    @Composable
    fun brush(): FontFamily {
        val ctx = LocalContext.current
        return remember { loadFromAssets(ctx, "xiansheng_brush.ttf") }
    }

    @Composable
    fun note(): FontFamily {
        val ctx = LocalContext.current
        return remember { loadFromAssets(ctx, "xiansheng_note.ttf") }
    }

    @Composable
    fun sign(): FontFamily {
        val ctx = LocalContext.current
        return remember { loadFromAssets(ctx, "xiansheng_sign.ttf") }
    }
}
