package ai.hyworld.gpt.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ai.hyworld.gpt.data.WorldRepository
import ai.hyworld.gpt.data.WorldTask
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WorldUiState(
    val isSubmitting: Boolean = false,
    val task: WorldTask? = null,
    val error: String? = null
)

class WorldViewModel : ViewModel() {
    private val repository = WorldRepository()
    private val _state = MutableStateFlow(WorldUiState())
    val state: StateFlow<WorldUiState> = _state.asStateFlow()
    private var pollingJob: Job? = null

    fun createWorld(prompt: String) {
        if (prompt.isBlank() || _state.value.isSubmitting) return
        pollingJob?.cancel()
        viewModelScope.launch {
            _state.value = WorldUiState(isSubmitting = true)
            try {
                val task = repository.create(prompt.trim())
                _state.value = WorldUiState(task = task)
                startPolling(task.task_id)
            } catch (e: Exception) {
                _state.value = WorldUiState(error = e.message ?: "تعذر الاتصال بالخادم")
            }
        }
    }

    private fun startPolling(taskId: String) {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                delay(3000)
                try {
                    val task = repository.refresh(taskId)
                    _state.value = _state.value.copy(task = task, error = null)
                    if (task.status == "completed" || task.status == "failed") break
                } catch (e: Exception) {
                    _state.value = _state.value.copy(
                        error = "انقطع الاتصال أثناء تحديث الحالة: ${e.message ?: "خطأ اتصال"}"
                    )
                    delay(5000)
                }
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    override fun onCleared() {
        pollingJob?.cancel()
        super.onCleared()
    }
}
