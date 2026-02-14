package com.masteren.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.masteren.myapplication.model.RecognizeItem
import com.masteren.myapplication.model.UiState
import com.masteren.myapplication.repository.DemoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DemoViewModel(private val repository: DemoRepository) : ViewModel() {
    private val _sampleState = MutableStateFlow<UiState<List<String>>>(UiState.Idle)
    val sampleState: StateFlow<UiState<List<String>>> = _sampleState.asStateFlow()

    private val _recognizeState = MutableStateFlow<UiState<List<RecognizeItem>>>(UiState.Idle)
    val recognizeState: StateFlow<UiState<List<RecognizeItem>>> = _recognizeState.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<Int>>(UiState.Idle)
    val saveState: StateFlow<UiState<Int>> = _saveState.asStateFlow()

    private val _selectedImageUrl = MutableStateFlow<String?>(null)
    val selectedImageUrl: StateFlow<String?> = _selectedImageUrl.asStateFlow()

    private val _source = MutableStateFlow("gallery")
    val source: StateFlow<String> = _source.asStateFlow()

    private val _candidateCount = MutableStateFlow(0)
    val candidateCount: StateFlow<Int> = _candidateCount.asStateFlow()

    fun loadSamples() {
        viewModelScope.launch {
            // Keep current grid visible while reloading to avoid flicker/disappear effect.
            if (_sampleState.value !is UiState.Success) {
                _sampleState.value = UiState.Loading
            }
            val result = repository.loadSampleImages()
            _sampleState.value = when (result) {
                is UiState.Success -> {
                    _candidateCount.value = result.data.candidateTotal
                    UiState.Success(result.data.displayImages)
                }
                is UiState.Error -> {
                    // If we already have samples, keep them for demo stability.
                    val existing = (_sampleState.value as? UiState.Success)?.data.orEmpty()
                    if (existing.isNotEmpty()) UiState.Success(existing) else UiState.Error(result.message, result.code)
                }
                else -> UiState.Error("サンプル取得に失敗しました")
            }

            val samples = (_sampleState.value as? UiState.Success)?.data.orEmpty()
            if (_selectedImageUrl.value == null && samples.isNotEmpty()) {
                _selectedImageUrl.value = samples.first()
                _source.value = "gallery"
            }
        }
    }

    fun selectImage(url: String) {
        _selectedImageUrl.value = url
        _source.value = "gallery"
        _recognizeState.value = UiState.Idle
        _saveState.value = UiState.Idle
    }

    fun recognizeSelectedImage() {
        val url = _selectedImageUrl.value ?: return
        viewModelScope.launch {
            _source.value = "gallery"
            _recognizeState.value = UiState.Loading
            _recognizeState.value = repository.recognizeByImageUrl(url)
        }
    }

    fun recognizeByGalleryBytes(bytes: ByteArray) {
        viewModelScope.launch {
            _source.value = "gallery"
            _recognizeState.value = UiState.Loading
            _recognizeState.value = repository.recognizeByBytes(bytes, "gallery.jpg")
        }
    }

    fun recognizeByCameraBytes(bytes: ByteArray) {
        viewModelScope.launch {
            _source.value = "camera"
            _recognizeState.value = UiState.Loading
            _recognizeState.value = repository.recognizeByBytes(bytes, "camera.jpg")
        }
    }

    fun saveRecognizedItems() {
        if (_source.value == "camera") {
            _saveState.value = UiState.Error("カメラ撮影モードはデモ表示のみで、在庫保存はできません。")
            return
        }
        val items = (_recognizeState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            _saveState.value = repository.saveRecognizedItems(items)
        }
    }

    fun clearSaveState() {
        _saveState.value = UiState.Idle
    }

    class Factory(private val repository: DemoRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DemoViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return DemoViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
