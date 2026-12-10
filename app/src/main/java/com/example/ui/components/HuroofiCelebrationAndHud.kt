package com.example.ui.components

import android.os.SystemClock
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CharacterCompanion
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonBlueBottom
import com.example.ui.theme.ButtonGoldShadow
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonGreenBottom
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.CreamCardBottom
import com.example.ui.theme.CreamCardTop
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.ForestCanopyGreen
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelDark
import com.example.ui.theme.GoldBevelLight
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.HuroofiTokens
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.LocalReduceVisualEffects
import com.example.ui.theme.MeadowDeep
import com.example.ui.theme.MeadowHighlight
import com.example.ui.theme.MeadowMid
import com.example.ui.theme.MintLight
import com.example.ui.theme.RiverDeep
import com.example.ui.theme.RiverFoam
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.VibrantPink
import com.example.ui.theme.WarmOrange
import com.example.ui.theme.WoodPlaqueBottom
import com.example.ui.theme.WoodPlaqueRim
import com.example.ui.theme.WoodPlaqueShadow
import com.example.ui.theme.WoodPlaqueTop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun worldLandmarkArt(kind: WorldLandmarkKind): Int? = when (kind) {
    WorldLandmarkKind.LETTERS_ISLAND -> R.drawable.world_letters
    WorldLandmarkKind.TRACING_CITY -> R.drawable.world_writing
    WorldLandmarkKind.WORDS_FOREST -> R.drawable.world_words
    WorldLandmarkKind.PRONUNCIATION_STUDIO -> R.drawable.world_pronunciation
    WorldLandmarkKind.GAMES_PARK -> R.drawable.world_games
    WorldLandmarkKind.READING_CASTLE -> R.drawable.world_reading
    WorldLandmarkKind.STORIES_CASTLE -> R.drawable.world_stories
    WorldLandmarkKind.ACHIEVEMENTS_PALACE -> R.drawable.world_achievements
    WorldLandmarkKind.HARAKAT_BRIDGE -> R.drawable.world_harakat
    WorldLandmarkKind.PHONETIC_BELL -> R.drawable.world_sound_discrimination
}

/** Baked plaque already names the world. Sound discrimination has no plaque. */
fun worldLandmarkHasBakedTitle(kind: WorldLandmarkKind): Boolean = when (kind) {
    WorldLandmarkKind.LETTERS_ISLAND,
    WorldLandmarkKind.TRACING_CITY,
    WorldLandmarkKind.WORDS_FOREST,
    WorldLandmarkKind.PRONUNCIATION_STUDIO,
    WorldLandmarkKind.GAMES_PARK,
    WorldLandmarkKind.READING_CASTLE,
    WorldLandmarkKind.STORIES_CASTLE,
    WorldLandmarkKind.ACHIEVEMENTS_PALACE,
    WorldLandmarkKind.HARAKAT_BRIDGE,
    WorldLandmarkKind.PHONETIC_BELL -> true
}

enum class WorldLandmarkKind {
    LETTERS_ISLAND,
    PRONUNCIATION_STUDIO,
    PHONETIC_BELL,
    TRACING_CITY,
    HARAKAT_BRIDGE,
    WORDS_FOREST,
    GAMES_PARK,
    STORIES_CASTLE,
    READING_CASTLE,
    ACHIEVEMENTS_PALACE
}

@Composable
fun <T> HuroofiScreenTransition(
    targetState: T,
    label: String = "huroofi_screen_transition",
    content: @Composable (T) -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    Crossfade(
        targetState = targetState,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else HuroofiTokens.AnimTransitionMs),
        label = label,
        content = content
    )
}

