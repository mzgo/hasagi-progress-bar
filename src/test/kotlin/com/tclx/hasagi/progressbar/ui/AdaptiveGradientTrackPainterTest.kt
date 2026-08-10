package com.tclx.hasagi.progressbar.ui

import java.awt.Color
import java.awt.image.BufferedImage
import javax.swing.JPanel
import javax.swing.JProgressBar
import javax.swing.SwingUtilities
import javax.swing.border.EmptyBorder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class AdaptiveGradientTrackPainterTest {
    @Test
    fun `opaque component clears the previous pixels and paints the turquoise gradient`() {
        SwingUtilities.invokeAndWait {
            val componentBackground = Color(0xF1F2F3)
            val progressBar = progressBar(componentBackground, isDarkTheme = false).apply {
                isOpaque = true
                isIndeterminate = true
            }
            val image = render(progressBar, Color.MAGENTA, clearOpaque = true)
            val center = Color(image.getRGB(image.width / 2, image.height / 2), true)

            assertEquals(componentBackground.rgb, image.getRGB(0, 0))
            val hsb = Color.RGBtoHSB(center.red, center.green, center.blue, null)
            assertTrue(hsb[0] in 0.40f..0.52f)
            assertTrue(hsb[1] in 0.18f..0.40f)
            assertEquals(
                0,
                (0 until image.height).sumOf { y ->
                    (0 until image.width).count { x -> image.getRGB(x, y) == Color.MAGENTA.rgb }
                },
            )
        }
    }

    @Test
    fun `light and dark themes select different turquoise palettes`() {
        SwingUtilities.invokeAndWait {
            val lightBar = progressBar(Color(0xF1F2F3), isDarkTheme = false).apply { isIndeterminate = true }
            val darkBar = progressBar(Color(0x25282C), isDarkTheme = true).apply { isIndeterminate = true }
            val lightImage = render(lightBar, lightBar.parent.background)
            val darkImage = render(darkBar, darkBar.parent.background)
            val lightCenter = Color(lightImage.getRGB(80, 12), true)
            val darkCenter = Color(darkImage.getRGB(80, 12), true)

            assertNotEquals(lightCenter.rgb, darkCenter.rgb)
            assertTrue(luminance(lightCenter) > luminance(darkCenter))
            assertTrue(Color.RGBtoHSB(lightCenter.red, lightCenter.green, lightCenter.blue, null)[0] in 0.40f..0.52f)
            assertTrue(Color.RGBtoHSB(darkCenter.red, darkCenter.green, darkCenter.blue, null)[0] in 0.40f..0.52f)
        }
    }

    @Test
    fun `transparent component keeps parent pixels outside the metal track`() {
        SwingUtilities.invokeAndWait {
            val parentPixel = Color(0xDDEEFF)
            val progressBar = progressBar(parentPixel, isDarkTheme = false).apply {
                isOpaque = false
                isIndeterminate = true
            }
            val image = render(progressBar, parentPixel, clearOpaque = true)

            assertEquals(parentPixel.rgb, image.getRGB(0, 0))
            assertNotEquals(parentPixel.rgb, image.getRGB(image.width / 2, image.height / 2))
        }
    }

    @Test
    fun `determinate highlight and bottom line stop at the actual progress value`() {
        SwingUtilities.invokeAndWait {
            val background = Color(0xF1F2F3)
            val emptyBar = progressBar(background, isDarkTheme = false).apply { value = 0 }
            val quarterBar = progressBar(background, isDarkTheme = false).apply { value = 25 }
            val emptyImage = render(emptyBar, background)
            val quarterImage = render(quarterBar, background)

            assertNotEquals(emptyImage.getRGB(10, 12), quarterImage.getRGB(10, 12))
            assertNotEquals(emptyImage.getRGB(10, 20), quarterImage.getRGB(10, 20))
            assertEquals(emptyImage.getRGB(80, 12), quarterImage.getRGB(80, 12))
            assertEquals(emptyImage.getRGB(80, 20), quarterImage.getRGB(80, 20))
        }
    }

    @Test
    fun `track stays horizontally uniform without a sprite-local backdrop`() {
        SwingUtilities.invokeAndWait {
            val lightBar = progressBar(Color(0xF1F2F3), isDarkTheme = false).apply { isIndeterminate = true }
            val darkBar = progressBar(Color(0x25282C), isDarkTheme = true).apply { isIndeterminate = true }
            val lightImage = render(lightBar, lightBar.parent.background)
            val darkImage = render(darkBar, darkBar.parent.background)

            assertEquals(lightImage.getRGB(30, 12), lightImage.getRGB(130, 12))
            assertEquals(darkImage.getRGB(30, 12), darkImage.getRGB(130, 12))
        }
    }

    @Test
    fun `metal track remains visible when layout forces compact geometry`() {
        SwingUtilities.invokeAndWait {
            val background = Color(0x25282C)
            val progressBar = progressBar(background, isDarkTheme = true).apply {
                isIndeterminate = true
                setSize(120, 1)
            }
            val image = render(progressBar, background)

            assertNotEquals(background.rgb, image.getRGB(image.width / 2, 0))
        }
    }

    private fun progressBar(background: Color, isDarkTheme: Boolean): JProgressBar {
        val progressBar = JProgressBar(0, 100).apply {
            border = EmptyBorder(0, 0, 0, 0)
            this.background = background
            setSize(160, 24)
        }
        JPanel(null).apply {
            this.background = if (isDarkTheme) Color(0x25282C) else Color(0xF1F2F3)
            add(progressBar)
        }
        return progressBar
    }

    private fun render(
        progressBar: JProgressBar,
        initialColor: Color,
        clearOpaque: Boolean = false,
    ): BufferedImage {
        val image = BufferedImage(progressBar.width, progressBar.height, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        try {
            graphics.color = initialColor
            graphics.fillRect(0, 0, image.width, image.height)
            if (clearOpaque) {
                AdaptiveGradientTrackPainter.clearOpaqueComponent(graphics, progressBar)
            }
            AdaptiveGradientTrackPainter.paint(graphics, progressBar)
        } finally {
            graphics.dispose()
        }
        return image
    }

    private fun luminance(color: Color): Double {
        fun linear(channel: Int): Double {
            val value = channel / 255.0
            return if (value <= 0.04045) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
        }

        return 0.2126 * linear(color.red) +
            0.7152 * linear(color.green) +
            0.0722 * linear(color.blue)
    }
}
