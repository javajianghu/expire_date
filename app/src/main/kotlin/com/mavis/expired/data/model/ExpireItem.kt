package com.mavis.expired.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 单个过期提醒物品
 *
 * @param id 主键
 * @param name 物品名称
 * @param durationValue 时长数值
 * @param durationUnit 时长单位（存枚举名）
 * @param createdAt 创建时间（毫秒）
 * @param startTime 本轮计时开始时间（毫秒），重新计时时会更新
 * @param expireAt 到期时间（毫秒），由 startTime + duration 计算得出
 */
@Entity(tableName = "expire_items")
data class ExpireItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val durationValue: Long,
    val durationUnit: String,
    val createdAt: Long,
    val startTime: Long,
    val expireAt: Long
) {
    fun unitEnum(): ExpireUnit = ExpireUnit.fromName(durationUnit)

    /**
     * 距到期还剩多少毫秒（负数表示已过期）
     */
    fun remainingMillis(now: Long): Long = expireAt - now

    /**
     * 本轮总时长（毫秒）。直接用毫秒差，避免 ChronoUnit.between 误解。
     */
    fun totalDurationMillis(): Long = (expireAt - startTime).coerceAtLeast(1L)

    /**
     * 已过去百分比 0..1
     */
    fun progress(now: Long): Float {
        val total = totalDurationMillis()
        val elapsed = (now - startTime).coerceAtLeast(0L)
        return (elapsed.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    }
}
