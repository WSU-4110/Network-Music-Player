package com.example.networkmusicplayer

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.networkmusicplayer.filemanagement.Track
import com.example.networkmusicplayer.viewmodel.MusicPlayerViewModel
import org.junit.Assert
import org.junit.Test
private fun setupActivity(): Triple<MainActivity, MusicPlayerViewModel, FakePlayer> {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = MusicPlayerViewModel()
    val fakePlayer = FakePlayer()

    val activity = MainActivity()

    val vmField = MainActivity::class.java.declaredFields.first {
        it.name == "viewModel" || it.name == "viewModel\$delegate"
    }
    vmField.isAccessible = true
    if (vmField.name.endsWith("\$delegate")) {
        vmField.set(activity, lazyOf(viewModel))
    } else {
        vmField.set(activity, viewModel)
    }

    val playerField = MainActivity::class.java.getDeclaredField("player")
    playerField.isAccessible = true
    playerField.set(activity, fakePlayer)

    return Triple(activity, viewModel, fakePlayer)
}
class MainActivityTest {
    @Test
    fun playSong_startsFirstTrack_whenCurrentTrackIsNull() {
        val (activity, viewModel, fakePlayer) = setupActivity()
        val track1 = Track(id = "1", title = "Song")

        val playMethod = MainActivity::class.java.getDeclaredMethod("playSong")
        playMethod.isAccessible = true
        playMethod.invoke(activity)

        Assert.assertEquals(track1, viewModel.uiState.value.currentTrack)
        Assert.assertFalse(fakePlayer.isPlaying)
    }

    @Test
    fun playSong_resumesPlayback_whenTrackIsPaused() {
        val (activity, viewModel, fakePlayer) = setupActivity()
        val track1 = Track(id = "1", title = "Song")
        viewModel.playTrack(track1)
        if (viewModel.uiState.value.isPlaying) {
            viewModel.togglePlayPause()
        }

        val playMethod = MainActivity::class.java.getDeclaredMethod("playSong")
        playMethod.isAccessible = true
        playMethod.invoke(activity)

        Assert.assertTrue(fakePlayer.isPlaying)
        Assert.assertTrue(viewModel.uiState.value.isPlaying)
    }

    @Test
    fun pauseSong_pausesPlayer() {
        val (activity, viewModel, fakePlayer) = setupActivity()
        val track1 = Track(id = "1", title = "Song")
        viewModel.playTrack(track1)
        fakePlayer.play()
        if (!viewModel.uiState.value.isPlaying) {
            viewModel.togglePlayPause()
        }

        activity.pauseSong()

        Assert.assertFalse(fakePlayer.isPlaying)
        Assert.assertFalse(viewModel.uiState.value.isPlaying)
    }

    @Test
    fun nextSong_advancesQueue() {
        val (activity, viewModel, fakePlayer) = setupActivity()
        val tracks = listOf(
            Track(id = "1", title = "Song"),
            Track(id = "2", title = "Song2")
        )
        viewModel.playTrack(tracks[0])

        activity.nextSong()

        val expectedIndex = viewModel.uiState.value.currentQueueIndex
        Assert.assertEquals(1, expectedIndex)
        Assert.assertEquals(1, fakePlayer.lastSeekIndex)
        Assert.assertTrue(fakePlayer.isPlaying)
    }

    @Test
    fun prevSong_goesBackInQueue() {
        val (activity, viewModel, fakePlayer) = setupActivity()
        val tracks = listOf(
            Track(id = "1", title = "Song"),
            Track(id = "2", title = "Song2")
        )
        viewModel.playTrack(tracks[1])

        activity.prevSong()

        val expectedIndex = viewModel.uiState.value.currentQueueIndex
        Assert.assertEquals(0, expectedIndex)
        Assert.assertEquals(0, fakePlayer.lastSeekIndex)
        Assert.assertTrue(fakePlayer.isPlaying)
    }
}
class FakePlayer {
    var isPlaying = false
    var lastSeekIndex = -1

    fun play() {
        isPlaying = true
    }

    fun pause() {
        isPlaying = false
    }

    fun seekToDefaultPosition(mediaItemIndex: Int) {
        lastSeekIndex = mediaItemIndex
    }
}
}