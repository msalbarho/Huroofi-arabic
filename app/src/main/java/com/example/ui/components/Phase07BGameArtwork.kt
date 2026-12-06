package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.FishingBoatStyle
import com.example.game.FishingFishSpecies
import com.example.game.FishingLakeTheme
import com.example.game.FishingRodStyle
import com.example.game.MemoryCardBackStyle
import com.example.game.MemoryTheme
import com.example.game.RescueAnimalSpecies
import com.example.game.RescueEnvironment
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
import kotlin.math.cos
import kotlin.math.sin

// ---------------------------------------------------------------------------
// GAME 7: ANIMAL RESCUE VECTOR ARTWORK (8 Species + 4 Environments + Props)
// ---------------------------------------------------------------------------

@Composable
fun RescueAnimalCharacterCanvas(
    species: RescueAnimalSpecies,
    modifier: Modifier = Modifier,
    walkPhase: Float = 0f,
    isHappy: Boolean = false
) {
    Canvas(modifier = modifier) {
        drawRescueAnimalSpecies(species, walkPhase = walkPhase, isHappy = isHappy)
    }
}

fun DrawScope.drawRescueAnimalSpecies(
    species: RescueAnimalSpecies,
    walkPhase: Float = 0f,
    isHappy: Boolean = false
) {
    val cx = size.width * 0.5f
    val bob = if (isHappy) -size.height * 0.05f else sin(walkPhase * 2f * PI.toFloat()) * size.height * 0.025f
    val cy = size.height * 0.56f + bob
    val r = size.minDimension * 0.34f
    val ink = Color(0xFF1E293B)

    // Soft ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.14f),
        topLeft = Offset(cx - r * 0.72f, size.height * 0.84f),
        size = Size(r * 1.44f, size.height * 0.10f)
    )

    when (species) {
        RescueAnimalSpecies.DUCK -> {
            // Fluffy wing flap
            val wingAngle = if (isHappy) -18f else sin(walkPhase * 2f * PI.toFloat()) * 10f
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), GoldenYellow)),
                topLeft = Offset(cx - r * 0.76f, cy - r * 0.06f),
                size = Size(r * 1.42f, r * 0.84f)
            )
            rotate(wingAngle, pivot = Offset(cx - r * 0.10f, cy + r * 0.20f)) {
                drawOval(Color(0xFFF59E0B), topLeft = Offset(cx - r * 0.48f, cy + r * 0.04f), size = Size(r * 0.64f, r * 0.40f))
            }
            // Head & expressive eyes
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF9C3), GoldenYellow)), radius = r * 0.48f, center = Offset(cx + r * 0.36f, cy - r * 0.44f))
            drawOval(WarmOrange, topLeft = Offset(cx + r * 0.68f, cy - r * 0.48f), size = Size(r * 0.46f, r * 0.22f))
            drawCircle(ink, radius = r * 0.08f, center = Offset(cx + r * 0.48f, cy - r * 0.52f))
            drawCircle(CardWhite, radius = r * 0.03f, center = Offset(cx + r * 0.50f, cy - r * 0.54f))
            drawCircle(Color(0xFFF472B6).copy(alpha = 0.55f), radius = r * 0.09f, center = Offset(cx + r * 0.30f, cy - r * 0.34f))
        }

        RescueAnimalSpecies.BUNNY -> {
            // Tall ears
            drawOval(CardWhite, topLeft = Offset(cx - r * 0.46f, cy - r * 1.18f), size = Size(r * 0.30f, r * 0.72f))
            drawOval(CardWhite, topLeft = Offset(cx + r * 0.16f, cy - r * 1.18f), size = Size(r * 0.30f, r * 0.72f))
            drawOval(Color(0xFFF9A8D4), topLeft = Offset(cx - r * 0.38f, cy - r * 1.05f), size = Size(r * 0.16f, r * 0.50f))
            drawOval(Color(0xFFF9A8D4), topLeft = Offset(cx + r * 0.22f, cy - r * 1.05f), size = Size(r * 0.16f, r * 0.50f))
            // Cozy body & green adventure backpack
            drawOval(Color(0xFF86EFAC), topLeft = Offset(cx - r * 0.62f, cy + r * 0.06f), size = Size(r * 1.24f, r * 0.76f))
            drawCircle(CardWhite, radius = r * 0.56f, center = Offset(cx, cy - r * 0.18f))
            // Eyes, cheeks, nose
            drawCircle(ink, radius = r * 0.09f, center = Offset(cx - r * 0.22f, cy - r * 0.24f))
            drawCircle(ink, radius = r * 0.09f, center = Offset(cx + r * 0.22f, cy - r * 0.24f))
            drawCircle(CardWhite, radius = r * 0.035f, center = Offset(cx - r * 0.24f, cy - r * 0.27f))
            drawCircle(CardWhite, radius = r * 0.035f, center = Offset(cx + r * 0.20f, cy - r * 0.27f))
            drawCircle(Color(0xFFEC4899), radius = r * 0.08f, center = Offset(cx, cy - r * 0.08f))
            drawCircle(Color(0xFFFBCFE8), radius = r * 0.11f, center = Offset(cx - r * 0.32f, cy - r * 0.06f))
            drawCircle(Color(0xFFFBCFE8), radius = r * 0.11f, center = Offset(cx + r * 0.32f, cy - r * 0.06f))
        }

        RescueAnimalSpecies.CAT -> {
            val orangeBody = Color(0xFFFB923C)
            val cream = Color(0xFFFFEDD5)
            // Curled tail
            drawArc(
                color = orangeBody,
                startAngle = -60f,
                sweepAngle = 190f,
                useCenter = false,
                topLeft = Offset(cx + r * 0.36f, cy - r * 0.10f),
                size = Size(r * 0.60f, r * 0.68f),
                style = Stroke(width = r * 0.16f, cap = StrokeCap.Round)
            )
            // Body & ears
            drawOval(orangeBody, topLeft = Offset(cx - r * 0.56f, cy + r * 0.02f), size = Size(r * 1.12f, r * 0.78f))
            val leftEar = Path().apply { moveTo(cx - r * 0.48f, cy - r * 0.36f); lineTo(cx - r * 0.54f, cy - r * 0.96f); lineTo(cx - r * 0.08f, cy - r * 0.62f); close() }
            val rightEar = Path().apply { moveTo(cx + r * 0.48f, cy - r * 0.36f); lineTo(cx + r * 0.54f, cy - r * 0.96f); lineTo(cx + r * 0.08f, cy - r * 0.62f); close() }
            drawPath(leftEar, orangeBody)
            drawPath(rightEar, orangeBody)
            drawCircle(orangeBody, radius = r * 0.54f, center = Offset(cx, cy - r * 0.22f))
            drawOval(cream, topLeft = Offset(cx - r * 0.32f, cy - r * 0.16f), size = Size(r * 0.64f, r * 0.38f))
            drawCircle(ink, radius = r * 0.08f, center = Offset(cx - r * 0.22f, cy - r * 0.28f))
            drawCircle(ink, radius = r * 0.08f, center = Offset(cx + r * 0.22f, cy - r * 0.28f))
            drawCircle(Color(0xFFEC4899), radius = r * 0.07f, center = Offset(cx, cy - r * 0.10f))
        }

        RescueAnimalSpecies.BIRD -> {
            val flap = if (isHappy) -22f else sin(walkPhase * 2f * PI.toFloat()) * 16f
            drawCircle(Brush.radialGradient(listOf(Color(0xFF7DD3FC), SkyBlue)), radius = r * 0.64f, center = Offset(cx, cy - r * 0.08f))
            drawOval(CardWhite, topLeft = Offset(cx - r * 0.34f, cy + r * 0.06f), size = Size(r * 0.68f, r * 0.46f))
            rotate(flap, pivot = Offset(cx - r * 0.34f, cy - r * 0.08f)) {
                drawOval(DeepBlue, topLeft = Offset(cx - r * 0.84f, cy - r * 0.22f), size = Size(r * 0.56f, r * 0.32f))
            }
            // Beak
            val beak = Path().apply { moveTo(cx + r * 0.52f, cy - r * 0.18f); lineTo(cx + r * 0.90f, cy - r * 0.06f); lineTo(cx + r * 0.52f, cy + r * 0.06f); close() }
            drawPath(beak, GoldenYellow)
            drawCircle(ink, radius = r * 0.09f, center = Offset(cx + r * 0.28f, cy - r * 0.22f))
            drawCircle(CardWhite, radius = r * 0.03f, center = Offset(cx + r * 0.30f, cy - r * 0.24f))
        }

        RescueAnimalSpecies.TURTLE -> {
            // Cute smiling green turtle
            drawCircle(FreshGreen, radius = r * 0.30f, center = Offset(cx + r * 0.72f, cy + r * 0.02f))
            drawCircle(ink, radius = r * 0.06f, center = Offset(cx + r * 0.80f, cy - r * 0.05f))
            drawCircle(Color(0xFF86EFAC), radius = r * 0.18f, center = Offset(cx - r * 0.42f, cy + r * 0.58f))
            drawCircle(Color(0xFF86EFAC), radius = r * 0.18f, center = Offset(cx + r * 0.32f, cy + r * 0.58f))
            drawArc(
                brush = Brush.verticalGradient(listOf(Color(0xFF15803D), Color(0xFF065F46))),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r * 0.82f, cy - r * 0.52f),
                size = Size(r * 1.48f, r * 1.62f)
            )
            // Shell pattern
            drawCircle(GoldenYellow.copy(alpha = 0.72f), radius = r * 0.20f, center = Offset(cx - r * 0.08f, cy - r * 0.08f))
            drawCircle(GoldenYellow.copy(alpha = 0.55f), radius = r * 0.14f, center = Offset(cx - r * 0.42f, cy + r * 0.06f))
            drawCircle(GoldenYellow.copy(alpha = 0.55f), radius = r * 0.14f, center = Offset(cx + r * 0.28f, cy + r * 0.06f))
        }

        RescueAnimalSpecies.ELEPHANT -> {
            val blueEle = Color(0xFF60A5FA)
            val earPink = Color(0xFFFBCFE8)
            // Ears
            drawOval(blueEle, topLeft = Offset(cx - r * 0.96f, cy - r * 0.56f), size = Size(r * 0.62f, r * 0.82f))
            drawOval(earPink, topLeft = Offset(cx - r * 0.82f, cy - r * 0.42f), size = Size(r * 0.36f, r * 0.54f))
            drawOval(blueEle, topLeft = Offset(cx + r * 0.34f, cy - r * 0.56f), size = Size(r * 0.62f, r * 0.82f))
            drawOval(earPink, topLeft = Offset(cx + r * 0.46f, cy - r * 0.42f), size = Size(r * 0.36f, r * 0.54f))
            // Head
            drawCircle(Brush.radialGradient(listOf(Color(0xFF93C5FD), blueEle)), radius = r * 0.62f, center = Offset(cx, cy - r * 0.12f))
            // Trunk curl
            drawArc(
                color = blueEle,
                startAngle = 0f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.10f, cy - r * 0.02f),
                size = Size(r * 0.44f, r * 0.66f),
                style = Stroke(width = r * 0.22f, cap = StrokeCap.Round)
            )
            drawCircle(ink, radius = r * 0.08f, center = Offset(cx - r * 0.24f, cy - r * 0.24f))
            drawCircle(ink, radius = r * 0.08f, center = Offset(cx + r * 0.24f, cy - r * 0.24f))
        }

        RescueAnimalSpecies.SHEEP -> {
            val fleece = Color(0xFFF8FAFC)
            // Fluffy wool cloud
            for (i in 0 until 8) {
                val a = i * (2f * PI.toFloat() / 8f)
                drawCircle(fleece, radius = r * 0.36f, center = Offset(cx + cos(a) * r * 0.46f, cy + sin(a) * r * 0.34f))
            }
            drawCircle(fleece, radius = r * 0.54f, center = Offset(cx, cy))
            // Ears & cute cream face
            drawOval(Color(0xFFFDE68A), topLeft = Offset(cx - r * 0.58f, cy - r * 0.28f), size = Size(r * 0.30f, r * 0.18f))
            drawOval(Color(0xFFFDE68A), topLeft = Offset(cx + r * 0.28f, cy - r * 0.28f), size = Size(r * 0.30f, r * 0.18f))
            drawOval(Color(0xFFFEF3C7), topLeft = Offset(cx - r * 0.36f, cy - r * 0.30f), size = Size(r * 0.72f, r * 0.64f))
            drawCircle(ink, radius = r * 0.075f, center = Offset(cx - r * 0.16f, cy - r * 0.06f))
            drawCircle(ink, radius = r * 0.075f, center = Offset(cx + r * 0.16f, cy - r * 0.06f))
            drawCircle(Color(0xFFEC4899), radius = r * 0.07f, center = Offset(cx, cy + r * 0.10f))
        }

        RescueAnimalSpecies.MONKEY -> {
            val fur = Color(0xFFB45309)
            val tan = Color(0xFFFDE68A)
            // Tail
            drawArc(
                color = fur,
                startAngle = -50f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(cx + r * 0.42f, cy - r * 0.10f),
                size = Size(r * 0.56f, r * 0.64f),
                style = Stroke(width = r * 0.14f, cap = StrokeCap.Round)
            )
            // Ears
            drawCircle(fur, radius = r * 0.24f, center = Offset(cx - r * 0.56f, cy - r * 0.24f))
            drawCircle(tan, radius = r * 0.14f, center = Offset(cx - r * 0.56f, cy - r * 0.24f))
            drawCircle(fur, radius = r * 0.24f, center = Offset(cx + r * 0.56f, cy - r * 0.24f))
            drawCircle(tan, radius = r * 0.14f, center = Offset(cx + r * 0.56f, cy - r * 0.24f))
            // Body & Face
            drawOval(fur, topLeft = Offset(cx - r * 0.48f, cy + r * 0.12f), size = Size(r * 0.96f, r * 0.68f))
            drawCircle(fur, radius = r * 0.54f, center = Offset(cx, cy - r * 0.22f))
            drawOval(tan, topLeft = Offset(cx - r * 0.40f, cy - r * 0.20f), size = Size(r * 0.80f, r * 0.52f))
            drawCircle(ink, radius = r * 0.075f, center = Offset(cx - r * 0.18f, cy - r * 0.28f))
            drawCircle(ink, radius = r * 0.075f, center = Offset(cx + r * 0.18f, cy - r * 0.28f))
            drawArc(
                color = ink,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.18f, cy - r * 0.04f),
                size = Size(r * 0.36f, r * 0.22f),
                style = Stroke(width = r * 0.06f, cap = StrokeCap.Round)
            )
        }
    }

    if (isHappy) {
        drawCircle(GoldenYellow, radius = r * 0.11f, center = Offset(cx - r * 0.82f, cy - r * 0.72f))
        drawCircle(CheerfulRed.copy(alpha = 0.75f), radius = r * 0.09f, center = Offset(cx + r * 0.84f, cy - r * 0.66f))
    }
}

