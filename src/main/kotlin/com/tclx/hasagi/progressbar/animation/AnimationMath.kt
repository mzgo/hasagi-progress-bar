package com.tclx.hasagi.progressbar.animation

import kotlin.math.floor
import kotlin.math.roundToInt

internal object AnimationMath {
    fun nextFrameIndex(currentIndex: Int, frameCount: Int): Int {
        if (frameCount <= 0) return 0
        return Math.floorMod(currentIndex + 1, frameCount)
    }

    fun determinateX(
        barWidth: Int,
        spriteWidth: Int,
        value: Int,
        minimum: Int,
        maximum: Int,
    ): Int {
        val availableWidth = (barWidth - spriteWidth).coerceAtLeast(0)
        if (availableWidth == 0 || maximum <= minimum) return 0

        val progress = progressFraction(value, minimum, maximum)
        return (progress * availableWidth).roundToInt().coerceIn(0, availableWidth)
    }

    fun progressFraction(value: Int, minimum: Int, maximum: Int): Double {
        if (maximum <= minimum) return 0.0
        return ((value.toDouble() - minimum.toDouble()) / (maximum.toDouble() - minimum.toDouble()))
            .coerceIn(0.0, 1.0)
    }

    fun frameIndexAtElapsed(elapsedMs: Double, frameIntervalMs: Int, frameCount: Int): Int {
        if (elapsedMs <= 0.0 || frameIntervalMs <= 0 || frameCount <= 0) return 0
        val elapsedFrames = floor(elapsedMs / frameIntervalMs.toDouble()).toLong()
        return Math.floorMod(elapsedFrames, frameCount.toLong()).toInt()
    }

    fun indeterminateX(barWidth: Int, spriteWidth: Int, distancePx: Double): Int {
        val availableWidth = (barWidth - spriteWidth).coerceAtLeast(0)
        if (availableWidth == 0) return 0

        val cycleLength = availableWidth + 1
        return Math.floorMod(floor(distancePx).toLong(), cycleLength.toLong()).toInt()
    }
}
