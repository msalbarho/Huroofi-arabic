package com.example

import android.graphics.BitmapFactory
import com.example.ui.components.*
import org.robolectric.RuntimeEnvironment
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WorldMapGeometryTest {
    @Test
    fun coverFillsTheSlotWithoutDistortionAndWithoutVerticalCrop() {
        for (device in WorldMapDevice.entries) {
            for ((width, height) in listOf(320f to 700f, 360f to 588f, 768f to 812f, 1024f to 540f)) {
                val scene = WorldMapGeometry.coveredScene(aspect(device), width, height)
                assertTrue(scene.imageWidth >= width)
                assertTrue(scene.contentHeight >= height)
                assertEquals(aspect(device), scene.imageWidth / scene.contentHeight, .0001f)
                assertEquals(scene.imageWidth, width + 2f * scene.cropLeft, .001f)
                assertEquals(scene.contentHeight - height, scene.scrollRange, 0f)
            }
        }
    }

    @Test
    fun phoneUsesTheNewImageHeightAndScrollsOnlyWhenItsSlotIsTooShort() {
        val aspect = aspect(WorldMapDevice.PHONE)
        val full = WorldMapGeometry.coveredScene(aspect, 360f, 592f)
        assertEquals(592f, full.contentHeight, .001f)
        assertEquals(0f, full.scrollRange, 0f)
        val compact = WorldMapGeometry.coveredScene(aspect, 360f, 550f)
        assertEquals(360f, compact.imageWidth, .001f)
        assertEquals(360f / aspect, compact.contentHeight, .001f)
        assertTrue(compact.scrollRange > 0f)
    }

    @Test
    fun previewScaleLeavesNormalizedPositionsAndSizesUnchanged() {
        for (device in WorldMapDevice.entries) {
            val scene = WorldMapGeometry.coveredScene(aspect(device), device.referenceWidthDp.toFloat(), 630f)
            val preview = WorldMapGeometry.coveredScene(aspect(device), device.referenceWidthDp * .5f, 315f)
            approvedWorldMapLayout(selectWorldMapMode(device.referenceWidthDp.toFloat(), device.referenceHeightDp.toFloat())).placements.forEach { item ->
                val actual = WorldMapGeometry.place(item, scene)
                val scaled = WorldMapGeometry.place(item, preview)
                assertEquals(actual.left, scaled.left * 2f, .001f)
                assertEquals(actual.top, scaled.top * 2f, .001f)
                assertEquals(actual.width, scaled.width * 2f, .001f)
                assertEquals(actual.height, scaled.height * 2f, .001f)
            }
        }
    }

    @Test
    fun landscapeFillsTheMapPaneButCapsFigureSize() {
        for ((width, height) in listOf(800f to 360f, 915f to 412f, 1024f to 768f, 1280f to 800f)) {
            val device = selectWorldMapDevice(width, height)
            assertEquals(device, selectWorldMapDevice(height, width))
            val panel = WorldMapGeometry.landscapePanelWidth(width - 16f)
            val pane = width - 24f - panel
            val availableHeight = height - 40f
            val scene = WorldMapGeometry.landscapeScene(device, aspect(device), pane, availableHeight, pixelsPerDp = 1f)
            assertTrue(panel in 148f..260f)
            assertEquals(pane, scene.imageWidth, 0f)
            assertEquals(pane / aspect(device), scene.contentHeight, .001f)
            assertTrue(scene.scrollRange > 0f)
            val figureReference = if (device == WorldMapDevice.PHONE) 360f else 540f
            assertTrue(scene.figureWidthBasis <= figureReference)
            assertEquals(0f, scene.cropLeft, .001f)
            approvedWorldMapLayout(selectWorldMapMode(width, height)).placements.forEach { item ->
                val box = WorldMapGeometry.place(item, scene)
                assertTrue(box.left >= 0f && box.right <= pane + .001f)
                assertTrue(box.top >= 0f && box.bottom <= scene.contentHeight + .001f)
                assertEquals(item.normalizedSize * minOf(pane, figureReference), box.width, .001f)
                assertEquals(
                    (item.normalizedX * pane).coerceIn(box.width / 2f, pane - box.width / 2f),
                    box.anchorX, .001f
                )
                assertEquals(
                    (item.normalizedY * scene.contentHeight).coerceIn(box.height, scene.contentHeight),
                    box.bottom, .001f
                )
            }
        }
    }

    @Test
    fun layoutUsesPhysicalCoordinatesAndKeepsFiguresInsideCrop() {
        val scene = WorldMapGeometry.coveredScene(aspect(WorldMapDevice.PHONE), 320f, 760f)
        assertTrue(scene.cropLeft > 0f)
        val left = WorldMapLandmarkPlacement("letters", .1f, 0f, .3f, 1f)
        val right = left.copy(normalizedX = .9f, normalizedY = 1f)
        val leftBox = WorldMapGeometry.place(left, scene)
        val rightBox = WorldMapGeometry.place(right, scene)
        assertEquals(0f, leftBox.left, .001f)
        assertEquals(0f, leftBox.top, .001f)
        assertEquals(scene.viewportWidth, rightBox.right, .001f)
        assertEquals(scene.contentHeight, rightBox.bottom, .001f)
    }
    private fun aspect(device: WorldMapDevice): Float {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(RuntimeEnvironment.getApplication().resources, device.artwork, options)
        check(options.outWidth > 0 && options.outHeight > 0)
        return options.outWidth.toFloat() / options.outHeight
    }
}