@Composable
fun RescueBridgeAndBrookCanvas(
    planksPlaced: Int,
    requiredPlanks: Int,
    environment: RescueEnvironment,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Brook water band
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(SkyBlueLight, Color(0xFF0284C7))),
            topLeft = Offset(w * 0.26f, h * 0.12f),
            size = Size(w * 0.48f, h * 0.80f),
            cornerRadius = CornerRadius(18f)
        )
        // Left and right wooden piers
        drawRoundRect(Color(0xFF92400E), topLeft = Offset(0f, h * 0.28f), size = Size(w * 0.28f, h * 0.48f), cornerRadius = CornerRadius(14f))
        drawRoundRect(Color(0xFF92400E), topLeft = Offset(w * 0.72f, h * 0.28f), size = Size(w * 0.28f, h * 0.48f), cornerRadius = CornerRadius(14f))
        // Bridge rails
        drawLine(Color(0xFFB45309), Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.24f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(Color(0xFFB45309), Offset(w * 0.24f, h * 0.78f), Offset(w * 0.76f, h * 0.78f), strokeWidth = 8f, cap = StrokeCap.Round)
        // Placed planks
        val slots = requiredPlanks.coerceAtLeast(1)
        val spanW = w * 0.46f / slots
        for (i in 0 until slots) {
            val left = w * 0.27f + i * spanW + 4f
            if (i < planksPlaced) {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFBBF24), Color(0xFFD97706))),
                    topLeft = Offset(left, h * 0.28f),
                    size = Size(spanW - 8f, h * 0.48f),
                    cornerRadius = CornerRadius(10f)
                )
            } else {
                drawRoundRect(
                    color = CardWhite.copy(alpha = 0.55f),
                    topLeft = Offset(left, h * 0.28f),
                    size = Size(spanW - 8f, h * 0.48f),
                    cornerRadius = CornerRadius(10f),
                    style = Stroke(width = 4f)
                )
            }
        }
        // Flowers on banks
        drawCircle(Color(environment.grassHex), radius = 14f, center = Offset(w * 0.08f, h * 0.16f))
        drawCircle(GoldenYellow, radius = 8f, center = Offset(w * 0.90f, h * 0.18f))
    }
}

