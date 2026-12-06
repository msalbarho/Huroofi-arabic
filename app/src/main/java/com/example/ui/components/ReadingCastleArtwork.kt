package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.reading.CartoonSceneKind
import com.example.reading.CartoonSceneSpec
import com.example.reading.MaddKind
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.MeadowHighlight
import com.example.ui.theme.MeadowMid
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.VibrantPink
import com.example.ui.theme.WarmOrange
import kotlin.math.cos
import kotlin.math.sin

/**
 * 2.5D Illustrated Reading Castle Facade with towers, stone bridge, books, and butterflies.
 */
@Composable
fun ReadingCastleHeroCanvas(modifier: Modifier = Modifier) {
    val animationsActive = LocalAnimationsActive.current
    val phase = if (animationsActive) {
        val inf = rememberInfiniteTransition(label = "castle_hero")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
            label = "castle_phase"
        )
        p
    } else 0.2f

    Canvas(modifier = modifier.semantics { contentDescription = "قَلْعَةُ الْقِرَاءَةِ" }) {
        val w = size.width
        val h = size.height

        // Twilight storybook sky glow
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF312E81), Color(0xFF6366F1), Color(0xFFBAE6FD))
            ),
            cornerRadius = CornerRadius(24f)
        )

        // Glowing moon & floating stars
        drawCircle(GoldenYellow.copy(alpha = 0.25f), radius = w * 0.10f, center = Offset(w * 0.14f, h * 0.24f))
        drawCircle(ButtonGoldTop, radius = w * 0.055f, center = Offset(w * 0.14f, h * 0.24f))

        val starPositions = listOf(0.28f to 0.18f, 0.72f to 0.16f, 0.86f to 0.28f, 0.48f to 0.11f)
        starPositions.forEachIndexed { idx, (sx, sy) ->
            val twinkle = 0.55f + 0.45f * sin((phase * 6.28f) + idx)
            drawCircle(
                color = GoldenYellow.copy(alpha = twinkle.coerceIn(0.2f, 1f)),
                radius = 4f + (idx % 2) * 2f,
                center = Offset(w * sx, h * sy)
            )
        }

        // Rolling green castle garden hill
        drawOval(
            brush = Brush.verticalGradient(listOf(MeadowHighlight, MeadowMid)),
            topLeft = Offset(-w * 0.1f, h * 0.68f),
            size = Size(w * 1.2f, h * 0.50f)
        )

        // Stone bridge leading into golden castle gate
        drawRoundRect(
            color = Color(0xFFFDE68A),
            topLeft = Offset(w * 0.40f, h * 0.72f),
            size = Size(w * 0.20f, h * 0.28f),
            cornerRadius = CornerRadius(8f)
        )

        // Left & right fairytale castle towers
        val leftTowerX = w * 0.22f
        val rightTowerX = w * 0.66f
        val towerW = w * 0.12f
        listOf(leftTowerX, rightTowerX).forEach { tx ->
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFF5F3FF), Color(0xFFDDD6FE))),
                topLeft = Offset(tx, h * 0.30f),
                size = Size(towerW, h * 0.48f),
                cornerRadius = CornerRadius(6f)
            )
            val spire = Path().apply {
                moveTo(tx - towerW * 0.15f, h * 0.31f)
                lineTo(tx + towerW * 0.5f, h * 0.12f)
                lineTo(tx + towerW * 1.15f, h * 0.31f)
                close()
            }
            drawPath(spire, Brush.verticalGradient(listOf(VibrantPink, DeepPurple)))
            drawCircle(ButtonGoldTop, radius = 4f, center = Offset(tx + towerW * 0.5f, h * 0.11f))
        }

        // Central keep & sunlit reading dome
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEDE9FE))),
            topLeft = Offset(w * 0.34f, h * 0.24f),
            size = Size(w * 0.32f, h * 0.54f),
            cornerRadius = CornerRadius(12f)
        )
        val centerRoof = Path().apply {
            moveTo(w * 0.31f, h * 0.26f)
            lineTo(w * 0.50f, h * 0.06f)
            lineTo(w * 0.69f, h * 0.26f)
            close()
        }
        drawPath(centerRoof, Brush.verticalGradient(listOf(Color(0xFF38BDF8), DeepBlue)))

        // Grand arched castle gate with golden doorway
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(ButtonGoldTop, WarmOrange)),
            topLeft = Offset(w * 0.43f, h * 0.48f),
            size = Size(w * 0.14f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.07f)
        )
        // Open book crest above gate
        drawRoundRect(
            color = CardWhite,
            topLeft = Offset(w * 0.445f, h * 0.32f),
            size = Size(w * 0.11f, h * 0.08f),
            cornerRadius = CornerRadius(4f)
        )
        drawLine(
            color = DeepPurple,
            start = Offset(w * 0.50f, h * 0.325f),
            end = Offset(w * 0.50f, h * 0.395f),
            strokeWidth = 2.5f
        )

        // Drifting butterflies in castle garden
        val bX = w * (0.16f + 0.06f * sin(phase * 6.28f))
        drawCircle(VibrantPink, radius = 5f, center = Offset(bX - 4f, h * 0.72f))
        drawCircle(GoldenYellow, radius = 5f, center = Offset(bX + 4f, h * 0.72f))
    }
}

