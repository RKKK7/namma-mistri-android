package com.nammamistri.app.ui.screens.settings

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammamistri.app.core.datastore.TokenDataStore
import com.nammamistri.app.core.utils.LocaleHelper
import com.nammamistri.app.ui.theme.Saffron
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val tokenDataStore: TokenDataStore
) : ViewModel() {

    val language = tokenDataStore.languageFlow.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(),
        initialValue = "en"
    )

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            tokenDataStore.saveLanguage(lang)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageScreen(
    onBack: () -> Unit,
    viewModel: LanguageViewModel = hiltViewModel()
) {
    val currentLang by viewModel.language.collectAsState()
    val context     = LocalContext.current
    var selected    by remember { mutableStateOf(currentLang ?: "en") }

    // Keep selected in sync with current language
    LaunchedEffect(currentLang) {
        selected = currentLang ?: "en"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Language / ಭಾಷೆ") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            Text(
                text       = "Select Language / ಭಾಷೆ ಆಯ್ಕೆ ಮಾಡಿ",
                fontWeight = FontWeight.Bold,
                style      = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(24.dp))

            listOf("en" to "English", "kn" to "ಕನ್ನಡ").forEach { (code, label) ->
                ElevatedCard(
                    onClick   = { selected = code },
                    modifier  = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.elevatedCardElevation(
                        defaultElevation = if (selected == code) 6.dp else 2.dp
                    ),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (selected == code)
                            Saffron.copy(alpha = 0.1f)
                        else
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RadioButton(
                                selected = selected == code,
                                onClick  = { selected = code },
                                colors   = RadioButtonDefaults.colors(
                                    selectedColor = Saffron
                                )
                            )
                            Text(
                                text       = label,
                                fontSize   = 18.sp,
                                fontWeight = if (selected == code)
                                    FontWeight.Bold else FontWeight.Normal
                            )
                        }

                        if (selected == code) {
                            Icon(Icons.Default.Check, null, tint = Saffron)
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    // 1. Save to DataStore
                    viewModel.setLanguage(selected)

                    // 2. Save to SharedPreferences for MainActivity
                    val prefs = context.getSharedPreferences(
                        "language_prefs", Context.MODE_PRIVATE
                    )
                    prefs.edit().putString("language", selected).apply()

                    // 3. Apply locale
                    LocaleHelper.setLocale(context, selected)

                    // 4. Restart activity
                    val activity = context as? Activity
                    activity?.recreate()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Saffron)
            ) {
                Text("Save & Apply", fontSize = 16.sp)
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text  = "App will restart to apply language change.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}