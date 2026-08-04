package com.example.mini_ivi.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mini_ivi.viewmodel.MediaViewModel

@Composable
fun MediaScreen(
    viewModel: MediaViewModel = viewModel()
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = uiState.value.songTitle
        )

        Text(
            text = uiState.value.artistName,
            modifier = Modifier.padding(top = 8.dp)
        )

        Text(
            text = if (uiState.value.isPlaying) {
                "Now Playing"
            } else {
                "Paused"
            },
            modifier = Modifier.padding(top = 16.dp)
        )

        Row(
            modifier = Modifier.padding(top = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    viewModel.previousSong()
                }
            ) {
                Text(text = "Previous")
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = {
                    viewModel.togglePlayPause()
                }
            ) {
                Text(
                    text = if (uiState.value.isPlaying) {
                        "Pause"
                    } else {
                        "Play"
                    }
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = {
                    viewModel.nextSong()
                }
            ) {
                Text(text = "Next")
            }
        }
    }
}