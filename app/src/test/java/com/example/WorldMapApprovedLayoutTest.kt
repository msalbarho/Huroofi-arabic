package com.example

import com.example.ui.components.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WorldMapApprovedLayoutTest {
    @Test
    fun selectsArtworkUsingSmallestWindowSide() {
        assertEquals(WorldMapDevice.PHONE, selectWorldMapDevice(360f, 800f))
        assertEquals(WorldMapDevice.PHONE, selectWorldMapDevice(800f, 360f))
        assertEquals(WorldMapDevice.PHONE, selectWorldMapDevice(599f, 1024f))
        assertEquals(WorldMapDevice.TABLET, selectWorldMapDevice(600f, 1024f))
        assertEquals(WorldMapDevice.TABLET, selectWorldMapDevice(1024f, 768f))
        assertEquals(R.drawable.world_map_background_phone, WorldMapDevice.PHONE.artwork)
        assertEquals(R.drawable.world_map_background_tablet, WorldMapDevice.TABLET.artwork)
    }

    @Test
    fun allLayoutsContainTenUniqueLandmarksAndOneCompanion() {
        WorldMapMode.entries.forEach { mode ->
            val layout = approvedWorldMapLayout(mode)
            assertEquals(WorldMapIds.landmarkIds, layout.landmarks.map { it.worldId })
            assertTrue(layout.landmarks.all { worldMapKind(it.worldId) != null })
            assertEquals(WorldMapIds.COMPANION, layout.companion.worldId)
            assertEquals(11, layout.placements.map { it.zIndex }.distinct().size)
        }
    }

    @Test
    fun fourModesHaveIndependentApprovedLayouts() {
        assertEquals(WorldMapMode.PHONE_PORTRAIT, selectWorldMapMode(360f, 800f))
        assertEquals(WorldMapMode.PHONE_LANDSCAPE, selectWorldMapMode(800f, 360f))
        assertEquals(WorldMapMode.TABLET_PORTRAIT, selectWorldMapMode(768f, 1024f))
        assertEquals(WorldMapMode.TABLET_LANDSCAPE, selectWorldMapMode(1024f, 768f))
        assertEquals(WorldMapMode.TABLET_LANDSCAPE, selectWorldMapMode(900f, 600f))
        assertEquals(WorldMapMode.PHONE_LANDSCAPE, selectWorldMapMode(900f, 599f))
        assertEquals(4, WorldMapMode.entries.map(::approvedWorldMapLayout).distinct().size)
        val portrait = approvedWorldMapLayout(WorldMapMode.PHONE_PORTRAIT)
        val landscape = approvedWorldMapLayout(WorldMapMode.PHONE_LANDSCAPE)
        assertEquals(0.2810894846916199f, portrait.landmarks.single { it.worldId == WorldMapIds.HARAKAT }.normalizedSize, 0f)
        assertEquals(0.41140076518058777f, landscape.companion.normalizedSize, 0f)
        assertEquals(8f, landscape.companion.zIndex, 0f)
    }
}