@Composable
fun HuroofiWorldPortal(
    kind: WorldLandmarkKind,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    masteryLabel: String? = null,
    isRecommended: Boolean = false
) {
    val reduceMotion = LocalReduceMotion.current
    val animationsActive = LocalAnimationsActive.current
    val reduceVisualEffects = LocalReduceVisualEffects.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var lastClickAt by remember { mutableLongStateOf(-10_000L) }

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.95f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(stiffness = 600f),
        label = "portal_press"
    )

    val beaconPulse = if (isRecommended && animationsActive) {
        val infinite = rememberInfiniteTransition(label = "portal_beacon")
        val v by infinite.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "beacon_scale"
        )
        v
    } else {
        1f
    }

    Box(
        modifier = modifier
            .scale(pressScale)
            .shadow(if (isRecommended) 4.dp else 2.dp, RoundedCornerShape(24.dp), ambientColor = accentColor.copy(alpha = 0.16f))
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                val now = SystemClock.elapsedRealtime()
                if (now - lastClickAt >= 300L) {
                    lastClickAt = now
                    onClick()
                }
            }
            .testTag(testTag)
            .semantics { contentDescription = "$title - $subtitle" },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        listOf(CreamCardTop, CardWhite)
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .border(
                    width = if (isRecommended) 1.5.dp else 1.dp,
                    color = if (isRecommended) GoldBevelMid else CardWhite.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isRecommended) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldBevelMid,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = "خُطْوَتُكَ التَّالِيَةُ",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            val landmarkArt = worldLandmarkArt(kind)
            if (landmarkArt != null) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(landmarkArt)
                        .crossfade(false)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .scale(if (isRecommended) beaconPulse else 1f)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .scale(if (isRecommended) beaconPulse else 1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawIsometricPedestal(accentColor)
                        drawLandmarkArchitecture(kind, accentColor)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (landmarkArt == null || !worldLandmarkHasBakedTitle(kind)) Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 17.sp,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = TextDark.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 13.sp,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = masteryLabel ?: "ادْخُلْ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (accentColor == ButtonGoldTop || accentColor == GoldenYellow) TextDark else CardWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun DrawScope.drawIsometricPedestal(accentColor: Color) {
    val w = size.width
    val h = size.height
    // Shimmering water ring ripple underneath floating island
    drawOval(
        color = RiverDeep.copy(alpha = 0.14f),
        topLeft = Offset(w * 0.06f, h * 0.74f),
        size = Size(w * 0.88f, h * 0.22f)
    )
    drawOval(
        color = RiverFoam.copy(alpha = 0.65f),
        topLeft = Offset(w * 0.08f, h * 0.73f),
        size = Size(w * 0.84f, h * 0.19f),
        style = Stroke(width = 1.8f)
    )
    // Sculpted earth cliff underneath island
    val cliff = Path().apply {
        moveTo(w * 0.14f, h * 0.72f)
        quadraticTo(w * 0.30f, h * 0.94f, w * 0.50f, h * 0.92f)
        quadraticTo(w * 0.72f, h * 0.93f, w * 0.86f, h * 0.72f)
        close()
    }
    drawPath(cliff, Brush.verticalGradient(listOf(Color(0xFFD97706), Color(0xFF92400E))))
    // Extruded meadow island lip
    drawOval(
        color = MeadowDeep,
        topLeft = Offset(w * 0.10f, h * 0.66f),
        size = Size(w * 0.80f, h * 0.23f)
    )
    // Top sunlit meadow disc
    drawOval(
        brush = Brush.verticalGradient(listOf(MeadowHighlight, MeadowMid)),
        topLeft = Offset(w * 0.10f, h * 0.60f),
        size = Size(w * 0.80f, h * 0.22f)
    )
    // Colored aura ring on top of island
    drawOval(
        color = accentColor.copy(alpha = 0.32f),
        topLeft = Offset(w * 0.18f, h * 0.63f),
        size = Size(w * 0.64f, h * 0.15f)
    )
}

