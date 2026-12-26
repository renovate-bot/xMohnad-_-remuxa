package app.remuxa.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.remuxa.data.preferences.Preference

@Composable
fun <T> Preference<T>.asState(): State<T> = state.collectAsStateWithLifecycle()
