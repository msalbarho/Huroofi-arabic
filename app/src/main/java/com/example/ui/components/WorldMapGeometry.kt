package com.example.ui.components

import com.example.R
import kotlin.math.min

enum class WorldMapDevice(
    val artwork: Int,
    val referenceWidthDp: Int,
    val referenceHeightDp: Int
) {
    PHONE(R.drawable.world_map_background_phone, 360, 800),
    TABLET(R.drawable.world_map_background_tablet, 768, 1024)
}

fun selectWorldMapDevice(windowWidthDp: Float, windowHeightDp: Float): WorldMapDevice =
    if (min(windowWidthDp, windowHeightDp) >= 600f) WorldMapDevice.TABLET else WorldMapDevice.PHONE

enum class WorldMapMode(val device: WorldMapDevice, val landscape: Boolean) {
    PHONE_PORTRAIT(WorldMapDevice.PHONE, false),
    PHONE_LANDSCAPE(WorldMapDevice.PHONE, true),
    TABLET_PORTRAIT(WorldMapDevice.TABLET, false),
    TABLET_LANDSCAPE(WorldMapDevice.TABLET, true)
}

fun selectWorldMapMode(windowWidthDp: Float, windowHeightDp: Float): WorldMapMode {
    val device = selectWorldMapDevice(windowWidthDp, windowHeightDp)
    return WorldMapMode.entries.first { it.device == device && it.landscape == (windowWidthDp > windowHeightDp) }
}

object WorldMapGeometry {
    const val landmarkBoxAspect = 0.86f
    const val companionBoxAspect = 1.35f

    data class CoveredScene(
        val viewportWidth: Float,
        val viewportHeight: Float,
        val imageWidth: Float,
        val contentHeight: Float,
        val figureWidthBasis: Float = imageWidth
    ) {
        val cropLeft: Float get() = (imageWidth - viewportWidth) / 2f
        val scrollRange: Float get() = (contentHeight - viewportHeight).coerceAtLeast(0f)
    }

    data class PlacedBox(val left: Float, val top: Float, val width: Float, val height: Float) {
        val right: Float get() = left + width
        val bottom: Float get() = top + height
        val anchorX: Float get() = left + width / 2f
    }

    fun landscapePanelWidth(windowWidth: Float): Float =
        (windowWidth * .23f).coerceIn(148f, 260f).coerceAtMost(windowWidth * .40f)

    fun landscapeScene(
        device: WorldMapDevice,
        imageAspect: Float,
        paneWidth: Float,
        paneHeight: Float,
        pixelsPerDp: Float
    ): CoveredScene {
        val scene = coveredScene(imageAspect, paneWidth, paneHeight)
        // Keep figures readable without letting them grow with a wide window.
        val figureReferenceDp = if (device == WorldMapDevice.PHONE) 360f else 540f
        return scene.copy(figureWidthBasis = min(scene.viewportWidth, figureReferenceDp * pixelsPerDp))
    }

    // Cover with horizontal center crop only. Keep tall paintings scrollable.
    fun coveredScene(imageAspect: Float, viewportWidth: Float, viewportHeight: Float): CoveredScene {
        val width = viewportWidth.coerceAtLeast(1f)
        val height = viewportHeight.coerceAtLeast(1f)
        val contentHeight = maxOf(height, width / imageAspect)
        val imageWidth = maxOf(width, contentHeight * imageAspect)
        return CoveredScene(width, height, imageWidth, contentHeight)
    }

    fun place(placement: WorldMapLandmarkPlacement, covered: CoveredScene): PlacedBox {
        val aspect = if (placement.worldId == WorldMapIds.COMPANION) companionBoxAspect else landmarkBoxAspect
        val width = (placement.normalizedSize * covered.figureWidthBasis)
            .coerceAtMost(min(covered.viewportWidth, covered.contentHeight / aspect))
        val height = width * aspect
        val left = (placement.normalizedX * covered.imageWidth - covered.cropLeft - width / 2f)
            .coerceIn(0f, (covered.viewportWidth - width).coerceAtLeast(0f))
        val top = (placement.normalizedY * covered.contentHeight - height)
            .coerceIn(0f, (covered.contentHeight - height).coerceAtLeast(0f))
        return PlacedBox(left, top, width, height)
    }

    /** ContentScale.Fit rect. The destination keeps the image aspect. */
    fun fittedContentRect(
        imageWidth: Int,
        imageHeight: Int,
        boxWidth: Float,
        boxHeight: Float
    ): PlacedBox {
        val srcW = imageWidth.coerceAtLeast(1).toFloat()
        val srcH = imageHeight.coerceAtLeast(1).toFloat()
        val boxW = boxWidth.coerceAtLeast(1f)
        val boxH = boxHeight.coerceAtLeast(1f)
        val scale = min(boxW / srcW, boxH / srcH)
        val width = srcW * scale
        val height = srcH * scale
        val left = (boxW - width) / 2f
        val top = (boxH - height) / 2f
        return PlacedBox(left, top, width, height)
    }

}

data class WorldMapLandmarkPlacement(
    val worldId: String,
    val normalizedX: Float,
    val normalizedY: Float,
    val normalizedSize: Float,
    val zIndex: Float
)

data class WorldMapLayoutSnapshot(
    val landmarks: List<WorldMapLandmarkPlacement>,
    val companion: WorldMapLandmarkPlacement
) {
    val placements: List<WorldMapLandmarkPlacement> get() = landmarks + companion

    fun item(worldId: String): WorldMapLandmarkPlacement? =
        if (worldId == companion.worldId) companion else landmarks.firstOrNull { it.worldId == worldId }
}

data class WorldMapPresentation(
    val layout: WorldMapLayoutSnapshot,
    val appearance: WorldMapAppearance = DefaultWorldMapAppearance
)

object WorldMapIds {
    const val LETTERS = "letters"
    const val PRONUNCIATION = "pronunciation"
    const val PHONETIC = "phonetic"
    const val TRACING = "tracing"
    const val HARAKAT = "harakat"
    const val WORDS = "words"
    const val READING = "reading"
    const val STORIES = "stories"
    const val GAMES = "games"
    const val ACHIEVEMENTS = "achievements"
    const val COMPANION = "companion"

    val landmarkIds = listOf(
        LETTERS, PRONUNCIATION, PHONETIC, TRACING, HARAKAT,
        WORDS, READING, STORIES, GAMES, ACHIEVEMENTS
    )
}

