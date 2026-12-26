package app.remuxa.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.remuxa.R
import app.remuxa.data.preferences.AppTheme
import app.remuxa.data.preferences.LocalAppPreferences
import app.remuxa.data.preferences.ThemeMode
import app.remuxa.ui.theme.LocalIsDarkTheme
import app.remuxa.ui.theme.resolveColorScheme
import app.remuxa.ui.util.asState

private val ThemeMode.iconRes: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.drawable.ic_brightness_auto
        ThemeMode.LIGHT -> R.drawable.ic_light_mode
        ThemeMode.DARK -> R.drawable.ic_dark_mode
    }

@Composable
fun ThemeSelector() {
    val preferences = LocalAppPreferences.current
    val selectedMode by preferences.themeMode.asState()
    val selectedTheme by preferences.appTheme.asState()

    Column(
        modifier = Modifier.padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.pref_theme),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        ThemeModeButtons(selected = selectedMode, onSelect = { preferences.themeMode.value = it })
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .selectableGroup()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AppTheme.entries.forEach { theme ->
                ThemeCard(
                    theme = theme,
                    isSelected = theme == selectedTheme,
                    onClick = { preferences.appTheme.value = theme },
                )
            }
        }
    }
}

@Composable
private fun ThemeModeButtons(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        ThemeMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = mode == selected,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
                icon = {
                    SegmentedButtonDefaults.Icon(active = mode == selected) {
                        Icon(
                            painter = painterResource(mode.iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(SegmentedButtonDefaults.IconSize),
                        )
                    }
                },
            ) {
                Text(
                    text = stringResource(mode.titleRes),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ThemeCard(theme: AppTheme, isSelected: Boolean, onClick: () -> Unit) {
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    val isAmoled by LocalAppPreferences.current.isAmoled.asState()
    val scheme = remember(context, theme, isDark, isAmoled) {
        resolveColorScheme(context, theme, isDark, isAmoled)
    }
    val colors = MaterialTheme.colorScheme
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) colors.primary else colors.outlineVariant.copy(alpha = 0.6f),
        label = "themeCardBorder",
    )

    Column(
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(16.dp))
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp),
            shape = RoundedCornerShape(16.dp),
            color = scheme.background,
            border = BorderStroke(if (isSelected) 2.5.dp else 1.dp, borderColor),
        ) {
            ThemePreview(scheme = scheme, isSelected = isSelected)
        }
        Text(
            text = stringResource(theme.titleRes),
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) colors.primary else colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(2.dp),
        )
    }
}

/** A miniature screen drawn with the colors of [scheme]. */
@Composable
private fun ThemePreview(scheme: ColorScheme, isSelected: Boolean) {
    Column(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ColorBlock(scheme.primary, Modifier.size(width = 30.dp, height = 7.dp))
            if (isSelected) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = scheme.onPrimary,
                    modifier = Modifier
                        .size(16.dp)
                        .background(scheme.primary, CircleShape)
                        .padding(2.5.dp),
                )
            } else {
                ColorBlock(scheme.secondary, Modifier.size(10.dp))
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(scheme.surfaceContainer, RoundedCornerShape(8.dp))
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ColorBlock(
                color = scheme.onSurface.copy(alpha = 0.75f),
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(5.dp),
            )
            ColorBlock(
                color = scheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(4.dp),
            )
        }
    }
}

@Composable
private fun ColorBlock(color: Color, modifier: Modifier) {
    Box(modifier = modifier.background(color, CircleShape))
}
