package app.remuxa.data.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.StringRes
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.core.content.edit
import app.remuxa.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(@get:StringRes val titleRes: Int) {
    SYSTEM(R.string.theme_mode_system),
    LIGHT(R.string.theme_mode_light),
    DARK(R.string.theme_mode_dark),
}

enum class AppTheme(@get:StringRes val titleRes: Int) {
    CATPPUCCIN(R.string.theme_catppuccin),
    DYNAMIC(R.string.theme_dynamic),
    MONOCHROME(R.string.theme_monochrome),
    NORD(R.string.theme_nord),
    REMUXA(R.string.theme_remuxa),
    TOKYO_NIGHT(R.string.theme_tokyo_night),
}

enum class TabletUiMode(@get:StringRes val titleRes: Int) {
    AUTOMATIC(R.string.tablet_mode_auto),
    ALWAYS(R.string.tablet_mode_always),
    LANDSCAPE(R.string.tablet_mode_landscape),
    NEVER(R.string.tablet_mode_never),
}

/** A [SharedPreferences] value observable as a [StateFlow]. */
class Preference<T>(
    private val defaultValue: T,
    initialValue: T,
    private val save: (T) -> Unit,
) {
    private val _state = MutableStateFlow(initialValue)
    val state: StateFlow<T> = _state.asStateFlow()

    var value: T
        get() = _state.value
        set(newValue) {
            if (_state.value == newValue) return
            save(newValue)
            _state.value = newValue
        }

    fun reset() {
        value = defaultValue
    }
}

class AppPreferences private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val themeMode = enumPref("theme_mode", ThemeMode.SYSTEM)
    val appTheme = enumPref("app_theme", AppTheme.TOKYO_NIGHT)
    val isAmoled = booleanPref("theme_dark_amoled", false)
    val tabletUiMode = enumPref("tablet_ui_mode", TabletUiMode.AUTOMATIC)
    val defaultWrapDetails = booleanPref("default_wrap_details", false)
    val confirmDiscardChanges = booleanPref("confirm_discard_changes", true)
    val outputFileSuffix = stringPref("output_file_suffix", "")
    val defaultChapterDurationSec = intPref("default_chapter_duration_sec", DEFAULT_CHAPTER_DURATION_SEC)
    val useFilenameAsTrackName = booleanPref("use_filename_as_track_name", true)
    val hapticFeedback = booleanPref("haptic_feedback", true)

    private fun booleanPref(key: String, default: Boolean) =
        Preference(default, prefs.getBoolean(key, default)) { prefs.edit { putBoolean(key, it) } }

    private fun intPref(key: String, default: Int) =
        Preference(default, prefs.getInt(key, default)) { prefs.edit { putInt(key, it) } }

    private fun stringPref(key: String, default: String) =
        Preference(default, prefs.getString(key, null) ?: default) { prefs.edit { putString(key, it) } }

    private inline fun <reified E : Enum<E>> enumPref(key: String, default: E): Preference<E> {
        val stored = prefs.getString(key, null)
        val initial = enumValues<E>().firstOrNull { it.name == stored } ?: default
        return Preference(default, initial) { prefs.edit { putString(key, it.name) } }
    }

    companion object {
        private const val PREFS_NAME = "remuxa_preferences"
        const val DEFAULT_CHAPTER_DURATION_SEC = 60

        @Volatile
        private var instance: AppPreferences? = null

        fun getInstance(context: Context): AppPreferences =
            instance ?: synchronized(this) {
                instance ?: AppPreferences(context.applicationContext ?: context).also {
                    instance = it
                }
            }
    }
}

val LocalAppPreferences = staticCompositionLocalOf<AppPreferences> {
    error("LocalAppPreferences not initialized!")
}
