package com.shortdrama.app.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVKit.AVPlayerViewController
import platform.Foundation.NSURL

// iOS actual: AVPlayer inside an AVPlayerViewController view.
// NOTE: compiles only on a Mac with Xcode - it is not built in the Linux CI environment.
@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun VideoPlayer(url: String, playing: Boolean, modifier: Modifier) {
    val controller = remember {
        val item = AVPlayerItem(uRL = NSURL.URLWithString(url)!!)
        val avPlayer = AVPlayer(playerItem = item)
        AVPlayerViewController().apply { player = avPlayer; showsPlaybackControls = true }
    }
    UIKitView(
        modifier = modifier,
        factory = { controller.view },
        update = {
            val p = controller.player
            if (p != null) {
                if (playing) p.play() else p.pause()
            }
        },
    )
}
