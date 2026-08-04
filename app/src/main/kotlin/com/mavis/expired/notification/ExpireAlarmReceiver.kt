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

@AndroidEntryPoint
class ExpireAlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var repository: ExpireRepository
    @Inject lateinit var notifier: ExpireNotifier

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ExpireNotifier.ACTION_EXPIRE) return
        val itemId = intent.getLongExtra(ExpireNotifier.EXTRA_ITEM_ID, -1L)
        if (itemId < 0) return

        val pending = goAsync()
        scope.launch {
            try {
                val item = repository.getById(itemId)
                if (item != null) {
                    notifier.notify(item.id, item.name)
                    notifier.markNotified(item.id)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
