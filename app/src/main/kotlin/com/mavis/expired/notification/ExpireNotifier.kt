package com.mavis.expired.notification

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import com.mavis.expired.MainActivity
import com.mavis.expired.R
import com.mavis.expired.data.repository.ExpireRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

/**
 * 通知 + 闹钟管理
 * - scheduleOne(id):  为单个 item 设置到点闹钟
 * - scheduleUpcoming():  重新扫描所有未过期 item，重置闹钟
 * - cancel(id):        取消指定 item 的闹钟
 * - notify(itemId, name):  立即弹通知（被 BroadcastReceiver 调用）
 */
@Singleton
class ExpireNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: ExpireRepository
) {
    private val alarmManager: AlarmManager by lazy { context.getSystemService()!! }
    private val notificationManager: NotificationManager by lazy { context.getSystemService()!! }

    suspend fun scheduleOne(itemId: Long) {
        runCatching {
            val item = repository.getById(itemId) ?: return@runCatching
            val now = System.currentTimeMillis()
            if (item.expireAt <= now) {
                // 已经过期，立即通知一次
                notify(item.id, item.name)
                return@runCatching
            }
            scheduleAlarm(item.id, item.expireAt)
        }
    }

    suspend fun scheduleUpcoming() {
        val now = System.currentTimeMillis()
        val items = repository.getAllOnce()
        items.forEach { item ->
            if (item.expireAt > now) {
                scheduleAlarm(item.id, item.expireAt)
            } else if (!hasNotified(item.id)) {
                // 开机后重新检查时，若已过期但本次没通知过，补发一次
                notify(item.id, item.name)
            }
        }
    }

    fun cancel(itemId: Long) {
        val pi = pendingIntentFor(itemId, create = false) ?: return
        alarmManager.cancel(pi)
    }

    fun notify(itemId: Long, name: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ITEM_ID, itemId)
        }
        val contentPi = PendingIntent.getActivity(
            context,
            itemId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, NotificationConstants.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.notif_title, name))
            .setContentText(context.getString(R.string.notif_text))
            .setStyle(NotificationCompat.BigTextStyle().bigText("${name}已到期，点击查看详情"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentPi)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 300, 200, 300))
            .build()

        notificationManager.notify(
            NotificationConstants.NOTIFICATION_ID_BASE + itemId.toInt(),
            notif
        )
    }

    private fun scheduleAlarm(itemId: Long, triggerAtMillis: Long) {
        val pi = pendingIntentFor(itemId, create = true) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            // 没权限就用非精确闹钟兜底
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            return
        }
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }

    private fun pendingIntentFor(itemId: Long, create: Boolean): PendingIntent? {
        val intent = Intent(context, ExpireAlarmReceiver::class.java).apply {
            action = ACTION_EXPIRE
            putExtra(EXTRA_ITEM_ID, itemId)
        }
        val flags = if (create) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        }
        return PendingIntent.getBroadcast(context, itemId.toInt(), intent, flags)
    }

    /**
     * 用 SharedPreferences 简单去重，避免重复通知
     */
    private fun hasNotified(itemId: Long): Boolean {
        val prefs = context.getSharedPreferences("notified", Context.MODE_PRIVATE)
        val key = "item_$itemId"
        val last = prefs.getLong(key, 0L)
        return last == itemId // 用 itemId 本身做 token，重新计时后 id 不变但语义变了
    }

    fun markNotified(itemId: Long) {
        val prefs = context.getSharedPreferences("notified", Context.MODE_PRIVATE)
        prefs.edit().putLong("item_$itemId", abs(itemId)).apply()
    }

    companion object {
        const val ACTION_EXPIRE = "com.mavis.expired.ACTION_EXPIRE"
        const val EXTRA_ITEM_ID = "item_id"
    }
}
