package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrix

/** Cream behind the map background. Landmarks are not drawn with this alpha. */
val WorldMapCanvasCream = Color(0xFFFFF8EB)

const val WORLD_MAP_BACKGROUND_ALPHA = 0.70f
const val WORLD_MAP_HALO_STRENGTH = 0.93f
const val WORLD_MAP_HALO_SIZE = 0.40f
const val WORLD_MAP_BACKGROUND_SATURATION = 1.0f
const val WORLD_MAP_LANDMARK_ALPHA = 1.0f
const val WORLD_MAP_CHARACTER_ALPHA = 1.0f

data class WorldMapAppearance(
    val backgroundAlpha: Float = WORLD_MAP_BACKGROUND_ALPHA,
    val haloStrength: Float = WORLD_MAP_HALO_STRENGTH,
    val haloSize: Float = WORLD_MAP_HALO_SIZE,
    val backgroundSaturation: Float = WORLD_MAP_BACKGROUND_SATURATION,
    val groundShadow: Boolean = true
)

val DefaultWorldMapAppearance = WorldMapAppearance()

fun creamSilhouetteMatrix(): ColorMatrix = ColorMatrix(
    floatArrayOf(
        0f, 0f, 0f, 0f, 255f,
        0f, 0f, 0f, 0f, 248f,
        0f, 0f, 0f, 0f, 235f,
        0f, 0f, 0f, 1f, 0f
    )
)
