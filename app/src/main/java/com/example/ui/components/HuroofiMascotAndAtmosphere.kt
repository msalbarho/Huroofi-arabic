package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.KidProfileEntity
import com.example.data.model.CharacterCompanion
import com.example.profile.AvatarAccessoryStyle
import com.example.profile.AvatarColorTheme
import com.example.profile.AvatarOutfitStyle
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.ForestCanopyGreen
import com.example.ui.theme.ForestSkyTop
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.HillDistant
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.LocalReduceVisualEffects
import com.example.ui.theme.MapSkyHorizon
import com.example.ui.theme.MapSkyMid
import com.example.ui.theme.MapSkyTop
import com.example.ui.theme.MeadowDeep
import com.example.ui.theme.MeadowMid
import com.example.ui.theme.OrchardWarmBg
import com.example.ui.theme.PalaceGoldGlow
import com.example.ui.theme.ParentSlateBg
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import kotlin.math.sin

enum class MascotMood {
    IDLE,
    BLINK,
    WAVE,
    TALKING,
    THINKING,
    HAPPY,
    ENCOURAGING,
    JUMPING,
    CLAPPING,
    CELEBRATING,
    HINTING
}

enum class HuroofiBackgroundVariant {
    DEFAULT_SKY,
    MEADOW_ISLAND,
    FOREST_GROVE,
    ORCHARD_WARM,
    CASTLE_TWILIGHT,
    PALACE_GOLD,
    PARENT_CALM
}

