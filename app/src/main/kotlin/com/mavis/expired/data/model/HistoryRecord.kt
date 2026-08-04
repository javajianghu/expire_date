package com.mavis.expired.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 历史记录：每次重新计时或删除都会留下一条
 */
@Entity(tableName = "history_records")
data class HistoryRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val itemId: Long,
    val name: String,
    val durationValue: Long,
    val durationUnit: String,
    val startTime: Long,
    val endTime: Long,
    val reason: String, // RETIME / DELETED / EXPIRED
    val createdAt: Long
) {
    companion object {
        const val REASON_RETIME = "RETIME"
        const val REASON_DELETED = "DELETED"
    }
}
