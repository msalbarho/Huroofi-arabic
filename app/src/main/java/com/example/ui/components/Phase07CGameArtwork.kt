package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.example.game.CityGridSlot
import com.example.game.CityHouseColor
import com.example.game.CityItemCatalog
import com.example.game.CityWorldState
import com.example.game.CityZone
import com.example.game.CustomerOutfitStyle
import com.example.game.IceCreamContainerStyle
import com.example.game.IceCreamFlavor
import com.example.game.IceCreamMismatchPart
import com.example.game.IceCreamShopTheme
import com.example.game.IceCreamTopping
import com.example.game.PlacedCityItem
import com.example.game.RobotAccessoryStyle
import com.example.game.RobotArmStyle
import com.example.game.RobotBodyStyle
import com.example.game.RobotColorPalette
import com.example.game.RobotDanceMove
import com.example.game.RobotEyeStyle
import com.example.game.RobotHeadStyle
import com.example.game.RobotLegStyle
import com.example.game.SavedRobotSpec
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.WarmOrange
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// ---------------------------------------------------------------------------
// GAME 10: MY LITTLE CITY – 2.5D ISOMETRIC VECTOR ARTWORK
// ---------------------------------------------------------------------------

fun isometricSlotCenter(slot: CityGridSlot, w: Float, h: Float): Offset {
    // 3 rows (0..2) x 4 cols (0..3) projected in clean 2.5D isometric diamond layout
    val originX = w * 0.50f
    val originY = h * 0.28f
    val halfTileW = w * 0.112f
    val halfTileH = h * 0.082f
    val cx = originX + (slot.col - slot.row) * halfTileW + (halfTileW * 0.45f)
    val cy = originY + (slot.col + slot.row) * halfTileH
    return Offset(cx, cy)
}

fun findCitySlotAtOffset(offset: Offset, size: IntSize): CityGridSlot? {
    if (size.width <= 0 || size.height <= 0) return null
    val w = size.width.toFloat()
    val h = size.height.toFloat()
    val maxDist = (w.coerceAtMost(h) * 0.16f)
    var bestSlot: CityGridSlot? = null
    var bestDist = Float.MAX_VALUE
    for (slot in CityGridSlot.allSlots) {
        val c = isometricSlotCenter(slot, w, h)
        val dx = offset.x - c.x
        val dy = offset.y - c.y
        val dist = sqrt(dx * dx + dy * dy)
        if (dist < bestDist && dist <= maxDist) {
            bestDist = dist
            bestSlot = slot
        }
    }
    return bestSlot
}

@Composable
fun IsometricCityWorldCanvas(
    cityState: CityWorldState,
    selectedSlotId: String?,
    highlightedDropSlotId: String?,
    activeHouseColor: CityHouseColor,
    ambientPhase: Float,
    unlockedZoneIds: Set<String>,
    onSlotTapped: (CityGridSlot) -> Unit,
    onCanvasSizeChanged: (IntSize) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .onSizeChanged { onCanvasSizeChanged(it) }
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    findCitySlotAtOffset(pos, size)?.let(onSlotTapped)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Sky & sunny clouds
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFBAE6FD), Color(0xFFE0F2FE), Color(0xFFDCFCE7))
                ),
                topLeft = Offset.Zero,
                size = Size(w, h * 0.34f)
            )
            // Soft rolling emerald park ground
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF86EFAC), Color(0xFF4ADE80), Color(0xFF22C55E))
                ),
                topLeft = Offset(0f, h * 0.24f),
                size = Size(w, h * 0.76f)
            )

            // Sun + gentle drifting clouds
            drawCircle(
                color = GoldenYellow,
                radius = w * 0.055f,
                center = Offset(w * 0.87f, h * 0.11f)
            )
            val cloudDrift = ((ambientPhase * 0.18f) % 1f) * w * 0.24f
            drawCartoonCloud(Offset((w * 0.14f + cloudDrift) % (w * 0.9f), h * 0.11f), w * 0.09f)
            drawCartoonCloud(Offset((w * 0.52f + cloudDrift * 0.7f) % (w * 0.9f), h * 0.08f), w * 0.07f)

            // 2. Isometric tiles sorted painter's order (row + col ascending)
            val halfW = w * 0.110f
            val halfH = h * 0.080f
            val placedBySlot = cityState.placedItems.associateBy { it.slotId }

            val sortedSlots = CityGridSlot.allSlots.sortedBy { it.row + it.col }
            sortedSlots.forEach { slot ->
                val center = isometricSlotCenter(slot, w, h)
                val zoneUnlocked = slot.zone.id in unlockedZoneIds || slot.zone.id in cityState.unlockedZoneIds
                val placed = placedBySlot[slot.slotId]
                val isSelected = slot.slotId == selectedSlotId
                val isDropTarget = slot.slotId == highlightedDropSlotId

                // Isometric diamond base
                val diamond = Path().apply {
                    moveTo(center.x, center.y - halfH)
                    lineTo(center.x + halfW, center.y)
                    lineTo(center.x, center.y + halfH)
                    lineTo(center.x - halfW, center.y)
                    close()
                }
                val baseColor = when {
                    !zoneUnlocked -> Color(0xFFCBD5E1).copy(alpha = 0.85f)
                    isDropTarget -> ButtonGoldTop.copy(alpha = 0.85f)
                    else -> Color(slot.zone.groundHex).copy(alpha = 0.92f)
                }
                drawPath(diamond, baseColor)

                // Isometric depth rim
                val rimPath = Path().apply {
                    moveTo(center.x - halfW, center.y)
                    lineTo(center.x, center.y + halfH)
                    lineTo(center.x + halfW, center.y)
                    lineTo(center.x + halfW, center.y + halfH * 0.24f)
                    lineTo(center.x, center.y + halfH * 1.24f)
                    lineTo(center.x - halfW, center.y + halfH * 0.24f)
                    close()
                }
                drawPath(
                    rimPath,
                    if (zoneUnlocked) Color(slot.zone.accentHex).copy(alpha = 0.78f) else Color(0xFF94A3B8)
                )

                drawPath(
                    path = diamond,
                    color = when {
                        isSelected -> DeepPurple
                        isDropTarget -> CheerfulRed
                        zoneUnlocked -> CardWhite.copy(alpha = 0.85f)
                        else -> Color(0xFF64748B).copy(alpha = 0.55f)
                    },
                    style = Stroke(
                        width = if (isSelected || isDropTarget) 5f else 2.2f,
                        pathEffect = if (placed == null && zoneUnlocked) {
                            PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                        } else null
                    )
                )

                if (!zoneUnlocked) {
                    // Little padlock glyph on locked zone tile
                    drawRoundRect(
                        color = Color(0xFF475569),
                        topLeft = Offset(center.x - halfW * 0.16f, center.y - halfH * 0.10f),
                        size = Size(halfW * 0.32f, halfH * 0.36f),
                        cornerRadius = CornerRadius(4f)
                    )
                } else if (placed != null) {
                    drawIsometricCityItem(
                        center = center,
                        halfW = halfW,
                        halfH = halfH,
                        placedItem = placed,
                        fallbackColor = activeHouseColor,
                        ambientPhase = ambientPhase
                    )
                } else {
                    // Subtle plus dot inviting tap or drop
                    drawCircle(
                        color = CardWhite.copy(alpha = 0.75f),
                        radius = halfW * 0.13f,
                        center = center
                    )
                }
            }

            // 3. Ambient moving cartoon vehicle & joyful birds/butterflies
            val carT = (ambientPhase * 1.0f) % 1f
            val carX = w * (0.18f + carT * 0.64f)
            val carY = h * (0.64f - sin(carT * PI.toFloat()) * 0.05f)
            drawMiniCityCar(Offset(carX, carY), w * 0.048f)

            val butterflyX = w * (0.28f + 0.44f * ((ambientPhase + 0.35f) % 1f))
            val butterflyY = h * 0.24f + sin(ambientPhase * 4f * PI.toFloat()) * h * 0.025f
            drawButterfly(Offset(butterflyX, butterflyY), w * 0.022f, Color(0xFFF472B6))
        }
    }
}

