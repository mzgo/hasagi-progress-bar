package com.tclx.hasagi.progressbar.animation

import java.awt.image.BufferedImage

internal interface ProgressAnimation {
    val frames: List<BufferedImage>
    val frameIntervalMs: Int
}

internal object AnimationConfig {
    const val CLOCK_INTERVAL_MS = 50
    const val FRAME_INTERVAL_MS = 167
    const val MIN_PREFERRED_BAR_HEIGHT = 20
    const val MAX_SPRITE_HEIGHT = 24
    const val INDETERMINATE_SPEED_DP_PER_SECOND = 16.0
}
