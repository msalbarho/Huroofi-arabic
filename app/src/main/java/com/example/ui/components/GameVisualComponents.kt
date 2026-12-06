package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.BalloonShapeStyle
import com.example.game.CarColorStyle
import com.example.game.CarModelStyle
import com.example.game.EducationalGameEngine
import com.example.game.RacingEnvironment
import com.example.game.TrainThemeStyle
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.MeadowDeep
import com.example.ui.theme.MeadowMid
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.WarmOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun racingLaneCenterXFraction(laneIndex: Int, progressY: Float): Float {
    val safeLane = laneIndex.coerceIn(0, 2)
    val t = progressY.coerceIn(0f, 1f)
    // Perspective narrows at horizon (t = 0) and widens at car (t = 1)
    val topHalfWidth = 0.21f
    val bottomHalfWidth = 0.41f
    val halfWidth = topHalfWidth + (bottomHalfWidth - topHalfWidth) * t
    val laneOffsetFactor = when (safeLane) {
        0 -> -0.66f
        1 -> 0f
        else -> 0.66f
    }
    return 0.5f + laneOffsetFactor * halfWidth
}

fun DrawScope.drawPerspectiveRacingTrack(
    environment: RacingEnvironment,
    roadPhase: Float,
    showFinishLine: Boolean = false,
    checkpointProgress: Float = 0f
) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.16f

    // 1. Sky & Horizon Backdrop per Environment
    val skyColors = when (environment) {
        RacingEnvironment.MEADOW -> listOf(Color(0xFF7DD3FC), Color(0xFFE0F2FE))
        RacingEnvironment.DESERT -> listOf(Color(0xFFFDE68A), Color(0xFFFEF3C7))
        RacingEnvironment.CITY -> listOf(Color(0xFF60A5FA), Color(0xFFDBEAFE))
        RacingEnvironment.SNOW -> listOf(Color(0xFF93C5FD), Color(0xFFF0F9FF))
    }
    drawRect(
        brush = Brush.verticalGradient(skyColors),
        topLeft = Offset.Zero,
        size = Size(w, horizonY + 8f)
    )

    // Sun / Clouds
    val sunColor = when (environment) {
        RacingEnvironment.DESERT -> WarmOrange
        RacingEnvironment.SNOW -> Color(0xFFE0F2FE)
        else -> GoldenYellow
    }
    drawCircle(sunColor, radius = w * 0.055f, center = Offset(w * 0.84f, horizonY * 0.42f))

    // 2. Ground terrain below horizon
    val groundColors = when (environment) {
        RacingEnvironment.MEADOW -> listOf(MeadowMid, MeadowDeep)
        RacingEnvironment.DESERT -> listOf(Color(0xFFFCD34D), Color(0xFFD97706))
        RacingEnvironment.CITY -> listOf(Color(0xFF94A3B8), Color(0xFF64748B))
        RacingEnvironment.SNOW -> listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1))
    }
    drawRect(
        brush = Brush.verticalGradient(groundColors),
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY)
    )

    // Distant hills / city skyline / snow peaks along horizon
    when (environment) {
        RacingEnvironment.CITY -> {
            val bColors = listOf(Color(0xFFA78BFA), Color(0xFF38BDF8), Color(0xFFF472B6), Color(0xFFFBBF24))
            for (i in 0 until 8) {
                val bx = w * (i * 0.13f)
                val bh = h * (0.07f + (i % 3) * 0.03f)
                drawRoundRect(
                    color = bColors[i % bColors.size].copy(alpha = 0.72f),
                    topLeft = Offset(bx, horizonY - bh + 4f),
                    size = Size(w * 0.11f, bh),
                    cornerRadius = CornerRadius(6f)
                )
            }
        }
        RacingEnvironment.SNOW -> {
            for (i in 0 until 4) {
                val peakX = w * (0.14f + i * 0.24f)
                val peak = Path().apply {
                    moveTo(peakX - w * 0.14f, horizonY + 4f)
                    lineTo(peakX, horizonY - h * 0.10f)
                    lineTo(peakX + w * 0.14f, horizonY + 4f)
                    close()
                }
                drawPath(peak, Color(0xFFF8FAFC))
            }
        }
        else -> {
            val hillColor = if (environment == RacingEnvironment.DESERT) Color(0xFFF59E0B) else Color(0xFF86EFAC)
            drawOval(hillColor.copy(alpha = 0.7f), topLeft = Offset(-w * 0.08f, horizonY - h * 0.06f), size = Size(w * 0.56f, h * 0.13f))
            drawOval(hillColor.copy(alpha = 0.85f), topLeft = Offset(w * 0.48f, horizonY - h * 0.05f), size = Size(w * 0.62f, h * 0.12f))
        }
    }

    // 3. Perspective Asphalt Trapezoid
    val roadTopLeftX = w * 0.29f
    val roadTopRightX = w * 0.71f
    val roadBotLeftX = w * 0.07f
    val roadBotRightX = w * 0.93f

    // Shoulder border
    val shoulderPath = Path().apply {
        moveTo(roadTopLeftX - w * 0.015f, horizonY)
        lineTo(roadTopRightX + w * 0.015f, horizonY)
        lineTo(roadBotRightX + w * 0.025f, h)
        lineTo(roadBotLeftX - w * 0.025f, h)
        close()
    }
    val shoulderColor = if (environment == RacingEnvironment.DESERT) Color(0xFFFEF3C7) else CardWhite
    drawPath(shoulderPath, shoulderColor.copy(alpha = 0.9f))

    val roadPath = Path().apply {
        moveTo(roadTopLeftX, horizonY)
        lineTo(roadTopRightX, horizonY)
        lineTo(roadBotRightX, h)
        lineTo(roadBotLeftX, h)
        close()
    }
    val roadTint = when (environment) {
        RacingEnvironment.SNOW -> listOf(Color(0xFF475569), Color(0xFF334155))
        RacingEnvironment.DESERT -> listOf(Color(0xFF57534E), Color(0xFF44403C))
        else -> listOf(Color(0xFF334155), Color(0xFF1E293B))
    }
    drawPath(roadPath, Brush.verticalGradient(roadTint))

    // 4. Scrolling Perspective Lane Dividers (3 clear lanes)
    val segments = 9
    for (s in 0 until segments) {
        val t0 = ((s.toFloat() + (roadPhase % 1f)) / segments.toFloat()).coerceIn(0f, 1f)
        val t1 = ((s.toFloat() + 0.52f + (roadPhase % 1f)) / segments.toFloat()).coerceIn(0f, 1f)
        if (t1 <= t0) continue
        val y0 = horizonY + (h - horizonY) * (t0 * t0 * 0.45f + t0 * 0.55f)
        val y1 = horizonY + (h - horizonY) * (t1 * t1 * 0.45f + t1 * 0.55f)

        val l1TopX = roadTopLeftX + (roadTopRightX - roadTopLeftX) / 3f
        val l1BotX = roadBotLeftX + (roadBotRightX - roadBotLeftX) / 3f
        val l2TopX = roadTopLeftX + (roadTopRightX - roadTopLeftX) * (2f / 3f)
        val l2BotX = roadBotLeftX + (roadBotRightX - roadBotLeftX) * (2f / 3f)

        val p0 = (y0 - horizonY) / (h - horizonY)
        val p1 = (y1 - horizonY) / (h - horizonY)

        drawLine(
            color = CardWhite.copy(alpha = 0.72f),
            start = Offset(l1TopX + (l1BotX - l1TopX) * p0, y0),
            end = Offset(l1TopX + (l1BotX - l1TopX) * p1, y1),
            strokeWidth = 3f + p1 * 5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = CardWhite.copy(alpha = 0.72f),
            start = Offset(l2TopX + (l2BotX - l2TopX) * p0, y0),
            end = Offset(l2TopX + (l2BotX - l2TopX) * p1, y1),
            strokeWidth = 3f + p1 * 5f,
            cap = StrokeCap.Round
        )
    }

    // 5. Parallax Roadside Scenery (Trees / Palms / Buildings / Snowmen)
    for (k in 0 until 4) {
        val rawT = ((k * 0.25f) + (roadPhase % 1f) * 0.25f) % 1f
        val depth = rawT * rawT * 0.4f + rawT * 0.6f
        val py = horizonY + (h - horizonY) * depth
        val leftRoadEdge = roadTopLeftX + (roadBotLeftX - roadTopLeftX) * depth
        val rightRoadEdge = roadTopRightX + (roadBotRightX - roadTopRightX) * depth
        val scale = (0.35f + depth * 0.85f) * w * 0.045f

        drawRoadsideProp(environment, Offset(leftRoadEdge * 0.45f, py), scale)
        drawRoadsideProp(environment, Offset(rightRoadEdge + (w - rightRoadEdge) * 0.55f, py), scale)
    }

    // 6. Optional Checkered Finish / Checkpoint Banner
    if (showFinishLine) {
        val fy = horizonY + (h - horizonY) * 0.22f
        val leftX = roadTopLeftX + (roadBotLeftX - roadTopLeftX) * 0.22f
        val rightX = roadTopRightX + (roadBotRightX - roadTopRightX) * 0.22f
        val squares = 10
        val sqW = (rightX - leftX) / squares
        for (i in 0 until squares) {
            drawRect(
                color = if (i % 2 == 0) CardWhite else TextDark,
                topLeft = Offset(leftX + i * sqW, fy),
                size = Size(sqW, 12f)
            )
        }
    }

    // Progress ribbon at road horizon
    if (checkpointProgress > 0f) {
        drawRoundRect(
            color = ButtonGoldTop.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.30f, horizonY - 6f),
            size = Size(w * 0.40f * checkpointProgress.coerceIn(0f, 1f), 6f),
            cornerRadius = CornerRadius(3f)
        )
    }
}