private fun DrawScope.drawCartoonCloud(center: Offset, r: Float) {
    drawCircle(CardWhite.copy(alpha = 0.90f), radius = r * 0.46f, center = Offset(center.x - r * 0.35f, center.y))
    drawCircle(CardWhite.copy(alpha = 0.92f), radius = r * 0.56f, center = Offset(center.x, center.y - r * 0.15f))
    drawCircle(CardWhite.copy(alpha = 0.90f), radius = r * 0.42f, center = Offset(center.x + r * 0.38f, center.y))
}

private fun DrawScope.drawMiniCityCar(center: Offset, r: Float) {
    drawRoundRect(
        color = CheerfulRed,
        topLeft = Offset(center.x - r, center.y - r * 0.45f),
        size = Size(r * 2.0f, r * 0.85f),
        cornerRadius = CornerRadius(r * 0.32f)
    )
    drawRoundRect(
        color = SkyBlueLight,
        topLeft = Offset(center.x - r * 0.55f, center.y - r * 0.82f),
        size = Size(r * 1.10f, r * 0.45f),
        cornerRadius = CornerRadius(r * 0.20f)
    )
    drawCircle(Color(0xFF1E293B), radius = r * 0.28f, center = Offset(center.x - r * 0.52f, center.y + r * 0.42f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.28f, center = Offset(center.x + r * 0.52f, center.y + r * 0.42f))
}

private fun DrawScope.drawButterfly(center: Offset, r: Float, color: Color) {
    drawCircle(color, radius = r * 0.65f, center = Offset(center.x - r * 0.45f, center.y))
    drawCircle(GoldenYellow, radius = r * 0.55f, center = Offset(center.x + r * 0.45f, center.y))
    drawCircle(Color(0xFF1E293B), radius = r * 0.18f, center = center)
}

private fun DrawScope.drawIsometricCityItem(
    center: Offset,
    halfW: Float,
    halfH: Float,
    placedItem: PlacedCityItem,
    fallbackColor: CityHouseColor,
    ambientPhase: Float
) {
    val item = CityItemCatalog.fromId(placedItem.itemId)
    val housePalette = CityHouseColor.fromId(placedItem.colorId.ifBlank { fallbackColor.id })

    when (item) {
        CityItemCatalog.COLORFUL_HOUSE -> {
            draw25DBuildingBox(
                baseCenter = center,
                boxW = halfW * 1.04f,
                boxH = halfH * 1.38f,
                leftWall = Color(housePalette.wallHex),
                rightWall = Color(housePalette.wallHex).copy(alpha = 0.84f),
                roofColor = Color(housePalette.roofHex),
                hasPeakedRoof = true
            )
            // Warm glowing window + door
            drawRoundRect(
                color = GoldenYellow,
                topLeft = Offset(center.x - halfW * 0.34f, center.y - halfH * 0.90f),
                size = Size(halfW * 0.22f, halfH * 0.34f),
                cornerRadius = CornerRadius(3f)
            )
            drawRoundRect(
                color = Color(0xFF78350F),
                topLeft = Offset(center.x + halfW * 0.08f, center.y - halfH * 0.58f),
                size = Size(halfW * 0.22f, halfH * 0.52f),
                cornerRadius = CornerRadius(4f)
            )
        }

        CityItemCatalog.SCHOOL -> {
            draw25DBuildingBox(
                baseCenter = center,
                boxW = halfW * 1.24f,
                boxH = halfH * 1.65f,
                leftWall = Color(0xFFFEF3C7),
                rightWall = Color(0xFFFDE68A),
                roofColor = DeepBlue,
                hasPeakedRoof = false
            )
            // School bell & arched door
            drawCircle(GoldenYellow, radius = halfW * 0.14f, center = Offset(center.x, center.y - halfH * 1.85f))
            drawRoundRect(
                color = WarmOrange,
                topLeft = Offset(center.x - halfW * 0.16f, center.y - halfH * 0.64f),
                size = Size(halfW * 0.32f, halfH * 0.62f),
                cornerRadius = CornerRadius(8f)
            )
        }

        CityItemCatalog.LIBRARY -> {
            draw25DBuildingBox(
                baseCenter = center,
                boxW = halfW * 1.18f,
                boxH = halfH * 1.56f,
                leftWall = Color(0xFFE0F2FE),
                rightWall = Color(0xFFBAE6FD),
                roofColor = DeepPurple,
                hasPeakedRoof = true
            )
            // Book emblem on facade
            drawRoundRect(
                color = CardWhite,
                topLeft = Offset(center.x - halfW * 0.24f, center.y - halfH * 1.05f),
                size = Size(halfW * 0.48f, halfH * 0.36f),
                cornerRadius = CornerRadius(4f)
            )
        }

        CityItemCatalog.SHOP -> {
            draw25DBuildingBox(
                baseCenter = center,
                boxW = halfW * 1.14f,
                boxH = halfH * 1.36f,
                leftWall = Color(0xFFFCE7F3),
                rightWall = Color(0xFFFBCFE8),
                roofColor = CheerfulRed,
                hasPeakedRoof = false
            )
            // Striped shop awning
            for (s in 0 until 4) {
                drawRoundRect(
                    color = if (s % 2 == 0) CheerfulRed else CardWhite,
                    topLeft = Offset(center.x - halfW * 0.52f + s * halfW * 0.26f, center.y - halfH * 0.96f),
                    size = Size(halfW * 0.26f, halfH * 0.26f),
                    cornerRadius = CornerRadius(3f)
                )
            }
        }

        CityItemCatalog.PLAYGROUND -> {
            // Colorful slide & arch swing
            drawLine(
                color = WarmOrange,
                start = Offset(center.x - halfW * 0.36f, center.y - halfH * 1.05f),
                end = Offset(center.x + halfW * 0.34f, center.y + halfH * 0.08f),
                strokeWidth = halfW * 0.20f,
                cap = StrokeCap.Round
            )
            drawRoundRect(
                color = DeepPurple,
                topLeft = Offset(center.x - halfW * 0.44f, center.y - halfH * 1.16f),
                size = Size(halfW * 0.24f, halfH * 1.10f),
                cornerRadius = CornerRadius(5f)
            )
            drawCircle(GoldenYellow, radius = halfW * 0.16f, center = Offset(center.x + halfW * 0.35f, center.y - halfH * 0.48f))
        }

        CityItemCatalog.TRAIN_STATION -> {
            draw25DBuildingBox(
                baseCenter = center,
                boxW = halfW * 1.28f,
                boxH = halfH * 1.45f,
                leftWall = Color(0xFFE2E8F0),
                rightWall = Color(0xFFCBD5E1),
                roofColor = Color(0xFF0284C7),
                hasPeakedRoof = false
            )
            // Clock tower circle
            drawCircle(CardWhite, radius = halfW * 0.19f, center = Offset(center.x, center.y - halfH * 1.32f))
            drawCircle(DeepBlue, radius = halfW * 0.14f, center = Offset(center.x, center.y - halfH * 1.32f), style = Stroke(2.2f))
        }

        CityItemCatalog.PARK_TREE -> {
            // Trunk & layered lush leaves + little flowers
            drawRoundRect(
                color = Color(0xFF78350F),
                topLeft = Offset(center.x - halfW * 0.10f, center.y - halfH * 0.56f),
                size = Size(halfW * 0.20f, halfH * 0.66f),
                cornerRadius = CornerRadius(4f)
            )
            drawCircle(Color(0xFF15803D), radius = halfW * 0.38f, center = Offset(center.x - halfW * 0.14f, center.y - halfH * 0.92f))
            drawCircle(FreshGreen, radius = halfW * 0.40f, center = Offset(center.x + halfW * 0.12f, center.y - halfH * 0.98f))
            drawCircle(Color(0xFF86EFAC), radius = halfW * 0.30f, center = Offset(center.x, center.y - halfH * 1.24f))
            drawCircle(Color(0xFFF472B6), radius = halfW * 0.08f, center = Offset(center.x - halfW * 0.34f, center.y + halfH * 0.18f))
            drawCircle(GoldenYellow, radius = halfW * 0.08f, center = Offset(center.x + halfW * 0.34f, center.y + halfH * 0.14f))
        }

        CityItemCatalog.STONE_ROAD -> {
            val roadDiamond = Path().apply {
                moveTo(center.x, center.y - halfH * 0.62f)
                lineTo(center.x + halfW * 0.82f, center.y)
                lineTo(center.x, center.y + halfH * 0.62f)
                lineTo(center.x - halfW * 0.82f, center.y)
                close()
            }
            drawPath(roadDiamond, Color(0xFF475569))
            drawLine(
                color = GoldenYellow,
                start = Offset(center.x - halfW * 0.42f, center.y),
                end = Offset(center.x + halfW * 0.42f, center.y),
                strokeWidth = 3.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
            )
        }

        CityItemCatalog.FOUNTAIN -> {
            drawOval(
                color = Color(0xFFCBD5E1),
                topLeft = Offset(center.x - halfW * 0.56f, center.y - halfH * 0.32f),
                size = Size(halfW * 1.12f, halfH * 0.70f)
            )
            drawOval(
                color = SkyBlue,
                topLeft = Offset(center.x - halfW * 0.44f, center.y - halfH * 0.24f),
                size = Size(halfW * 0.88f, halfH * 0.52f)
            )
            val sprayBoost = sin(ambientPhase * 4f * PI.toFloat()) * halfH * 0.12f
            drawLine(
                color = Color(0xFFE0F2FE),
                start = Offset(center.x, center.y - halfH * 0.10f),
                end = Offset(center.x, center.y - halfH * 1.05f - sprayBoost),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            drawCircle(CardWhite, radius = halfW * 0.14f, center = Offset(center.x - halfW * 0.16f, center.y - halfH * 0.90f - sprayBoost))
            drawCircle(CardWhite, radius = halfW * 0.14f, center = Offset(center.x + halfW * 0.16f, center.y - halfH * 0.90f - sprayBoost))
        }

        CityItemCatalog.SMALL_LAKE -> {
            drawOval(
                color = Color(0xFF0284C7),
                topLeft = Offset(center.x - halfW * 0.68f, center.y - halfH * 0.46f),
                size = Size(halfW * 1.36f, halfH * 0.92f)
            )
            drawOval(
                color = SkyBlueLight.copy(alpha = 0.85f),
                topLeft = Offset(center.x - halfW * 0.46f, center.y - halfH * 0.24f),
                size = Size(halfW * 0.92f, halfH * 0.52f)
            )
            // Little yellow duck floating on lake
            val bob = sin(ambientPhase * 2f * PI.toFloat()) * halfH * 0.08f
            drawCircle(GoldenYellow, radius = halfW * 0.14f, center = Offset(center.x + halfW * 0.10f, center.y - halfH * 0.05f + bob))
        }
    }
}

private fun DrawScope.draw25DBuildingBox(
    baseCenter: Offset,
    boxW: Float,
    boxH: Float,
    leftWall: Color,
    rightWall: Color,
    roofColor: Color,
    hasPeakedRoof: Boolean
) {
    val hw = boxW * 0.5f
    val hh = boxH * 0.22f
    val wallTopY = baseCenter.y - boxH * 0.72f

    // Left face
    val leftFace = Path().apply {
        moveTo(baseCenter.x - hw, baseCenter.y)
        lineTo(baseCenter.x, baseCenter.y + hh)
        lineTo(baseCenter.x, wallTopY + hh)
        lineTo(baseCenter.x - hw, wallTopY)
        close()
    }
    drawPath(leftFace, leftWall)

    // Right face
    val rightFace = Path().apply {
        moveTo(baseCenter.x, baseCenter.y + hh)
        lineTo(baseCenter.x + hw, baseCenter.y)
        lineTo(baseCenter.x + hw, wallTopY)
        lineTo(baseCenter.x, wallTopY + hh)
        close()
    }
    drawPath(rightFace, rightWall)

    if (hasPeakedRoof) {
        val peakY = wallTopY - boxH * 0.36f
        val leftRoof = Path().apply {
            moveTo(baseCenter.x - hw * 1.08f, wallTopY)
            lineTo(baseCenter.x, peakY)
            lineTo(baseCenter.x, wallTopY + hh * 1.15f)
            close()
        }
        val rightRoof = Path().apply {
            moveTo(baseCenter.x + hw * 1.08f, wallTopY)
            lineTo(baseCenter.x, peakY)
            lineTo(baseCenter.x, wallTopY + hh * 1.15f)
            close()
        }
        drawPath(leftRoof, roofColor)
        drawPath(rightRoof, roofColor.copy(alpha = 0.85f))
    } else {
        val flatRoof = Path().apply {
            moveTo(baseCenter.x, wallTopY - hh)
            lineTo(baseCenter.x + hw * 1.06f, wallTopY)
            lineTo(baseCenter.x, wallTopY + hh * 1.06f)
            lineTo(baseCenter.x - hw * 1.06f, wallTopY)
            close()
        }
        drawPath(flatRoof, roofColor)
    }
}

// ---------------------------------------------------------------------------
// GAME 11: ICE CREAM SHOP ARTWORK (Parlor Stage + Customers + Cone/Cup Builder)
// ---------------------------------------------------------------------------

@Composable
fun IceCreamParlorStageCanvas(
    theme: IceCreamShopTheme,
    customerId: String,
    outfit: CustomerOutfitStyle,
    isCustomerHappy: Boolean,
    ambientPhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Pastel parlor wall
        drawRect(
            color = Color(theme.wallHex),
            topLeft = Offset.Zero,
            size = Size(w, h)
        )

        // Striped awning along top edge
        val stripes = 8
        val stripeW = w / stripes
        for (i in 0 until stripes) {
            drawRoundRect(
                color = if (i % 2 == 0) Color(theme.awningHex) else CardWhite,
                topLeft = Offset(i * stripeW, 0f),
                size = Size(stripeW + 2f, h * 0.22f),
                cornerRadius = CornerRadius(12f)
            )
        }

        // Gelato Scoop Dispenser Machine on left
        drawRoundRect(
            color = Color(0xFFE2E8F0),
            topLeft = Offset(w * 0.06f, h * 0.28f),
            size = Size(w * 0.19f, h * 0.44f),
            cornerRadius = CornerRadius(14f)
        )
        drawRoundRect(
            color = SkyBlueLight,
            topLeft = Offset(w * 0.09f, h * 0.34f),
            size = Size(w * 0.13f, h * 0.18f),
            cornerRadius = CornerRadius(8f)
        )
        drawCircle(
            color = Color(theme.awningHex),
            radius = w * 0.032f,
            center = Offset(w * 0.155f, h * 0.62f)
        )

        // Friendly Customer standing behind display counter
        val custCx = w * 0.52f
        val bob = if (isCustomerHappy) -h * 0.04f else sin(ambientPhase * 2f * PI.toFloat()) * h * 0.02f
        val custCy = h * 0.48f + bob
        val cr = size.minDimension * 0.19f

        // Apron / shirt
        drawOval(
            color = Color(outfit.apronHex),
            topLeft = Offset(custCx - cr * 0.85f, custCy + cr * 0.25f),
            size = Size(cr * 1.70f, cr * 1.30f)
        )
        when (customerId) {
            "bunny" -> {
                drawOval(CardWhite, topLeft = Offset(custCx - cr * 0.48f, custCy - cr * 1.40f), size = Size(cr * 0.30f, cr * 0.82f))
                drawOval(CardWhite, topLeft = Offset(custCx + cr * 0.18f, custCy - cr * 1.40f), size = Size(cr * 0.30f, cr * 0.82f))
                drawCircle(CardWhite, radius = cr * 0.66f, center = Offset(custCx, custCy - cr * 0.22f))
            }
            "cat" -> {
                val earL = Path().apply { moveTo(custCx - cr * 0.55f, custCy - cr * 0.40f); lineTo(custCx - cr * 0.60f, custCy - cr * 1.05f); lineTo(custCx - cr * 0.12f, custCy - cr * 0.72f); close() }
                val earR = Path().apply { moveTo(custCx + cr * 0.55f, custCy - cr * 0.40f); lineTo(custCx + cr * 0.60f, custCy - cr * 1.05f); lineTo(custCx + cr * 0.12f, custCy - cr * 0.72f); close() }
                drawPath(earL, WarmOrange)
                drawPath(earR, WarmOrange)
                drawCircle(WarmOrange, radius = cr * 0.66f, center = Offset(custCx, custCy - cr * 0.22f))
            }
            else -> {
                val skin = Color(0xFFFDE68A)
                val hair = if (customerId == "sara") Color(0xFF78350F) else Color(0xFF1E293B)
                drawCircle(hair, radius = cr * 0.72f, center = Offset(custCx, custCy - cr * 0.32f))
                drawCircle(skin, radius = cr * 0.64f, center = Offset(custCx, custCy - cr * 0.20f))
            }
        }
        // Hat accessory from CustomerOutfitStyle
        drawRoundRect(
            color = Color(outfit.hatHex),
            topLeft = Offset(custCx - cr * 0.44f, custCy - cr * 1.06f),
            size = Size(cr * 0.88f, cr * 0.30f),
            cornerRadius = CornerRadius(10f)
        )
        // Eyes + bright smile
        drawCircle(Color(0xFF1E293B), radius = cr * 0.09f, center = Offset(custCx - cr * 0.24f, custCy - cr * 0.26f))
        drawCircle(Color(0xFF1E293B), radius = cr * 0.09f, center = Offset(custCx + cr * 0.24f, custCy - cr * 0.26f))
        drawArc(
            color = CheerfulRed,
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(custCx - cr * 0.22f, custCy - cr * 0.14f),
            size = Size(cr * 0.44f, cr * 0.24f),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )

        // Glass Display Counter along bottom
        drawRoundRect(
            color = Color(theme.counterHex),
            topLeft = Offset(w * 0.04f, h * 0.68f),
            size = Size(w * 0.92f, h * 0.30f),
            cornerRadius = CornerRadius(16f)
        )
        // Colorful flavor display tubs inside glass showcase
        val tubColors = listOf(
            Color(IceCreamFlavor.STRAWBERRY.colorHex),
            Color(IceCreamFlavor.VANILLA.colorHex),
            Color(IceCreamFlavor.PISTACHIO.colorHex),
            Color(IceCreamFlavor.CHOCOLATE.colorHex),
            Color(IceCreamFlavor.MANGO.colorHex)
        )
        tubColors.forEachIndexed { idx, col ->
            drawRoundRect(
                color = col,
                topLeft = Offset(w * (0.14f + idx * 0.15f), h * 0.74f),
                size = Size(w * 0.12f, h * 0.16f),
                cornerRadius = CornerRadius(10f)
            )
        }
    }
}

@Composable
fun IceCreamPreviewCanvas(
    containerStyle: IceCreamContainerStyle,
    scoopFlavors: List<IceCreamFlavor>,
    topping: IceCreamTopping?,
    highlightMismatch: IceCreamMismatchPart? = null,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val h = size.height
        val w = size.width
        val scoopR = size.minDimension * 0.17f

        // 1. Container (Cone or Cup) at bottom
        val containerTopY = h * 0.58f
        if (containerStyle.isCup) {
            val cupColor = if (containerStyle == IceCreamContainerStyle.STAR_BOWL) GoldenYellow else Color(0xFF38BDF8)
            val cupPath = Path().apply {
                moveTo(cx - w * 0.25f, containerTopY)
                lineTo(cx + w * 0.25f, containerTopY)
                lineTo(cx + w * 0.17f, h * 0.90f)
                lineTo(cx - w * 0.17f, h * 0.90f)
                close()
            }
            drawPath(cupPath, cupColor)
            drawRoundRect(
                color = CardWhite.copy(alpha = 0.8f),
                topLeft = Offset(cx - w * 0.27f, containerTopY - 8f),
                size = Size(w * 0.54f, 14f),
                cornerRadius = CornerRadius(8f)
            )
        } else {
            val coneBrush = if (containerStyle == IceCreamContainerStyle.RAINBOW_CONE) {
                Brush.verticalGradient(listOf(Color(0xFFF472B6), GoldenYellow, SkyBlue))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFFBBF24), Color(0xFFD97706)))
            }
            val conePath = Path().apply {
                moveTo(cx - w * 0.22f, containerTopY)
                lineTo(cx + w * 0.22f, containerTopY)
                lineTo(cx, h * 0.94f)
                close()
            }
            drawPath(conePath, coneBrush)
            // Waffle criss-cross lines
            drawLine(Color(0xFF92400E).copy(alpha = 0.45f), Offset(cx - w * 0.14f, containerTopY + 8f), Offset(cx + w * 0.08f, h * 0.78f), 2.5f)
            drawLine(Color(0xFF92400E).copy(alpha = 0.45f), Offset(cx + w * 0.14f, containerTopY + 8f), Offset(cx - w * 0.08f, h * 0.78f), 2.5f)
        }

        if (highlightMismatch == IceCreamMismatchPart.CONTAINER) {
            drawCircle(
                color = CheerfulRed.copy(alpha = 0.22f),
                radius = w * 0.28f,
                center = Offset(cx, h * 0.76f)
            )
        }

        // 2. Stacked Scoops
        var topScoopY = containerTopY - scoopR * 0.62f
        scoopFlavors.forEachIndexed { idx, flavor ->
            val sy = containerTopY - scoopR * (0.62f + idx * 1.15f)
            topScoopY = sy
            val baseCol = Color(flavor.colorHex)
            val hiCol = Color(flavor.accentHex)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(hiCol, baseCol),
                    center = Offset(cx - scoopR * 0.3f, sy - scoopR * 0.3f),
                    radius = scoopR * 1.5f
                ),
                radius = scoopR,
                center = Offset(cx, sy)
            )
            // Cute scoop ruffles at base
            drawCircle(baseCol, radius = scoopR * 0.34f, center = Offset(cx - scoopR * 0.64f, sy + scoopR * 0.56f))
            drawCircle(baseCol, radius = scoopR * 0.34f, center = Offset(cx + scoopR * 0.64f, sy + scoopR * 0.56f))
            // Specular highlight
            drawCircle(CardWhite.copy(alpha = 0.42f), radius = scoopR * 0.22f, center = Offset(cx - scoopR * 0.32f, sy - scoopR * 0.34f))
        }

        // 3. Topping on Top Scoop
        if (topping != null && scoopFlavors.isNotEmpty()) {
            val ty = topScoopY - scoopR * 0.78f
            when (topping) {
                IceCreamTopping.CHERRY_TOP -> {
                    drawCircle(CheerfulRed, radius = scoopR * 0.38f, center = Offset(cx, ty))
                    drawLine(Color(0xFF15803D), Offset(cx, ty - scoopR * 0.3f), Offset(cx + scoopR * 0.24f, ty - scoopR * 0.85f), 4f)
                }
                IceCreamTopping.RAINBOW_SPRINKLES -> {
                    val cols = listOf(CheerfulRed, GoldenYellow, SkyBlue, FreshGreen)
                    for (i in 0 until 6) {
                        drawRoundRect(
                            color = cols[i % cols.size],
                            topLeft = Offset(cx - scoopR * 0.65f + i * scoopR * 0.25f, topScoopY - scoopR * 0.35f + (i % 2) * 8f),
                            size = Size(10f, 5f),
                            cornerRadius = CornerRadius(3f)
                        )
                    }
                }
                IceCreamTopping.CARAMEL_SWIRL -> {
                    drawArc(
                        color = Color(0xFFD97706),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - scoopR * 0.72f, topScoopY - scoopR * 0.92f),
                        size = Size(scoopR * 1.44f, scoopR * 0.70f)
                    )
                }
                IceCreamTopping.BANANA_SLICE -> {
                    drawCircle(GoldenYellow, radius = scoopR * 0.38f, center = Offset(cx + scoopR * 0.22f, ty + 4f))
                    drawCircle(Color(0xFFFEF9C3), radius = scoopR * 0.24f, center = Offset(cx + scoopR * 0.22f, ty + 4f))
                }
                else -> {
                    // Strawberry / Apple bright berry slice
                    drawCircle(Color(topping.accentHex), radius = scoopR * 0.40f, center = Offset(cx, ty + 2f))
                    drawCircle(FreshGreen, radius = scoopR * 0.16f, center = Offset(cx, ty - scoopR * 0.32f))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// GAME 12: ROBOT LABORATORY – WORKSHOP STAGE & MODULAR ROBOT ARTWORK
// ---------------------------------------------------------------------------

@Composable
fun RobotLabStageCanvas(
    ambientPhase: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Futuristic workshop background gradient
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF1E293B))
                ),
                topLeft = Offset.Zero,
                size = Size(w, h)
            )

            // Digital monitor screens on left & right walls
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(w * 0.05f, h * 0.12f),
                size = Size(w * 0.20f, h * 0.24f),
                cornerRadius = CornerRadius(12f)
            )
            drawRoundRect(
                color = Color(0xFF0284C7).copy(alpha = 0.55f),
                topLeft = Offset(w * 0.07f, h * 0.15f),
                size = Size(w * 0.16f, h * 0.18f),
                cornerRadius = CornerRadius(8f)
            )
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(w * 0.75f, h * 0.12f),
                size = Size(w * 0.20f, h * 0.24f),
                cornerRadius = CornerRadius(12f)
            )
            drawRoundRect(
                color = Color(0xFF7C3AED).copy(alpha = 0.55f),
                topLeft = Offset(w * 0.77f, h * 0.15f),
                size = Size(w * 0.16f, h * 0.18f),
                cornerRadius = CornerRadius(8f)
            )

            // Overhead robotic assembly arms
            drawLine(Color(0xFF64748B), Offset(w * 0.22f, 0f), Offset(w * 0.30f, h * 0.20f), strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(Color(0xFF64748B), Offset(w * 0.78f, 0f), Offset(w * 0.70f, h * 0.20f), strokeWidth = 10f, cap = StrokeCap.Round)
            drawCircle(GoldenYellow, radius = 8f, center = Offset(w * 0.30f, h * 0.20f))
            drawCircle(GoldenYellow, radius = 8f, center = Offset(w * 0.70f, h * 0.20f))

            // Glowing holographic assembly bay ring at bottom
            val pulseAlpha = 0.35f + 0.25f * sin(ambientPhase * 2f * PI.toFloat())
            drawOval(
                color = Color(0xFF38BDF8).copy(alpha = pulseAlpha),
                topLeft = Offset(w * 0.18f, h * 0.78f),
                size = Size(w * 0.64f, h * 0.16f)
            )
            drawOval(
                color = Color(0xFF67E8F9),
                topLeft = Offset(w * 0.24f, h * 0.81f),
                size = Size(w * 0.52f, h * 0.10f),
                style = Stroke(width = 4f)
            )
        }
        content()
    }
}

