package com.example.ui.components

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ButtonBlueBottom
import com.example.ui.theme.ButtonBlueShadow
import com.example.ui.theme.ButtonBlueTop
import com.example.ui.theme.ButtonGoldBottom
import com.example.ui.theme.ButtonGoldShadow
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonGreenBottom
import com.example.ui.theme.ButtonGreenShadow
import com.example.ui.theme.ButtonGreenTop
import com.example.ui.theme.ButtonOrangeBottom
import com.example.ui.theme.ButtonOrangeShadow
import com.example.ui.theme.ButtonOrangeTop
import com.example.ui.theme.ButtonPinkBottom
import com.example.ui.theme.ButtonPinkShadow
import com.example.ui.theme.ButtonPinkTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.ButtonPurpleTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamCardBottom
import com.example.ui.theme.CreamCardTop
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelDark
import com.example.ui.theme.GoldBevelLight
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.HuroofiTokens
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.VibrantPink
import com.example.ui.theme.WarmOrange
import com.example.ui.theme.WoodPlaqueBottom
import com.example.ui.theme.WoodPlaqueRim
import com.example.ui.theme.WoodPlaqueShadow
import com.example.ui.theme.WoodPlaqueTop
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class ButtonStyle3D {
    GREEN, PURPLE, GOLD, BLUE, ORANGE, PINK
}