/**
 * 2.5D Room Tower Arch Door that opens smoothly when selected/entered.
 */
@Composable
fun ReadingCastleDoorIcon(
    accentColor: Color,
    isOpen: Boolean,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val openFraction by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(360, easing = FastOutSlowInEasing),
        label = "door_open"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Turret wall backdrop
        drawRoundRect(
            color = accentColor.copy(alpha = 0.22f),
            topLeft = Offset(w * 0.08f, h * 0.14f),
            size = Size(w * 0.84f, h * 0.82f),
            cornerRadius = CornerRadius(w * 0.18f)
        )
        // Glowing interior reveal behind door
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(ButtonGoldTop.copy(alpha = 0.85f), CardWhite)),
            topLeft = Offset(w * 0.24f, h * 0.24f),
            size = Size(w * 0.52f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.26f)
        )
        // Door leaves swinging open sideways
        val leafWidth = (w * 0.26f) * (1f - openFraction * 0.78f)
        drawRoundRect(
            color = accentColor,
            topLeft = Offset(w * 0.24f, h * 0.26f),
            size = Size(leafWidth, h * 0.66f),
            cornerRadius = CornerRadius(6f)
        )
        drawRoundRect(
            color = accentColor.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.76f - leafWidth, h * 0.26f),
            size = Size(leafWidth, h * 0.66f),
            cornerRadius = CornerRadius(6f)
        )
        // Golden frame arch
        drawRoundRect(
            color = ButtonGoldTop,
            topLeft = Offset(w * 0.22f, h * 0.24f),
            size = Size(w * 0.56f, h * 0.70f),
            cornerRadius = CornerRadius(w * 0.28f),
            style = Stroke(width = 3.5f)
        )
    }
}

/**
 * Animated visual length comparator for Short vowel vs Long Madd vowel (visual pedagogical aid only).
 */
@Composable
fun MaddSoundWaveVisualizer(
    shortLabel: String,
    longLabel: String,
    maddKind: MaddKind,
    highlightLong: Boolean,
    modifier: Modifier = Modifier
) {
    val animationsActive = LocalAnimationsActive.current
    val pulse = if (animationsActive) {
        val inf = rememberInfiniteTransition(label = "madd_wave")
        val v by inf.animateFloat(
            initialValue = 0.65f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "madd_pulse"
        )
        v
    } else 0.85f

    val maddColor = Color(maddKind.colorHex)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardWhite.copy(alpha = 0.94f))
            .border(2.dp, maddColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "قَصِيرٌ: $shortLabel",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = DeepBlue
            )
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(DeepBlue.copy(alpha = if (!highlightLong) 0.9f else 0.4f))
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "مَدٌّ طَوِيلٌ: $longLabel",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = maddColor
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(maddColor.copy(alpha = if (highlightLong) pulse else 0.55f))
            )
        }
    }
}

/**
 * Animated RTL syllable merge visualizer: shows syllables side-by-side then fused cleanly into the word.
 */
