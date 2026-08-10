package com.tclx.hasagi.progressbar.animation

import java.awt.event.HierarchyEvent
import java.util.Collections
import java.util.WeakHashMap
import javax.swing.JProgressBar
import javax.swing.Timer

internal object SharedAnimationClock {
    private const val MAX_ELAPSED_SECONDS = 0.5

    private val progressBars = Collections.newSetFromMap(WeakHashMap<JProgressBar, Boolean>())
    private val animation = YasuoWheelchairAnimation
    private val timer = Timer(AnimationConfig.CLOCK_INTERVAL_MS) { tick() }.apply {
        isCoalesce = true
    }

    private var frameIndex = 0
    private var distanceDp = 0.0
    private var activeElapsedMs = 0.0
    private var lastTickNanos = 0L

    val currentFrameIndex: Int
        get() = frameIndex

    val indeterminateDistanceDp: Double
        get() = distanceDp

    fun register(progressBar: JProgressBar) {
        if (animation.frames.isEmpty()) return
        progressBars.add(progressBar)
        updateTimerState()
    }

    fun unregister(progressBar: JProgressBar) {
        progressBars.remove(progressBar)
        updateTimerState()
    }

    fun hierarchyChanged(event: HierarchyEvent) {
        if ((event.changeFlags and HierarchyEvent.SHOWING_CHANGED.toLong()) != 0L) {
            updateTimerState()
        }
    }

    private fun tick() {
        val now = System.nanoTime()
        val elapsedSeconds = if (lastTickNanos == 0L) {
            AnimationConfig.CLOCK_INTERVAL_MS / 1_000.0
        } else {
            ((now - lastTickNanos) / 1_000_000_000.0).coerceIn(0.0, MAX_ELAPSED_SECONDS)
        }
        lastTickNanos = now

        activeElapsedMs += elapsedSeconds * 1_000.0
        frameIndex = AnimationMath.frameIndexAtElapsed(
            elapsedMs = activeElapsedMs,
            frameIntervalMs = animation.frameIntervalMs,
            frameCount = animation.frames.size,
        )
        distanceDp += AnimationConfig.INDETERMINATE_SPEED_DP_PER_SECOND * elapsedSeconds

        progressBars.forEach { progressBar ->
            if (progressBar.isShowing) {
                progressBar.repaint()
            }
        }
        updateTimerState()
    }

    private fun updateTimerState() {
        val hasVisibleProgressBar = progressBars.any(JProgressBar::isShowing)
        if (hasVisibleProgressBar && !timer.isRunning) {
            lastTickNanos = System.nanoTime()
            timer.start()
        } else if (!hasVisibleProgressBar && timer.isRunning) {
            timer.stop()
            lastTickNanos = 0L
        }
    }
}