@Composable
fun RescueDoorCanvas(
    label: String,
    isOpen: Boolean,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Frame
        drawRoundRect(
            color = if (isHighlighted) ButtonGoldTop else Color(0xFF78350F),
            topLeft = Offset(w * 0.08f, h * 0.06f),
            size = Size(w * 0.84f, h * 0.90f),
            cornerRadius = CornerRadius(w * 0.22f)
        )
        // Interior glow when opened
        if (isOpen) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFEF9C3), ButtonGoldTop)),
                topLeft = Offset(w * 0.16f, h * 0.14f),
                size = Size(w * 0.68f, h * 0.78f),
                cornerRadius = CornerRadius(w * 0.16f)
            )
        } else {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFD97706), Color(0xFF92400E))),
                topLeft = Offset(w * 0.15f, h * 0.13f),
                size = Size(w * 0.70f, h * 0.78f),
                cornerRadius = CornerRadius(w * 0.16f)
            )
            // Gold doorknob
            drawCircle(GoldenYellow, radius = w * 0.07f, center = Offset(w * 0.70f, h * 0.56f))
        }
    }
}

// ---------------------------------------------------------------------------
// GAME 8: MAGIC MEMORY VECTOR ARTWORK (4 Card Backs + Enchanted Theme Sparkles)
// ---------------------------------------------------------------------------

