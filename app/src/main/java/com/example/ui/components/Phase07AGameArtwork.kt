package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AdventureHeroChoice
import com.example.game.AdventureWorldTheme
import com.example.game.SpaceshipColorStyle
import com.example.game.SpaceshipStyle
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.VibrantPink
import com.example.ui.theme.WarmOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 2.5D / 3D cartoon artwork for Phase 07A games:
 * - Letter Adventure platformer worlds, rope bridges, magic gates & animated heroes
 * - Little Supermarket rolling shopping cart & checkout register
 * - Space Adventure customizable spaceships, planets, portals & friendly cartoon meteors
 */

fun DrawScope.drawAdventureWorldBackdrop(
    world: AdventureWorldTheme,
    bridgeUnlocked: Boolean,
    ambientPhase: Float
) {
    val w = size.width
    val h = size.height
    val groundTopY = h * 0.80f

    // Soft glowing horizon mist over background art
    drawRect(
        brush = Brush.verticalGradient(
            listOf(
                Color(world.skyHex).copy(alpha = 0.24f),
                Color.Transparent,
                Color(world.groundHex).copy(alpha = 0.16f)
            )
        )
    )

    // Drifting puffy cartoon clouds
    for (i in 0 until 3) {
        val cloudX = ((w * (0.18f + i * 0.34f) + ambientPhase * w * 0.12f) % (w * 1.15f)) - w * 0.08f
        val cloudY = h * (0.11f + (i % 2) * 0.06f)
        drawCircle(CardWhite.copy(alpha = 0.72f), radius = w * 0.045f, center = Offset(cloudX, cloudY))
        drawCircle(CardWhite.copy(alpha = 0.72f), radius = w * 0.055f, center = Offset(cloudX + w * 0.045f, cloudY - w * 0.015f))
        drawCircle(CardWhite.copy(alpha = 0.72f), radius = w * 0.040f, center = Offset(cloudX + w * 0.09f, cloudY))
    }

    // Castle towers or island palms or mountain snow peaks based on world
    when (world) {
        AdventureWorldTheme.CASTLE -> {
            drawRoundRect(
                color = Color(0xFFDDD6FE).copy(alpha = 0.80f),
                topLeft = Offset(w * 0.05f, h * 0.36f),
                size = Size(w * 0.12f, groundTopY - h * 0.36f),
                cornerRadius = CornerRadius(12f)
            )
            drawCircle(VibrantPink.copy(alpha = 0.85f), radius = w * 0.06f, center = Offset(w * 0.11f, h * 0.36f))
        }
        AdventureWorldTheme.ISLAND -> {
            drawRect(
                color = SkyBlue.copy(alpha = 0.36f),
                topLeft = Offset(0f, groundTopY + h * 0.05f),
                size = Size(w, h * 0.15f)
            )
        }
        AdventureWorldTheme.MOUNTAINS -> {
            val peak = Path().apply {
                moveTo(w * 0.04f, groundTopY)
                lineTo(w * 0.18f, h * 0.34f)
                lineTo(w * 0.34f, groundTopY)
                close()
            }
            drawPath(peak, Color(0xFF94A3B8).copy(alpha = 0.42f))
        }
        AdventureWorldTheme.FOREST -> {
            drawCircle(FreshGreen.copy(alpha = 0.35f), radius = w * 0.11f, center = Offset(w * 0.10f, groundTopY - h * 0.05f))
            drawCircle(FreshGreen.copy(alpha = 0.35f), radius = w * 0.12f, center = Offset(w * 0.90f, groundTopY - h * 0.06f))
        }
    }

    // Main solid ground ledge (safe floor across entire width so there is NEVER a scary pit)
    drawRoundRect(
        color = Color(0xFF78350F).copy(alpha = 0.88f),
        topLeft = Offset(-8f, groundTopY + 8f),
        size = Size(w + 16f, h - groundTopY),
        cornerRadius = CornerRadius(24f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color(world.groundHex), Color(world.accentHex))
        ),
        topLeft = Offset(-8f, groundTopY),
        size = Size(w + 16f, h * 0.075f),
        cornerRadius = CornerRadius(20f)
    )

    // 3 Elevated 2.5D Stone/Moss Platforms
    val platformSpecs = listOf(
        Triple(0.08f, 0.56f, 0.24f),
        Triple(0.38f, 0.42f, 0.24f),
        Triple(0.68f, 0.56f, 0.24f)
    )
    platformSpecs.forEach { (px, py, pw) ->
        val left = w * px
        val top = h * py
        val platW = w * pw
        // Drop shadow
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.18f),
            topLeft = Offset(left + 4f, top + 10f),
            size = Size(platW, h * 0.055f),
            cornerRadius = CornerRadius(18f)
        )
        // Earthy underside
        drawRoundRect(
            color = Color(0xFF92400E),
            topLeft = Offset(left, top + 6f),
            size = Size(platW, h * 0.048f),
            cornerRadius = CornerRadius(16f)
        )
        // Lush moss / tile cap
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(CardWhite.copy(alpha = 0.35f), Color(world.groundHex))),
            topLeft = Offset(left, top),
            size = Size(platW, h * 0.032f),
            cornerRadius = CornerRadius(16f)
        )
    }

    // Wooden Rope Bridge connecting middle to right portal (glows gold when unlocked)
    val bridgeY = h * 0.48f
    val bridgeStartX = w * 0.60f
    val bridgeEndX = w * 0.72f
    val plankCount = 5
    val plankW = (bridgeEndX - bridgeStartX) / plankCount
    for (p in 0 until plankCount) {
        val alpha = if (bridgeUnlocked) 0.95f else 0.42f
        val color = if (bridgeUnlocked) GoldenYellow else Color(0xFFB45309)
        drawRoundRect(
            color = color.copy(alpha = alpha),
            topLeft = Offset(bridgeStartX + p * plankW + 2f, bridgeY + (if (bridgeUnlocked) 0f else 6f)),
            size = Size(plankW - 4f, 10f),
            cornerRadius = CornerRadius(5f)
        )
    }

    // Magic Goal Portal / Gate on right edge
    val portalX = w * 0.90f
    val portalY = groundTopY - h * 0.18f
    val glowColor = if (bridgeUnlocked) FreshGreen else DeepPurple
    drawCircle(glowColor.copy(alpha = 0.28f), radius = w * 0.075f, center = Offset(portalX, portalY))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(if (bridgeUnlocked) ButtonGoldTop else ButtonGoldTop.copy(alpha = 0.55f), glowColor)),
        topLeft = Offset(portalX - w * 0.045f, portalY - h * 0.08f),
        size = Size(w * 0.09f, h * 0.18f),
        cornerRadius = CornerRadius(w * 0.045f)
    )
    drawRoundRect(
        color = if (bridgeUnlocked) MintLight else SkyBlueLight.copy(alpha = 0.75f),
        topLeft = Offset(portalX - w * 0.03f, portalY - h * 0.06f),
        size = Size(w * 0.06f, h * 0.15f),
        cornerRadius = CornerRadius(w * 0.03f)
    )
}