@Composable
fun SyllableMagnetMergeBar(
    syllablesRightToLeft: List<String>,
    assembledWord: String,
    isMerged: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = if (isMerged) Color(0xFFECFDF5) else CardWhite,
        border = androidx.compose.foundation.BorderStroke(
            2.dp,
            if (isMerged) FreshGreen else DeepPurple.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!isMerged) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    syllablesRightToLeft.forEach { seg ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(DeepPurple.copy(alpha = 0.12f))
                                .border(1.5.dp, DeepPurple, RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = seg,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepPurple
                            )
                        }
                    }
                }
            }
            Text(
                text = if (isMerged) assembledWord else "ادْمِجْهَا -> $assembledWord",
                fontSize = if (isMerged) 36.sp else 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isMerged) FreshGreen else DeepBlue,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Dedicated multi-layered Compose Canvas cartoon scene renderer for Reading & Comprehension Rooms.
 * Zero emojis — every CartoonSceneKind renders a clear, readable cartoon scene.
 */
@Composable
fun CartoonSceneIllustration(
    spec: CartoonSceneSpec,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .semantics { contentDescription = spec.descriptionAr }
    ) {
        val w = size.width
        val h = size.height

        // Pleasant sky/backdrop
        val isNight = spec.kind == CartoonSceneKind.MOON_IN_NIGHT_SKY
        drawRect(
            brush = Brush.verticalGradient(
                if (isNight) listOf(Color(0xFF1E1B4B), Color(0xFF312E81))
                else listOf(SkyBlueLight.copy(alpha = 0.85f), Color(0xFFF0FDF4))
            )
        )

        // Ground strip
        if (spec.kind != CartoonSceneKind.FISH_IN_SEA && !isNight) {
            drawRect(
                color = MeadowHighlight.copy(alpha = 0.8f),
                topLeft = Offset(0f, h * 0.72f),
                size = Size(w, h * 0.28f)
            )
        }

        when (spec.kind) {
            CartoonSceneKind.CAT_ON_CHAIR -> {
                drawCartoonChair(w * 0.50f, h * 0.64f, w * 0.34f, h * 0.34f)
                drawCartoonCat(w * 0.50f, h * 0.44f, w * 0.14f, Color(0xFFFB923C))
            }
            CartoonSceneKind.CAT_UNDER_CHAIR -> {
                drawCartoonChair(w * 0.50f, h * 0.48f, w * 0.38f, h * 0.40f)
                drawCartoonCat(w * 0.50f, h * 0.72f, w * 0.11f, Color(0xFFFB923C))
            }
            CartoonSceneKind.TWO_CATS_IN_GARDEN -> {
                drawCartoonFlower(w * 0.18f, h * 0.74f, VibrantPink)
                drawCartoonFlower(w * 0.82f, h * 0.74f, GoldenYellow)
                drawCartoonCat(w * 0.36f, h * 0.66f, w * 0.11f, Color(0xFFFB923C))
                drawCartoonCat(w * 0.66f, h * 0.66f, w * 0.11f, Color(0xFF94A3B8))
            }
            CartoonSceneKind.THREE_BIRDS_ON_TREE -> {
                drawCartoonTree(w * 0.50f, h * 0.54f, w * 0.42f, h * 0.52f)
                drawCartoonBird(w * 0.36f, h * 0.36f, w * 0.06f, SkyBlue)
                drawCartoonBird(w * 0.50f, h * 0.26f, w * 0.06f, GoldenYellow)
                drawCartoonBird(w * 0.64f, h * 0.36f, w * 0.06f, VibrantPink)
            }
            CartoonSceneKind.BOY_READING_BOOK -> {
                drawCartoonKid(w * 0.50f, h * 0.50f, w * 0.16f, Color(0xFF3B82F6), false)
                drawRoundRect(CardWhite, Offset(w * 0.38f, h * 0.60f), Size(w * 0.24f, h * 0.15f), CornerRadius(6f))
                drawLine(DeepBlue, Offset(w * 0.50f, h * 0.61f), Offset(w * 0.50f, h * 0.74f), 3f)
            }
            CartoonSceneKind.GIRL_DRINKING_WATER -> {
                drawCartoonKid(w * 0.46f, h * 0.50f, w * 0.16f, VibrantPink, true)
                drawRoundRect(SkyBlue, Offset(w * 0.60f, h * 0.54f), Size(w * 0.10f, h * 0.16f), CornerRadius(5f))
            }
            CartoonSceneKind.GIRL_WATERING_ROSE -> {
                drawCartoonKid(w * 0.34f, h * 0.54f, w * 0.15f, VibrantPink, true)
                drawCartoonFlower(w * 0.72f, h * 0.66f, Color(0xFFE11D48))
                drawLine(SkyBlue, Offset(w * 0.48f, h * 0.52f), Offset(w * 0.66f, h * 0.62f), 4f)
            }
            CartoonSceneKind.BOY_PLAYING_BALL -> {
                drawCartoonKid(w * 0.38f, h * 0.54f, w * 0.15f, FreshGreen, false)
                drawCircle(CardWhite, radius = w * 0.10f, center = Offset(w * 0.68f, h * 0.68f))
                drawCircle(DeepBlue, radius = w * 0.04f, center = Offset(w * 0.68f, h * 0.68f))
            }
            CartoonSceneKind.RED_APPLE_ON_TABLE -> {
                drawRoundRect(Color(0xFF92400E), Offset(w * 0.22f, h * 0.64f), Size(w * 0.56f, h * 0.10f), CornerRadius(6f))
                drawCircle(Color(0xFFEF4444), radius = w * 0.13f, center = Offset(w * 0.50f, h * 0.49f))
                drawCircle(FreshGreen, radius = w * 0.045f, center = Offset(w * 0.55f, h * 0.34f))
            }
            CartoonSceneKind.YELLOW_BANANA_IN_BASKET -> {
                drawRoundRect(Color(0xFFB45309), Offset(w * 0.25f, h * 0.58f), Size(w * 0.50f, h * 0.22f), CornerRadius(12f))
                drawArc(GoldenYellow, startAngle = 20f, sweepAngle = 140f, useCenter = false,
                    topLeft = Offset(w * 0.32f, h * 0.36f), size = Size(w * 0.34f, h * 0.26f),
                    style = Stroke(width = w * 0.08f, cap = StrokeCap.Round))
            }
            CartoonSceneKind.FISH_IN_SEA -> {
                drawRect(Brush.verticalGradient(listOf(SkyBlue, Color(0xFF0369A1))))
                drawOval(WarmOrange, Offset(w * 0.34f, h * 0.42f), Size(w * 0.34f, h * 0.22f))
                val tail = Path().apply {
                    moveTo(w * 0.66f, h * 0.53f)
                    lineTo(w * 0.80f, h * 0.40f)
                    lineTo(w * 0.80f, h * 0.66f)
                    close()
                }
                drawPath(tail, WarmOrange)
                drawCircle(CardWhite, radius = w * 0.03f, center = Offset(w * 0.42f, h * 0.50f))
            }
            CartoonSceneKind.LION_IN_FOREST -> {
                drawCartoonTree(w * 0.20f, h * 0.48f, w * 0.24f, h * 0.40f)
                drawCircle(Color(0xFFB45309), radius = w * 0.17f, center = Offset(w * 0.56f, h * 0.56f))
                drawCircle(ButtonGoldTop, radius = w * 0.12f, center = Offset(w * 0.56f, h * 0.56f))
                drawCircle(TextDark, radius = 3.5f, center = Offset(w * 0.52f, h * 0.54f))
                drawCircle(TextDark, radius = 3.5f, center = Offset(w * 0.60f, h * 0.54f))
            }
            CartoonSceneKind.SUN_OVER_HOUSE -> {
                drawCircle(GoldenYellow, radius = w * 0.11f, center = Offset(w * 0.78f, h * 0.24f))
                drawCartoonHouse(w * 0.45f, h * 0.58f, w * 0.38f, h * 0.32f, Color(0xFFEF4444))
            }
            CartoonSceneKind.MOON_IN_NIGHT_SKY -> {
                drawCircle(ButtonGoldTop, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.42f))
                drawCircle(Color(0xFF25225F), radius = w * 0.12f, center = Offset(w * 0.56f, h * 0.38f))
                drawCircle(CardWhite, radius = 4f, center = Offset(w * 0.24f, h * 0.24f))
                drawCircle(CardWhite, radius = 5f, center = Offset(w * 0.76f, h * 0.26f))
                drawCircle(CardWhite, radius = 3.5f, center = Offset(w * 0.30f, h * 0.66f))
            }
            CartoonSceneKind.BUS_AT_SCHOOL -> {
                drawCartoonHouse(w * 0.68f, h * 0.52f, w * 0.36f, h * 0.36f, SkyBlue)
                drawRoundRect(GoldenYellow, Offset(w * 0.12f, h * 0.54f), Size(w * 0.36f, h * 0.20f), CornerRadius(8f))
                drawCircle(TextDark, radius = w * 0.045f, center = Offset(w * 0.20f, h * 0.75f))
                drawCircle(TextDark, radius = w * 0.045f, center = Offset(w * 0.40f, h * 0.75f))
            }
            CartoonSceneKind.CAR_ON_ROAD -> {
                drawRect(Color(0xFF475569), Offset(0f, h * 0.64f), Size(w, h * 0.24f))
                drawRoundRect(Color(0xFFEF4444), Offset(w * 0.26f, h * 0.48f), Size(w * 0.48f, h * 0.20f), CornerRadius(12f))
                drawCircle(TextDark, radius = w * 0.06f, center = Offset(w * 0.36f, h * 0.70f))
                drawCircle(TextDark, radius = w * 0.06f, center = Offset(w * 0.64f, h * 0.70f))
            }
            CartoonSceneKind.DOG_NEXT_TO_HOUSE -> {
                drawCartoonHouse(w * 0.34f, h * 0.56f, w * 0.34f, h * 0.32f, WarmOrange)
                drawCircle(Color(0xFFA16207), radius = w * 0.10f, center = Offset(w * 0.72f, h * 0.64f))
                drawCircle(Color(0xFF78350F), radius = w * 0.04f, center = Offset(w * 0.64f, h * 0.60f))
            }
            CartoonSceneKind.DUCK_SWIMMING_LAKE -> {
                drawOval(SkyBlue, Offset(w * 0.10f, h * 0.56f), Size(w * 0.80f, h * 0.32f))
                drawCircle(GoldenYellow, radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.56f))
                drawCircle(GoldenYellow, radius = w * 0.07f, center = Offset(w * 0.59f, h * 0.45f))
                drawCircle(WarmOrange, radius = w * 0.03f, center = Offset(w * 0.66f, h * 0.46f))
            }
            CartoonSceneKind.EVENT_WAKE_AND_SCHOOL -> {
                // Split panel 1 (sunrise + bed) -> 2 (school)
                drawCircle(GoldenYellow, radius = w * 0.09f, center = Offset(w * 0.22f, h * 0.28f))
                drawRoundRect(SkyBlue, Offset(w * 0.10f, h * 0.52f), Size(w * 0.28f, h * 0.18f), CornerRadius(8f))
                drawLine(DeepPurple, Offset(w * 0.43f, h * 0.50f), Offset(w * 0.55f, h * 0.50f), 6f, StrokeCap.Round)
                drawCartoonHouse(w * 0.76f, h * 0.52f, w * 0.28f, h * 0.34f, DeepPurple)
            }
            CartoonSceneKind.EVENT_PLANT_AND_FLOWER -> {
                // Seed step -> full bloom flower step
                drawOval(Color(0xFF78350F), Offset(w * 0.18f, h * 0.56f), Size(w * 0.12f, h * 0.16f))
                drawLine(DeepPurple, Offset(w * 0.40f, h * 0.52f), Offset(w * 0.54f, h * 0.52f), 6f, StrokeCap.Round)
                drawCartoonFlower(w * 0.74f, h * 0.54f, VibrantPink)
            }
        }
    }
}

