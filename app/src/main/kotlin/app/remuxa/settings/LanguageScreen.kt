package app.remuxa.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.remuxa.R
import app.remuxa.ui.components.AppBar
import app.remuxa.ui.components.Scaffold
import app.remuxa.ui.components.SettingsDivider
import app.remuxa.ui.components.SettingsGroup
import app.remuxa.ui.components.SettingsRow
import app.remuxa.ui.util.plus
import app.remuxa.util.AppLocale
import app.remuxa.util.getCurrentAppLocaleTag
import app.remuxa.util.getSupportedLocales
import app.remuxa.util.setAppLocaleTag

@Composable
fun LanguageScreen(onNavigateUp: () -> Unit) {
    val context = LocalContext.current
    val locales = remember(context) { context.getSupportedLocales() }
    val activeTag = remember(context) { getCurrentAppLocaleTag() }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(R.string.pref_app_language),
                navigateUp = onNavigateUp,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding + PaddingValues(16.dp),
        ) {
            item {
                SettingsGroup(modifier = Modifier.selectableGroup()) {
                    locales.forEachIndexed { index, locale ->
                        if (index > 0) SettingsDivider()
                        LanguageRow(
                            locale = locale,
                            isSelected = locale.tag.equals(activeTag, ignoreCase = true),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageRow(locale: AppLocale, isSelected: Boolean) {
    val colors = MaterialTheme.colorScheme
    SettingsRow(
        title = locale.displayName,
        subtitle = locale.localizedName,
        titleColor = if (isSelected) colors.primary else colors.onSurface,
        modifier = Modifier.selectable(
            selected = isSelected,
            role = Role.RadioButton,
            onClick = { setAppLocaleTag(locale.tag) },
        ),
    ) {
        if (isSelected) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
