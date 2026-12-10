package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.CharacterCompanion
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiWoodHeaderBanner
import com.example.ui.components.MascotMood
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamCardBottom
import com.example.ui.theme.CreamCardTop
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark

@Composable
fun SplashScreen(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val scale = remember { Animatable(if (reduceMotion) 1f else 0.84f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            scale.snapTo(1f)
        } else {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onContinue)
            .testTag("splash_screen_root"),
        contentAlignment = Alignment.Center
    ) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.MEADOW_ISLAND)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .scale(scale.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Sculpted Crown Emblem (Vector Canvas Art)
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .offset(y = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    HuroofiCartoonIllustration(
                        key = "crown",
                        contentDescription = "تَاجُ حُرُوفِي",
                        modifier = Modifier.fillMaxSize(),
                        preferPhoto = false
                    )
                }

                // 3D Sculpted Cream-Gold Huroofi Logo Plaque
                Surface(
                    shape = RoundedCornerShape(36.dp),
                    color = CreamCardTop,
                    modifier = Modifier
                        .shadow(14.dp, RoundedCornerShape(36.dp))
                        .border(4.dp, GoldBevelMid, RoundedCornerShape(36.dp))
                        .border(2.dp, CardWhite, RoundedCornerShape(36.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    listOf(CreamCardTop, CreamCardBottom)
                                )
                            )
                            .padding(horizontal = 36.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "حُرُوفِي",
                            fontSize = 56.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepPurple,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "HUROOFI",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = DeepBlue,
                            letterSpacing = 4.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Carved Wood Adventure Subtitle Plaque
                HuroofiWoodHeaderBanner(
                    title = "تَعَلَّمِ الْعَرَبِيَّةَ بِاللَّعِبِ وَالْمُغَامَرَةِ",
                    fontSize = 15
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Hero Companions Showcase (3:2 wide sunlit meadow trio card)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .height(198.dp)
                        .shadow(14.dp, RoundedCornerShape(32.dp))
                        .clip(RoundedCornerShape(32.dp))
                        .border(4.dp, GoldBevelMid, RoundedCornerShape(32.dp)),
                    shape = RoundedCornerShape(32.dp),
                    color = CardWhite
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .semantics {
                                contentDescription = "شَخْصِيَّاتُ حُرُوفِي: آدَم وَسَارَة وَرُوبُو"
                            },
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        listOf(
                            R.drawable.img_zaid_welcome_full,
                            R.drawable.img_robo_welcome_full,
                            R.drawable.img_sara_welcome_full
                        ).forEach { portrait ->
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(portrait)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Trio Companion Medallions Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HuroofiMascot(companion = CharacterCompanion.BOY, mood = MascotMood.HAPPY, size = 56.dp)
                    HuroofiMascot(companion = CharacterCompanion.ROBOT, mood = MascotMood.WAVE, size = 62.dp)
                    HuroofiMascot(companion = CharacterCompanion.GIRL, mood = MascotMood.HAPPY, size = 56.dp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Age Badge (Zero Emoji)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ButtonPurpleBottom,
                    shadowElevation = 4.dp,
                    modifier = Modifier.border(2.dp, CardWhite.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = GoldenYellow,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "لِلْأَطْفَالِ مِنْ عُمْرِ ٥ - ٦ سَنَوَاتٍ",
                            color = CardWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Big 3D Start CTA
                Huroofi3DButton(
                    text = "هَيَّا نَبْدَأُ الْمُغَامَرَةَ!",
                    icon = Icons.Default.PlayArrow,
                    onClick = onContinue,
                    style = ButtonStyle3D.GREEN,
                    fontSize = 19,
                    height = 64.dp,
                    modifier = Modifier.fillMaxWidth(0.92f),
                    testTag = "splash_start_button"
                )
            }
        }
    }
}
