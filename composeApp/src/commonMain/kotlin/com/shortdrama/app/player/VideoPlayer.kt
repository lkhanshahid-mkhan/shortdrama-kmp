package com.shortdrama.app.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Platform video surface. Android = Media3 ExoPlayer, iOS = AVPlayer. */
@Composable
expect fun VideoPlayer(url: String, playing: Boolean, modifier: Modifier = Modifier)
