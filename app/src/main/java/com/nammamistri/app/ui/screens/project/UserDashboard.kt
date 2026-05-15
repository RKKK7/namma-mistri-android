package com.nammamistri.app.ui.screens.project

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammamistri.app.core.network.ApiService
import com.nammamistri.app.data.model.MistriContactResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── ViewModel ─────────────────────────────────────────────
@HiltViewModel
class UserDashboardViewModel @Inject constructor(
    private val api: ApiService
) : ViewModel() {

    private val _contact = MutableStateFlow<MistriContactResponse?>(null)
    val contact: StateFlow<MistriContactResponse?> = _contact

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadMistriContact(projectId: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value   = null
            try {
                val response = api.getMistriContact(projectId)
                if (response.isSuccessful) {
                    _contact.value = response.body()
                } else {
                    _error.value = "Could not load Mistri contact"
                }
            } catch (e: Exception) {
                _error.value = "Network error"
            }
            _loading.value = false
        }
    }
}

// ── Screen ────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDashboard(
    projectId: String,
    projectName: String,
    onNavigateToMaterials: (String) -> Unit,
    onNavigateToCalculator: (String) -> Unit,
    onNavigateToLabor: (String) -> Unit,
    onNavigateToPhotos: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: UserDashboardViewModel = hiltViewModel()
) {
    val contact by viewModel.contact.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error   by viewModel.error.collectAsState()

    var showContactDialog by remember { mutableStateOf(false) }

    val tiles = listOf(
        DashboardTile("Material Cost",  Icons.Default.Receipt,            Color(0xFFE65100), { onNavigateToCalculator(projectId) }),
        DashboardTile("Labor Diary",    Icons.Default.People,             Color(0xFF5D4037), { onNavigateToLabor(projectId) }),
        DashboardTile("Site Photos",    Icons.Default.PhotoLibrary,       Color(0xFF1565C0), { onNavigateToPhotos(projectId) }),
        DashboardTile("Material List",  Icons.Default.FormatListBulleted, Color(0xFF2E7D32), { onNavigateToMaterials(projectId) }),
        DashboardTile("Contact Mistri", Icons.Default.Phone,              Color(0xFF6A1B9A), {
            viewModel.loadMistriContact(projectId)
            showContactDialog = true
        }),
    )

    // Contact Dialog — shows name and phone only
    if (showContactDialog) {
        AlertDialog(
            onDismissRequest = { showContactDialog = false },
            title = {
                Text("Contact Mistri", fontWeight = FontWeight.Bold)
            },
            text = {
                when {
                    loading -> {
                        Box(
                            modifier         = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFFE65100))
                        }
                    }
                    error != null -> {
                        Text(error!!, color = MaterialTheme.colorScheme.error)
                    }
                    contact != null -> {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                            // Name
                            Row(
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    Icons.Default.Person,
                                    null,
                                    tint     = Color(0xFFE65100),
                                    modifier = Modifier.size(32.dp)
                                )
                                Column {
                                    Text(
                                        "Name",
                                        fontSize = 12.sp,
                                        color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        contact!!.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize   = 16.sp
                                    )
                                }
                            }

                            HorizontalDivider()

                            // Phone — display only, no call button
                            Row(
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    Icons.Default.Phone,
                                    null,
                                    tint     = Color(0xFF2E7D32),
                                    modifier = Modifier.size(32.dp)
                                )
                                Column {
                                    Text(
                                        "Phone",
                                        fontSize = 12.sp,
                                        color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        contact!!.phone,
                                        fontWeight = FontWeight.Bold,
                                        fontSize   = 16.sp
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        Text("Loading contact details...")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showContactDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            projectName,
                            fontWeight = FontWeight.Bold,
                            color      = Color(0xFFE65100)
                        )
                        Text(
                            "House Owner View",
                            fontSize = 12.sp,
                            color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns               = GridCells.Fixed(2),
            modifier              = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement   = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(tiles) { tile -> DashboardTileCard(tile) }
        }
    }
}