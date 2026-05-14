package com.sahyadri.forestsentinel.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sahyadri.forestsentinel.data.local.SyncStatus
import com.sahyadri.forestsentinel.data.repository.AlertRepository
import kotlinx.coroutines.flow.*

data class HomeStats(val total: Int = 0, val pending: Int = 0)

class HomeViewModel(repo: AlertRepository) : ViewModel() {
    val stats: StateFlow<HomeStats> = repo.getAll()
        .map { HomeStats(it.size, it.count { a -> a.syncStatus == SyncStatus.PENDING }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeStats())

    class Factory(private val repo: AlertRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(c: Class<T>) = HomeViewModel(repo) as T
    }
}