@Composable
fun MagicMemoryCardBackCanvas(
    style: MemoryCardBackStyle,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val primary = Color(style.primaryHex)
        val accent = Color(style.accentHex)

        drawRoundRect(
            brush = Brush.verticalGradient(listOf(primary, primary.copy(alpha = 0.82f))),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(24f)
        )
        drawRoundRect(
            color = accent.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.08f, h * 0.07f),
            size = Size(w * 0.84f, h * 0.86f),
            cornerRadius = CornerRadius(18f),
            style = Stroke(width = 3.5f)
        )

        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = size.minDimension * 0.24f

        when (style) {
            MemoryCardBackStyle.STARRY_BLUE -> {
                drawCircle(accent, radius = r, center = Offset(cx, cy))
                drawCircle(primary, radius = r * 0.42f, center = Offset(cx, cy))
                drawCircle(CardWhite.copy(alpha = 0.75f), radius = r * 0.22f, center = Offset(cx - r * 1.15f, cy - r * 1.15f))
                drawCircle(CardWhite.copy(alpha = 0.75f), radius = r * 0.22f, center = Offset(cx + r * 1.15f, cy + r * 1.15f))
            }
            MemoryCardBackStyle.ROYAL_GARDEN -> {
                for (i in 0 until 6) {
                    val a = i * (2f * PI.toFloat() / 6f)
                    drawCircle(accent, radius = r * 0.48f, center = Offset(cx + cos(a) * r * 0.66f, cy + sin(a) * r * 0.66f))
                }
                drawCircle(GoldenYellow, radius = r * 0.46f, center = Offset(cx, cy))
            }
            MemoryCardBackStyle.ANIMAL_PAWS -> {
                drawOval(accent, topLeft = Offset(cx - r * 0.58f, cy - r * 0.16f), size = Size(r * 1.16f, r * 0.86f))
                drawCircle(accent, radius = r * 0.26f, center = Offset(cx - r * 0.54f, cy - r * 0.54f))
                drawCircle(accent, radius = r * 0.26f, center = Offset(cx, cy - r * 0.74f))
                drawCircle(accent, radius = r * 0.26f, center = Offset(cx + r * 0.54f, cy - r * 0.54f))
            }
            MemoryCardBackStyle.GOLDEN_CROWN -> {
                val crown = Path().apply {
                    moveTo(cx - r * 0.88f, cy + r * 0.48f)
                    lineTo(cx - r * 0.96f, cy - r * 0.42f)
                    lineTo(cx - r * 0.42f, cy + r * 0.04f)
                    lineTo(cx, cy - r * 0.64f)
                    lineTo(cx + r * 0.42f, cy + r * 0.04f)
                    lineTo(cx + r * 0.96f, cy - r * 0.42f)
                    lineTo(cx + r * 0.88f, cy + r * 0.48f)
                    close()
                }
                drawPath(crown, accent)
                drawCircle(CheerfulRed, radius = r * 0.16f, center = Offset(cx, cy + r * 0.12f))
            }
        }
    }
}

