package com.example.mini_ivi.data.media

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.example.mini_ivi.R
import com.example.mini_ivi.model.MediaUiState
import com.example.mini_ivi.model.Song

class MediaRepository(
    private val context: Context
) {

    private val songs = listOf(
        Song(
            title = "Believer",
            artist = "Imagine Dragons",
            audioResourceId = R.raw.believer
        ),
        Song(
            title = "Blinding Lights",
            artist = "The Weeknd",
            audioResourceId = R.raw.blinding_lights
        ),
        Song(
            title = "Counting Stars",
            artist = "OneRepublic",
            audioResourceId = R.raw.counting_stars
        )
    )

    private val player: ExoPlayer =
        ExoPlayer.Builder(context).build()

    init {
        preparePlaylist()
    }

    private fun preparePlaylist() {
        val mediaItems = songs.map { song ->
            val uri =
                "android.resource://${context.packageName}/${song.audioResourceId}"

            MediaItem.fromUri(uri)
        }

        player.setMediaItems(mediaItems)
        player.prepare()
    }

    fun getCurrentMedia(): MediaUiState {
        val currentIndex = player.currentMediaItemIndex
            .coerceIn(songs.indices)

        val currentSong = songs[currentIndex]

        return MediaUiState(
            songTitle = currentSong.title,
            artistName = currentSong.artist,
            isPlaying = player.isPlaying,
            currentSongIndex = currentIndex
        )
    }

    fun togglePlayPause(): MediaUiState {
        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }

        return getCurrentMedia()
    }

    fun nextSong(): MediaUiState {
        if (player.hasNextMediaItem()) {
            player.seekToNextMediaItem()
        } else {
            player.seekToDefaultPosition(0)
        }

        player.play()

        return getCurrentMedia()
    }

    fun previousSong(): MediaUiState {
        if (player.hasPreviousMediaItem()) {
            player.seekToPreviousMediaItem()
        } else {
            player.seekToDefaultPosition(songs.lastIndex)
        }

        player.play()

        return getCurrentMedia()
    }

    fun releasePlayer() {
        player.release()
    }
}
