package cn.jixinletter.xiansheng.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * 每天 10 点刷新小组件的 Worker。
 * 跑完后会再排一个「明天 10 点」的任务，形成每日循环。
 */
class WidgetRefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // 刷新所有已添加的小组件
        XianshengWidget().updateAll(applicationContext)
        // 排下一次
        schedule(applicationContext)
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "xiansheng_daily_refresh"

        /** 排一个「下一个 10:00」触发的一次性任务 */
        fun schedule(context: Context) {
            val now = LocalDateTime.now()
            var next = now.toLocalDate().atTime(LocalTime.of(10, 0))
            if (!now.isBefore(next)) {
                next = next.plusDays(1)   // 今天 10 点已过，排到明天
            }
            val delay = Duration.between(now, next)

            val request = OneTimeWorkRequestBuilder<WidgetRefreshWorker>()
                .setInitialDelay(delay)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
