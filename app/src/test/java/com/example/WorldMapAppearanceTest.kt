package com.example

import com.example.ui.components.*
import org.junit.Assert.*
import org.junit.Test

class WorldMapAppearanceTest {
    @Test
    fun defaultsFadeTheBackgroundOnceAndKeepFiguresOpaque() {
        assertEquals(.70f, DefaultWorldMapAppearance.backgroundAlpha, 0f)
        assertEquals(.93f, DefaultWorldMapAppearance.haloStrength, 0f)
        assertEquals(.40f, DefaultWorldMapAppearance.haloSize, 0f)
        assertEquals(1f, DefaultWorldMapAppearance.backgroundSaturation, 0f)
        assertTrue(DefaultWorldMapAppearance.groundShadow)
        assertEquals(1f, WORLD_MAP_LANDMARK_ALPHA, 0f)
        assertEquals(1f, WORLD_MAP_CHARACTER_ALPHA, 0f)
        assertEquals(1f, WorldMapCanvasCream.red, 0f)
        assertEquals(248f / 255f, WorldMapCanvasCream.green, .001f)
        assertEquals(235f / 255f, WorldMapCanvasCream.blue, .001f)
    }

    @Test
    fun fittedArtKeepsItsAspectInsideTheBox() {
        val box = WorldMapGeometry.fittedContentRect(800, 1200, 200f, 160f)
        assertEquals(800f / 1200f, box.width / box.height, .001f)
        assertTrue(box.right <= 200.001f && box.bottom <= 160.001f)
        assertTrue(box.left >= -.001f && box.top >= -.001f)
    }
}
