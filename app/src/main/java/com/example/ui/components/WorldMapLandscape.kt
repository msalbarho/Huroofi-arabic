package com.example.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ButtonBlueBottom
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.CreamCardBottom
import com.example.ui.theme.DeepBlue

@Composable
internal fun WorldMapLandscape(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    controls: @Composable () -> Unit,
    scene: @Composable (Dp) -> Unit
) {
    BoxWithConstraints(modifier.fillMaxSize().background(WorldMapCanvasCream).padding(8.dp)) {
        val sidebarWidth = WorldMapGeometry.landscapePanelWidth(maxWidth.value).dp
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BoxWithConstraints(
                    Modifier.weight(1f).fillMaxHeight().clipToBounds().testTag("home_landscape_map")
                ) {
                    val viewportHeight = maxHeight
                    Column(Modifier.fillMaxSize().verticalScroll(scrollState)) {
                        scene(viewportHeight)
                    }
                }
                Surface(
                    modifier = Modifier.width(sidebarWidth).fillMaxHeight().testTag("home_landscape_controls"),
                    shape = RoundedCornerShape(22.dp),
                    color = CreamCardBottom
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        controls()
                    }
                }
            }
        }
    }
}

@Composable
internal fun WorldMapLandscapeControls(
    kidName: String,
    stars: Int,
    progress: Float,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenParents: () -> Unit,
    onContinueAdventure: () -> Unit,
    avatar: @Composable () -> Unit,
    /** G12: avatar + name become the profile switcher (no separate button). */
    onIdentityClick: (() -> Unit)? = null
) {
    Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(
                modifier = if (onIdentityClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(role = Role.Button) { onIdentityClick() }
                        .testTag("home_profile_switcher")
                        .semantics { contentDescription = "تَبْدِيلُ الطِّفْلِ: $kidName" }
                } else Modifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                avatar()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = kidName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        textAlign = TextAlign.Center
                    )
                    if (onIdentityClick != null) {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = DeepBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            HuroofiStarCounter(stars)
            HuroofiProgressBar(progress, height = 10.dp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CircularIconButton3D(
                    icon = Icons.Default.Lock,
                    onClick = onOpenParents,
                    size = 48.dp,
                    backgroundColor = ButtonPurpleBottom,
                    contentDescription = "بَوَّابَةُ الْوَالِدَيْنِ",
                    testTag = "top_bar_parents_button"
                )
                CircularIconButton3D(
                    icon = if (soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    onClick = onToggleSound,
                    size = 48.dp,
                    backgroundColor = ButtonBlueBottom,
                    contentDescription = if (soundEnabled) "إِيقَافُ الصَّوْتِ" else "تَشْغِيلُ الصَّوْتِ",
                    testTag = "top_bar_sound_button"
                )
            }
        }
        Huroofi3DButton(
            text = "تَابِعِ الْمُغَامَرَةَ",
            onClick = onContinueAdventure,
            style = ButtonStyle3D.GREEN,
            fontSize = 14,
            height = 54.dp,
            modifier = Modifier.fillMaxWidth(),
            testTag = "home_continue_adventure_button"
        )
    }
}