@Composable
fun MagicMemorySparklesCanvas(
    theme: MemoryTheme,
    sparklePhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val accent = Color(theme.secondaryHex)
        val count = 16
        for (i in 0 until count) {
            val fx = ((i * 0.19f + 0.07f) % 0.92f) * size.width
            val fy = ((i * 0.23f + sparklePhase * 0.35f) % 0.94f) * size.height
            val rad = 4f + (i % 4) * 2.5f
            drawCircle(
                color = if (i % 2 == 0) GoldenYellow.copy(alpha = 0.26f) else accent.copy(alpha = 0.22f),
                radius = rad,
                center = Offset(fx, fy)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// GAME 9: LETTER FISHING VECTOR ARTWORK (4 Lakes, 4 Boats, 3 Rods, 5 Fish)
// ---------------------------------------------------------------------------

@Composable
fun FishingLakeWaterCanvas(
    lake: FishingLakeTheme,
    wavePhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val surface = Color(lake.surfaceHex)
        val deep = Color(lake.deepHex)

        // Multi-layer gradient lake depth
        drawRect(
            brush = Brush.verticalGradient(
                listOf(surface.copy(alpha = 0.72f), surface.copy(alpha = 0.88f), deep.copy(alpha = 0.94f))
            )
        )

        // Soft underwater sun rays
        for (i in 0 until 3) {
            val rayX = w * (0.18f + i * 0.28f + sin(wavePhase * 2f * PI.toFloat() + i) * 0.03f)
            val ray = Path().apply {
                moveTo(rayX, 0f)
                lineTo(rayX + w * 0.12f, 0f)
                lineTo(rayX + w * 0.28f, h)
                lineTo(rayX - w * 0.04f, h)
                close()
            }
            drawPath(ray, CardWhite.copy(alpha = 0.09f))
        }

        // Gentle undulating underwater plants along bottom
        for (p in 0 until 5) {
            val bx = w * (0.10f + p * 0.20f)
            val sway = sin(wavePhase * 2f * PI.toFloat() + p * 1.1f) * 14f
            val weed = Path().apply {
                moveTo(bx, h)
                quadraticTo(bx + sway, h * 0.84f, bx + sway * 1.3f, h * 0.72f)
                quadraticTo(bx + 18f, h * 0.84f, bx + 16f, h)
                close()
            }
            drawPath(weed, Color(0xFF10B981).copy(alpha = 0.48f))
        }

        // Translucent rising bubbles
        for (b in 0 until 10) {
            val bx = w * ((b * 0.13f + 0.06f) % 0.92f)
            val by = h * (1f - ((b * 0.17f + wavePhase) % 0.95f))
            drawCircle(
                color = CardWhite.copy(alpha = 0.34f),
                radius = 5f + (b % 3) * 3f,
                center = Offset(bx, by),
                style = Stroke(width = 2f)
            )
        }

        // Water surface wave crest
        val waveY = h * 0.14f
        val crest = Path().apply {
            moveTo(0f, waveY)
            for (step in 0..8) {
                val x = w * step / 8f
                val y = waveY + sin(wavePhase * 2f * PI.toFloat() + step * 0.9f) * 7f
                lineTo(x, y)
            }
            lineTo(w, 0f)
            lineTo(0f, 0f)
            close()
        }
        drawPath(crest, CardWhite.copy(alpha = 0.16f))
    }
}

@Composable
fun FishingBoatCanvas(
    boat: FishingBoatStyle,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val hull = Color(boat.hullHex)
        val trim = Color(boat.trimHex)

        // Sail / Canopy / Periscope
        if (boat == FishingBoatStyle.SUBMARINE_BOAT) {
            drawRoundRect(hull, topLeft = Offset(w * 0.38f, h * 0.12f), size = Size(w * 0.24f, h * 0.34f), cornerRadius = CornerRadius(12f))
            drawCircle(trim, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.58f))
        } else {
            // Mast & sail
            drawLine(Color(0xFF78350F), Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.56f), strokeWidth = 6f, cap = StrokeCap.Round)
            val sail = Path().apply {
                moveTo(w * 0.50f, h * 0.10f)
                lineTo(w * 0.78f, h * 0.42f)
                lineTo(w * 0.50f, h * 0.46f)
                close()
            }
            drawPath(sail, trim)
        }

        // Cute Buddy Head inside boat
        drawCircle(CardWhite, radius = w * 0.11f, center = Offset(w * 0.34f, h * 0.44f))
        drawCircle(Color(0xFF1E293B), radius = w * 0.025f, center = Offset(w * 0.37f, h * 0.43f))

        // Rounded boat hull
        val boatPath = Path().apply {
            moveTo(w * 0.12f, h * 0.54f)
            lineTo(w * 0.88f, h * 0.54f)
            quadraticTo(w * 0.78f, h * 0.88f, w * 0.50f, h * 0.88f)
            quadraticTo(w * 0.22f, h * 0.88f, w * 0.12f, h * 0.54f)
            close()
        }
        drawPath(boatPath, hull)
        drawLine(trim, Offset(w * 0.16f, h * 0.62f), Offset(w * 0.84f, h * 0.62f), strokeWidth = 5f, cap = StrokeCap.Round)
    }
}

