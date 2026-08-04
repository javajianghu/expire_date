package com.mavis.expired.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mavis.expired.data.local.Prefs
import com.mavis.expired.data.model.ExpireItem
import com.mavis.expired.data.repository.ExpireRepository
import com.mavis.expired.notification.ExpireNotifier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ExpireRepository,
    private val notifier: ExpireNotifier,
    private val prefs: Prefs
) : ViewModel() {

    private val nowFlow = MutableStateFlow(System.currentTimeMillis())
    private val shouldRequestPermissionFlow = MutableStateFlow(!prefs.permissionOnboardShown)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeAll(),
        nowFlow
    ) { items, now ->
        HomeUiState(
            items = items,
            now = now,
            loading = false,
            shouldShowPermissionOnboard = shouldRequestPermissionFlow.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(loading = true)
    )

    init {
        // 1 分钟刷新一次（保证剩余时间显示实时）
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                nowFlow.value = System.currentTimeMillis()
            }
        }
        // 启动时刷新一次即将到期的通知
        viewModelScope.launch(Dispatchers.IO) {
            notifier.scheduleUpcoming()
        }
    }

    /** 首次进入权限引导后调用，把标记置上 */
    fun markPermissionOnboardShown() {
        prefs.permissionOnboardShown = true
        shouldRequestPermissionFlow.value = false
    }

    fun retime(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.retime(id)
            notifier.scheduleUpcoming()
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteWithHistory(id)
            notifier.cancel(id)
        }
    }
}

data class HomeUiState(
    val items: List<ExpireItem> = emptyList(),
    val now: Long = System.currentTimeMillis(),
    val loading: Boolean = false,
    val shouldShowPermissionOnboard: Boolean = false
)
