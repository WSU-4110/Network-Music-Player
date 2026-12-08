package com.example.networkmusicplayer.model

import com.example.networkmusicplayer.filemanagement.Track

/**
 * Playlist data model representing a user-created custom playlist.
 */
data class Playlist(
    val id: String,
    val name: String,
    val tracks: List<Track> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
) {
    val totalDurationMs: Long
        get() = tracks.sumOf { it.durationMs }
}