private fun DrawScope.drawLandmarkArchitecture(kind: WorldLandmarkKind, accentColor: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val baseY = h * 0.70f

    when (kind) {
        WorldLandmarkKind.LETTERS_ISLAND -> {
            // Two cheerful letter blocks + sun arch
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(ButtonPurpleBottom, DeepPurple)),
                topLeft = Offset(cx - w * 0.28f, baseY - h * 0.38f),
                size = Size(w * 0.26f, h * 0.34f),
                cornerRadius = CornerRadius(w * 0.06f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(ButtonGoldTop, WarmOrange)),
                topLeft = Offset(cx + w * 0.02f, baseY - h * 0.48f),
                size = Size(w * 0.27f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.06f)
            )
            drawCircle(CardWhite.copy(alpha = 0.85f), radius = w * 0.06f, center = Offset(cx - w * 0.15f, baseY - h * 0.21f))
            drawCircle(CardWhite.copy(alpha = 0.90f), radius = w * 0.07f, center = Offset(cx + w * 0.15f, baseY - h * 0.27f))
        }

        WorldLandmarkKind.PRONUNCIATION_STUDIO -> {
            // Sound studio dome & microphone
            drawRoundRect(
                color = DeepBlue,
                topLeft = Offset(cx - w * 0.04f, baseY - h * 0.18f),
                size = Size(w * 0.08f, h * 0.18f),
                cornerRadius = CornerRadius(4f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(SkyBlue, DeepBlue)),
                topLeft = Offset(cx - w * 0.14f, baseY - h * 0.52f),
                size = Size(w * 0.28f, h * 0.38f),
                cornerRadius = CornerRadius(w * 0.14f)
            )
            drawArc(
                color = ButtonGoldTop,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.26f, baseY - h * 0.58f),
                size = Size(w * 0.52f, h * 0.32f),
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
        }

        WorldLandmarkKind.PHONETIC_BELL -> {
            // Golden acoustic bell + sound waves
            val bell = Path().apply {
                moveTo(cx - w * 0.22f, baseY - h * 0.12f)
                quadraticTo(cx - w * 0.16f, baseY - h * 0.50f, cx, baseY - h * 0.52f)
                quadraticTo(cx + w * 0.16f, baseY - h * 0.50f, cx + w * 0.22f, baseY - h * 0.12f)
                close()
            }
            drawPath(bell, Brush.verticalGradient(listOf(ButtonGoldTop, WarmOrange)))
            drawCircle(AmberDark, radius = w * 0.06f, center = Offset(cx, baseY - h * 0.08f))
            drawArc(
                color = DeepPurple,
                startAngle = -35f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(cx + w * 0.14f, baseY - h * 0.44f),
                size = Size(w * 0.22f, h * 0.28f),
                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
            )
        }

        WorldLandmarkKind.TRACING_CITY -> {
            // Diagonal giant golden pencil
            drawRoundRect(
                color = CardWhite,
                topLeft = Offset(cx - w * 0.24f, baseY - h * 0.42f),
                size = Size(w * 0.48f, h * 0.36f),
                cornerRadius = CornerRadius(w * 0.06f)
            )
            drawLine(
                brush = Brush.linearGradient(listOf(WarmOrange, GoldenYellow)),
                start = Offset(cx - w * 0.10f, baseY - h * 0.12f),
                end = Offset(cx + w * 0.18f, baseY - h * 0.54f),
                strokeWidth = w * 0.14f,
                cap = StrokeCap.Round
            )
            drawCircle(VibrantPink, radius = w * 0.07f, center = Offset(cx + w * 0.18f, baseY - h * 0.54f))
            drawCircle(TextDark, radius = w * 0.035f, center = Offset(cx - w * 0.13f, baseY - h * 0.08f))
        }

        WorldLandmarkKind.HARAKAT_BRIDGE -> {
            // Rainbow arch over meadow
            val bands = listOf(CheerfulRed, WarmOrange, GoldenYellow, FreshGreen, SkyBlue)
            bands.forEachIndexed { idx, bandColor ->
                val inset = idx * (w * 0.042f)
                drawArc(
                    color = bandColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.14f + inset, baseY - h * 0.48f + inset),
                    size = Size(w * 0.72f - inset * 2f, h * 0.62f - inset * 2f),
                    style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
                )
            }
        }

        WorldLandmarkKind.WORDS_FOREST -> {
            // Cozy forest treehouse + lush layered canopy
            drawRoundRect(
                color = Color(0xFF92400E),
                topLeft = Offset(cx - w * 0.07f, baseY - h * 0.32f),
                size = Size(w * 0.14f, h * 0.32f),
                cornerRadius = CornerRadius(4f)
            )
            drawCircle(ForestCanopyGreen, radius = w * 0.22f, center = Offset(cx - w * 0.12f, baseY - h * 0.34f))
            drawCircle(FreshGreen, radius = w * 0.22f, center = Offset(cx + w * 0.12f, baseY - h * 0.34f))
            drawCircle(MeadowHighlight, radius = w * 0.23f, center = Offset(cx, baseY - h * 0.48f))
            drawCircle(CheerfulRed, radius = w * 0.045f, center = Offset(cx - w * 0.10f, baseY - h * 0.42f))
            drawCircle(WarmOrange, radius = w * 0.045f, center = Offset(cx + w * 0.11f, baseY - h * 0.36f))
        }

        WorldLandmarkKind.GAMES_PARK -> {
            // Striped carnival arcade tent
            val tent = Path().apply {
                moveTo(cx - w * 0.30f, baseY - h * 0.04f)
                lineTo(cx - w * 0.24f, baseY - h * 0.34f)
                lineTo(cx, baseY - h * 0.56f)
                lineTo(cx + w * 0.24f, baseY - h * 0.34f)
                lineTo(cx + w * 0.30f, baseY - h * 0.04f)
                close()
            }
            drawPath(tent, Brush.verticalGradient(listOf(VibrantPink, DeepPurple)))
            drawRoundRect(
                color = ButtonGoldTop,
                topLeft = Offset(cx - w * 0.09f, baseY - h * 0.22f),
                size = Size(w * 0.18f, h * 0.18f),
                cornerRadius = CornerRadius(w * 0.09f)
            )
            drawCircle(GoldenYellow, radius = w * 0.05f, center = Offset(cx, baseY - h * 0.58f))
        }

        WorldLandmarkKind.STORIES_CASTLE -> {
            // Fairy castle towers
            drawRoundRect(
                color = Color(0xFFDDD6FE),
                topLeft = Offset(cx - w * 0.26f, baseY - h * 0.38f),
                size = Size(w * 0.52f, h * 0.36f),
                cornerRadius = CornerRadius(6f)
            )
            val leftTurret = Path().apply {
                moveTo(cx - w * 0.30f, baseY - h * 0.38f)
                lineTo(cx - w * 0.20f, baseY - h * 0.56f)
                lineTo(cx - w * 0.10f, baseY - h * 0.38f)
                close()
            }
            val rightTurret = Path().apply {
                moveTo(cx + w * 0.10f, baseY - h * 0.38f)
                lineTo(cx + w * 0.20f, baseY - h * 0.56f)
                lineTo(cx + w * 0.30f, baseY - h * 0.38f)
                close()
            }
            drawPath(leftTurret, VibrantPink)
            drawPath(rightTurret, VibrantPink)
            drawRoundRect(
                color = DeepPurple,
                topLeft = Offset(cx - w * 0.08f, baseY - h * 0.22f),
                size = Size(w * 0.16f, h * 0.20f),
                cornerRadius = CornerRadius(w * 0.08f)
            )
        }

        WorldLandmarkKind.READING_CASTLE -> {
            // Royal Reading Castle with golden twin spires & open storybook arch
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEDE9FE))),
                topLeft = Offset(cx - w * 0.28f, baseY - h * 0.42f),
                size = Size(w * 0.56f, h * 0.40f),
                cornerRadius = CornerRadius(8f)
            )
            val centerSpire = Path().apply {
                moveTo(cx - w * 0.16f, baseY - h * 0.42f)
                lineTo(cx, baseY - h * 0.64f)
                lineTo(cx + w * 0.16f, baseY - h * 0.42f)
                close()
            }
            drawPath(centerSpire, Brush.verticalGradient(listOf(ButtonGoldTop, WarmOrange)))
            drawRoundRect(
                color = DeepPurple,
                topLeft = Offset(cx - w * 0.11f, baseY - h * 0.24f),
                size = Size(w * 0.22f, h * 0.22f),
                cornerRadius = CornerRadius(w * 0.11f)
            )
            // Open storybook crest on castle keep
            drawRoundRect(
                color = CardWhite,
                topLeft = Offset(cx - w * 0.14f, baseY - h * 0.37f),
                size = Size(w * 0.28f, h * 0.10f),
                cornerRadius = CornerRadius(4f)
            )
            drawLine(
                color = DeepBlue,
                start = Offset(cx, baseY - h * 0.37f),
                end = Offset(cx, baseY - h * 0.27f),
                strokeWidth = 2.5f
            )
        }

        WorldLandmarkKind.ACHIEVEMENTS_PALACE -> {
            // Gleaming Trophy Pavilion
            val cup = Path().apply {
                moveTo(cx - w * 0.22f, baseY - h * 0.52f)
                lineTo(cx + w * 0.22f, baseY - h * 0.52f)
                quadraticTo(cx + w * 0.16f, baseY - h * 0.18f, cx, baseY - h * 0.14f)
                quadraticTo(cx - w * 0.16f, baseY - h * 0.18f, cx - w * 0.22f, baseY - h * 0.52f)
                close()
            }
            drawPath(cup, Brush.verticalGradient(listOf(ButtonGoldTop, GoldenYellow)))
            drawRoundRect(
                color = AmberDark,
                topLeft = Offset(cx - w * 0.14f, baseY - h * 0.12f),
                size = Size(w * 0.28f, h * 0.10f),
                cornerRadius = CornerRadius(4f)
            )
            drawCircle(CardWhite.copy(alpha = 0.8f), radius = w * 0.04f, center = Offset(cx - w * 0.24f, baseY - h * 0.54f))
            drawCircle(CardWhite.copy(alpha = 0.8f), radius = w * 0.04f, center = Offset(cx + w * 0.24f, baseY - h * 0.54f))
        }
    }
}

