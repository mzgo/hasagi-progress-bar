package com.tclx.hasagi.progressbar.animation

import java.awt.Color
import java.awt.image.BufferedImage
import kotlin.math.max
import kotlin.math.min

internal object SpriteOutline {
    private const val MAX_OUTLINE_ALPHA = 235

    fun add(
        source: BufferedImage,
        color: Color,
        radius: Int,
        alphaThreshold: Int,
    ): BufferedImage {
        require(radius >= 0) { "Outline radius must not be negative" }
        require(alphaThreshold in 0..255) { "Alpha threshold must be between 0 and 255" }
        if (radius == 0) return source

        val targetWidth = source.width + radius * 2
        val targetHeight = source.height + radius * 2
        val outlineAlpha = IntArray(targetWidth * targetHeight)

        for (sourceY in 0 until source.height) {
            for (sourceX in 0 until source.width) {
                val sourceAlpha = source.getRGB(sourceX, sourceY).ushr(24)
                if (sourceAlpha < alphaThreshold) continue

                for (offsetY in -radius..radius) {
                    for (offsetX in -radius..radius) {
                        if (offsetX * offsetX + offsetY * offsetY > radius * radius) continue
                        val targetX = sourceX + radius + offsetX
                        val targetY = sourceY + radius + offsetY
                        val index = targetY * targetWidth + targetX
                        outlineAlpha[index] = max(outlineAlpha[index], min(sourceAlpha, MAX_OUTLINE_ALPHA))
                    }
                }
            }
        }

        val outlined = BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB)
        val colorRgb = color.rgb and 0x00FFFFFF
        for (targetY in 0 until targetHeight) {
            for (targetX in 0 until targetWidth) {
                val alpha = outlineAlpha[targetY * targetWidth + targetX]
                if (alpha != 0) {
                    outlined.setRGB(targetX, targetY, alpha shl 24 or colorRgb)
                }
            }
        }

        val graphics = outlined.createGraphics()
        try {
            graphics.drawImage(source, radius, radius, null)
        } finally {
            graphics.dispose()
        }
        return outlined
    }
}
