package com.tclx.hasagi.progressbar.ui

import com.intellij.ui.scale.JBUIScale
import com.intellij.util.ui.JBUI
import com.tclx.hasagi.progressbar.animation.AnimationMath
import java.awt.Color
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.LinearGradientPaint
import java.awt.RenderingHints
import java.awt.Shape
import java.awt.geom.Rectangle2D
import java.awt.geom.RoundRectangle2D
import javax.swing.JProgressBar
import javax.swing.UIManager
import kotlin.math.max
import kotlin.math.min

internal object AdaptiveGradientTrackPainter {
    private const val TRACK_HEIGHT = 20
    private const val DARK_THEME_LUMINANCE_THRESHOLD = 0.35
    private val verticalStops = floatArrayOf(0.0f, 0.48f, 1.0f)

    private val lightPalette = Palette(
        borderColors = arrayOf(Color(0x80938C), Color(0x638179), Color(0x496E66)),
        trackColors = arrayOf(Color(0xC2DED4), Color(0x96C4B7), Color(0x6EA79B)),
        progressColors = arrayOf(
            Color(255, 255, 255, 54),
            Color(248, 250, 252, 40),
            Color(232, 236, 241, 28),
        ),
        progressLine = Color(0xE1F0EB),
    )

    private val darkPalette = Palette(
        borderColors = arrayOf(Color(0x435E59), Color(0x364F49), Color(0x2C413E)),
        trackColors = arrayOf(Color(0x658F87), Color(0x52786F), Color(0x42625E)),
        progressColors = arrayOf(
            Color(255, 255, 255, 48),
            Color(246, 248, 251, 36),
            Color(226, 231, 237, 24),
        ),
        progressLine = Color(0xA9C8C0),
    )

    fun clearOpaqueComponent(graphics: Graphics, progressBar: JProgressBar) {
        if (!progressBar.isOpaque) return
        val background = progressBar.background ?: return
        val backgroundGraphics = graphics.create()
        try {
            backgroundGraphics.color = background
            backgroundGraphics.fillRect(0, 0, progressBar.width, progressBar.height)
        } finally {
            backgroundGraphics.dispose()
        }
    }

    fun paint(graphics: Graphics, progressBar: JProgressBar) {
        if (graphics !is Graphics2D) return
        val geometry = trackGeometry(progressBar) ?: return
        val palette = palette(progressBar)
        val trackGraphics = graphics.create() as Graphics2D

        try {
            trackGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            trackGraphics.paint = verticalGradient(
                geometry.trackY,
                geometry.trackHeight,
                palette.borderColors,
            )
            trackGraphics.fill(geometry.outerShape)

            trackGraphics.paint = verticalGradient(
                geometry.innerY,
                geometry.innerHeight,
                palette.trackColors,
            )
            trackGraphics.fill(geometry.innerShape)

            if (!progressBar.isIndeterminate) {
                paintDeterminateProgress(trackGraphics, progressBar, geometry, palette)
            }
        } finally {
            trackGraphics.dispose()
        }
    }

    private fun paintDeterminateProgress(
        graphics: Graphics2D,
        progressBar: JProgressBar,
        geometry: TrackGeometry,
        palette: Palette,
    ) {
        val progressWidth = (
            AnimationMath.progressFraction(
                value = progressBar.value,
                minimum = progressBar.minimum,
                maximum = progressBar.maximum,
            ) * geometry.innerWidth
            ).toFloat()
        if (progressWidth <= 0.0f) return

        val progressGraphics = graphics.create() as Graphics2D
        try {
            progressGraphics.clip(geometry.innerShape)
            progressGraphics.paint = verticalGradient(
                geometry.innerY,
                geometry.innerHeight,
                palette.progressColors,
            )
            progressGraphics.fill(
                Rectangle2D.Float(
                    geometry.innerX,
                    geometry.innerY,
                    progressWidth,
                    geometry.innerHeight,
                ),
            )

            val lineHeight = min(scale(2.0f), geometry.innerHeight)
            progressGraphics.color = palette.progressLine
            progressGraphics.fill(
                RoundRectangle2D.Float(
                    geometry.innerX,
                    geometry.innerY + geometry.innerHeight - lineHeight,
                    progressWidth,
                    lineHeight,
                    lineHeight,
                    lineHeight,
                ),
            )
        } finally {
            progressGraphics.dispose()
        }
    }

    private fun trackGeometry(progressBar: JProgressBar): TrackGeometry? {
        val insets = progressBar.insets
        val trackWidth = progressBar.width - insets.left - insets.right
        val availableHeight = progressBar.height - insets.top - insets.bottom
        if (trackWidth <= 0 || availableHeight <= 0) return null

        var trackHeight = min(availableHeight, JBUI.scale(TRACK_HEIGHT)).coerceAtLeast(1)
        if (trackHeight < availableHeight && (availableHeight - trackHeight) % 2 != 0) {
            trackHeight++
        }
        val trackX = insets.left.toFloat()
        val trackY = (insets.top + (availableHeight - trackHeight) / 2).toFloat()
        val maxInset = max(0.0f, (min(trackWidth, trackHeight) - 1.0f) / 2.0f)
        val inset = min(scale(1.0f).coerceAtLeast(1.0f), maxInset)
        val innerX = trackX + inset
        val innerY = trackY + inset
        val innerWidth = trackWidth - 2.0f * inset
        val innerHeight = trackHeight - 2.0f * inset
        if (innerWidth <= 0.0f || innerHeight <= 0.0f) return null

        return TrackGeometry(
            trackY = trackY,
            trackHeight = trackHeight.toFloat(),
            innerX = innerX,
            innerY = innerY,
            innerWidth = innerWidth,
            innerHeight = innerHeight,
            outerShape = RoundRectangle2D.Float(
                trackX,
                trackY,
                trackWidth.toFloat(),
                trackHeight.toFloat(),
                scale(10.0f),
                scale(10.0f),
            ),
            innerShape = RoundRectangle2D.Float(
                innerX,
                innerY,
                innerWidth,
                innerHeight,
                innerHeight,
                innerHeight,
            ),
        )
    }

    private fun palette(progressBar: JProgressBar): Palette {
        return if (relativeLuminance(themeBackground(progressBar)) < DARK_THEME_LUMINANCE_THRESHOLD) {
            darkPalette
        } else {
            lightPalette
        }
    }

    private fun themeBackground(progressBar: JProgressBar): Color {
        return progressBar.parent?.background
            ?: progressBar.background
            ?: UIManager.getColor("Panel.background")
            ?: Color.GRAY
    }

    private fun verticalGradient(y: Float, height: Float, colors: Array<Color>): LinearGradientPaint {
        return LinearGradientPaint(
            0.0f,
            y,
            0.0f,
            y + max(height, 1.0f),
            verticalStops,
            colors,
        )
    }

    private fun relativeLuminance(color: Color): Double {
        fun linear(channel: Int): Double {
            val value = channel / 255.0
            return if (value <= 0.04045) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
        }

        return 0.2126 * linear(color.red) +
            0.7152 * linear(color.green) +
            0.0722 * linear(color.blue)
    }

    private fun scale(value: Float): Float = JBUIScale.scale(value)

    private data class Palette(
        val borderColors: Array<Color>,
        val trackColors: Array<Color>,
        val progressColors: Array<Color>,
        val progressLine: Color,
    )

    private data class TrackGeometry(
        val trackY: Float,
        val trackHeight: Float,
        val innerX: Float,
        val innerY: Float,
        val innerWidth: Float,
        val innerHeight: Float,
        val outerShape: Shape,
        val innerShape: Shape,
    )
}
