package com.example.ui.screens.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioCatalog
import com.example.audio.TtsArabicStatus
import com.example.data.model.CharacterCompanion
import com.example.reading.ReadingRoomId
import com.example.reading.RoomReadinessSummary
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.MascotMood
import com.example.ui.components.ReadingCastleDoorIcon
import com.example.ui.components.ReadingCastleHeroCanvas
import com.example.ui.theme.ButtonGoldShadow
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.TextDark

@Composable
fun ReadingCastleHubScreen(
    stars: Int,
    roomSummaries: List<RoomReadinessSummary>,
    lastRoomId: ReadingRoomId,
    ttsArabicStatus: TtsArabicStatus,
    onNavigateBack: () -> Unit,
    onOpenRoom: (ReadingRoomId) -> Unit,
    onPlayClip: (String, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val recommendedSummary = roomSummaries.firstOrNull { it.isRecommendedNext } ?: roomSummaries.firstOrNull()
    val recommendedRoom = recommendedSummary?.roomId ?: lastRoomId
    val overallCastlePercent = if (roomSummaries.isEmpty()) 0 else {
        roomSummaries.sumOf { it.masteryPercent } / roomSummaries.size
    }

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.CASTLE_TWILIGHT)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CircularIconButton3D(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        onClick = onNavigateBack,
                        size = 48.dp,
                        backgroundColor = ButtonPurpleBottom,
                        shadowColor = ButtonPurpleShadow,
                        contentDescription = "رُجُوعٌ",
                        testTag = "reading_castle_back"
                    )

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CardWhite.copy(alpha = 0.96f),
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "قَلْعَةُ الْقِرَاءَةِ",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ButtonGoldTop,
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = TextDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "$stars", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = TextDark)
                        }
                    }
                }

                // 2.5D Castle Hero Banner
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, RoundedCornerShape(28.dp))
                        .border(2.5.dp, CardWhite, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    color = CardWhite
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        ReadingCastleHeroCanvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(155.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "رِحْلَةُ الْقِرَاءَةِ: مِنَ الْحَرَكَةِ إِلَى الْفَهْمِ",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                            Text(
                                text = "$overallCastlePercent%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (overallCastlePercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = FreshGreen,
                            trackColor = Color(0xFFE2E8F0)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Interactive Robo Companion Guidance Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, CardWhite, RoundedCornerShape(22.dp)),
                    shape = RoundedCornerShape(22.dp),
                    color = CardWhite.copy(alpha = 0.96f),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HuroofiMascot(
                            companion = CharacterCompanion.ROBOT,
                            mood = MascotMood.ENCOURAGING,
                            size = 54.dp,
                            onClick = {
                                onPlayClip(
                                    "instruction_reading_castle",
                                    AudioCatalog.getClip("instruction_reading_castle")?.arabicScriptWithTashkeel
                                )
                            }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "رُوبُو مُرْشِدُ الْقَلْعَةِ",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = DeepPurple
                            )
                            Text(
                                text = "أَهْلًا بِكَ! غُرْفَتُكَ الْمُوصَى بِهَا الْآنَ: ${recommendedRoom.titleAr}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextDark,
                                lineHeight = 17.sp
                            )
                            if (ttsArabicStatus != TtsArabicStatus.READY_OFFLINE) {
                                Text(
                                    text = "تَنْبِيهٌ: ${ttsArabicStatus.labelAr} (التَّعَلُّمُ الْبَصَرِيُّ يَعْمَلُ بِشَكْلٍ كَامِلٍ)",
                                    fontSize = 11.sp,
                                    color = Color(0xFFB45309),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("reading_hub_audio_status_notice")
                                )
                            }
                        }
                        CircularIconButton3D(
                            icon = Icons.Default.VolumeUp,
                            onClick = {
                                onPlayClip(
                                    "instruction_reading_castle",
                                    AudioCatalog.getClip("instruction_reading_castle")?.arabicScriptWithTashkeel
                                )
                            },
                            size = 48.dp,
                            backgroundColor = ButtonGoldTop,
                            shadowColor = ButtonGoldShadow,
                            iconTint = TextDark,
                            contentDescription = "تَشْغِيلُ تَوْجِيهِ الْقَلْعَةِ",
                            testTag = "reading_hub_speak_btn"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Primary Recommended Room CTA
                Huroofi3DButton(
                    text = "ابْدَأْ: ${recommendedRoom.titleAr}",
                    icon = Icons.Default.PlayArrow,
                    onClick = { onOpenRoom(recommendedRoom) },
                    style = ButtonStyle3D.GREEN,
                    fontSize = 16,
                    height = 58.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "reading_hub_recommended_cta"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 6 Castle Rooms Grid (adaptive 2 or 3 columns)
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = if (maxWidth >= 600.dp) 3 else 2
                    val rows = ReadingRoomId.values().toList().chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowRooms ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowRooms.forEach { room ->
                                    val summary = roomSummaries.firstOrNull { it.roomId == room }
                                    CastleRoomCard(
                                        room = room,
                                        summary = summary,
                                        isCurrentLast = room == lastRoomId,
                                        onOpen = { onOpenRoom(room) },
                                        onPlayPrompt = {
                                            onPlayClip(room.roomAudioClipId, "${room.titleAr}: ${room.subtitleAr}")
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowRooms.size < columns) {
                                    repeat(columns - rowRooms.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun CastleRoomCard(
    room: ReadingRoomId,
    summary: RoomReadinessSummary?,
    isCurrentLast: Boolean,
    onOpen: () -> Unit,
    onPlayPrompt: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(room.accentHex)
    val mastery = summary?.masteryPercent ?: 0
    val isRecommended = summary?.isRecommendedNext == true

    Surface(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .clickable(role = Role.Button, onClick = onOpen)
            .testTag("reading_room_${room.id}"),
        shape = RoundedCornerShape(26.dp),
        color = CardWhite,
        border = BorderStroke(
            width = if (isRecommended) 3.dp else 2.dp,
            color = if (isRecommended) GoldenYellow else accent.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(listOf(CardWhite, accent.copy(alpha = 0.10f)))
                )
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = room.levelLabelAr,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f))
                        .clickable(role = Role.Button, onClick = onPlayPrompt)
                        .testTag("reading_room_audio_${room.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "سَمَاعُ اسْمِ ${room.titleAr}",
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            ReadingCastleDoorIcon(
                accentColor = accent,
                isOpen = mastery >= 80 || isCurrentLast,
                modifier = Modifier.size(68.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = room.titleAr,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = room.subtitleAr,
                fontSize = 11.sp,
                color = TextDark.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 14.sp,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { (mastery / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accent,
                trackColor = Color(0xFFE2E8F0)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent)
                    .padding(vertical = 6.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isRecommended) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CardWhite, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = if (mastery > 0) "تَقَدُّمٌ $mastery%" else "ادْخُلِ الْغُرْفَةَ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CardWhite
                )
            }
        }
    }
}