private fun DrawScope.drawCartoonChair(cx: Float, cy: Float, cw: Float, ch: Float) {
    val wood = Color(0xFF92400E)
    drawLine(wood, Offset(cx - cw * 0.4f, cy - ch * 0.5f), Offset(cx - cw * 0.4f, cy + ch * 0.5f), 8f, StrokeCap.Round)
    drawLine(wood, Offset(cx + cw * 0.4f, cy), Offset(cx + cw * 0.4f, cy + ch * 0.5f), 8f, StrokeCap.Round)
    drawRoundRect(Color(0xFFB45309), Offset(cx - cw * 0.45f, cy - ch * 0.04f), Size(cw * 0.90f, ch * 0.16f), CornerRadius(6f))
}

private fun DrawScope.drawCartoonCat(cx: Float, cy: Float, r: Float, fur: Color) {
    drawCircle(fur, radius = r, center = Offset(cx, cy))
    val leftEar = Path().apply { moveTo(cx - r * 0.8f, cy - r * 0.5f); lineTo(cx - r * 0.5f, cy - r * 1.4f); lineTo(cx - r * 0.1f, cy - r * 0.8f); close() }
    val rightEar = Path().apply { moveTo(cx + r * 0.8f, cy - r * 0.5f); lineTo(cx + r * 0.5f, cy - r * 1.4f); lineTo(cx + r * 0.1f, cy - r * 0.8f); close() }
    drawPath(leftEar, fur)
    drawPath(rightEar, fur)
    drawCircle(TextDark, radius = r * 0.14f, center = Offset(cx - r * 0.32f, cy - r * 0.1f))
    drawCircle(TextDark, radius = r * 0.14f, center = Offset(cx + r * 0.32f, cy - r * 0.1f))
    drawCircle(VibrantPink, radius = r * 0.12f, center = Offset(cx, cy + r * 0.18f))
}

