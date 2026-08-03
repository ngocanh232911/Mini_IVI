package com.example.mini_ivi.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mini_ivi.data.media.MediaRepository
import com.example.mini_ivi.model.MediaUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MediaViewModel : ViewModel() {
    private val repository = MediaRepository()
    private val _uiState = MutableStateFlow(repository.getCurrentMedia())
    val uiState: StateFlow<MediaUiState> = _uiState.asStateFlow()

    fun togglePlayPause() {
        val current = _uiState.value
        _uiState.value = current.copy(isPlaying = !current.isPlaying)
    }
}