private fun DrawScope.drawRoadsideProp(
    env: RacingEnvironment,
    center: Offset,
    propSize: Float
) {
    when (env) {
        RacingEnvironment.MEADOW -> {
            drawRoundRect(
                color = Color(0xFF78350F),
                topLeft = Offset(center.x - propSize * 0.18f, center.y - propSize * 0.2f),
                size = Size(propSize * 0.36f, propSize * 0.85f),
                cornerRadius = CornerRadius(4f)
            )
            drawCircle(FreshGreen, radius = propSize * 0.72f, center = Offset(center.x, center.y - propSize * 0.45f))
            drawCircle(Color(0xFF86EFAC), radius = propSize * 0.45f, center = Offset(center.x - propSize * 0.2f, center.y - propSize * 0.65f))
        }
        RacingEnvironment.DESERT -> {
            // Cartoon cactus / palm
            drawRoundRect(
                color = Color(0xFF15803D),
                topLeft = Offset(center.x - propSize * 0.18f, center.y - propSize * 0.85f),
                size = Size(propSize * 0.36f, propSize * 1.3f),
                cornerRadius = CornerRadius(propSize * 0.18f)
            )
            drawCircle(Color(0xFF22C55E), radius = propSize * 0.28f, center = Offset(center.x - propSize * 0.36f, center.y - propSize * 0.45f))
            drawCircle(Color(0xFF22C55E), radius = propSize * 0.28f, center = Offset(center.x + propSize * 0.36f, center.y - propSize * 0.55f))
        }
        RacingEnvironment.CITY -> {
            // Colorful street lamp / shop kiosk
            drawRoundRect(
                color = Color(0xFF8B5CF6),
                topLeft = Offset(center.x - propSize * 0.5f, center.y - propSize * 0.9f),
                size = Size(propSize, propSize * 1.4f),
                cornerRadius = CornerRadius(6f)
            )
            drawCircle(GoldenYellow, radius = propSize * 0.24f, center = Offset(center.x, center.y - propSize * 0.4f))
        }
        RacingEnvironment.SNOW -> {
            // Snow-capped pine tree
            val tree = Path().apply {
                moveTo(center.x, center.y - propSize * 1.15f)
                lineTo(center.x - propSize * 0.68f, center.y + propSize * 0.45f)
                lineTo(center.x + propSize * 0.68f, center.y + propSize * 0.45f)
                close()
            }
            drawPath(tree, Color(0xFF0F766E))
            val cap = Path().apply {
                moveTo(center.x, center.y - propSize * 1.15f)
                lineTo(center.x - propSize * 0.32f, center.y - propSize * 0.45f)
                lineTo(center.x + propSize * 0.32f, center.y - propSize * 0.45f)
                close()
            }
            drawPath(cap, CardWhite)
        }
    }
}