@Composable
fun ModularRobotCanvas(
    spec: SavedRobotSpec,
    danceMove: RobotDanceMove,
    dancePhase: Float,
    highlightSlot: String? = null,
    isPoweredUp: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        val jumpOffset = when (danceMove) {
            RobotDanceMove.JUMP -> -abs(sin(dancePhase * 2f * PI.toFloat())) * h * 0.08f
            RobotDanceMove.DANCE -> -abs(sin(dancePhase * 4f * PI.toFloat())) * h * 0.04f
            else -> 0f
        }
        val swayDeg = when (danceMove) {
            RobotDanceMove.DANCE -> sin(dancePhase * 2f * PI.toFloat()) * 6f
            RobotDanceMove.WALK -> sin(dancePhase * 2f * PI.toFloat()) * 3f
            else -> 0f
        }
        val waveArmAngle = when (danceMove) {
            RobotDanceMove.WAVE -> -35f + sin(dancePhase * 4f * PI.toFloat()) * 25f
            RobotDanceMove.DANCE -> -20f + cos(dancePhase * 4f * PI.toFloat()) * 22f
            else -> 0f
        }

        val primary = Color(spec.colorPalette.primaryHex)
        val secondary = Color(spec.colorPalette.secondaryHex)
        val glow = Color(spec.colorPalette.glowHex)
        val r = size.minDimension * 0.25f

        if (isPoweredUp) {
            drawCircle(
                color = glow.copy(alpha = 0.25f),
                radius = size.minDimension * 0.44f,
                center = Offset(cx, h * 0.52f + jumpOffset)
            )
        }

        rotate(degrees = swayDeg, pivot = Offset(cx, h * 0.55f + jumpOffset)) {
            val headCy = h * 0.29f + jumpOffset
            val bodyCy = h * 0.55f + jumpOffset
            val legsTopY = h * 0.69f + jumpOffset

            // Accessory behind body (Wings / Cape)
            when (spec.accessoryStyle) {
                RobotAccessoryStyle.JET_WINGS -> {
                    val wingL = Path().apply { moveTo(cx - r * 0.65f, bodyCy - r * 0.3f); lineTo(cx - r * 1.48f, bodyCy - r * 0.68f); lineTo(cx - r * 1.32f, bodyCy + r * 0.25f); close() }
                    val wingR = Path().apply { moveTo(cx + r * 0.65f, bodyCy - r * 0.3f); lineTo(cx + r * 1.48f, bodyCy - r * 0.68f); lineTo(cx + r * 1.32f, bodyCy + r * 0.25f); close() }
                    drawPath(wingL, GoldenYellow)
                    drawPath(wingR, GoldenYellow)
                }
                RobotAccessoryStyle.CAPE -> {
                    val cape = Path().apply {
                        moveTo(cx - r * 0.72f, bodyCy - r * 0.45f)
                        lineTo(cx + r * 0.72f, bodyCy - r * 0.45f)
                        lineTo(cx + r * 1.15f, legsTopY + r * 0.55f)
                        lineTo(cx - r * 1.15f, legsTopY + r * 0.55f)
                        close()
                    }
                    drawPath(cape, CheerfulRed.copy(alpha = 0.85f))
                }
                else -> Unit
            }

            // Legs
            val walkStride = if (danceMove == RobotDanceMove.WALK) sin(dancePhase * 2f * PI.toFloat()) * r * 0.16f else 0f
            when (spec.legStyle) {
                RobotLegStyle.TURBO_WHEELS -> {
                    drawCircle(Color(0xFF1E293B), radius = r * 0.34f, center = Offset(cx - r * 0.36f, legsTopY + r * 0.32f))
                    drawCircle(Color(0xFF1E293B), radius = r * 0.34f, center = Offset(cx + r * 0.36f, legsTopY + r * 0.32f))
                    drawCircle(glow, radius = r * 0.16f, center = Offset(cx - r * 0.36f, legsTopY + r * 0.32f))
                    drawCircle(glow, radius = r * 0.16f, center = Offset(cx + r * 0.36f, legsTopY + r * 0.32f))
                }
                RobotLegStyle.SPRING_FEET -> {
                    drawLine(secondary, Offset(cx - r * 0.34f, legsTopY), Offset(cx - r * 0.34f, legsTopY + r * 0.44f + walkStride), strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(secondary, Offset(cx + r * 0.34f, legsTopY), Offset(cx + r * 0.34f, legsTopY + r * 0.44f - walkStride), strokeWidth = 10f, cap = StrokeCap.Round)
                    drawRoundRect(GoldenYellow, topLeft = Offset(cx - r * 0.56f, legsTopY + r * 0.38f + walkStride), size = Size(r * 0.44f, r * 0.22f), cornerRadius = CornerRadius(10f))
                    drawRoundRect(GoldenYellow, topLeft = Offset(cx + r * 0.12f, legsTopY + r * 0.38f - walkStride), size = Size(r * 0.44f, r * 0.22f), cornerRadius = CornerRadius(10f))
                }
                RobotLegStyle.HOVER_JETS -> {
                    drawRoundRect(secondary, topLeft = Offset(cx - r * 0.52f, legsTopY), size = Size(r * 0.38f, r * 0.42f), cornerRadius = CornerRadius(10f))
                    drawRoundRect(secondary, topLeft = Offset(cx + r * 0.14f, legsTopY), size = Size(r * 0.38f, r * 0.42f), cornerRadius = CornerRadius(10f))
                    drawCircle(WarmOrange, radius = r * 0.18f, center = Offset(cx - r * 0.33f, legsTopY + r * 0.52f))
                    drawCircle(WarmOrange, radius = r * 0.18f, center = Offset(cx + r * 0.33f, legsTopY + r * 0.52f))
                }
                RobotLegStyle.BOOTS -> {
                    drawRoundRect(secondary, topLeft = Offset(cx - r * 0.52f, legsTopY + walkStride), size = Size(r * 0.36f, r * 0.48f), cornerRadius = CornerRadius(12f))
                    drawRoundRect(secondary, topLeft = Offset(cx + r * 0.16f, legsTopY - walkStride), size = Size(r * 0.36f, r * 0.48f), cornerRadius = CornerRadius(12f))
                }
            }

            // Left & Right Arms
            rotate(degrees = -waveArmAngle * 0.3f, pivot = Offset(cx - r * 0.78f, bodyCy - r * 0.25f)) {
                drawRobotArm(Offset(cx - r * 0.85f, bodyCy - r * 0.22f), isLeft = true, style = spec.armStyle, primary = primary, secondary = secondary, r = r)
            }
            rotate(degrees = waveArmAngle, pivot = Offset(cx + r * 0.78f, bodyCy - r * 0.25f)) {
                drawRobotArm(Offset(cx + r * 0.85f, bodyCy - r * 0.22f), isLeft = false, style = spec.armStyle, primary = primary, secondary = secondary, r = r)
            }

            // Body
            when (spec.bodyStyle) {
                RobotBodyStyle.ROCKET_CHEST -> {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(primary, secondary)),
                        topLeft = Offset(cx - r * 0.80f, bodyCy - r * 0.56f),
                        size = Size(r * 1.60f, r * 1.12f),
                        cornerRadius = CornerRadius(r * 0.45f)
                    )
                    drawCircle(GoldenYellow, radius = r * 0.28f, center = Offset(cx, bodyCy))
                }
                RobotBodyStyle.HEART_PANEL -> {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(primary, secondary)),
                        topLeft = Offset(cx - r * 0.78f, bodyCy - r * 0.54f),
                        size = Size(r * 1.56f, r * 1.10f),
                        cornerRadius = CornerRadius(r * 0.30f)
                    )
                    drawCircle(CheerfulRed, radius = r * 0.26f, center = Offset(cx, bodyCy))
                }
                RobotBodyStyle.ARMOR_BOT -> {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(secondary, primary)),
                        topLeft = Offset(cx - r * 0.86f, bodyCy - r * 0.58f),
                        size = Size(r * 1.72f, r * 1.16f),
                        cornerRadius = CornerRadius(r * 0.22f)
                    )
                    drawRoundRect(glow, topLeft = Offset(cx - r * 0.46f, bodyCy - r * 0.24f), size = Size(r * 0.92f, r * 0.44f), cornerRadius = CornerRadius(10f))
                }
                RobotBodyStyle.COMPACT_CORE -> {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(primary, secondary)),
                        topLeft = Offset(cx - r * 0.76f, bodyCy - r * 0.52f),
                        size = Size(r * 1.52f, r * 1.06f),
                        cornerRadius = CornerRadius(r * 0.28f)
                    )
                    drawRoundRect(Color(0xFF0F172A), topLeft = Offset(cx - r * 0.42f, bodyCy - r * 0.26f), size = Size(r * 0.84f, r * 0.50f), cornerRadius = CornerRadius(10f))
                    drawCircle(glow, radius = r * 0.14f, center = Offset(cx, bodyCy))
                }
            }

            // Neck connector
            drawRoundRect(Color(0xFF94A3B8), topLeft = Offset(cx - r * 0.16f, headCy + r * 0.42f), size = Size(r * 0.32f, r * 0.34f), cornerRadius = CornerRadius(6f))

            // Head
            when (spec.headStyle) {
                RobotHeadStyle.CUBE_VISOR -> {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(primary, secondary)),
                        topLeft = Offset(cx - r * 0.72f, headCy - r * 0.58f),
                        size = Size(r * 1.44f, r * 1.12f),
                        cornerRadius = CornerRadius(r * 0.22f)
                    )
                }
                RobotHeadStyle.CAT_BOT -> {
                    val earL = Path().apply { moveTo(cx - r * 0.56f, headCy - r * 0.36f); lineTo(cx - r * 0.64f, headCy - r * 0.96f); lineTo(cx - r * 0.14f, headCy - r * 0.52f); close() }
                    val earR = Path().apply { moveTo(cx + r * 0.56f, headCy - r * 0.36f); lineTo(cx + r * 0.64f, headCy - r * 0.96f); lineTo(cx + r * 0.14f, headCy - r * 0.52f); close() }
                    drawPath(earL, secondary)
                    drawPath(earR, secondary)
                    drawRoundRect(primary, topLeft = Offset(cx - r * 0.68f, headCy - r * 0.54f), size = Size(r * 1.36f, r * 1.06f), cornerRadius = CornerRadius(r * 0.42f))
                }
                RobotHeadStyle.STAR_DOME -> {
                    drawCircle(brush = Brush.radialGradient(listOf(glow, primary)), radius = r * 0.72f, center = Offset(cx, headCy))
                }
                RobotHeadStyle.ROUND_BOT -> {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(primary, secondary)),
                        topLeft = Offset(cx - r * 0.70f, headCy - r * 0.56f),
                        size = Size(r * 1.40f, r * 1.08f),
                        cornerRadius = CornerRadius(r * 0.50f)
                    )
                }
            }

            // Face Visor & Eyes
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(cx - r * 0.50f, headCy - r * 0.28f),
                size = Size(r * 1.00f, r * 0.52f),
                cornerRadius = CornerRadius(r * 0.20f)
            )
            when (spec.eyeStyle) {
                RobotEyeStyle.STAR_EYES -> {
                    drawCircle(GoldenYellow, radius = r * 0.15f, center = Offset(cx - r * 0.22f, headCy - r * 0.04f))
                    drawCircle(GoldenYellow, radius = r * 0.15f, center = Offset(cx + r * 0.22f, headCy - r * 0.04f))
                }
                RobotEyeStyle.HEART_VISOR -> {
                    drawRoundRect(Color(0xFFF472B6), topLeft = Offset(cx - r * 0.38f, headCy - r * 0.12f), size = Size(r * 0.76f, r * 0.18f), cornerRadius = CornerRadius(8f))
                }
                RobotEyeStyle.CYCLOPS_GLOW -> {
                    drawCircle(glow, radius = r * 0.20f, center = Offset(cx, headCy - r * 0.04f))
                    drawCircle(CardWhite, radius = r * 0.08f, center = Offset(cx + r * 0.04f, headCy - r * 0.08f))
                }
                RobotEyeStyle.HAPPY_DOTS -> {
                    drawCircle(glow, radius = r * 0.14f, center = Offset(cx - r * 0.22f, headCy - r * 0.04f))
                    drawCircle(glow, radius = r * 0.14f, center = Offset(cx + r * 0.22f, headCy - r * 0.04f))
                }
            }

            // Head Top Accessory (Antenna / Crown)
            when (spec.accessoryStyle) {
                RobotAccessoryStyle.ANTENNA_STAR -> {
                    drawLine(Color(0xFFCBD5E1), Offset(cx, headCy - r * 0.56f), Offset(cx, headCy - r * 0.92f), strokeWidth = 6f, cap = StrokeCap.Round)
                    drawCircle(CheerfulRed, radius = r * 0.14f, center = Offset(cx, headCy - r * 0.96f))
                }
                RobotAccessoryStyle.CROWN_CAP -> {
                    val crown = Path().apply {
                        moveTo(cx - r * 0.36f, headCy - r * 0.54f)
                        lineTo(cx - r * 0.42f, headCy - r * 0.92f)
                        lineTo(cx - r * 0.16f, headCy - r * 0.72f)
                        lineTo(cx, headCy - r * 1.00f)
                        lineTo(cx + r * 0.16f, headCy - r * 0.72f)
                        lineTo(cx + r * 0.42f, headCy - r * 0.92f)
                        lineTo(cx + r * 0.36f, headCy - r * 0.54f)
                        close()
                    }
                    drawPath(crown, GoldenYellow)
                }
                else -> Unit
            }

            // Highlight ring for currently selected modular slot
            when (highlightSlot) {
                "head" -> drawCircle(GoldenYellow, radius = r * 0.85f, center = Offset(cx, headCy), style = Stroke(4f))
                "body" -> drawCircle(GoldenYellow, radius = r * 0.98f, center = Offset(cx, bodyCy), style = Stroke(4f))
                "legs" -> drawCircle(GoldenYellow, radius = r * 0.72f, center = Offset(cx, legsTopY + r * 0.22f), style = Stroke(4f))
            }
        }
    }
}

private fun DrawScope.drawRobotArm(
    shoulder: Offset,
    isLeft: Boolean,
    style: RobotArmStyle,
    primary: Color,
    secondary: Color,
    r: Float
) {
    val dir = if (isLeft) -1f else 1f
    val handX = shoulder.x + dir * r * 0.46f
    val handY = shoulder.y + r * 0.36f
    drawLine(
        color = Color(0xFF94A3B8),
        start = shoulder,
        end = Offset(handX, handY),
        strokeWidth = r * 0.22f,
        cap = StrokeCap.Round
    )
    when (style) {
        RobotArmStyle.ROCKET_FINS -> drawCircle(WarmOrange, radius = r * 0.20f, center = Offset(handX, handY))
        RobotArmStyle.PAINT_ARMS -> drawCircle(Color(0xFFF472B6), radius = r * 0.20f, center = Offset(handX, handY))
        RobotArmStyle.SPRING_HANDS -> drawCircle(GoldenYellow, radius = r * 0.20f, center = Offset(handX, handY))
        RobotArmStyle.CLAW_ARMS -> drawCircle(secondary, radius = r * 0.20f, center = Offset(handX, handY))
    }
}