private fun DrawScope.drawCartoonTree(cx: Float, cy: Float, tw: Float, th: Float) {
    drawRoundRect(Color(0xFF78350F), Offset(cx - tw * 0.10f, cy), Size(tw * 0.20f, th * 0.50f), CornerRadius(4f))
    drawCircle(FreshGreen, radius = tw * 0.38f, center = Offset(cx, cy - th * 0.18f))
    drawCircle(MeadowMid, radius = tw * 0.28f, center = Offset(cx - tw * 0.22f, cy))
    drawCircle(MeadowMid, radius = tw * 0.28f, center = Offset(cx + tw * 0.22f, cy))
}

private fun DrawScope.drawCartoonBird(cx: Float, cy: Float, r: Float, color: Color) {
    drawCircle(color, radius = r, center = Offset(cx, cy))
    drawCircle(WarmOrange, radius = r * 0.35f, center = Offset(cx + r * 0.9f, cy))
}

private fun DrawScope.drawCartoonFlower(cx: Float, cy: Float, petalColor: Color) {
    drawLine(FreshGreen, Offset(cx, cy), Offset(cx, cy + 28f), 6f, StrokeCap.Round)
    val r = 10f
    for (i in 0 until 5) {
        val ang = i * 1.256f
        drawCircle(petalColor, radius = r, center = Offset(cx + cos(ang) * r * 1.1f, cy + sin(ang) * r * 1.1f))
    }
    drawCircle(GoldenYellow, radius = r * 0.8f, center = Offset(cx, cy))
}

