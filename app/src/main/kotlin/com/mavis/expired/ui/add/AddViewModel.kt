package com.mavis.expired.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mavis.expired.data.model.ExpireUnit
import com.mavis.expired.data.repository.ExpireRepository
import com.mavis.expired.notification.ExpireNotifier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class AddViewModel @Inject constructor(
    private val repository: ExpireRepository,
    private val notifier: ExpireNotifier
) : ViewModel() {

    private val _state = MutableStateFlow(AddUiState())
    val state: StateFlow<AddUiState> = _state.asStateFlow()

    fun onNameChange(name: String) {
        _state.update { it.copy(name = name) }
    }

    fun onDurationValueChange(value: String) {
        // 仅允许数字
        val filtered = value.filter { it.isDigit() }.take(6)
        _state.update { it.copy(durationValue = filtered) }
    }

    fun onUnitChange(unit: ExpireUnit) {
        _state.update { it.copy(unit = unit) }
    }

    fun save(onDone: () -> Unit) {
        val current = _state.value
        if (!current.canSave) return
        viewModelScope.launch(Dispatchers.IO) {
            val id = repository.addItem(
                name = current.name,
                durationValue = current.durationValue.toLong(),
                unit = current.unit
            )
            notifier.scheduleOne(id)
            // 导航回调必须在主线程
            withContext(Dispatchers.Main) {
                onDone()
            }
        }
    }

    private fun computeExpireAtMillis(value: Long, unit: ExpireUnit, now: Long): Long {
        val zone = ZoneId.systemDefault()
        val start = LocalDateTime.ofInstant(Instant.ofEpochMilli(now), zone)
        val end = start.plus(value, unit.chronoUnit)
        return end.atZone(zone).toInstant().toEpochMilli()
    }
}

data class AddUiState(
    val name: String = "",
    val durationValue: String = "",
    val unit: ExpireUnit = ExpireUnit.DAY
) {
    val numericValue: Long? get() = durationValue.toLongOrNull()
    val canSave: Boolean get() = name.isNotBlank() && (numericValue ?: 0L) > 0L

    fun expireAtMillis(now: Long = System.currentTimeMillis()): Long? {
        val v = numericValue ?: return null
        if (v <= 0L) return null
        val zone = ZoneId.systemDefault()
        val start = LocalDateTime.ofInstant(Instant.ofEpochMilli(now), zone)
        val end = start.plus(v, unit.chronoUnit)
        return end.atZone(zone).toInstant().toEpochMilli()
    }
}
