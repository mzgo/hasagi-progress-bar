package com.tclx.hasagi.progressbar.animation

import java.awt.Color
import java.awt.image.BufferedImage
import kotlin.test.Test
import kotlin.test.assertEquals

class SpriteOutlineTest {
    @Test
    fun `outline expands the canvas and keeps the original sprite on top`() {
        val source = BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).apply {
            setRGB(0, 0, Color.BLACK.rgb)
        }

        val outlined = SpriteOutline.add(
            source = source,
            color = Color.WHITE,
            radius = 1,
            alphaThreshold = 1,
        )

        assertEquals(3, outlined.width)
        assertEquals(3, outlined.height)
        assertEquals(Color.BLACK.rgb, outlined.getRGB(1, 1))
        assertEquals(Color.WHITE.rgb and 0x00FFFFFF, outlined.getRGB(1, 0) and 0x00FFFFFF)
        assertEquals(235, outlined.getRGB(1, 0).ushr(24))
        assertEquals(0, outlined.getRGB(0, 0).ushr(24))
    }
}