/**
 * Display-only celebratory overlay. NEVER mutates star counts or calls claimRewardOnce().
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HuroofiCelebrationOverlay(
    visible: Boolean,
    title: String,
    subtitle: String,
    earnedStars: Int,
    companion: CharacterCompanion = CharacterCompanion.ROBOT,
    unlockedBadges: List<String> = emptyList(),
    primaryButtonText: String = "تَابِعِ الْمُغَامَرَةَ",
    onPlayAgain: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val reduceVisualEffects = LocalReduceVisualEffects.current

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, GoldBevelMid, RoundedCornerShape(32.dp))
                .testTag("celebration_overlay"),
            shape = RoundedCornerShape(32.dp),
            color = CreamCardTop,
            shadowElevation = 14.dp
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(R.drawable.reward_stars_soft_trio),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                        .height(52.dp),
                    contentScale = ContentScale.Fit,
                    alpha = if (reduceVisualEffects) 0.45f else 0.92f
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HuroofiGlossyStarRow(
                        earnedCount = if (earnedStars > 0) 3 else 2,
                        totalCount = 3,
                        starSize = 30.dp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier.size(156.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.reward_frame_blank),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                        HuroofiPoseFigure(
                            moment = LearningMoment.ACHIEVEMENT,
                            mood = MascotMood.CELEBRATING,
                            companion = companion,
                            height = 112.dp
                        )
                    }
                    Image(
                        painter = painterResource(R.drawable.reward_pedestal),
                        contentDescription = null,
                        modifier = Modifier
                            .width(132.dp)
                            .height(34.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.reward_ribbon_blank),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                        Text(
                            text = title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextDark,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = subtitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        textAlign = TextAlign.Center
                    )

                    if (earnedStars > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MintLight,
                            border = androidx.compose.foundation.BorderStroke(2.dp, FreshGreen)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.reward_star_learning),
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp),
                                    contentScale = ContentScale.Fit
                                )
                                Text(
                                    text = "+$earnedStars نَجْمَةٍ",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkGreen
                                )
                            }
                        }
                    }

                    if (unlockedBadges.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ButtonGoldTop.copy(alpha = 0.24f),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, GoldBevelMid)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HuroofiRewardChestGraphic(
                                    isOpen = true,
                                    modifier = Modifier.size(44.dp)
                                )
                                Column(horizontalAlignment = Alignment.Start) {
                                    Text(
                                        text = "مُكَافَأَةٌ جَدِيدَةٌ مَفْتُوحَةٌ!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AmberDark
                                    )
                                    unlockedBadges.take(2).forEach { badge ->
                                        Text(
                                            text = badge,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepBlue
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (onPlayAgain != null) {
                        Huroofi3DButton(
                            text = "الْعَبْ مَرَّةً أُخْرَى",
                            icon = Icons.Default.Refresh,
                            onClick = onPlayAgain,
                            style = ButtonStyle3D.BLUE,
                            height = 52.dp,
                            modifier = Modifier.fillMaxWidth(0.92f),
                            testTag = "celebration_play_again_button"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Huroofi3DButton(
                        text = if (onPlayAgain != null) primaryButtonText else "رَائِعٌ!",
                        onClick = onDismiss,
                        style = ButtonStyle3D.GREEN,
                        height = 54.dp,
                        modifier = Modifier.fillMaxWidth(0.92f),
                        testTag = "celebration_dismiss_button"
                    )
                }
            }
        }
    }
}

@Composable
fun HuroofiGameHUD(
    title: String,
    roundLabel: String,
    score: Int,
    stars: Int,
    onBack: () -> Unit,
    onPause: () -> Unit,
    backTestTag: String,
    modifier: Modifier = Modifier,
    pauseTestTag: String = "game_pause_button"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CircularIconButton3D(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                onClick = onBack,
                size = 48.dp,
                backgroundColor = ButtonPurpleBottom,
                shadowColor = ButtonPurpleShadow,
                contentDescription = "رُجُوعٌ",
                testTag = backTestTag
            )
            CircularIconButton3D(
                icon = Icons.Default.Pause,
                onClick = onPause,
                size = 48.dp,
                backgroundColor = ButtonBlueBottom,
                shadowColor = Color(0xFF1E40AF),
                contentDescription = "إِيقَافٌ مُؤَقَّتٌ",
                testTag = pauseTestTag
            )
        }

        HuroofiWoodHeaderBanner(
            title = title,
            subtitle = "$roundLabel • النِّقَاطُ: $score",
            fontSize = 13,
            modifier = Modifier.weight(1f, fill = false).padding(horizontal = 6.dp)
        )

        HuroofiStarCounter(stars = stars)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HuroofiPauseDialog(
    visible: Boolean,
    gameTitle: String,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit
) {
    if (!visible) return
    BasicAlertDialog(onDismissRequest = onResume) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("game_pause_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = CardWhite,
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HuroofiMascot(
                    companion = LocalSelectedCompanion.current,
                    mood = MascotMood.HAPPY,
                    size = 68.dp
                )
                Text(
                    text = "اسْتِرَاحَةٌ قَصِيرَةٌ",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
                Text(
                    text = gameTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(4.dp))

                Huroofi3DButton(
                    text = "مُتَابَعَةُ اللُّعْبَةِ",
                    icon = Icons.Default.PlayArrow,
                    onClick = onResume,
                    style = ButtonStyle3D.GREEN,
                    height = 52.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pause_resume_button"
                )
                Huroofi3DButton(
                    text = "إِعَادَةُ الْبَدْءِ",
                    icon = Icons.Default.Refresh,
                    onClick = onRestart,
                    style = ButtonStyle3D.BLUE,
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pause_restart_button"
                )
                Huroofi3DButton(
                    text = "الْخُرُوجُ",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onClick = onExit,
                    style = ButtonStyle3D.PURPLE,
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pause_exit_button"
                )
            }
        }
    }
}
