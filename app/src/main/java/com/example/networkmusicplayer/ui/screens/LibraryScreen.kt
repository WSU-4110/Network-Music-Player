package com.example.networkmusicplayer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.networkmusicplayer.data.SampleData
import androidx.compose.material.icons.filled.Add
import com.example.networkmusicplayer.model.LibraryFilter
import com.example.networkmusicplayer.model.Playlist
import com.example.networkmusicplayer.filemanagement.Track
import com.example.networkmusicplayer.ui.components.PlaylistCard
import com.example.networkmusicplayer.ui.components.TrackListItem
import com.example.networkmusicplayer.ui.theme.NetworkMusicPlayerTheme


//// Imports needed to support track sorting options in the library screen.

import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.networkmusicplayer.model.SortOption


@Composable
fun LibraryScreen(
    tracks: List<Track>,
    playlists: List<Playlist> = emptyList(),
    currentTrack: Track?,
    activeFilter: LibraryFilter,
    onFilterSelect: (LibraryFilter) -> Unit,
    onTrackSelect: (Track) -> Unit,
    onFavoriteToggle: (Int) -> Unit,
    onPlayAll: () -> Unit,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onShuffleAll: () -> Unit,
    onCreatePlaylistClick: () -> Unit = {},
    onPlaylistSelect: (Playlist) -> Unit = {},
    onPlayPlaylist: (String) -> Unit = {},
    onShufflePlaylist: (String) -> Unit = {},
    onDeletePlaylist: (String) -> Unit = {},
    onAddToQueue: (Track) -> Unit = {},
    onPlayNext: (Track) -> Unit = {},
    onAddToPlaylist: (Track) -> Unit = {},
    modifier: Modifier = Modifier
) {
    //Keep track of the sorting option selected by the user.
    var sortOption by remember {
        mutableStateOf(SortOption.TITLE)
    }

    val filteredTracks = when (activeFilter) {
        LibraryFilter.ALL -> tracks
        LibraryFilter.FAVORITES -> tracks.filter { it.isFavorite }
        LibraryFilter.LOCAL -> tracks.filter { !it.isNetworkTrack }
        LibraryFilter.NETWORK -> tracks.filter { it.isNetworkTrack }
        LibraryFilter.PLAYLISTS -> emptyList()
    }
//Sort tracks by title in alphabetical order.
    //val sortedTracks = filteredTracks.sortedBy { it.title.lowercase() }

    //Sort tracks based on the option selected by the user.
    val sortedTracks = when (sortOption) {
        SortOption.TITLE -> filteredTracks.sortedBy { it.title.lowercase() }
        SortOption.ARTIST -> filteredTracks.sortedBy { it.artist.lowercase() }
        SortOption.ALBUM -> filteredTracks.sortedBy { it.album.lowercase() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp)
    ) {
        // Filter Chips Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LibraryFilter.entries) { filter ->
                val label = when (filter) {
                    LibraryFilter.ALL -> "All Tracks (${tracks.size})"
                    LibraryFilter.PLAYLISTS -> "Playlists (${playlists.size})"
                    LibraryFilter.FAVORITES -> "Favorites"
                    LibraryFilter.LOCAL -> "Local Only"
                    LibraryFilter.NETWORK -> "Network Streams"
                }
                FilterChip(
                    selected = activeFilter == filter,
                    onClick = { onFilterSelect(filter) },
                    label = { Text(text = label, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        // FR10: Allow users to choose how tracks are sorted
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // FR10: Sort tracks by title
            item {
                FilterChip(
                    selected = sortOption == SortOption.TITLE,
                    onClick = { sortOption = SortOption.TITLE },
                    label = { Text("Title") }
                )
            }

            // FR10: Sort tracks by artist
            item {
                FilterChip(
                    selected = sortOption == SortOption.ARTIST,
                    onClick = { sortOption = SortOption.ARTIST },
                    label = { Text("Artist") }
                )
            }

            // FR10: Sort tracks by album
            item {
                FilterChip(
                    selected = sortOption == SortOption.ALBUM,
                    onClick = { sortOption = SortOption.ALBUM },
                    label = { Text("Album") }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeFilter == LibraryFilter.PLAYLISTS) {
            // Playlist Header Quick Action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "YOUR PLAYLISTS",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                Button(
                    onClick = onCreatePlaylistClick,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Playlist", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (playlists.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No custom playlists created yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tap 'New Playlist' above to create one",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(playlists, key = { it.id }) { playlist ->
                        PlaylistCard(
                            playlist = playlist,
                            onPlaylistClick = { onPlaylistSelect(playlist) },
                            onPlayPlaylist = { onPlayPlaylist(playlist.id) },
                            onShufflePlaylist = { onShufflePlaylist(playlist.id) },
                            onDeletePlaylist = { onDeletePlaylist(playlist.id) }
                        )
                    }
                }
            }
        } else {
            // Play All / Shuffle All Quick Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        onPlayClick()
                        onPlayAll()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Play All", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onShuffleAll,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Shuffle", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tracks List
            if (filteredTracks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No tracks found in this category",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
//<<<<<<< HEAD
                    //items(filteredTracks, key = { it.id }) { track ->
                    //Display tracks sorted alphabetically by title
                    items(sortedTracks, key = { it.id }) { track ->
                    TrackListItem(
//=======

                    //Display tracks using the selected sorting option
                    //items(sortedTracks, key = { it.id }) { track ->
                        TrackListItem(
>>>>>>> 7eff7db (Expand FR10 library sorting options)
                            track = track,
                            isPlayingCurrent = currentTrack?.id == track.id,
                            onTrackClick = { onTrackSelect(track) },
                            onFavoriteToggle = { onFavoriteToggle(track.id) },
                            onAddToQueue = { onAddToQueue(track) },
                            onPlayNext = { onPlayNext(track) },
                            onAddToPlaylist = { onAddToPlaylist(track) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LibraryScreenPreview() {
    NetworkMusicPlayerTheme {
        LibraryScreen(
            tracks = SampleData.sampleTracks,
            currentTrack = SampleData.sampleTracks.firstOrNull(),
            activeFilter = LibraryFilter.ALL,
            onFilterSelect = {},
            onTrackSelect = {},
            onFavoriteToggle = {},
            onPlayAll = {},
            onShuffleAll = {},
            isPlaying = true,
            onPlayClick = {}
        )
    }
}
