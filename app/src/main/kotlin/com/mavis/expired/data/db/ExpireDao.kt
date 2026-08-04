package com.mavis.expired.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mavis.expired.data.model.ExpireItem
import com.mavis.expired.data.model.HistoryRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpireDao {

    // —— 当前物品 ——

    @Query("SELECT * FROM expire_items ORDER BY expireAt ASC")
    fun observeAll(): Flow<List<ExpireItem>>

    @Query("SELECT * FROM expire_items WHERE id = :id")
    suspend fun getById(id: Long): ExpireItem?

    @Query("SELECT * FROM expire_items WHERE id = :id")
    fun observeById(id: Long): Flow<ExpireItem?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ExpireItem): Long

    @Update
    suspend fun update(item: ExpireItem)

    @Delete
    suspend fun delete(item: ExpireItem)

    @Query("SELECT * FROM expire_items WHERE expireAt > :now AND expireAt <= :threshold")
    suspend fun getUpcoming(now: Long, threshold: Long): List<ExpireItem>

    @Query("SELECT * FROM expire_items ORDER BY expireAt ASC")
    suspend fun getAllOnce(): List<ExpireItem>

    // —— 历史 ——

    @Query("SELECT * FROM history_records ORDER BY createdAt DESC")
    fun observeAllHistory(): Flow<List<HistoryRecord>>

    @Query("SELECT * FROM history_records WHERE itemId = :itemId ORDER BY createdAt DESC")
    fun observeHistoryByItem(itemId: Long): Flow<List<HistoryRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(record: HistoryRecord): Long

    @Query("DELETE FROM history_records WHERE itemId = :itemId")
    suspend fun deleteHistoryByItem(itemId: Long)

    @Query("DELETE FROM expire_items")
    suspend fun clearAll()
}
