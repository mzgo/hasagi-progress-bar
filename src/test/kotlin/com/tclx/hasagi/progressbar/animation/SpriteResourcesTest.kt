package com.tclx.hasagi.progressbar.animation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpriteResourcesTest {
    @Test
    fun `all animation frames are loadable and aligned`() {
        val frames = YasuoWheelchairAnimation.frames

        assertEquals(3, frames.size)
        assertEquals(1, frames.map { it.width to it.height }.distinct().size)
        assertEquals(64 to 52, frames.first().width to frames.first().height)
        assertTrue(frames.all { it.colorModel.hasAlpha() })
        assertTrue(frames.all { frame ->
            (0 until frame.width).any { x ->
                (0 until frame.height).any { y -> frame.getRGB(x, y).ushr(24) != 0 }
            }
        })
    }
}
