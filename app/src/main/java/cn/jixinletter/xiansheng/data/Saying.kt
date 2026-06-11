package cn.jixinletter.xiansheng.data

import android.content.Context
import org.json.JSONArray
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** 一条「双句体」：先生的冷句子 + 憨憨大白话批注 */
data class Saying(
    val date: LocalDate,   // 解锁日期
    val say: String,       // 上句：先生的话
    val note: String       // 下句：朱笔批注（大白话翻译）
)

/**
 * 句子仓库 —— 负责：
 *  1. 从 assets/sentences.json 读出所有句子
 *  2. 按「每天早上 10 点解锁当天那条」的规则，算出当前能看到哪些
 *
 * 解锁规则（核心）：
 *  - 某条 date=D 的句子，要到 D 当天的 10:00 之后才算解锁。
 *  - 所以「今天但还没到 10 点」时，今天这条还锁着，最新可见的是昨天那条。
 *  - 已解锁的全部可往回翻；未解锁的（明天及以后）根本不返回，用户看不到。
 */
object SayingRepository {

    /** 解锁时刻：每天早上 10:00。想改成 0 点就把这里设为 LocalTime.MIDNIGHT。 */
    val UNLOCK_TIME: LocalTime = LocalTime.of(10, 0)

    private var cache: List<Saying>? = null

    /** 读取并缓存全部句子（按日期升序） */
    fun loadAll(context: Context): List<Saying> {
        cache?.let { return it }
        val text = context.assets.open("sentences.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val arr = JSONArray(text)
        val list = ArrayList<Saying>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                Saying(
                    date = LocalDate.parse(o.getString("date")),
                    say = o.getString("say"),
                    note = o.getString("note")
                )
            )
        }
        list.sortBy { it.date }
        cache = list
        return list
    }

    /**
     * 返回「截至此刻已解锁」的句子列表（按日期升序）。
     * 列表最后一条 = 当前最新可见的句子。
     */
    fun unlockedSayings(
        context: Context,
        now: LocalDateTime = LocalDateTime.now()
    ): List<Saying> {
        return loadAll(context).filter { isUnlocked(it.date, now) }
    }

    /** 当前最新一条（已解锁里日期最大的）；若一条都没解锁返回 null */
    fun latestUnlocked(
        context: Context,
        now: LocalDateTime = LocalDateTime.now()
    ): Saying? = unlockedSayings(context, now).lastOrNull()

    /** 判断某个解锁日期的句子，在 now 时刻是否已解锁 */
    fun isUnlocked(date: LocalDate, now: LocalDateTime): Boolean {
        val unlockMoment = date.atTime(UNLOCK_TIME)
        return !now.isBefore(unlockMoment)   // now >= 当天10点
    }
}
