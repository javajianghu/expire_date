package com.mavis.expired.data.repository

import com.mavis.expired.data.db.ExpireDao
import com.mavis.expired.data.model.ExpireItem
import com.mavis.expired.data.model.ExpireUnit
import com.mavis.expired.data.model.HistoryRecord
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpireRepository @Inject constructor(
    private val dao: ExpireDao
) {
    fun observeAll(): Flow<List<ExpireItem>> = dao.observeAll()

    fun observeById(id: Long): Flow<ExpireItem?> = dao.observeById(id)

    fun observeAllHistory(): Flow<List<HistoryRecord>> = dao.observeAllHistory()

    fun observeHistoryByItem(itemId: Long): Flow<List<HistoryRecord>> =
        dao.observeHistoryByItem(itemId)

    suspend fun getById(id: Long): ExpireItem? = dao.getById(id)

    suspend fun getAllOnce(): List<ExpireItem> = dao.getAllOnce()

    suspend fun getUpcoming(now: Long, threshold: Long): List<ExpireItem> =
        dao.getUpcoming(now, threshold)

    /**
     * 添加物品，计算 expireAt 并入库
     */
    suspend fun addItem(
        name: String,
        durationValue: Long,
        unit: ExpireUnit,
        now: Long = System.currentTimeMillis()
    ): Long {
        val zone = ZoneId.systemDefault()
        val startDateTime = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(now), zone)
        val endDateTime = startDateTime.plus(durationValue, unit.chronoUnit)
        val expireAt = endDateTime.atZone(zone).toInstant().toEpochMilli()

        val item = ExpireItem(
            name = name.trim(),
            durationValue = durationValue,
            durationUnit = unit.name,
            createdAt = now,
            startTime = now,
            expireAt = expireAt
        )
        return dao.insert(item)
    }

    /**
     * 重新计时：从现在开始重新计算 expireAt，并写入历史
     */
    suspend fun retime(id: Long, now: Long = System.currentTimeMillis()): Boolean {
        val current = dao.getById(id) ?: return false

        // 记录历史
        dao.insertHistory(
            HistoryRecord(
                itemId = current.id,
                name = current.name,
                durationValue = current.durationValue,
                durationUnit = current.durationUnit,
                startTime = current.startTime,
                endTime = now,
                reason = HistoryRecord.REASON_RETIME,
                createdAt = now
            )
        )

        // 重新计算
        val zone = ZoneId.systemDefault()
        val startDateTime = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(now), zone)
        val unit = current.unitEnum()
        val endDateTime = startDateTime.plus(current.durationValue, unit.chronoUnit)
        val newExpireAt = endDateTime.atZone(zone).toInstant().toEpochMilli()

        dao.update(current.copy(startTime = now, expireAt = newExpireAt))
        return true
    }

    /**
     * 删除并写入历史
     */
    suspend fun deleteWithHistory(id: Long, now: Long = System.currentTimeMillis()): Boolean {
        val current = dao.getById(id) ?: return false
        dao.insertHistory(
            HistoryRecord(
                itemId = current.id,
                name = current.name,
                durationValue = current.durationValue,
                durationUnit = current.durationUnit,
                startTime = current.startTime,
                endTime = current.expireAt,
                reason = HistoryRecord.REASON_DELETED,
                createdAt = now
            )
        )
        dao.deleteHistoryByItem(current.id) // 删除历史中属于该物品的旧记录，避免误关联
        dao.delete(current)
        return true
    }
}