@Composable
fun Huroofi3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle3D = ButtonStyle3D.GREEN,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    fontSize: Int = 18,
    height: Dp = 60.dp,
    debounceMs: Long = 300L,
    testTag: String = "huroofi_3d_button"
) {
    val reduceMotion = LocalReduceMotion.current
    val (topColor, bottomColor, shadowColor) = when (style) {
        ButtonStyle3D.GREEN -> Triple(ButtonGreenTop, ButtonGreenBottom, ButtonGreenShadow)
        ButtonStyle3D.PURPLE -> Triple(ButtonPurpleTop, ButtonPurpleBottom, ButtonPurpleShadow)
        ButtonStyle3D.GOLD -> Triple(ButtonGoldTop, ButtonGoldBottom, ButtonGoldShadow)
        ButtonStyle3D.BLUE -> Triple(ButtonBlueTop, ButtonBlueBottom, ButtonBlueShadow)
        ButtonStyle3D.ORANGE -> Triple(ButtonOrangeTop, ButtonOrangeBottom, ButtonOrangeShadow)
        ButtonStyle3D.PINK -> Triple(ButtonPinkTop, ButtonPinkBottom, ButtonPinkShadow)
    }

    val textColor = if (style == ButtonStyle3D.GOLD) TextDark else CardWhite
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var lastClickAt by remember { mutableLongStateOf(-10_000L) }

    val pressOffset by animateFloatAsState(
        targetValue = if (isPressed && enabled) 4f else 0f,
        animationSpec = if (reduceMotion) tween(0) else spring(stiffness = 650f),
        label = "press_offset"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reduceMotion) 0.985f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(stiffness = 650f),
        label = "press_scale"
    )

    val shape = RoundedCornerShape(HuroofiTokens.RadiusButton)
    val effectiveHeight = if (height < HuroofiTokens.MinTouchTarget) HuroofiTokens.MinTouchTarget else height

    Box(
        modifier = modifier
            .scale(pressScale)
            .shadow(if (enabled) 6.dp else 2.dp, shape, ambientColor = shadowColor)
            .testTag(testTag)
            .height(effectiveHeight)
            .clip(shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                val now = SystemClock.elapsedRealtime()
                if (now - lastClickAt >= debounceMs) {
                    lastClickAt = now
                    onClick()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // 3D Extruded Bottom Lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 5.5.dp)
                .background(if (enabled) shadowColor else Color(0xFF94A3B8), shape)
        )

        // Glossy Raised Cap
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset { IntOffset(0, pressOffset.roundToInt()) }
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (enabled) listOf(topColor, bottomColor) else listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8))
                    ),
                    shape = shape
                )
                .border(2.2.dp, CardWhite.copy(alpha = 0.72f), shape),
            contentAlignment = Alignment.Center
        ) {
            // Top glossy specular highlight band
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(effectiveHeight * 0.36f)
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                CardWhite.copy(alpha = if (enabled) 0.36f else 0.14f),
                                CardWhite.copy(alpha = 0.05f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(textColor.copy(alpha = 0.18f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = textColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = textColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = fontSize.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun CircularIconButton3D(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = ButtonPurpleBottom,
    shadowColor: Color = ButtonPurpleShadow,
    iconTint: Color = CardWhite,
    size: Dp = 50.dp,
    contentDescription: String? = null,
    debounceMs: Long = 220L,
    testTag: String = "circle_icon_button"
) {
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var lastClickAt by remember { mutableLongStateOf(-10_000L) }
    val pressOffset by animateFloatAsState(
        targetValue = if (isPressed) 3f else 0f,
        animationSpec = if (reduceMotion) tween(0) else spring(stiffness = 650f),
        label = "circle_press"
    )
    val safeSize = if (size < HuroofiTokens.MinTouchTarget) HuroofiTokens.MinTouchTarget else size

    Box(
        modifier = modifier
            .size(safeSize)
            .testTag(testTag)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                val now = SystemClock.elapsedRealtime()
                if (now - lastClickAt >= debounceMs) {
                    lastClickAt = now
                    onClick()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.5.dp)
                .background(shadowColor, CircleShape)
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .offset { IntOffset(0, pressOffset.roundToInt()) }
                .background(
                    Brush.verticalGradient(
                        listOf(
                            backgroundColor.copy(alpha = 0.92f),
                            backgroundColor
                        )
                    ),
                    CircleShape
                )
                .border(2.dp, CardWhite.copy(alpha = 0.72f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Glossy top crescent
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
                    .size(width = safeSize * 0.56f, height = safeSize * 0.22f)
                    .clip(RoundedCornerShape(50))
                    .background(CardWhite.copy(alpha = 0.28f))
            )
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(safeSize * 0.50f)
            )
        }
    }
}

@Composable
fun HuroofiAudioButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSpeaking: Boolean = false,
    size: Dp = 52.dp,
    contentDescription: String = "اسْمَعِ الصَّوْتَ",
    testTag: String = "huroofi_audio_button"
) {
    val animationsActive = LocalAnimationsActive.current
    val pulseScale = if (isSpeaking && animationsActive) {
        val infinite = rememberInfiniteTransition(label = "audio_pulse")
        val value by infinite.animateFloat(
            initialValue = 1f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(
                animation = tween(550, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "audio_pulse_scale"
        )
        value
    } else {
        1f
    }

    CircularIconButton3D(
        icon = Icons.Default.VolumeUp,
        onClick = onClick,
        modifier = modifier.scale(pulseScale),
        backgroundColor = ButtonGoldTop,
        shadowColor = ButtonGoldShadow,
        iconTint = TextDark,
        size = size,
        contentDescription = contentDescription,
        testTag = testTag
    )
}

@Composable
fun HuroofiAdventureCard(
    modifier: Modifier = Modifier,
    accentColor: Color = SkyBlueLight,
    backgroundColor: Color = CardWhite,
    cornerRadius: Dp = HuroofiTokens.RadiusCard,
    shadowElevation: Dp = 8.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .shadow(shadowElevation, shape, ambientColor = accentColor.copy(alpha = 0.25f))
            .border(2.5.dp, CardWhite, shape)
            .border(1.dp, accentColor.copy(alpha = 0.45f), shape),
        shape = shape,
        color = backgroundColor,
        shadowElevation = 0.dp
    ) {
        androidx.compose.foundation.layout.Column(content = content)
    }
}

@Composable
fun HuroofiProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    fillColor: Color = FreshGreen,
    trackColor: Color = SkyBlueLight.copy(alpha = 0.45f),
    height: Dp = 14.dp
) {
    val reduceMotion = LocalReduceMotion.current
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = if (reduceMotion) tween(0) else tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "huroofi_progress"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
            .border(1.5.dp, CardWhite.copy(alpha = 0.8f), RoundedCornerShape(50))
    ) {
        if (animatedProgress > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            listOf(fillColor.copy(alpha = 0.85f), fillColor)
                        )
                    )
            )
        }
    }
}

@Composable
fun StarBadge(
    stars: Int,
    modifier: Modifier = Modifier
) {
    HuroofiStarCounter(stars = stars, modifier = modifier)
}

