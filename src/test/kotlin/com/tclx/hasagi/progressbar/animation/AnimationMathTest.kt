package com.tclx.hasagi.progressbar.animation

import kotlin.test.Test
import kotlin.test.assertEquals

class AnimationMathTest {
    @Test
    fun `determinate position stays inside the drawable width`() {
        assertEquals(0, AnimationMath.determinateX(100, 20, 0, 0, 100))
        assertEquals(20, AnimationMath.determinateX(100, 20, 25, 0, 100))
        assertEquals(40, AnimationMath.determinateX(100, 20, 50, 0, 100))
        assertEquals(60, AnimationMath.determinateX(100, 20, 75, 0, 100))
        assertEquals(80, AnimationMath.determinateX(100, 20, 100, 0, 100))
    }

    @Test
    fun `determinate position honors a non-zero model minimum`() {
        assertEquals(40, AnimationMath.determinateX(100, 20, 15, 10, 20))
    }

    @Test
    fun `determinate position handles the full integer model range without overflow`() {
        assertEquals(
            40,
            AnimationMath.determinateX(100, 20, 0, Int.MIN_VALUE, Int.MAX_VALUE),
        )
    }

    @Test
    fun `determinate position clamps values outside the model range`() {
        assertEquals(0, AnimationMath.determinateX(100, 20, -1, 0, 100))
        assertEquals(80, AnimationMath.determinateX(100, 20, 101, 0, 100))
    }

    @Test
    fun `bar narrower than sprite uses a stable zero position`() {
        assertEquals(0, AnimationMath.determinateX(12, 20, 50, 0, 100))
        assertEquals(0, AnimationMath.indeterminateX(12, 20, 100.0))
    }

    @Test
    fun `animation frames loop`() {
        assertEquals(1, AnimationMath.nextFrameIndex(0, 3))
        assertEquals(2, AnimationMath.nextFrameIndex(1, 3))
        assertEquals(0, AnimationMath.nextFrameIndex(2, 3))
    }

    @Test
    fun `three frames complete about two loops per second`() {
        val interval = AnimationConfig.FRAME_INTERVAL_MS
        assertEquals(0, AnimationMath.frameIndexAtElapsed(0.0, interval, 3))
        assertEquals(0, AnimationMath.frameIndexAtElapsed((interval - 1).toDouble(), interval, 3))
        assertEquals(1, AnimationMath.frameIndexAtElapsed(interval.toDouble(), interval, 3))
        assertEquals(2, AnimationMath.frameIndexAtElapsed((interval * 2).toDouble(), interval, 3))
        assertEquals(0, AnimationMath.frameIndexAtElapsed((interval * 3).toDouble(), interval, 3))
        assertEquals(0, AnimationMath.frameIndexAtElapsed((interval * 6).toDouble(), interval, 3))
    }

    @Test
    fun `animation timings match the selected motion profile`() {
        assertEquals(50, AnimationConfig.CLOCK_INTERVAL_MS)
        assertEquals(167, AnimationConfig.FRAME_INTERVAL_MS)
        assertEquals(20, AnimationConfig.MIN_PREFERRED_BAR_HEIGHT)
        assertEquals(16.0, AnimationConfig.INDETERMINATE_SPEED_DP_PER_SECOND)
    }

    @Test
    fun `indeterminate position wraps from right to left`() {
        assertEquals(80, AnimationMath.indeterminateX(100, 20, 80.0))
        assertEquals(0, AnimationMath.indeterminateX(100, 20, 81.0))
        assertEquals(1, AnimationMath.indeterminateX(100, 20, 82.0))
    }
}