fun DrawScope.drawCustomRaceCarArt(
    model: CarModelStyle,
    colorStyle: CarColorStyle,
    tiltDeg: Float = 0f
) {
    val primary = Color(colorStyle.primaryHex)
    val highlight = Color(colorStyle.secondaryHex)
    rotate(degrees = tiltDeg, pivot = Offset(size.width * 0.5f, size.height * 0.5f)) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.38f

        // Ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.26f),
            topLeft = Offset(cx - r * 0.88f, cy + r * 0.42f),
            size = Size(r * 1.76f, r * 0.44f)
        )

        when (model) {
            CarModelStyle.SKY_ROCKET -> {
                // Rocket fins + sleek nose
                val leftFin = Path().apply {
                    moveTo(cx - r * 0.55f, cy + r * 0.1f)
                    lineTo(cx - r * 0.95f, cy + r * 0.48f)
                    lineTo(cx - r * 0.45f, cy + r * 0.45f)
                    close()
                }
                val rightFin = Path().apply {
                    moveTo(cx + r * 0.55f, cy + r * 0.1f)
                    lineTo(cx + r * 0.95f, cy + r * 0.48f)
                    lineTo(cx + r * 0.45f, cy + r * 0.45f)
                    close()
                }
                drawPath(leftFin, GoldenYellow)
                drawPath(rightFin, GoldenYellow)
                drawOval(
                    brush = Brush.verticalGradient(listOf(highlight, primary)),
                    topLeft = Offset(cx - r * 0.55f, cy - r * 0.72f),
                    size = Size(r * 1.10f, r * 1.25f)
                )
                drawCircle(SkyBlueLight, radius = r * 0.24f, center = Offset(cx, cy - r * 0.24f))
                drawCircle(WarmOrange, radius = r * 0.16f, center = Offset(cx, cy + r * 0.56f))
            }

            CarModelStyle.TURBO_BUGGY -> {
                // Off-road buggy with big wheels & roll cage
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(highlight, primary)),
                    topLeft = Offset(cx - r * 0.76f, cy - r * 0.16f),
                    size = Size(r * 1.52f, r * 0.62f),
                    cornerRadius = CornerRadius(r * 0.24f)
                )
                drawArc(
                    color = SkyBlue,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - r * 0.46f, cy - r * 0.56f),
                    size = Size(r * 0.92f, r * 0.72f)
                )
                drawCircle(Color(0xFF1E293B), radius = r * 0.30f, center = Offset(cx - r * 0.56f, cy + r * 0.44f))
                drawCircle(Color(0xFF1E293B), radius = r * 0.30f, center = Offset(cx + r * 0.56f, cy + r * 0.44f))
                drawCircle(GoldenYellow, radius = r * 0.14f, center = Offset(cx - r * 0.56f, cy + r * 0.44f))
                drawCircle(GoldenYellow, radius = r * 0.14f, center = Offset(cx + r * 0.56f, cy + r * 0.44f))
            }

            CarModelStyle.SUNNY_RACER -> {
                // Formula star spoiler racer
                drawRoundRect(
                    color = GoldenYellow,
                    topLeft = Offset(cx - r * 0.85f, cy - r * 0.32f),
                    size = Size(r * 1.70f, r * 0.22f),
                    cornerRadius = CornerRadius(r * 0.1f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(highlight, primary)),
                    topLeft = Offset(cx - r * 0.78f, cy - r * 0.10f),
                    size = Size(r * 1.56f, r * 0.56f),
                    cornerRadius = CornerRadius(r * 0.26f)
                )
                drawRoundRect(
                    color = SkyBlueLight,
                    topLeft = Offset(cx - r * 0.36f, cy - r * 0.46f),
                    size = Size(r * 0.72f, r * 0.42f),
                    cornerRadius = CornerRadius(r * 0.20f)
                )
                drawCircle(Color(0xFF1E293B), radius = r * 0.24f, center = Offset(cx - r * 0.48f, cy + r * 0.46f))
                drawCircle(Color(0xFF1E293B), radius = r * 0.24f, center = Offset(cx + r * 0.48f, cy + r * 0.46f))
            }

            CarModelStyle.SPEEDY_CLASSIC -> {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(highlight, primary)),
                    topLeft = Offset(cx - r * 0.82f, cy - r * 0.14f),
                    size = Size(r * 1.64f, r * 0.62f),
                    cornerRadius = CornerRadius(r * 0.28f)
                )
                drawRoundRect(
                    color = SkyBlue,
                    topLeft = Offset(cx - r * 0.44f, cy - r * 0.48f),
                    size = Size(r * 0.88f, r * 0.46f),
                    cornerRadius = CornerRadius(r * 0.22f)
                )
                drawCircle(GoldenYellow, radius = r * 0.11f, center = Offset(cx - r * 0.62f, cy + r * 0.08f))
                drawCircle(GoldenYellow, radius = r * 0.11f, center = Offset(cx + r * 0.62f, cy + r * 0.08f))
                drawCircle(Color(0xFF1E293B), radius = r * 0.24f, center = Offset(cx - r * 0.46f, cy + r * 0.48f))
                drawCircle(Color(0xFF1E293B), radius = r * 0.24f, center = Offset(cx + r * 0.46f, cy + r * 0.48f))
                drawCircle(Color(0xFFCBD5E1), radius = r * 0.11f, center = Offset(cx - r * 0.46f, cy + r * 0.48f))
                drawCircle(Color(0xFFCBD5E1), radius = r * 0.11f, center = Offset(cx + r * 0.46f, cy + r * 0.48f))
            }
        }
    }
}

