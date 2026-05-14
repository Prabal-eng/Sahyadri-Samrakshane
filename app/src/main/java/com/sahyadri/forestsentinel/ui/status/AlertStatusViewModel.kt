package com.sahyadri.forestsentinel.ui.status

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sahyadri.forestsentinel.data.repository.AlertRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AlertStatusViewModel(private val repo: AlertRepository) : ViewModel() {
    private val _status = MutableStateFlow("reported")
    val status: StateFlow<String> = _status.asStateFlow()

    fun listen(key: String) {
        viewModelScope.launch {
            repo.listenStatus(key).catch { }.collect { _status.value = it }
        }
    }

    class Factory(private val repo: AlertRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(c: Class<T>) = AlertStatusViewModel(repo) as T
    }
}
