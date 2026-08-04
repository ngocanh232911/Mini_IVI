package com.example.mini_ivi.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import com.example.mini_ivi.data.media.MediaRepository
import com.example.mini_ivi.model.MediaUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MediaViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        MediaRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        repository.getCurrentMedia()
    )

    val uiState: StateFlow<MediaUiState> =
        _uiState.asStateFlow()

    fun togglePlayPause() {
        _uiState.value = repository.togglePlayPause()

        Log.d(
            "MiniIVI_Media",
            "Playback changed: ${_uiState.value.isPlaying}"
        )
    }

    fun nextSong() {
        _uiState.value = repository.nextSong()

        Log.d(
            "MiniIVI_Media",
            "Next song: ${_uiState.value.songTitle}"
        )
    }

    fun previousSong() {
        _uiState.value = repository.previousSong()

        Log.d(
            "MiniIVI_Media",
            "Previous song: ${_uiState.value.songTitle}"
        )
    }

    override fun onCleared() {
        repository.releasePlayer()

        Log.d(
            "MiniIVI_Media",
            "ExoPlayer released"
        )

        super.onCleared()
    }
}