@Composable
fun HuroofiMascot(
    companion: CharacterCompanion,
    modifier: Modifier = Modifier,
    mood: MascotMood = MascotMood.IDLE,
    size: Dp = 72.dp,
    isSpeaking: Boolean = false,
    avatarColorTheme: AvatarColorTheme? = null,
    avatarOutfitStyle: AvatarOutfitStyle? = null,
    avatarAccessoryStyle: AvatarAccessoryStyle? = null,
    onClick: (() -> Unit)? = null
) {
    val animationsActive = LocalAnimationsActive.current
    val reduceVisualEffects = LocalReduceVisualEffects.current
    val effectiveMood = if (isSpeaking && mood == MascotMood.IDLE) MascotMood.TALKING else mood

    val bobY: Float
    val tiltDeg: Float
    val pulseScale: Float

    if (animationsActive) {
        val infinite = rememberInfiniteTransition(label = "mascot_motion")
        val bobAmp = when (effectiveMood) {
            MascotMood.JUMPING, MascotMood.CELEBRATING -> 6.5f
            MascotMood.HAPPY, MascotMood.CLAPPING -> 4.0f
            MascotMood.TALKING, MascotMood.WAVE -> 2.8f
            else -> 1.8f
        }
        val bobDuration = when (effectiveMood) {
            MascotMood.JUMPING, MascotMood.CELEBRATING -> 550
            MascotMood.TALKING -> 420
            else -> 1500
        }
        val b by infinite.animateFloat(
            initialValue = -bobAmp,
            targetValue = bobAmp,
            animationSpec = infiniteRepeatable(
                animation = tween(bobDuration, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mascot_bob"
        )
        val t by infinite.animateFloat(
            initialValue = if (effectiveMood == MascotMood.WAVE || effectiveMood == MascotMood.ENCOURAGING) -4f else -1.5f,
            targetValue = if (effectiveMood == MascotMood.WAVE || effectiveMood == MascotMood.ENCOURAGING) 4f else 1.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mascot_tilt"
        )
        val s by infinite.animateFloat(
            initialValue = 1f,
            targetValue = if (isSpeaking || effectiveMood == MascotMood.CELEBRATING) 1.07f else 1.02f,
            animationSpec = infiniteRepeatable(
                animation = tween(720, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mascot_scale"
        )
        bobY = b
        tiltDeg = t
        pulseScale = s
    } else {
        bobY = 0f
        tiltDeg = 0f
        pulseScale = 1f
    }

    val portraitRes = when (companion) {
        CharacterCompanion.BOY -> R.drawable.img_zaid_portrait
        CharacterCompanion.GIRL -> R.drawable.img_sara_portrait
        CharacterCompanion.ROBOT -> R.drawable.img_robo_portrait
    }
    val ringColor = avatarColorTheme?.let { Color(it.ringColorHex) } ?: Color(companion.themeColor)
    val backdropTint = avatarColorTheme?.let { Color(it.primaryColorHex).copy(alpha = 0.24f) } ?: CardWhite

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationY = bobY
                rotationZ = tiltDeg
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        // Outer Celebration / Speaking Aura
        if (!reduceVisualEffects && (isSpeaking || effectiveMood == MascotMood.CELEBRATING || effectiveMood == MascotMood.HINTING)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(1.12f)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                ButtonGoldTop.copy(alpha = 0.45f),
                                ringColor.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Main Character Portrait Medallion
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(backdropTint)
                .border(3.dp, CardWhite, CircleShape)
                .border(2.5.dp, ringColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(portraitRes)
                    .crossfade(true)
                    .build(),
                contentDescription = companion.arabicName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Vector Outfit / Accessory Accent Emblem (zero emojis)
        val showAccessory = avatarAccessoryStyle != null && avatarAccessoryStyle != AvatarAccessoryStyle.CLASSIC
        if (showAccessory || (avatarOutfitStyle != null && avatarOutfitStyle != AvatarOutfitStyle.ADVENTURER)) {
            val badgeAlignment = if (showAccessory) Alignment.TopEnd else Alignment.BottomEnd
            Box(
                modifier = Modifier
                    .align(badgeAlignment)
                    .size(size * 0.30f)
                    .clip(CircleShape)
                    .background(ringColor)
                    .border(1.5.dp, CardWhite, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize(0.65f)) {
                    val w = this.size.width
                    val h = this.size.height
                    when (avatarAccessoryStyle) {
                        AvatarAccessoryStyle.STAR_CROWN -> {
                            val crown = Path().apply {
                                moveTo(w * 0.1f, h * 0.8f)
                                lineTo(w * 0.15f, h * 0.25f)
                                lineTo(w * 0.38f, h * 0.55f)
                                lineTo(w * 0.5f, h * 0.18f)
                                lineTo(w * 0.62f, h * 0.55f)
                                lineTo(w * 0.85f, h * 0.25f)
                                lineTo(w * 0.9f, h * 0.8f)
                                close()
                            }
                            drawPath(crown, color = ButtonGoldTop)
                        }
                        AvatarAccessoryStyle.SMART_GLASSES -> {
                            drawCircle(CardWhite, radius = w * 0.18f, center = Offset(w * 0.30f, h * 0.5f), style = Stroke(width = 2.2f))
                            drawCircle(CardWhite, radius = w * 0.18f, center = Offset(w * 0.70f, h * 0.5f), style = Stroke(width = 2.2f))
                            drawLine(CardWhite, Offset(w * 0.48f, h * 0.5f), Offset(w * 0.52f, h * 0.5f), strokeWidth = 2.2f)
                        }
                        AvatarAccessoryStyle.HERO_CAPE -> {
                            val shield = Path().apply {
                                moveTo(w * 0.5f, h * 0.12f)
                                lineTo(w * 0.85f, h * 0.30f)
                                lineTo(w * 0.75f, h * 0.75f)
                                lineTo(w * 0.5f, h * 0.90f)
                                lineTo(w * 0.25f, h * 0.75f)
                                lineTo(w * 0.15f, h * 0.30f)
                                close()
                            }
                            drawPath(shield, color = ButtonGoldTop)
                        }
                        else -> {
                            drawCircle(ButtonGoldTop, radius = this.size.minDimension * 0.32f)
                        }
                    }
                }
            }
        }

        // Mood indicator badge on bottom-start corner (sparkle/sound wave/hint dot — zero emojis)
        if (isSpeaking || effectiveMood == MascotMood.CELEBRATING || effectiveMood == MascotMood.HINTING) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(size * 0.30f)
                    .clip(CircleShape)
                    .background(
                        when (effectiveMood) {
                            MascotMood.CELEBRATING -> FreshGreen
                            MascotMood.HINTING -> Color(0xFFF59E0B)
                            else -> DeepBlue
                        }
                    )
                    .border(1.5.dp, CardWhite, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize(0.65f)) {
                    if (effectiveMood == MascotMood.TALKING || isSpeaking) {
                        val c = Offset(this.size.width * 0.25f, this.size.height * 0.5f)
                        drawCircle(CardWhite, radius = this.size.minDimension * 0.16f, center = c)
                        drawArc(
                            color = CardWhite,
                            startAngle = -50f,
                            sweepAngle = 100f,
                            useCenter = false,
                            topLeft = Offset(0f, this.size.height * 0.15f),
                            size = Size(this.size.width * 0.85f, this.size.height * 0.7f),
                            style = Stroke(width = 2.4f)
                        )
                    } else {
                        drawCircle(CardWhite, radius = this.size.minDimension * 0.32f)
                    }
                }
            }
        }
    }
}

@Composable
fun ChildProfileAvatar(
    profile: KidProfileEntity,
    modifier: Modifier = Modifier,
    mood: MascotMood = MascotMood.IDLE,
    size: Dp = 68.dp,
    onClick: (() -> Unit)? = null
) {
    val companion = CharacterCompanion.values().firstOrNull { it.id == profile.companionId } ?: CharacterCompanion.BOY
    HuroofiMascot(
        companion = companion,
        modifier = modifier,
        mood = mood,
        size = size,
        avatarColorTheme = AvatarColorTheme.fromId(profile.avatarColorId),
        avatarOutfitStyle = AvatarOutfitStyle.fromId(profile.outfitStyleId),
        avatarAccessoryStyle = AvatarAccessoryStyle.fromId(profile.avatarAccessoryId),
        onClick = onClick
    )
}

@Composable
fun HuroofiSpeechBubble(
    message: String,
    modifier: Modifier = Modifier,
    accentColor: Color = DeepBlue,
    backgroundColor: Color = CardWhite,
    onReplayAudio: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(22.dp))
            .border(2.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                lineHeight = 21.sp,
                modifier = Modifier.weight(1f)
            )
            if (onReplayAudio != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ButtonGoldTop)
                        .border(1.5.dp, CardWhite, CircleShape)
                        .clickable(onClick = onReplayAudio),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "إِعَادَةُ الصَّوْتِ",
                        tint = TextDark,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HuroofiAnimatedBackground(
    variant: HuroofiBackgroundVariant = HuroofiBackgroundVariant.DEFAULT_SKY,
    modifier: Modifier = Modifier
) {
    val animationsActive = LocalAnimationsActive.current

    val cloudDrift = if (animationsActive && variant != HuroofiBackgroundVariant.PARENT_CALM) {
        val infinite = rememberInfiniteTransition(label = "bg_clouds")
        val progress by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(22000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "cloud_drift"
        )
        progress
    } else {
        0.2f
    }

    val skyColors = when (variant) {
        HuroofiBackgroundVariant.DEFAULT_SKY -> listOf(MapSkyTop, SkyBlueLight, CreamWhite)
        HuroofiBackgroundVariant.MEADOW_ISLAND -> listOf(MapSkyTop, MapSkyMid, MapSkyHorizon)
        HuroofiBackgroundVariant.FOREST_GROVE -> listOf(ForestSkyTop, SkyBlueLight, Color(0xFFEBFBEE))
        HuroofiBackgroundVariant.ORCHARD_WARM -> listOf(SkyBlue, Color(0xFFFFE8B5), OrchardWarmBg)
        HuroofiBackgroundVariant.CASTLE_TWILIGHT -> listOf(Color(0xFF8EC5FC), Color(0xFFE0C3FC), CreamWhite)
        HuroofiBackgroundVariant.PALACE_GOLD -> listOf(SkyBlue, Color(0xFFFEF08A), PalaceGoldGlow)
        HuroofiBackgroundVariant.PARENT_CALM -> listOf(ParentSlateBg, Color(0xFFEBF2FA), ParentSlateBg)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(skyColors))
    ) {
        val w = size.width
        val h = size.height

        if (variant == HuroofiBackgroundVariant.PARENT_CALM) {
            // Subtle calm geometric background arcs for Parent Dashboard
            drawCircle(
                color = Color(0xFFDBEAFE).copy(alpha = 0.45f),
                radius = w * 0.45f,
                center = Offset(w * 0.92f, h * 0.08f)
            )
            drawCircle(
                color = Color(0xFFD1FAE5).copy(alpha = 0.35f),
                radius = w * 0.38f,
                center = Offset(w * 0.05f, h * 0.85f)
            )
            return@Canvas
        }

        // Soft glowing sun orb
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF59D).copy(alpha = 0.78f), Color.Transparent),
                center = Offset(w * 0.16f, h * 0.11f),
                radius = w * 0.22f
            ),
            radius = w * 0.22f,
            center = Offset(w * 0.16f, h * 0.11f)
        )

        // Drifting layered cartoon clouds
        fun drawCloud(cx: Float, cy: Float, scale: Float) {
            val cColor = Color.White.copy(alpha = 0.78f)
            drawCircle(cColor, radius = 26f * scale, center = Offset(cx - 24f * scale, cy + 4f * scale))
            drawCircle(cColor, radius = 34f * scale, center = Offset(cx, cy - 6f * scale))
            drawCircle(cColor, radius = 24f * scale, center = Offset(cx + 26f * scale, cy + 5f * scale))
            drawRoundRect(
                color = cColor,
                topLeft = Offset(cx - 38f * scale, cy + 2f * scale),
                size = Size(76f * scale, 26f * scale),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f * scale, 14f * scale)
            )
        }

        val c1x = ((w * 0.2f + cloudDrift * w * 1.25f) % (w * 1.3f)) - w * 0.15f
        val c2x = ((w * 0.75f + cloudDrift * w * 0.9f) % (w * 1.3f)) - w * 0.15f
        drawCloud(c1x, h * 0.10f, 1.15f)
        drawCloud(c2x, h * 0.18f, 0.9f)

        // Soft rolling horizon hills at the bottom
        val hillFarColor = when (variant) {
            HuroofiBackgroundVariant.FOREST_GROVE -> ForestCanopyGreen.copy(alpha = 0.22f)
            HuroofiBackgroundVariant.PALACE_GOLD -> Color(0xFFFDE68A).copy(alpha = 0.45f)
            else -> HillDistant.copy(alpha = 0.28f)
        }
        val hillNearColor = when (variant) {
            HuroofiBackgroundVariant.FOREST_GROVE -> ForestCanopyGreen.copy(alpha = 0.34f)
            HuroofiBackgroundVariant.ORCHARD_WARM -> MeadowMid.copy(alpha = 0.20f)
            HuroofiBackgroundVariant.PALACE_GOLD -> MeadowMid.copy(alpha = 0.18f)
            else -> MeadowMid.copy(alpha = 0.22f)
        }

        val farHill = Path().apply {
            moveTo(0f, h * 0.84f)
            quadraticTo(w * 0.25f, h * 0.75f, w * 0.55f, h * 0.83f)
            quadraticTo(w * 0.80f, h * 0.90f, w, h * 0.80f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(farHill, color = hillFarColor)

        val nearHill = Path().apply {
            moveTo(0f, h * 0.90f)
            quadraticTo(w * 0.35f, h * 0.83f, w * 0.72f, h * 0.91f)
            quadraticTo(w * 0.88f, h * 0.94f, w, h * 0.88f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(nearHill, color = hillNearColor)
    }
}