@Composable
fun HuroofiBalloonVisual(
    shapeStyle: BalloonShapeStyle,
    color: Color,
    label: String,
    illustrationKey: String? = null,
    sizeDp: Int = 86,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.size(sizeDp.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w * 0.5f
                val cy = h * 0.5f
                val r = size.minDimension * 0.46f

                val fillBrush = Brush.radialGradient(
                    colors = listOf(CardWhite.copy(alpha = 0.85f), color, color.copy(alpha = 0.92f)),
                    center = Offset(cx - r * 0.35f, cy - r * 0.35f),
                    radius = r * 1.65f
                )

                when (shapeStyle) {
                    BalloonShapeStyle.STAR -> {
                        val path = Path()
                        for (i in 0 until 10) {
                            val angle = (-PI / 2.0) + i * (PI / 5.0)
                            val rad = if (i % 2 == 0) r * 1.05f else r * 0.62f
                            val x = cx + (cos(angle) * rad).toFloat()
                            val y = cy + (sin(angle) * rad).toFloat()
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        path.close()
                        drawPath(path, fillBrush)
                    }
                    BalloonShapeStyle.HEART -> {
                        val heart = Path().apply {
                            moveTo(cx, cy + r * 0.85f)
                            cubicTo(cx - r * 1.2f, cy + r * 0.1f, cx - r * 0.95f, cy - r * 0.95f, cx, cy - r * 0.35f)
                            cubicTo(cx + r * 0.95f, cy - r * 0.95f, cx + r * 1.2f, cy + r * 0.1f, cx, cy + r * 0.85f)
                            close()
                        }
                        drawPath(heart, fillBrush)
                    }
                    BalloonShapeStyle.CLOUD -> {
                        drawCircle(fillBrush, radius = r * 0.56f, center = Offset(cx - r * 0.38f, cy + r * 0.08f))
                        drawCircle(fillBrush, radius = r * 0.56f, center = Offset(cx + r * 0.38f, cy + r * 0.08f))
                        drawCircle(fillBrush, radius = r * 0.68f, center = Offset(cx, cy - r * 0.15f))
                        drawRoundRect(
                            brush = fillBrush,
                            topLeft = Offset(cx - r * 0.72f, cy - r * 0.05f),
                            size = Size(r * 1.44f, r * 0.64f),
                            cornerRadius = CornerRadius(r * 0.32f)
                        )
                    }
                    BalloonShapeStyle.ROUND -> {
                        drawOval(
                            color = Color.Black.copy(alpha = 0.12f),
                            topLeft = Offset(cx - r * 0.84f, cy - r * 0.80f),
                            size = Size(r * 1.72f, r * 1.88f)
                        )
                        drawOval(
                            brush = fillBrush,
                            topLeft = Offset(cx - r * 0.88f, cy - r * 0.94f),
                            size = Size(r * 1.76f, r * 1.92f)
                        )
                        // Glossy specular shine arc
                        drawOval(
                            color = CardWhite.copy(alpha = 0.42f),
                            topLeft = Offset(cx - r * 0.56f, cy - r * 0.64f),
                            size = Size(r * 0.30f, r * 0.52f)
                        )
                    }
                }
            }

            if (!illustrationKey.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .size((sizeDp * 0.54f).dp)
                        .clip(CircleShape)
                        .background(CardWhite.copy(alpha = 0.92f))
                        .border(1.5.dp, CardWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    HuroofiCartoonIllustration(
                        key = illustrationKey,
                        contentDescription = label,
                        modifier = Modifier.size((sizeDp * 0.42f).dp),
                        preferPhoto = true
                    )
                }
            } else {
                Text(
                    text = label,
                    fontSize = if (label.length > 2) 24.sp else 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CardWhite
                )
            }
        }

        // Balloon knot & gently angled string
        Box(
            modifier = Modifier
                .size(9.dp)
                .background(color, CircleShape)
        )
        Canvas(
            modifier = Modifier
                .width(12.dp)
                .height(26.dp)
        ) {
            val path = Path().apply {
                moveTo(size.width * 0.5f, 0f)
                quadraticTo(size.width * 0.9f, size.height * 0.45f, size.width * 0.45f, size.height)
            }
            drawPath(
                path = path,
                color = DeepBlue.copy(alpha = 0.50f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f, cap = StrokeCap.Round)
            )
        }
    }
}