fun DrawScope.drawAdventureHeroArt(
    hero: AdventureHeroChoice,
    facingRight: Boolean,
    walkCycle: Float,
    isJumping: Boolean,
    isCelebrating: Boolean
) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.36f
    val stride = if (isJumping) r * 0.25f else sin(walkCycle * 2f * PI.toFloat()) * r * 0.22f
    val dir = if (facingRight) 1f else -1f

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = if (isJumping) 0.14f else 0.26f),
        topLeft = Offset(cx - r * 0.65f, cy + r * 0.75f),
        size = Size(r * 1.30f, r * 0.30f)
    )

    when (hero) {
        AdventureHeroChoice.ROBO -> {
            // Animated Legs
            drawLine(DeepBlue, Offset(cx - r * 0.20f, cy + r * 0.45f), Offset(cx - r * 0.20f - stride, cy + r * 0.80f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
            drawLine(DeepBlue, Offset(cx + r * 0.20f, cy + r * 0.45f), Offset(cx + r * 0.20f + stride, cy + r * 0.80f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
            // Body
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(SkyBlueLight, SkyBlue)),
                topLeft = Offset(cx - r * 0.46f, cy - r * 0.05f),
                size = Size(r * 0.92f, r * 0.58f),
                cornerRadius = CornerRadius(r * 0.22f)
            )
            // Head + Visor
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(CardWhite, SkyBlueLight)),
                topLeft = Offset(cx - r * 0.52f, cy - r * 0.72f),
                size = Size(r * 1.04f, r * 0.64f),
                cornerRadius = CornerRadius(r * 0.28f)
            )
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(cx - r * 0.38f + dir * r * 0.05f, cy - r * 0.58f),
                size = Size(r * 0.76f, r * 0.36f),
                cornerRadius = CornerRadius(r * 0.16f)
            )
            // Glowing eyes
            val eyeColor = if (isCelebrating) GoldenYellow else Color(0xFF38BDF8)
            drawCircle(eyeColor, radius = r * 0.09f, center = Offset(cx - r * 0.15f + dir * r * 0.08f, cy - r * 0.40f))
            drawCircle(eyeColor, radius = r * 0.09f, center = Offset(cx + r * 0.18f + dir * r * 0.08f, cy - r * 0.40f))
            // Antenna
            drawLine(GoldenYellow, Offset(cx, cy - r * 0.72f), Offset(cx, cy - r * 0.95f), strokeWidth = r * 0.09f, cap = StrokeCap.Round)
            drawCircle(GoldenYellow, radius = r * 0.11f, center = Offset(cx, cy - r * 0.96f))
        }

        AdventureHeroChoice.SARA -> {
            // Animated Shoes
            drawLine(DeepPurple, Offset(cx - r * 0.20f, cy + r * 0.45f), Offset(cx - r * 0.20f - stride, cy + r * 0.80f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
            drawLine(DeepPurple, Offset(cx + r * 0.20f, cy + r * 0.45f), Offset(cx + r * 0.20f + stride, cy + r * 0.80f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
            // Tunic & Pink Hijab
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFF472B6), VibrantPink)),
                topLeft = Offset(cx - r * 0.46f, cy - r * 0.06f),
                size = Size(r * 0.92f, r * 0.58f),
                cornerRadius = CornerRadius(r * 0.24f)
            )
            drawCircle(VibrantPink, radius = r * 0.52f, center = Offset(cx, cy - r * 0.40f))
            drawCircle(Color(0xFFFDE68A), radius = r * 0.36f, center = Offset(cx + dir * r * 0.05f, cy - r * 0.38f))
            drawCircle(Color(0xFF1E293B), radius = r * 0.06f, center = Offset(cx - r * 0.10f + dir * r * 0.08f, cy - r * 0.42f))
            drawCircle(Color(0xFF1E293B), radius = r * 0.06f, center = Offset(cx + r * 0.14f + dir * r * 0.08f, cy - r * 0.42f))
            drawCircle(ButtonGoldTop, radius = r * 0.12f, center = Offset(cx + r * 0.38f, cy - r * 0.72f))
        }

        AdventureHeroChoice.ZAID -> {
            // Animated Boots
            drawLine(Color(0xFF78350F), Offset(cx - r * 0.20f, cy + r * 0.45f), Offset(cx - r * 0.20f - stride, cy + r * 0.80f), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
            drawLine(Color(0xFF78350F), Offset(cx + r * 0.20f, cy + r * 0.45f), Offset(cx + r * 0.20f + stride, cy + r * 0.80f), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
            // Backpack & Jacket
            drawRoundRect(CheerfulRed, topLeft = Offset(cx - dir * r * 0.56f, cy - r * 0.02f), size = Size(r * 0.32f, r * 0.46f), cornerRadius = CornerRadius(r * 0.12f))
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(SkyBlue, DeepBlue)),
                topLeft = Offset(cx - r * 0.44f, cy - r * 0.06f),
                size = Size(r * 0.88f, r * 0.56f),
                cornerRadius = CornerRadius(r * 0.22f)
            )
            // Head + Hair
            drawCircle(Color(0xFFFDE68A), radius = r * 0.44f, center = Offset(cx, cy - r * 0.42f))
            drawArc(
                color = Color(0xFF78350F),
                startAngle = 175f,
                sweepAngle = 190f,
                useCenter = true,
                topLeft = Offset(cx - r * 0.46f, cy - r * 0.90f),
                size = Size(r * 0.92f, r * 0.62f)
            )
            drawCircle(Color(0xFF1E293B), radius = r * 0.07f, center = Offset(cx - r * 0.14f + dir * r * 0.08f, cy - r * 0.44f))
            drawCircle(Color(0xFF1E293B), radius = r * 0.07f, center = Offset(cx + r * 0.14f + dir * r * 0.08f, cy - r * 0.44f))
        }
    }
}

