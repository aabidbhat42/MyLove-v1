package com.example.myloveapp.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.memories.MemoriesRepository
import com.example.myloveapp.memories.MemoryLibrary
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: MemoriesRepository
) : ViewModel() {
    val library: StateFlow<MemoryLibrary> = repository.library().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        MemoryLibrary(emptyList(), emptyList(), emptyList())
    )

    init {
        viewModelScope.launch { repository.refreshReminders() }
    }
}
