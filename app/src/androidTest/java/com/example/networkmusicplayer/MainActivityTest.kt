package com.example.networkmusicplayer

import android.os.Looper
import androidx.media3.common.Player
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.networkmusicplayer.filemanagement.Track
import com.example.networkmusicplayer.viewmodel.MusicPlayerViewModel
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import java.lang.reflect.Proxy

private fun createPlayerProxy(fakePlayer: FakePlayer): Player {
    return Proxy.newProxyInstance(
        Player::class.java.classLoader,
        arrayOf(Player::class.java)
    ) { _, method, args ->
        when (method.name) {
            "play" -> {
                fakePlayer.play()
                null
            }
            "pause" -> {
                fakePlayer.pause()
                null
            }
            "isPlaying" -> fakePlayer.isPlaying
            "seekToDefaultPosition" -> {
                if (args != null && args.isNotEmpty() && args[0] is Int) {
                    fakePlayer.seekToDefaultPosition(args[0] as Int)
                }
                null
            }
            "getApplicationLooper" -> Looper.getMainLooper()
            else -> {
                when (method.returnType) {
                    Boolean::class.javaPrimitiveType -> false
                    Int::class.javaPrimitiveType -> 0
                    Long::class.javaPrimitiveType -> 0L
                    Float::class.javaPrimitiveType -> 0f
                    else -> null
                }
            }
        }
    } as Player
}

private fun setupActivity(): Triple<MainActivity, MusicPlayerViewModel, FakePlayer> {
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
    playerField.set(activity, createPlayerProxy(fakePlayer))

    return Triple(activity, viewModel, fakePlayer)
}

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @Test
    fun playSong_startsFirstTrack_whenCurrentTrackIsNull() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val (activity, viewModel, fakePlayer) = setupActivity()
            val track1 = Track(1)
            viewModel.updateScreen(listOf(track1))

            val playMethod = MainActivity::class.java.getDeclaredMethod("playSong")
            playMethod.isAccessible = true
            playMethod.invoke(activity)

            Assert.assertEquals(track1, viewModel.uiState.value.currentTrack)
            Assert.assertFalse(fakePlayer.isPlaying)
        }
    }

    @Test
    fun playSong_resumesPlayback_whenTrackIsPaused() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val (activity, viewModel, fakePlayer) = setupActivity()
            val track1 = Track(1)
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
    }

    @Test
    fun pauseSong_pausesPlayer() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val (activity, viewModel, fakePlayer) = setupActivity()
            val track1 = Track(1)
            viewModel.playTrack(track1)
            fakePlayer.play()
            if (!viewModel.uiState.value.isPlaying) {
                viewModel.togglePlayPause()
            }

            activity.pauseSong()

            Assert.assertFalse(fakePlayer.isPlaying)
            Assert.assertFalse(viewModel.uiState.value.isPlaying)
        }
    }

    @Test
    fun nextSong_advancesQueue() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val (activity, viewModel, fakePlayer) = setupActivity()
            val tracks = listOf(
                Track(1),
                Track(2)
            )
            viewModel.updateScreen(tracks)
            viewModel.playTrack(tracks[0])

            activity.nextSong()

            val expectedIndex = viewModel.uiState.value.currentQueueIndex
            Assert.assertEquals(1, expectedIndex)
            Assert.assertEquals(1, fakePlayer.lastSeekIndex)
            Assert.assertTrue(fakePlayer.isPlaying)
        }
    }

    @Test
    fun prevSong_goesBackInQueue() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val (activity, viewModel, fakePlayer) = setupActivity()
            val tracks = listOf(
                Track(1),
                Track(2)
            )
            viewModel.updateScreen(tracks)
            viewModel.playTrack(tracks[1])

            activity.prevSong()

            val expectedIndex = viewModel.uiState.value.currentQueueIndex
            Assert.assertEquals(0, expectedIndex)
            Assert.assertEquals(0, fakePlayer.lastSeekIndex)
            Assert.assertTrue(fakePlayer.isPlaying)
        }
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