@Composable
fun HuroofiStarCounter(
    stars: Int,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(stars) {
        if (stars > 0 && !reduceMotion) {
            popScale.animateTo(1.18f, tween(140, easing = FastOutSlowInEasing))
            popScale.animateTo(1f, tween(180, easing = FastOutSlowInEasing))
        }
    }

    Surface(
        modifier = modifier
            .scale(popScale.value)
            .shadow(4.dp, RoundedCornerShape(22.dp))
            .border(2.dp, CardWhite, RoundedCornerShape(22.dp))
            .semantics { contentDescription = "$stars نجمة" },
        shape = RoundedCornerShape(22.dp),
        color = ButtonGoldTop
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Canvas(modifier = Modifier.size(22.dp)) {
                val rOuter = size.minDimension * 0.48f
                val rInner = rOuter * 0.48f
                val cx = size.width / 2f
                val cy = size.height / 2f
                val path = Path()
                for (i in 0 until 10) {
                    val angle = (-Math.PI / 2.0) + i * (Math.PI / 5.0)
                    val r = if (i % 2 == 0) rOuter else rInner
                    val x = cx + (cos(angle) * r).toFloat()
                    val y = cy + (sin(angle) * r).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, color = Color(0xFFB45309))
                drawPath(
                    path,
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFF59E0B))),
                    style = Stroke(width = 2f)
                )
            }
            Text(
                text = "$stars",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                color = TextDark
            )
        }
    }
}

/**
 * Carved 3D wooden adventure plaque matching the reference UI sheets (03_Alphabet_cards & 04_UI_concepts).
 */
@Composable
fun HuroofiWoodHeaderBanner(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    fontSize: Int = 16
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .shadow(6.dp, shape, ambientColor = WoodPlaqueShadow)
            .clip(shape)
    ) {
        // Lower carved shadow lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .background(WoodPlaqueShadow, shape)
        )
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.verticalGradient(
                        listOf(WoodPlaqueTop, WoodPlaqueBottom)
                    ),
                    shape = shape
                )
                .border(2.dp, WoodPlaqueRim, shape)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            // Subtle wood-grain highlight lines & gold corner studs
            Canvas(modifier = Modifier.matchParentSize()) {
                drawLine(
                    color = WoodPlaqueRim.copy(alpha = 0.35f),
                    start = Offset(size.width * 0.12f, size.height * 0.22f),
                    end = Offset(size.width * 0.88f, size.height * 0.22f),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )
                drawCircle(GoldBevelLight, radius = 3.2f, center = Offset(10f, size.height * 0.5f))
                drawCircle(GoldBevelLight, radius = 3.2f, center = Offset(size.width - 10f, size.height * 0.5f))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (leadingIcon != null) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(GoldBevelMid)
                            .border(1.5.dp, GoldBevelLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = WoodPlaqueShadow,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = title,
                        fontSize = fontSize.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CreamCardTop,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldBevelLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Warm cream card with glossy gold bevel rim matching 03_Alphabet_cards.jpg & 04_UI_concepts.jpg.
 */
@Composable
fun HuroofiGoldCreamCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    borderColor: Color = GoldBevelMid,
    shadowElevation: Dp = 10.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .shadow(shadowElevation, shape, ambientColor = GoldBevelDark.copy(alpha = 0.25f))
            .border(3.dp, CardWhite, shape)
            .border(1.5.dp, borderColor, shape),
        shape = shape,
        color = Color.Transparent,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.background(
                Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom))
            ),
            content = content
        )
    }
}

/**
 * 3D Glossy Gold Star Trio / Meter matching 04_UI_concepts.jpg and 06_Rewards_sheet.jpg.
 */
