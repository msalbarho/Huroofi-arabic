package com.example.localization

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

enum class ParentSupportedLanguage(
    val tag: String,
    val nativeName: String,
    val isRtl: Boolean
) {
    ARABIC("ar", "العربية", isRtl = true),
    ENGLISH("en", "English", isRtl = false),
    NORWEGIAN_BOKMAL("nb", "Norsk bokmål", isRtl = false),
    SWEDISH("sv", "Svenska", isRtl = false),
    GERMAN("de", "Deutsch", isRtl = false),
    FRENCH("fr", "Français", isRtl = false),
    DUTCH("nl", "Nederlands", isRtl = false),
    DANISH("da", "Dansk", isRtl = false);

    val locale: Locale
        get() = Locale.forLanguageTag(tag)

    val layoutDirection: LayoutDirection
        get() = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    companion object {
        fun fromTagOrNull(tag: String?): ParentSupportedLanguage? {
            if (tag.isNullOrBlank()) return null
            val normalized = tag.trim().lowercase(Locale.ROOT)
            val base = normalized.substringBefore('-').substringBefore('_')
            return when (base) {
                "ar" -> ARABIC
                "en" -> ENGLISH
                "nb", "no", "nn" -> NORWEGIAN_BOKMAL
                "sv" -> SWEDISH
                "de" -> GERMAN
                "fr" -> FRENCH
                "nl" -> DUTCH
                "da" -> DANISH
                else -> values().firstOrNull { it.tag == normalized }
            }
        }

        fun detectFromDeviceLocale(locale: Locale = Locale.getDefault()): ParentSupportedLanguage {
            return fromTagOrNull(locale.toLanguageTag())
                ?: fromTagOrNull(locale.language)
                ?: ARABIC
        }
    }
}

fun Context.createLocalizedContext(language: ParentSupportedLanguage): Context {
    val config = Configuration(resources.configuration)
    val locale = language.locale
    config.setLocale(locale)
    config.setLayoutDirection(locale)
    return createConfigurationContext(config)
}

@Composable
fun ProvideParentLocalization(
    language: ParentSupportedLanguage,
    parentTextScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val baseDensity = androidx.compose.ui.platform.LocalDensity.current
    val clampedScale = parentTextScale.coerceIn(0.95f, 1.35f)
    val localizedContext = remember(baseContext, language) {
        baseContext.createLocalizedContext(language)
    }
    val scaledDensity = remember(baseDensity, clampedScale) {
        androidx.compose.ui.unit.Density(
            density = baseDensity.density,
            fontScale = baseDensity.fontScale * clampedScale
        )
    }
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalLayoutDirection provides language.layoutDirection,
        androidx.compose.ui.platform.LocalDensity provides scaledDensity,
        content = content
    )
}

@Composable
fun ProvideChildArabicRtl(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        content = content
    )
}
