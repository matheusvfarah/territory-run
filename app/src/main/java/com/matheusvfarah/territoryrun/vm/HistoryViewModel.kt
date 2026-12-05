package com.matheusvfarah.territoryrun.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.matheusvfarah.territoryrun.data.db.AppDatabase
import com.matheusvfarah.territoryrun.data.db.RunEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).runDao()

    val corridas: StateFlow<List<RunEntity>> = dao.todas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun apagar(id: Long) {
        viewModelScope.launch { dao.apagar(id) }
    }
}
