package com.example.mini_ivi.model

data class MediaUiState(
    val songTitle: String = "No song",
    val artistName: String = "Unknown artist",
    val isPlaying: Boolean = false,
    val currentSongIndex: Int = 0
)
