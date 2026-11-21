package io.github.nix18.wardrobe.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat
import io.github.nix18.wardrobe.R
import java.util.Locale

internal enum class AppLanguage(val tag: String, private val nativeName: String? = null) {
    SYSTEM(""),
    ENGLISH("en", "English"),
    SIMPLIFIED_CHINESE("zh-Hans", "简体中文"),
    TRADITIONAL_CHINESE("zh-Hant", "繁體中文"),
    FRENCH("fr", "Français"),
    PORTUGUESE("pt", "Português"),
    SPANISH("es", "Español"),
    GERMAN("de", "Deutsch"),
    JAPANESE("ja", "日本語");

    @Composable
    fun label(): String = nativeName ?: stringResource(R.string.settings_language_system)

    fun apply() = AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))

    companion object {
        fun current(): AppLanguage {
            val locale = AppCompatDelegate.getApplicationLocales()[0] ?: return SYSTEM
            return entries.firstOrNull {
                it != SYSTEM && LocaleListCompat.matchesLanguageAndScript(Locale.forLanguageTag(it.tag), locale)
            } ?: SYSTEM
        }
    }
}
