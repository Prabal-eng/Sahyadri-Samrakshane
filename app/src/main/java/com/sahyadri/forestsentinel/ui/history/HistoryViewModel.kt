package com.sahyadri.forestsentinel.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sahyadri.forestsentinel.data.local.AlertEntity
import com.sahyadri.forestsentinel.data.repository.AlertRepository
import kotlinx.coroutines.flow.*

class HistoryViewModel(repo: AlertRepository) : ViewModel() {
    val alerts: StateFlow<List<AlertEntity>> = repo.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    class Factory(private val repo: AlertRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(c: Class<T>) = HistoryViewModel(repo) as T
    }
}