@Composable
fun SupermarketCartVisual(
    cartItemKeys: List<String>,
    rollingToCheckout: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite.copy(alpha = 0.96f),
        border = androidx.compose.foundation.BorderStroke(
            2.5.dp,
            if (rollingToCheckout) FreshGreen else DeepBlue.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Rolling Shopping Cart Basket
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SkyBlueLight.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    HuroofiCartoonIllustration(
                        key = "supermarket",
                        contentDescription = "عَرَبَةُ التَّسَوُّقِ",
                        modifier = Modifier.size(36.dp),
                        preferPhoto = false
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (cartItemKeys.isEmpty()) "السَّلَّةُ فَارِغَةٌ" else "فِي السَّلَّةِ (${cartItemKeys.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (cartItemKeys.isEmpty()) {
                            Text(
                                text = "اضْغَطْ أَوِ اسْحَبِ الْمُنْتَجَاتِ هُنَا",
                                fontSize = 11.sp,
                                color = TextDark.copy(alpha = 0.7f),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        } else {
                            cartItemKeys.take(5).forEach { key ->
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(MintLight)
                                        .border(1.dp, FreshGreen, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    HuroofiCartoonIllustration(
                                        key = key,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        preferPhoto = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Cartoon Toy Cash Register / Cashier Counter
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (rollingToCheckout) MintLight else ButtonGoldTop.copy(alpha = 0.25f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Canvas(modifier = Modifier.size(30.dp)) {
                    drawRoundRect(DeepPurple, topLeft = Offset(size.width * 0.12f, size.height * 0.45f), size = Size(size.width * 0.76f, size.height * 0.44f), cornerRadius = CornerRadius(6f))
                    drawRoundRect(SkyBlueLight, topLeft = Offset(size.width * 0.22f, size.height * 0.14f), size = Size(size.width * 0.56f, size.height * 0.28f), cornerRadius = CornerRadius(5f))
                    drawRoundRect(GoldenYellow, topLeft = Offset(size.width * 0.24f, size.height * 0.66f), size = Size(size.width * 0.52f, size.height * 0.14f), cornerRadius = CornerRadius(3f))
                }
                Text(
                    text = "الْمُحَاسِبُ",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (rollingToCheckout) DarkGreen else DeepBlue
                )
            }
        }
    }
}

fun DrawScope.drawSpaceWorldBackdrop(
    twinklePhase: Float,
    portalUnlocked: Boolean
) {
    val w = size.width
    val h = size.height

    // Subtle deep space tint over generated backdrop
    drawRect(
        brush = Brush.verticalGradient(
            listOf(
                Color(0xFF0F172A).copy(alpha = 0.34f),
                Color(0xFF1E1B4B).copy(alpha = 0.22f),
                Color(0xFF0F172A).copy(alpha = 0.38f)
            )
        )
    )

    // Twinkling stars
    val starSeeds = listOf(
        0.10f to 0.14f, 0.26f to 0.28f, 0.42f to 0.12f,
        0.64f to 0.18f, 0.85f to 0.24f, 0.16f to 0.62f,
        0.78f to 0.70f, 0.52f to 0.82f, 0.32f to 0.76f
    )
    starSeeds.forEachIndexed { idx, (sx, sy) ->
        val pulse = 0.45f + 0.55f * ((sin((twinklePhase * 2f * PI + idx).toFloat()) + 1f) * 0.5f)
        drawCircle(
            color = GoldenYellow.copy(alpha = pulse),
            radius = 3.5f + (idx % 3) * 1.5f,
            center = Offset(w * sx, h * sy)
        )
    }

    // Ringed background planet on top-left
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFDBA74), WarmOrange)),
        radius = w * 0.085f,
        center = Offset(w * 0.14f, h * 0.16f)
    )
    rotate(degrees = -18f, pivot = Offset(w * 0.14f, h * 0.16f)) {
        drawOval(
            color = ButtonGoldTop.copy(alpha = 0.65f),
            topLeft = Offset(w * 0.02f, h * 0.135f),
            size = Size(w * 0.24f, h * 0.05f),
            style = Stroke(width = 5f)
        )
    }

    // Glowing Space Warp Portal at top-right
    val portalCenter = Offset(w * 0.87f, h * 0.15f)
    val portalColor = if (portalUnlocked) FreshGreen else DeepPurple
    drawCircle(portalColor.copy(alpha = 0.28f), radius = w * 0.095f, center = portalCenter)
    drawCircle(portalColor, radius = w * 0.068f, center = portalCenter, style = Stroke(width = 6f))
    drawCircle(if (portalUnlocked) MintLight else SkyBlueLight.copy(alpha = 0.6f), radius = w * 0.045f, center = portalCenter)
}

