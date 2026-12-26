package app.remuxa.settings

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import app.remuxa.BuildConfig
import app.remuxa.R
import app.remuxa.data.preferences.LocalAppPreferences
import app.remuxa.data.preferences.TabletUiMode
import app.remuxa.data.preferences.ThemeMode
import app.remuxa.ui.components.SettingsDivider
import app.remuxa.ui.components.SettingsGroup
import app.remuxa.ui.components.SettingsNavigationRow
import app.remuxa.ui.util.asState
import app.remuxa.util.getCurrentAppLocaleDisplayName

private val CHAPTER_DURATION_OPTIONS_SEC = listOf(30, 60, 120, 300)

enum class SettingsCategory(
    @get:StringRes val titleRes: Int,
    @get:DrawableRes val iconRes: Int,
) {
    APPEARANCE(R.string.settings_category_appearance, R.drawable.ic_palette),
    DISPLAY(R.string.settings_category_display, R.drawable.ic_language),
    EDITOR(R.string.settings_category_editor, R.drawable.ic_tune),
    INTERACTION(R.string.settings_category_interaction, R.drawable.ic_vibration),
}

/** The card of one category, shared by the phone and tablet layouts. */
@Composable
fun SettingsCategorySection(
    category: SettingsCategory,
    onOpenLanguage: () -> Unit,
) {
    SettingsGroup(title = stringResource(category.titleRes)) {
        when (category) {
            SettingsCategory.APPEARANCE -> AppearanceRows()
            SettingsCategory.DISPLAY -> DisplayRows(onOpenLanguage)
            SettingsCategory.EDITOR -> EditorRows()
            SettingsCategory.INTERACTION -> InteractionRows()
        }
    }
}

@Composable
fun AboutSection(onOpenAbout: () -> Unit) {
    val title = stringResource(R.string.settings_category_about)
    SettingsGroup(title = title) {
        SettingsNavigationRow(
            icon = R.drawable.ic_info,
            title = title,
            subtitle = BuildConfig.VERSION_NAME,
            onClick = onOpenAbout,
        )
    }
}

@Composable
private fun AppearanceRows() {
    val preferences = LocalAppPreferences.current
    val themeMode by preferences.themeMode.asState()

    ThemeSelector()
    AnimatedVisibility(visible = themeMode != ThemeMode.LIGHT) {
        Column {
            SettingsDivider()
            SwitchPreferenceRow(
                preference = preferences.isAmoled,
                icon = R.drawable.ic_contrast,
                title = stringResource(R.string.pref_pure_black),
            )
        }
    }
}

@Composable
private fun DisplayRows(onOpenLanguage: () -> Unit) {
    val preferences = LocalAppPreferences.current
    val languageName = remember { getCurrentAppLocaleDisplayName() }

    SettingsNavigationRow(
        icon = R.drawable.ic_language,
        title = stringResource(R.string.pref_app_language),
        subtitle = languageName ?: stringResource(R.string.label_system_default),
        onClick = onOpenLanguage,
    )
    SettingsDivider()
    ListPreferenceRow(
        preference = preferences.tabletUiMode,
        icon = R.drawable.ic_tablet,
        title = stringResource(R.string.pref_tablet_mode),
        options = TabletUiMode.entries,
        label = { stringResource(it.titleRes) },
    )
}

@Composable
private fun EditorRows() {
    val preferences = LocalAppPreferences.current

    SwitchPreferenceRow(
        preference = preferences.defaultWrapDetails,
        icon = R.drawable.ic_wrap_text,
        title = stringResource(R.string.pref_default_wrap_details),
    )
    SettingsDivider()
    SwitchPreferenceRow(
        preference = preferences.useFilenameAsTrackName,
        icon = R.drawable.ic_tracks,
        title = stringResource(R.string.pref_use_filename_as_track_name),
    )
    SettingsDivider()
    SwitchPreferenceRow(
        preference = preferences.confirmDiscardChanges,
        icon = R.drawable.ic_info,
        title = stringResource(R.string.pref_confirm_discard),
    )
    SettingsDivider()
    TextPreferenceRow(
        preference = preferences.outputFileSuffix,
        icon = R.drawable.ic_save,
        title = stringResource(R.string.pref_output_suffix),
        emptyLabel = stringResource(R.string.pref_output_suffix_empty),
        hint = stringResource(R.string.pref_output_suffix_example),
    )
    SettingsDivider()
    ListPreferenceRow(
        preference = preferences.defaultChapterDurationSec,
        icon = R.drawable.ic_timer,
        title = stringResource(R.string.pref_default_chapter_duration),
        options = CHAPTER_DURATION_OPTIONS_SEC,
        label = { formatChapterDuration(it) },
    )
}

@Composable
private fun InteractionRows() {
    SwitchPreferenceRow(
        preference = LocalAppPreferences.current.hapticFeedback,
        icon = R.drawable.ic_vibration,
        title = stringResource(R.string.pref_haptic_feedback),
    )
}

@Composable
private fun formatChapterDuration(seconds: Int): String =
    if (seconds >= 60 && seconds % 60 == 0) {
        stringResource(R.string.chapter_duration_minutes, seconds / 60)
    } else {
        stringResource(R.string.chapter_duration_seconds, seconds)
    }
