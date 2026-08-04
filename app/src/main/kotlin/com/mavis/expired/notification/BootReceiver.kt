package com.mavis.expired.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mavis.expired.data.repository.ExpireRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 开机/更新后，重新为所有未过期的 item 设置闹钟
 */
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var repository: ExpireRepository
    @Inject lateinit var notifier: ExpireNotifier

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.intent.action.QUICKBOOT_POWERON" -> {
                val pending = goAsync()
                scope.launch {
                    try {
                        notifier.scheduleUpcoming()
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }
}