fun DrawScope.drawTrainWorldTrackAndScenery(
    theme: TrainThemeStyle,
    stationProgress: Float
) {
    val w = size.width
    val h = size.height
    val groundY = h * 0.78f

    // Distant arch bridge / tunnel silhouette
    drawRoundRect(
        color = Color(theme.primaryHex).copy(alpha = 0.14f),
        topLeft = Offset(w * 0.04f, h * 0.14f),
        size = Size(w * 0.22f, groundY - h * 0.14f),
        cornerRadius = CornerRadius(24f)
    )
    drawOval(
        color = Color(0xFF1E293B).copy(alpha = 0.18f),
        topLeft = Offset(w * 0.08f, h * 0.28f),
        size = Size(w * 0.14f, groundY - h * 0.24f)
    )

    // Rolling grassy/desert floor strip
    val turfColor = when (theme) {
        TrainThemeStyle.DESERT_EXPRESS -> Color(0xFFFDE68A)
        TrainThemeStyle.ROYAL_EXPRESS -> Color(0xFFFBCFE8)
        else -> MintLight
    }
    drawRect(
        color = turfColor.copy(alpha = 0.7f),
        topLeft = Offset(0f, groundY),
        size = Size(w, h - groundY)
    )

    // Sleepers + twin steel rails
    var x = 14f
    while (x < w - 14f) {
        drawLine(
            color = Color(0xFF78350F),
            start = Offset(x, groundY - 4f),
            end = Offset(x + 6f, groundY + 18f),
            strokeWidth = 9f,
            cap = StrokeCap.Round
        )
        x += 36f
    }
    drawLine(
        color = Color(0xFF475569),
        start = Offset(0f, groundY + 4f),
        end = Offset(w, groundY + 4f),
        strokeWidth = 7f
    )
    drawLine(
        color = Color(0xFF64748B),
        start = Offset(0f, groundY + 12f),
        end = Offset(w, groundY + 12f),
        strokeWidth = 5f
    )

    // Station progress ribbon
    if (stationProgress > 0f) {
        drawRoundRect(
            color = Color(theme.accentHex).copy(alpha = 0.7f),
            topLeft = Offset(w * 0.12f, 8f),
            size = Size(w * 0.76f * stationProgress.coerceIn(0f, 1f), 6f),
            cornerRadius = CornerRadius(3f)
        )
    }
}

