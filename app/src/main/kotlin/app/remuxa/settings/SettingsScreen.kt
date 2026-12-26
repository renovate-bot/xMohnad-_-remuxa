package app.remuxa.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.remuxa.R
import app.remuxa.ui.components.AppBar
import app.remuxa.ui.components.Scaffold
import app.remuxa.ui.components.SettingsIconBadge
import app.remuxa.ui.util.isTabletUi
import app.remuxa.ui.util.plus

private val SECTION_SPACING = 20.dp
private val SIDEBAR_MAX_WIDTH = 280.dp

@Composable
fun SettingsScreen(
    onNavigateUp: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val isTablet = isTabletUi()

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(R.string.settings_title),
                navigateUp = onNavigateUp,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        if (isTablet) {
            TwoPaneSettings(
                onOpenLanguage = onOpenLanguage,
                onOpenAbout = onOpenAbout,
                modifier = Modifier.padding(contentPadding),
            )
        } else {
            SettingsList(contentPadding = contentPadding + PaddingValues(16.dp)) {
                items(SettingsCategory.entries) { SettingsCategorySection(it, onOpenLanguage) }
                item { AboutSection(onOpenAbout) }
            }
        }
    }
}

@Composable
private fun TwoPaneSettings(
    onOpenLanguage: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selected by rememberSaveable { mutableStateOf(SettingsCategory.APPEARANCE) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val sidebarWidth = (maxWidth / 2).coerceAtMost(SIDEBAR_MAX_WIDTH)

        Row(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .width(sidebarWidth)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(SettingsCategory.entries) { category ->
                    CategoryItem(
                        category = category,
                        isSelected = category == selected,
                        onClick = { selected = category },
                    )
                }
                item { AboutSection(onOpenAbout) }
            }
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            AnimatedContent(
                targetState = selected,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                label = "settingsDetailPane",
            ) { category ->
                SettingsList(contentPadding = PaddingValues(16.dp)) {
                    item { SettingsCategorySection(category, onOpenLanguage) }
                }
            }
        }
    }
}

@Composable
private fun SettingsList(
    contentPadding: PaddingValues,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(SECTION_SPACING),
        content = content,
    )
}

@Composable
private fun CategoryItem(
    category: SettingsCategory,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        selected = isSelected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingsIconBadge(icon = category.iconRes, isHighlighted = isSelected)
            Text(
                text = stringResource(category.titleRes),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