@Composable
fun FishingFishCanvas(
    species: FishingFishSpecies,
    facingRight: Boolean,
    swimPhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bodyColor = Color(species.bodyHex)
        val finColor = Color(species.finHex)
        val bellyColor = Color(species.bellyHex)

        val dir = if (facingRight) 1f else -1f
        val cx = w * 0.5f
        val cy = h * 0.52f
        val rx = w * 0.30f
        val ry = h * 0.28f
        val tailWag = sin(swimPhase * 2f * PI.toFloat()) * h * 0.06f

        // Tail Fin
        val tail = Path().apply {
            moveTo(cx - dir * rx * 0.82f, cy)
            lineTo(cx - dir * rx * 1.48f, cy - ry * 0.92f + tailWag)
            lineTo(cx - dir * rx * 1.28f, cy)
            lineTo(cx - dir * rx * 1.48f, cy + ry * 0.92f + tailWag)
            close()
        }
        drawPath(tail, finColor)

        // Dorsal Top Fin
        val dorsal = Path().apply {
            moveTo(cx - dir * rx * 0.22f, cy - ry * 0.82f)
            quadraticTo(cx, cy - ry * 1.38f, cx + dir * rx * 0.28f, cy - ry * 0.80f)
            close()
        }
        drawPath(dorsal, finColor)

        // Rounded sleek fish body (not a plain circle!)
        drawOval(
            brush = Brush.verticalGradient(listOf(bodyColor, bellyColor)),
            topLeft = Offset(cx - rx, cy - ry),
            size = Size(rx * 2f, ry * 2f)
        )
        drawOval(
            color = CardWhite.copy(alpha = 0.24f),
            topLeft = Offset(cx - rx * 0.5f, cy - ry * 0.72f),
            size = Size(rx * 0.9f, ry * 0.42f)
        )

        // Expressive eye
        val eyeX = cx + dir * rx * 0.55f
        val eyeY = cy - ry * 0.16f
        drawCircle(CardWhite, radius = ry * 0.28f, center = Offset(eyeX, eyeY))
        drawCircle(Color(0xFF0F172A), radius = ry * 0.14f, center = Offset(eyeX + dir * ry * 0.05f, eyeY))
        drawCircle(CardWhite, radius = ry * 0.05f, center = Offset(eyeX - dir * ry * 0.02f, eyeY - ry * 0.06f))
    }
}

