package com.example.ui.screens.parents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.localization.ParentSupportedLanguage
import com.example.localization.ProvideParentLocalization
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark

@Composable
fun ParentLanguageSelectionScreen(
    selectedLanguage: ParentSupportedLanguage,
    onSelectLanguage: (ParentSupportedLanguage) -> Unit,
    onNavigateBack: () -> Unit,
    parentTextScale: Float = 1.0f,
    modifier: Modifier = Modifier
) {
    ProvideParentLocalization(language = selectedLanguage, parentTextScale = parentTextScale) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("parent_language_selection_screen")
        ) {
            HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.PARENT_CALM)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CircularIconButton3D(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            onClick = onNavigateBack,
                            size = 48.dp,
                            backgroundColor = ButtonPurpleBottom,
                            shadowColor = ButtonPurpleShadow,
                            contentDescription = stringResource(R.string.parent_back),
                            testTag = "parent_lang_back"
                        )
                        Text(
                            text = stringResource(R.string.parent_language_picker_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                        Spacer(modifier = Modifier.size(48.dp))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ParentSectionCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = DeepPurple,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.parent_language_picker_desc),
                                fontSize = 12.sp,
                                color = TextDark
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        ParentSupportedLanguage.values().forEach { lang ->
                            val isSelected = lang == selectedLanguage
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectLanguage(lang) }
                                    .testTag("parent_lang_item_${lang.tag}"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) MintLight else SkyBlueLight.copy(alpha = 0.35f),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) FreshGreen else SkyBlueLight
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = lang.nativeName,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSelected) DarkGreen else DeepBlue
                                        )
                                        Text(
                                            text = "${lang.tag.uppercase()} • ${if (lang.isRtl) "RTL" else "LTR"}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF475569)
                                        )
                                    }

                                    if (isSelected) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = FreshGreen
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = CardWhite,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = stringResource(R.string.parent_language_active_badge),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CardWhite
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
