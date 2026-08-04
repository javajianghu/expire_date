package com.mavis.expired.util

import com.mavis.expired.data.model.ExpireUnit
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimeFormatter {

    private val dateTimePattern = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.getDefault())
    private val datePattern = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.getDefault())
    private val timePattern = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())

    fun formatDateTime(epochMillis: Long): String {
        val ldt = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault())
        return ldt.format(dateTimePattern)
    }

    fun formatDate(epochMillis: Long): String {
        val ldt = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault())
        return ldt.format(datePattern)
    }

    fun formatTime(epochMillis: Long): String {
        val ldt = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault())
        return ldt.format(timePattern)
    }

    /**
     * 人类可读的相对时间：刚刚 / 12 分钟后 / 3 天 2 小时 / 已过期
     */
    fun formatRelative(targetMillis: Long, now: Long = System.currentTimeMillis()): String {
        val diff = targetMillis - now
        val absDiff = kotlin.math.abs(diff)
        val past = diff < 0

        if (absDiff < 60_000L) return if (past) "刚刚过期" else "即将到期"

        val (value, unit) = decompose(absDiff)
        val text = "${value} ${unit.displayName}"
        return if (past) "已过 $text" else "$text 后"
    }

    /**
     * 拆出"最大单位 + 数值"
     */
    fun decompose(millis: Long): Pair<Long, ExpireUnit> {
        val minute = 60_000L
        val hour = 60 * minute
        val day = 24 * hour
        // 月 / 年按平均 30 / 365 天展示
        val month = 30L * day
        val year = 365L * day

        return when {
            millis >= year -> (millis / year) to ExpireUnit.YEAR
            millis >= month -> (millis / month) to ExpireUnit.MONTH
            millis >= day -> (millis / day) to ExpireUnit.DAY
            millis >= hour -> (millis / hour) to ExpireUnit.HOUR
            else -> (millis / minute).coerceAtLeast(1) to ExpireUnit.MINUTE
        }
    }

    /**
     * 较精细的"X 天 Y 小时 Z 分"
     */
    fun formatPreciseRemaining(targetMillis: Long, now: Long = System.currentTimeMillis()): String {
        val diff = (targetMillis - now).coerceAtLeast(0L)
        if (diff == 0L) return "已到期"

        val minute = 60_000L
        val hour = 60 * minute
        val day = 24 * hour

        val d = diff / day
        val h = (diff % day) / hour
        val m = (diff % hour) / minute

        return buildString {
            if (d > 0) append("${d} 天 ")
            if (h > 0 || d > 0) append("${h} 时 ")
            append("${m} 分")
        }.trim()
    }
}