fun DrawScope.drawStyledTrainEngineArt(theme: TrainThemeStyle) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.36f
    val primary = Color(theme.primaryHex)
    val accent = Color(theme.accentHex)

    // Chimney + gentle steam puff
    drawCircle(CardWhite.copy(alpha = 0.85f), radius = r * 0.16f, center = Offset(cx + r * 0.45f, cy - r * 0.88f))
    drawRoundRect(
        color = Color(0xFF334155),
        topLeft = Offset(cx + r * 0.30f, cy - r * 0.72f),
        size = Size(r * 0.26f, r * 0.45f),
        cornerRadius = CornerRadius(r * 0.08f)
    )
    // Cabin + Boiler
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(primary.copy(alpha = 0.78f), primary)),
        topLeft = Offset(cx - r * 0.78f, cy - r * 0.50f),
        size = Size(r * 0.66f, r * 0.96f),
        cornerRadius = CornerRadius(r * 0.16f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.85f), accent)),
        topLeft = Offset(cx - r * 0.18f, cy - r * 0.28f),
        size = Size(r * 0.96f, r * 0.74f),
        cornerRadius = CornerRadius(r * 0.20f)
    )
    drawRoundRect(
        color = GoldenYellow,
        topLeft = Offset(cx - r * 0.62f, cy - r * 0.34f),
        size = Size(r * 0.34f, r * 0.32f),
        cornerRadius = CornerRadius(r * 0.06f)
    )
    drawCircle(Color(0xFF1E293B), radius = r * 0.22f, center = Offset(cx - r * 0.44f, cy + r * 0.52f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.22f, center = Offset(cx + r * 0.10f, cy + r * 0.52f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.18f, center = Offset(cx + r * 0.58f, cy + r * 0.56f))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarGarageDialog(
    visible: Boolean,
    stars: Int,
    masteredLettersCount: Int,
    selectedCar: CarModelStyle,
    selectedColor: CarColorStyle,
    selectedEnvironment: RacingEnvironment,
    onSelectCar: (CarModelStyle) -> Unit,
    onSelectColor: (CarColorStyle) -> Unit,
    onSelectEnvironment: (RacingEnvironment) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("car_garage_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = CardWhite,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "مَرْآبُ السَّيَّارَاتِ وَالْعَوَالِمِ",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text("الْعَوَالِمُ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                RacingEnvironment.values().forEach { env ->
                    val unlocked = EducationalGameEngine.isEnvironmentUnlocked(env, stars, masteredLettersCount)
                    val isSelected = env == selectedEnvironment
                    CustomizationOptionRow(
                        title = env.arabicName,
                        subtitle = env.unlockRequirementLabel,
                        unlocked = unlocked,
                        selected = isSelected,
                        accent = FreshGreen,
                        onClick = { if (unlocked) onSelectEnvironment(env) },
                        testTag = "env_option_${env.id}"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("السَّيَّارَاتُ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                CarModelStyle.values().forEach { car ->
                    val unlocked = EducationalGameEngine.isCarModelUnlocked(car, stars, masteredLettersCount)
                    val isSelected = car == selectedCar
                    CustomizationOptionRow(
                        title = car.arabicName,
                        subtitle = car.unlockRequirementLabel,
                        unlocked = unlocked,
                        selected = isSelected,
                        accent = SkyBlue,
                        onClick = { if (unlocked) onSelectCar(car) },
                        testTag = "car_option_${car.id}"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("الأَلْوَانُ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CarColorStyle.values().forEach { col ->
                        val unlocked = EducationalGameEngine.isCarColorUnlocked(col, stars)
                        val isSelected = col == selectedColor
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(col.primaryHex).copy(alpha = if (unlocked) 1f else 0.35f))
                                .border(
                                    width = if (isSelected) 3.5.dp else 2.dp,
                                    color = if (isSelected) ButtonGoldTop else CardWhite,
                                    shape = CircleShape
                                )
                                .clickable(enabled = unlocked) { onSelectColor(col) }
                                .testTag("color_option_${col.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!unlocked) {
                                Icon(Icons.Default.Lock, contentDescription = col.arabicName, tint = CardWhite, modifier = Modifier.size(18.dp))
                            } else if (isSelected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = col.arabicName, tint = CardWhite, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Huroofi3DButton(
                    text = "تَمَّ",
                    onClick = onDismiss,
                    style = ButtonStyle3D.GREEN,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "garage_done_button"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleCosmeticPickerDialog(
    visible: Boolean,
    title: String,
    items: List<Triple<String, String, Boolean>>, // (id, title+subtitle, unlocked)
    selectedId: String,
    accentColor: Color,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cosmetic_picker_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = CardWhite,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
                Spacer(modifier = Modifier.height(10.dp))
                items.forEach { (id, desc, unlocked) ->
                    val parts = desc.split("|")
                    CustomizationOptionRow(
                        title = parts.getOrElse(0) { desc },
                        subtitle = parts.getOrElse(1) { "" },
                        unlocked = unlocked,
                        selected = id == selectedId,
                        accent = accentColor,
                        onClick = { if (unlocked) onSelect(id) },
                        testTag = "cosmetic_option_$id"
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Huroofi3DButton(
                    text = "تَمَّ",
                    onClick = onDismiss,
                    style = ButtonStyle3D.GREEN,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "cosmetic_done_button"
                )
            }
        }
    }
}

@Composable
private fun CustomizationOptionRow(
    title: String,
    subtitle: String,
    unlocked: Boolean,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else Color(0xFFF8FAFC),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else SkyBlueLight)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (unlocked) DeepBlue else Color(0xFF64748B)
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (unlocked) DarkGreen else Color(0xFF94A3B8)
                    )
                }
            }
            if (unlocked) {
                if (selected) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "مُخْتَارٌ", tint = accent, modifier = Modifier.size(22.dp))
                }
            } else {
                Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
            }
        }
    }
}
