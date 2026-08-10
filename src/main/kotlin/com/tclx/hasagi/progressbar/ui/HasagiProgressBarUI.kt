package com.tclx.hasagi.progressbar.ui

import com.intellij.util.ui.JBUI
import com.tclx.hasagi.progressbar.animation.AnimationConfig
import com.tclx.hasagi.progressbar.animation.AnimationMath
import com.tclx.hasagi.progressbar.animation.SharedAnimationClock
import com.tclx.hasagi.progressbar.animation.YasuoWheelchairAnimation
import java.awt.Component.BaselineResizeBehavior
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.event.HierarchyListener
import javax.accessibility.Accessible
import javax.swing.JComponent
import javax.swing.JProgressBar
import javax.swing.SwingConstants
import javax.swing.plaf.ComponentUI
import javax.swing.plaf.ProgressBarUI
import javax.swing.plaf.basic.BasicProgressBarUI
import kotlin.math.min
import kotlin.math.roundToInt

@Suppress("ACCIDENTAL_OVERRIDE")
internal class HasagiProgressBarUI private constructor(
    private val delegate: ProgressBarUI,
) : ProgressBarUI() {
    private val animation = YasuoWheelchairAnimation
    private var progressBar: JProgressBar? = null
    private val hierarchyListener = HierarchyListener(SharedAnimationClock::hierarchyChanged)

    override fun installUI(component: JComponent) {
        delegate.installUI(component)
        val bar = component as? JProgressBar ?: return
        progressBar = bar
        bar.addHierarchyListener(hierarchyListener)
        SharedAnimationClock.register(bar)
    }

    override fun uninstallUI(component: JComponent) {
        val bar = progressBar
        if (bar != null) {
            bar.removeHierarchyListener(hierarchyListener)
            SharedAnimationClock.unregister(bar)
        }
        progressBar = null
        delegate.uninstallUI(component)
    }

    override fun update(graphics: Graphics, component: JComponent) {
        val bar = component as? JProgressBar
        if (bar == null || !canDecorate(bar)) {
            delegate.update(graphics, component)
            return
        }

        AdaptiveGradientTrackPainter.clearOpaqueComponent(graphics, bar)
        paintDecoration(graphics, bar)
    }

    override fun paint(graphics: Graphics, component: JComponent) {
        val bar = component as? JProgressBar
        if (bar == null || !canDecorate(bar)) {
            delegate.paint(graphics, component)
            return
        }

        paintDecoration(graphics, bar)
    }

    override fun getPreferredSize(component: JComponent): Dimension? {
        val nativeSize = delegate.getPreferredSize(component) ?: return null
        val bar = component as? JProgressBar ?: return nativeSize
        if (!canDecorate(bar)) return nativeSize

        return Dimension(
            nativeSize.width,
            maxOf(nativeSize.height, JBUI.scale(AnimationConfig.MIN_PREFERRED_BAR_HEIGHT)),
        )
    }

    override fun getMinimumSize(component: JComponent): Dimension? = delegate.getMinimumSize(component)

    override fun getMaximumSize(component: JComponent): Dimension? = delegate.getMaximumSize(component)

    override fun contains(component: JComponent, x: Int, y: Int): Boolean = delegate.contains(component, x, y)

    override fun getBaseline(component: JComponent, width: Int, height: Int): Int =
        delegate.getBaseline(component, width, height)

    override fun getBaselineResizeBehavior(component: JComponent): BaselineResizeBehavior =
        delegate.getBaselineResizeBehavior(component)

    override fun getAccessibleChildrenCount(component: JComponent): Int =
        delegate.getAccessibleChildrenCount(component)

    override fun getAccessibleChild(component: JComponent, index: Int): Accessible? =
        delegate.getAccessibleChild(component, index)

    private fun paintDecoration(graphics: Graphics, component: JComponent) {
        val bar = component as? JProgressBar ?: return
        AdaptiveGradientTrackPainter.paint(graphics, bar)
        paintSprite(graphics, bar)
    }

    private fun canDecorate(bar: JProgressBar): Boolean {
        return animation.frames.isNotEmpty() &&
            !bar.isStringPainted &&
            bar.orientation == SwingConstants.HORIZONTAL &&
            bar.componentOrientation.isLeftToRight
    }

    private fun paintSprite(graphics: Graphics, component: JComponent) {
        val bar = component as? JProgressBar ?: return
        val frames = animation.frames
        if (frames.isEmpty() || graphics !is Graphics2D || bar.isStringPainted) return
        if (bar.orientation != SwingConstants.HORIZONTAL || !bar.componentOrientation.isLeftToRight) return

        val insets = bar.insets
        val trackWidth = bar.width - insets.left - insets.right
        if (trackWidth <= 0 || bar.height <= 0) return

        val frame = frames[SharedAnimationClock.currentFrameIndex % frames.size]
        var spriteHeight = min(JBUI.scale(AnimationConfig.MAX_SPRITE_HEIGHT), bar.height)
        var spriteWidth = (frame.width.toDouble() / frame.height.toDouble() * spriteHeight).roundToInt()
            .coerceAtLeast(1)
        if (spriteWidth > trackWidth) {
            val scale = trackWidth.toDouble() / spriteWidth.toDouble()
            spriteWidth = trackWidth
            spriteHeight = (spriteHeight * scale).roundToInt().coerceAtLeast(1)
        }

        val relativeX = if (bar.isIndeterminate) {
            val userScale = JBUI.scale(1_000) / 1_000.0
            val distancePx = SharedAnimationClock.indeterminateDistanceDp * userScale
            AnimationMath.indeterminateX(trackWidth, spriteWidth, distancePx)
        } else {
            AnimationMath.determinateX(
                barWidth = trackWidth,
                spriteWidth = spriteWidth,
                value = bar.value,
                minimum = bar.minimum,
                maximum = bar.maximum,
            )
        }
        val x = insets.left + relativeX
        val y = (bar.height - spriteHeight) / 2

        val spriteGraphics = graphics.create() as Graphics2D
        try {
            spriteGraphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR,
            )
            spriteGraphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED)
            spriteGraphics.drawImage(frame, x, y, spriteWidth, spriteHeight, null)
        } finally {
            spriteGraphics.dispose()
        }
    }

    companion object {
        @JvmStatic
        fun createUI(component: JComponent): ComponentUI {
            val progressBar = component as? JProgressBar ?: return BasicProgressBarUI()
            return HasagiProgressBarUI(ProgressBarUiInstaller.createNativeUi(progressBar))
        }
    }
}