fun DrawScope.drawFriendlyCartoonMeteor(center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFCBD5E1), Color(0xFF64748B))),
        radius = radius,
        center = center
    )
    drawCircle(Color(0xFF475569).copy(alpha = 0.55f), radius = radius * 0.24f, center = Offset(center.x - radius * 0.30f, center.y - radius * 0.20f))
    drawCircle(Color(0xFF475569).copy(alpha = 0.55f), radius = radius * 0.18f, center = Offset(center.x + radius * 0.28f, center.y + radius * 0.24f))
}

fun DrawScope.drawCustomizableSpaceshipArt(
    style: SpaceshipStyle,
    colorStyle: SpaceshipColorStyle,
    thrustPulse: Float
) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.50f
    val r = size.minDimension * 0.38f
    val primary = Color(colorStyle.primaryHex)
    val glow = Color(colorStyle.glowHex)

    // Thruster flame underneath
    val flameR = r * (0.28f + thrustPulse * 0.16f)
    drawCircle(WarmOrange.copy(alpha = 0.85f), radius = flameR, center = Offset(cx, cy + r * 0.75f))
    drawCircle(GoldenYellow, radius = flameR * 0.6f, center = Offset(cx, cy + r * 0.66f))

    when (style) {
        SpaceshipStyle.CRESCENT_CRUISER -> {
            // Swept crescent wings
            val wings = Path().apply {
                moveTo(cx, cy - r * 0.85f)
                lineTo(cx + r * 0.92f, cy + r * 0.45f)
                lineTo(cx, cy + r * 0.22f)
                lineTo(cx - r * 0.92f, cy + r * 0.45f)
                close()
            }
            drawPath(wings, Brush.verticalGradient(listOf(glow, primary)))
            drawCircle(SkyBlueLight, radius = r * 0.26f, center = Offset(cx, cy - r * 0.12f))
        }
        SpaceshipStyle.GALAXY_EXPLORER -> {
            // Round saucer + twin pods
            drawCircle(primary, radius = r * 0.24f, center = Offset(cx - r * 0.66f, cy + r * 0.18f))
            drawCircle(primary, radius = r * 0.24f, center = Offset(cx + r * 0.66f, cy + r * 0.18f))
            drawOval(Brush.verticalGradient(listOf(glow, primary)), topLeft = Offset(cx - r * 0.72f, cy - r * 0.32f), size = Size(r * 1.44f, r * 0.80f))
            drawArc(SkyBlueLight, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - r * 0.44f, cy - r * 0.62f), size = Size(r * 0.88f, r * 0.62f))
        }
        SpaceshipStyle.GOLDEN_ROCKET -> {
            // Sleek royal starship
            val leftFin = Path().apply { moveTo(cx - r * 0.35f, cy + r * 0.1f); lineTo(cx - r * 0.85f, cy + r * 0.56f); lineTo(cx - r * 0.30f, cy + r * 0.52f); close() }
            val rightFin = Path().apply { moveTo(cx + r * 0.35f, cy + r * 0.1f); lineTo(cx + r * 0.85f, cy + r * 0.56f); lineTo(cx + r * 0.30f, cy + r * 0.52f); close() }
            drawPath(leftFin, GoldenYellow)
            drawPath(rightFin, GoldenYellow)
            drawOval(Brush.verticalGradient(listOf(CardWhite, glow, primary)), topLeft = Offset(cx - r * 0.44f, cy - r * 0.84f), size = Size(r * 0.88f, r * 1.42f))
            drawCircle(DeepPurple, radius = r * 0.24f, center = Offset(cx, cy - r * 0.22f))
            drawCircle(GoldenYellow, radius = r * 0.12f, center = Offset(cx, cy - r * 0.22f))
        }
        SpaceshipStyle.STAR_SHUTTLE -> {
            val leftWing = Path().apply { moveTo(cx - r * 0.32f, cy - r * 0.10f); lineTo(cx - r * 0.86f, cy + r * 0.52f); lineTo(cx - r * 0.24f, cy + r * 0.50f); close() }
            val rightWing = Path().apply { moveTo(cx + r * 0.32f, cy - r * 0.10f); lineTo(cx + r * 0.86f, cy + r * 0.52f); lineTo(cx + r * 0.24f, cy + r * 0.50f); close() }
            drawPath(leftWing, glow)
            drawPath(rightWing, glow)
            drawOval(Brush.verticalGradient(listOf(CardWhite, primary)), topLeft = Offset(cx - r * 0.44f, cy - r * 0.82f), size = Size(r * 0.88f, r * 1.38f))
            drawCircle(SkyBlueLight, radius = r * 0.22f, center = Offset(cx, cy - r * 0.22f))
        }
    }
}