@Composable
fun HuroofiGlossyStarRow(
    earnedCount: Int,
    totalCount: Int = 3,
    starSize: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (idx in 0 until totalCount) {
            val active = idx < earnedCount
            val displaySize = if (totalCount == 3 && idx == 1) starSize * 1.18f else starSize
            Canvas(modifier = Modifier.size(displaySize)) {
                val rOuter = size.minDimension * 0.46f
                val rInner = rOuter * 0.48f
                val cx = size.width / 2f
                val cy = size.height / 2f
                val path = Path()
                for (i in 0 until 10) {
                    val angle = (-Math.PI / 2.0) + i * (Math.PI / 5.0)
                    val r = if (i % 2 == 0) rOuter else rInner
                    val x = cx + (cos(angle) * r).toFloat()
                    val y = cy + (sin(angle) * r).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                if (active) {
                    drawPath(
                        path,
                        brush = Brush.verticalGradient(listOf(GoldBevelLight, GoldBevelMid, WarmOrange))
                    )
                    drawPath(
                        path,
                        color = GoldBevelDark,
                        style = Stroke(width = 2.4f, join = StrokeJoin.Round)
                    )
                } else {
                    drawPath(
                        path,
                        brush = Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8)))
                    )
                    drawPath(
                        path,
                        color = Color(0xFF64748B),
                        style = Stroke(width = 2f, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}

/**
 * 3D Treasure Chest reward graphic inspired by 06_Rewards_sheet.jpg.
 */
@Composable
fun HuroofiRewardChestGraphic(
    isOpen: Boolean = true,
    accentColor: Color = DeepPurple,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Soft ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.14f),
            topLeft = Offset(w * 0.12f, h * 0.80f),
            size = Size(w * 0.76f, h * 0.14f)
        )
        // Open glow rays behind chest
        if (isOpen) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(GoldBevelLight.copy(alpha = 0.78f), Color.Transparent),
                    center = Offset(w * 0.50f, h * 0.42f),
                    radius = w * 0.44f
                ),
                radius = w * 0.44f,
                center = Offset(w * 0.50f, h * 0.42f)
            )
            // Sparkling gems & stars peeking out
            drawCircle(VibrantPink, radius = w * 0.08f, center = Offset(w * 0.38f, h * 0.45f))
            drawCircle(Color(0xFF38BDF8), radius = w * 0.09f, center = Offset(w * 0.52f, h * 0.41f))
            drawCircle(FreshGreen, radius = w * 0.075f, center = Offset(w * 0.64f, h * 0.46f))
        }
        // Chest lid
        val lidTop = if (isOpen) h * 0.16f else h * 0.32f
        val lidH = if (isOpen) h * 0.24f else h * 0.22f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(WoodPlaqueTop, accentColor)),
            topLeft = Offset(w * 0.18f, lidTop),
            size = Size(w * 0.64f, lidH),
            cornerRadius = CornerRadius(w * 0.10f)
        )
        drawRoundRect(
            color = GoldBevelMid,
            topLeft = Offset(w * 0.18f, lidTop),
            size = Size(w * 0.64f, lidH),
            cornerRadius = CornerRadius(w * 0.10f),
            style = Stroke(width = 4f)
        )
        // Chest base box
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(WoodPlaqueBottom, WoodPlaqueShadow)),
            topLeft = Offset(w * 0.16f, h * 0.48f),
            size = Size(w * 0.68f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.08f)
        )
        drawRoundRect(
            color = GoldBevelMid,
            topLeft = Offset(w * 0.16f, h * 0.48f),
            size = Size(w * 0.68f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.08f),
            style = Stroke(width = 4.5f)
        )
        // Golden Star Lock Emblem
        drawCircle(GoldBevelLight, radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.54f))
        drawCircle(GoldBevelDark, radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.54f), style = Stroke(width = 2.5f))
    }
}

/**
 * 3D Scalloped Ribbon Medal graphic inspired by 06_Rewards_sheet.jpg.
 */
@Composable
fun HuroofiRewardMedalGraphic(
    badgeColor: Color,
    isUnlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val bodyColor = if (isUnlocked) badgeColor else Color(0xFF94A3B8)
    val rimColor = if (isUnlocked) GoldBevelLight else Color(0xFFCBD5E1)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.42f
        val r = size.minDimension * 0.32f
        // Ribbon tails
        val leftTail = Path().apply {
            moveTo(cx - r * 0.55f, cy + r * 0.45f)
            lineTo(cx - r * 0.85f, h * 0.94f)
            lineTo(cx - r * 0.30f, h * 0.82f)
            lineTo(cx - r * 0.10f, h * 0.94f)
            lineTo(cx, cy + r * 0.45f)
            close()
        }
        val rightTail = Path().apply {
            moveTo(cx + r * 0.55f, cy + r * 0.45f)
            lineTo(cx + r * 0.85f, h * 0.94f)
            lineTo(cx + r * 0.30f, h * 0.82f)
            lineTo(cx + r * 0.10f, h * 0.94f)
            lineTo(cx, cy + r * 0.45f)
            close()
        }
        drawPath(leftTail, if (isUnlocked) GoldBevelMid else Color(0xFF64748B))
        drawPath(rightTail, if (isUnlocked) GoldBevelDark else Color(0xFF475569))
        // Scalloped rosette circles
        for (i in 0 until 12) {
            val a = i * (2.0 * Math.PI / 12.0)
            drawCircle(
                color = bodyColor,
                radius = r * 0.30f,
                center = Offset(cx + (cos(a) * r * 0.88f).toFloat(), cy + (sin(a) * r * 0.88f).toFloat())
            )
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(rimColor, bodyColor)),
            radius = r * 0.84f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = CardWhite.copy(alpha = 0.85f),
            radius = r * 0.64f,
            center = Offset(cx, cy),
            style = Stroke(width = 2.8f)
        )
    }
}

