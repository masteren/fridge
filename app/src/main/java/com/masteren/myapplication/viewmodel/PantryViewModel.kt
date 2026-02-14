package com.masteren.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.masteren.myapplication.model.PantryItem
import com.masteren.myapplication.model.UiState
import com.masteren.myapplication.repository.PantryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PantryViewModel(private val repository: PantryRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<PantryItem>>>(UiState.Idle)
    val state: StateFlow<UiState<List<PantryItem>>> = _state.asStateFlow()

    fun reset() {
        _state.value = UiState.Idle
    }

    fun loadPantry() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = repository.fetchPantry()
        }
    }

    class Factory(private val repository: PantryRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PantryViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return PantryViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