private fun DrawScope.drawCartoonKid(cx: Float, cy: Float, r: Float, shirtColor: Color, hairBow: Boolean) {
    drawRoundRect(shirtColor, Offset(cx - r * 0.9f, cy + r * 0.4f), Size(r * 1.8f, r * 1.4f), CornerRadius(10f))
    drawCircle(Color(0xFFFDE68A), radius = r, center = Offset(cx, cy - r * 0.2f))
    drawCircle(TextDark, radius = r * 0.12f, center = Offset(cx - r * 0.32f, cy - r * 0.25f))
    drawCircle(TextDark, radius = r * 0.12f, center = Offset(cx + r * 0.32f, cy - r * 0.25f))
    if (hairBow) {
        drawCircle(VibrantPink, radius = r * 0.28f, center = Offset(cx + r * 0.65f, cy - r * 0.95f))
    }
}

private fun DrawScope.drawCartoonHouse(cx: Float, cy: Float, hw: Float, hh: Float, roofColor: Color) {
    drawRoundRect(CardWhite, Offset(cx - hw * 0.42f, cy - hh * 0.15f), Size(hw * 0.84f, hh * 0.65f), CornerRadius(6f))
    val roof = Path().apply {
        moveTo(cx - hw * 0.50f, cy - hh * 0.15f)
        lineTo(cx, cy - hh * 0.65f)
        lineTo(cx + hw * 0.50f, cy - hh * 0.15f)
        close()
    }
    drawPath(roof, roofColor)
    drawRoundRect(Color(0xFF92400E), Offset(cx - hw * 0.12f, cy + hh * 0.14f), Size(hw * 0.24f, hh * 0.36f), CornerRadius(6f))
}
