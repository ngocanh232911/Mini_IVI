package com.example.mini_ivi.model

import androidx.annotation.RawRes

data class Song(
    val title: String,
    val artist: String,
    @RawRes val audioResourceId: Int
)
