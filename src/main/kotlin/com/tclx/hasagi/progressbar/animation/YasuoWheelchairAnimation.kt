package com.tclx.hasagi.progressbar.animation

import com.intellij.openapi.diagnostic.Logger
import java.awt.Color
import java.awt.image.BufferedImage
import javax.imageio.ImageIO

internal object YasuoWheelchairAnimation : ProgressAnimation {
    private const val OUTLINE_RADIUS_PX = 2
    private const val OUTLINE_ALPHA_THRESHOLD = 48
    private val outlineColor = Color(0xF2FAFF)
    private val logger = Logger.getInstance(YasuoWheelchairAnimation::class.java)
    private val resourcePaths = listOf(
        "/images/yasuo/frame_01@2x.png",
        "/images/yasuo/frame_02@2x.png",
        "/images/yasuo/frame_03@2x.png",
    )

    override val frameIntervalMs: Int = AnimationConfig.FRAME_INTERVAL_MS

    override val frames: List<BufferedImage> = resourcePaths
        .map(::loadFrame)
        .takeIf { loadedFrames -> loadedFrames.all { it != null } }
        ?.filterNotNull()
        ?.map { frame ->
            SpriteOutline.add(
                source = frame,
                color = outlineColor,
                radius = OUTLINE_RADIUS_PX,
                alphaThreshold = OUTLINE_ALPHA_THRESHOLD,
            )
        }
        .orEmpty()

    private fun loadFrame(resourcePath: String): BufferedImage? {
        return try {
            YasuoWheelchairAnimation::class.java.getResourceAsStream(resourcePath)?.use(ImageIO::read)
                ?: error("Missing image resource: $resourcePath")
        } catch (exception: Exception) {
            logger.warn("Unable to load Hasagi progress animation frame $resourcePath", exception)
            null
        }
    }
}
