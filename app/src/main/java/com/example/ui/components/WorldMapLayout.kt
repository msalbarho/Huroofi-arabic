package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.runtime.key
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.absoluteOffset
import com.example.data.model.CharacterCompanion
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.TextDark
import kotlin.math.roundToInt

data class WorldMapNode(
    val kind: WorldLandmarkKind,
    val title: String,
    val subtitle: String,
    val testTag: String,
    val destinationKey: String,
    val masteryLabel: String? = null,
    val onClick: () -> Unit
)

@Composable
fun HuroofiAdventureWorldMap(
    nodes: List<WorldMapNode>,
    companion: CharacterCompanion,
    recommendedKey: String?,
    mode: WorldMapMode,
    mapViewportHeight: Dp,
) {
    WorldMapScene(
        mode, activeWorldMapPresentation(mode), companion, mapViewportHeight,
        nodes = nodes, recommendedKey = recommendedKey
    )
}

@Composable
private fun WorldMapScene(
    mode: WorldMapMode,
    presentation: WorldMapPresentation,
    companion: CharacterCompanion,
    mapViewportHeight: Dp,
    nodes: List<WorldMapNode>,
    recommendedKey: String?
) {
    val context = LocalContext.current
    val artwork = remember(context.resources, mode.device) {
        BitmapFactory.decodeResource(context.resources, mode.device.artwork).asImageBitmap()
    }
    val imageAspect = artwork.width.toFloat() / artwork.height
    val landscape = mode.landscape
    val appearance = presentation.appearance
    val backgroundFilter = remember(appearance.backgroundSaturation) {
        ColorFilter.colorMatrix(
            ColorMatrix().apply { setToSaturation(appearance.backgroundSaturation) }
        )
    }
    val haloFilter = remember {
        ColorFilter.colorMatrix(creamSilhouetteMatrix())
    }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(WorldMapCanvasCream)
    ) {
        val density = LocalDensity.current
        val paneWidth = with(density) { maxWidth.toPx() }
        val paneHeight = with(density) { mapViewportHeight.toPx() }
        val covered = if (landscape) {
            WorldMapGeometry.landscapeScene(mode.device, imageAspect, paneWidth, paneHeight, density.density)
        } else {
            WorldMapGeometry.coveredScene(imageAspect, paneWidth, paneHeight)
        }
        val canvasHeight = with(density) { covered.contentHeight.toDp() }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(Modifier.fillMaxWidth().height(canvasHeight).clipToBounds()) {
                Canvas(Modifier.matchParentSize().zIndex(-Float.MAX_VALUE).background(WorldMapCanvasCream)) {
                    val scale = covered.imageWidth / artwork.width
                    withTransform({
                        translate(left = -covered.cropLeft)
                        scale(scale, scale, pivot = Offset.Zero)
                    }) {
                        drawImage(artwork, alpha = appearance.backgroundAlpha, colorFilter = backgroundFilter)
                    }
                }
                presentation.layout.placements.forEach { placement ->
                    key(placement.worldId) {
                        val isCompanion = placement.worldId == WorldMapIds.COMPANION
                        val kind = worldMapKind(placement.worldId)
                        val node = nodes.firstOrNull { it.kind == kind }
                        val figure = if (isCompanion) characterPoseDrawable(companion, CharacterPose.WELCOME)
                            else kind?.let(::worldLandmarkArt)
                        if (figure != null && (isCompanion || node != null)) {
                            val box = WorldMapGeometry.place(placement, covered)
                            val recommended = node != null && node.destinationKey == recommendedKey
                            MapFigure(
                                artwork = figure,
                                description = node?.let { "${it.title}. ${it.subtitle}" } ?: companion.arabicName,
                                box = box,
                                zIndex = placement.zIndex,
                                recommended = recommended && !landscape,
                                onClick = node?.onClick,
                                testTag = node?.testTag ?: "world_map_companion",
                                appearance = appearance,
                                halo = !isCompanion,
                                haloFilter = haloFilter
                            )
                            if (landscape && recommended) {
                                LandscapeNextStepLabel(box, Modifier.matchParentSize().zIndex(Float.MAX_VALUE))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapFigure(
    artwork: Int,
    description: String,
    box: WorldMapGeometry.PlacedBox,
    zIndex: Float,
    recommended: Boolean = false,
    onClick: (() -> Unit)?,
    testTag: String,
    appearance: WorldMapAppearance,
    halo: Boolean,
    haloFilter: ColorFilter
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val image = remember(artwork) {
        BitmapFactory.decodeResource(context.resources, artwork)?.asImageBitmap()
    }
    val left = with(density) { box.left.toDp() }
    val top = with(density) { box.top.toDp() }
    val width = with(density) { box.width.toDp() }
    val height = with(density) { box.height.toDp() }
    Box(
        modifier = Modifier
            .zIndex(zIndex)
            .absoluteOffset(x = left, y = top)
            .width(width)
            .height(height)
            .drawBehind {
                val bitmap = image ?: return@drawBehind
                val fitted = WorldMapGeometry.fittedContentRect(
                    bitmap.width, bitmap.height, size.width, size.height
                )
                if (appearance.groundShadow) {
                    drawOval(
                        color = Color(0xFFC4B39A).copy(alpha = 0.18f),
                        topLeft = Offset(
                            fitted.left + fitted.width * 0.18f,
                            fitted.bottom - fitted.height * 0.045f
                        ),
                        size = Size(fitted.width * 0.64f, fitted.height * 0.07f)
                    )
                }
                if (halo && appearance.haloStrength > 0f && appearance.haloSize > 0f) {
                    val spreads = floatArrayOf(0.42f, 0.72f, 1f)
                    val alphas = floatArrayOf(0.62f, 0.30f, 0.12f)
                    val centerX = fitted.left + fitted.width / 2f
                    val centerY = fitted.top + fitted.height / 2f
                    spreads.forEachIndexed { index, spread ->
                        val scale = 1f + appearance.haloSize * spread
                        val haloWidth = fitted.width * scale
                        val haloHeight = fitted.height * scale
                        drawImage(
                            image = bitmap,
                            dstOffset = IntOffset(
                                (centerX - haloWidth / 2f).roundToInt(),
                                (centerY - haloHeight / 2f).roundToInt()
                            ),
                            dstSize = IntSize(
                                haloWidth.roundToInt().coerceAtLeast(1),
                                haloHeight.roundToInt().coerceAtLeast(1)
                            ),
                            alpha = (appearance.haloStrength * alphas[index]).coerceIn(0f, 1f),
                            colorFilter = haloFilter
                        )
                    }
                }
                drawImage(
                    image = bitmap,
                    dstOffset = IntOffset(fitted.left.roundToInt(), fitted.top.roundToInt()),
                    dstSize = IntSize(
                        fitted.width.roundToInt().coerceAtLeast(1),
                        fitted.height.roundToInt().coerceAtLeast(1)
                    ),
                    alpha = if (halo) WORLD_MAP_LANDMARK_ALPHA else WORLD_MAP_CHARACTER_ALPHA
                )
            }
            .semantics { contentDescription = description }
            .testTag(testTag)
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
    ) {
        if (recommended) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                val labelLift = 22.dp
                val roomAbove = box.top >= with(density) { labelLift.toPx() }
                Text(
                    text = "خُطْوَتُكَ التَّالِيَةُ",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    modifier = Modifier
                        .offset(y = if (roomAbove) -labelLift else 4.dp)
                        .background(GoldBevelMid, RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun LandscapeNextStepLabel(box: WorldMapGeometry.PlacedBox, modifier: Modifier) {
    val direction = LayoutDirection.Rtl
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Layout(
            modifier = modifier,
            content = {
                Text(
                    text = "خُطْوَتُكَ التَّالِيَةُ",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    modifier = Modifier.background(GoldBevelMid, RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val height = constraints.maxHeight
            val label = measurables.single().measure(Constraints(maxWidth = width, maxHeight = height))
            val x = (box.anchorX.roundToInt() - label.width / 2).coerceIn(0, width - label.width)
            val y = (box.top.roundToInt() - label.height).coerceIn(0, height - label.height)
            layout(width, height) { label.place(x, y) }
        }
    }
}

fun worldMapKind(worldId: String): WorldLandmarkKind? = when (worldId) {
    WorldMapIds.LETTERS -> WorldLandmarkKind.LETTERS_ISLAND
    WorldMapIds.PRONUNCIATION -> WorldLandmarkKind.PRONUNCIATION_STUDIO
    WorldMapIds.PHONETIC -> WorldLandmarkKind.PHONETIC_BELL
    WorldMapIds.TRACING -> WorldLandmarkKind.TRACING_CITY
    WorldMapIds.HARAKAT -> WorldLandmarkKind.HARAKAT_BRIDGE
    WorldMapIds.WORDS -> WorldLandmarkKind.WORDS_FOREST
    WorldMapIds.READING -> WorldLandmarkKind.READING_CASTLE
    WorldMapIds.STORIES -> WorldLandmarkKind.STORIES_CASTLE
    WorldMapIds.GAMES -> WorldLandmarkKind.GAMES_PARK
    WorldMapIds.ACHIEVEMENTS -> WorldLandmarkKind.ACHIEVEMENTS_PALACE
    else -> null
}
