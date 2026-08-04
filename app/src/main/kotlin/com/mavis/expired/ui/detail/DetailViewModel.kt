package com.mavis.expired.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mavis.expired.data.model.ExpireItem
import com.mavis.expired.data.model.HistoryRecord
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
class DetailViewModel @Inject constructor(
    private val repository: ExpireRepository,
    private val notifier: ExpireNotifier,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val itemId: Long = savedStateHandle.get<Long>("id") ?: -1L
    private val nowFlow = MutableStateFlow(System.currentTimeMillis())

    val uiState: StateFlow<DetailUiState> = combine(
        repository.observeById(itemId),
        repository.observeHistoryByItem(itemId),
        nowFlow
    ) { item, history, now ->
        DetailUiState(
            item = item,
            history = history,
            now = now
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetailUiState()
    )

    init {
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                nowFlow.value = System.currentTimeMillis()
            }
        }
    }

    fun retime() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.retime(itemId)
            notifier.scheduleOne(itemId)
        }
    }
}

data class DetailUiState(
    val item: ExpireItem? = null,
    val history: List<HistoryRecord> = emptyList(),
    val now: Long = System.currentTimeMillis()
)
