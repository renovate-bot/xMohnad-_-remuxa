package app.remuxa.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.remuxa.R
import app.remuxa.data.preferences.Preference
import app.remuxa.ui.components.SettingsRow
import app.remuxa.ui.util.asState

@Composable
fun SwitchPreferenceRow(
    preference: Preference<Boolean>,
    @DrawableRes icon: Int,
    title: String,
) {
    val checked by preference.asState()
    SettingsRow(
        title = title,
        icon = icon,
        modifier = Modifier.toggleable(
            value = checked,
            role = Role.Switch,
            onValueChange = { preference.value = it },
        ),
    ) {
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** A row that picks one of [options] in a dialog. */
@Composable
fun <T> ListPreferenceRow(
    preference: Preference<T>,
    @DrawableRes icon: Int,
    title: String,
    options: List<T>,
    label: @Composable (T) -> String,
) {
    val selected by preference.asState()
    var isDialogOpen by rememberSaveable { mutableStateOf(false) }

    SettingsRow(
        title = title,
        icon = icon,
        subtitle = label(selected),
        modifier = Modifier.clickable { isDialogOpen = true },
    )

    if (!isDialogOpen) return
    AlertDialog(
        onDismissRequest = { isDialogOpen = false },
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .selectableGroup(),
            ) {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .selectable(
                                selected = option == selected,
                                role = Role.RadioButton,
                                onClick = {
                                    preference.value = option
                                    isDialogOpen = false
                                },
                            )
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RadioButton(selected = option == selected, onClick = null)
                        Text(text = label(option), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = { isDialogOpen = false }) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

/** A row that edits a text value in a dialog. */
@Composable
fun TextPreferenceRow(
    preference: Preference<String>,
    @DrawableRes icon: Int,
    title: String,
    emptyLabel: String,
    hint: String,
) {
    val value by preference.asState()
    var isDialogOpen by rememberSaveable { mutableStateOf(false) }

    SettingsRow(
        title = title,
        icon = icon,
        subtitle = value.ifBlank { emptyLabel },
        modifier = Modifier.clickable { isDialogOpen = true },
    )

    if (!isDialogOpen) return
    var text by rememberSaveable { mutableStateOf(value) }
    AlertDialog(
        onDismissRequest = { isDialogOpen = false },
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                supportingText = { Text(hint) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    preference.value = text.trim()
                    isDialogOpen = false
                },
            ) {
                Text(stringResource(R.string.action_apply))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (text.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            preference.reset()
                            isDialogOpen = false
                        },
                    ) {
                        Text(stringResource(R.string.action_reset))
                    }
                }
                TextButton(onClick = { isDialogOpen = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        },
    )
}
