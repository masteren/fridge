package com.masteren.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.masteren.myapplication.model.RecognizeItem
import com.masteren.myapplication.model.UiState
import com.masteren.myapplication.repository.RecognizeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecognizeViewModel(private val repository: RecognizeRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<RecognizeItem>>>(UiState.Idle)
    val state: StateFlow<UiState<List<RecognizeItem>>> = _state.asStateFlow()

    fun recognize(imageBytes: ByteArray) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = repository.recognize(imageBytes)
        }
    }

    fun reset() {
        _state.value = UiState.Idle
    }

    class Factory(private val repository: RecognizeRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(RecognizeViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return RecognizeViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