fun DrawScope.drawFishingRodOverlay(
    rodStyle: FishingRodStyle,
    anchorNormalized: Offset,
    lureNormalized: Offset
) {
    val start = Offset(size.width * anchorNormalized.x, size.height * anchorNormalized.y)
    val end = Offset(size.width * lureNormalized.x, size.height * lureNormalized.y)
    val rodTip = Offset(
        start.x + (end.x - start.x) * 0.28f,
        (start.y - size.height * 0.08f).coerceAtLeast(12f)
    )
    // Bamboo / Starlight / Rainbow Rod handle to tip
    drawLine(
        color = Color(rodStyle.rodHex),
        start = start,
        end = rodTip,
        strokeWidth = 10f,
        cap = StrokeCap.Round
    )
    // Curved fishing line from tip to lure/net
    val linePath = Path().apply {
        moveTo(rodTip.x, rodTip.y)
        quadraticTo(
            (rodTip.x + end.x) * 0.5f,
            (rodTip.y + end.y) * 0.42f,
            end.x,
            end.y
        )
    }
    drawPath(
        path = linePath,
        color = CardWhite.copy(alpha = 0.85f),
        style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Lure or Circular Landing Net
    if (rodStyle == FishingRodStyle.RAINBOW_NET) {
        drawCircle(Color(rodStyle.lureHex).copy(alpha = 0.26f), radius = 34f, center = end)
        drawCircle(Color(rodStyle.lureHex), radius = 34f, center = end, style = Stroke(width = 5f))
    } else {
        drawCircle(Color(rodStyle.lureHex), radius = 16f, center = end)
        drawCircle(CardWhite, radius = 6f, center = Offset(end.x - 4f, end.y - 4f))
    }
}
