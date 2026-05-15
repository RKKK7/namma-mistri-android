package com.nammamistri.app.ui.screens.photo

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.nammamistri.app.data.model.PhotoResponse
import com.nammamistri.app.ui.theme.AlertRed
import com.nammamistri.app.ui.theme.Saffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoScreen(
    projectId: String,
    isMistri: Boolean,
    onBack: () -> Unit,
    viewModel: PhotoViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state   by viewModel.state.collectAsState()
    val action  by viewModel.action.collectAsState()
    val role    by viewModel.role.collectAsState()
    val isMistriRole = role == "mistri"

    var selectedUri      by remember { mutableStateOf<Uri?>(null) }
    var caption          by remember { mutableStateOf("") }
    var showUploadDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedPhoto    by remember { mutableStateOf<PhotoResponse?>(null) }

    LaunchedEffect(projectId) {
        viewModel.loadPhotos(projectId)
    }

    LaunchedEffect(action) {
        if (action is PhotoAction.Success) {
            showUploadDialog = false
            showDeleteDialog = false
            selectedUri      = null
            caption          = ""
            viewModel.resetAction()
        }
    }

    // Gallery picker launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedUri      = it
            showUploadDialog = true
        }
    }

    // Upload Dialog
    if (showUploadDialog && selectedUri != null) {
        AlertDialog(
            onDismissRequest = { showUploadDialog = false; viewModel.resetAction() },
            title = { Text("Upload Photo", fontWeight = FontWeight.Bold) },
            text  = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Preview
                    AsyncImage(
                        model             = selectedUri,
                        contentDescription = null,
                        contentScale      = ContentScale.Crop,
                        modifier          = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )
                    OutlinedTextField(
                        value         = caption,
                        onValueChange = { caption = it },
                        label         = { Text("Caption (optional)") },
                        singleLine    = true,
                        modifier      = Modifier.fillMaxWidth()
                    )
                    (action as? PhotoAction.Error)?.let {
                        Text(it.message, color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.uploadPhoto(context, projectId, selectedUri!!, caption)
                    },
                    enabled = action !is PhotoAction.Loading,
                    colors  = ButtonDefaults.buttonColors(containerColor = Saffron)
                ) {
                    if (action is PhotoAction.Loading) {
                        CircularProgressIndicator(
                            color       = androidx.compose.ui.graphics.Color.White,
                            modifier    = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else { Text("Upload") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Delete Dialog
    if (showDeleteDialog && selectedPhoto != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title   = { Text("Delete Photo") },
            text    = { Text("Delete this photo?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePhoto(projectId, selectedPhoto!!.photo_id)
                    showDeleteDialog = false
                }) { Text("Delete", color = AlertRed) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Site Photos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        },
        floatingActionButton = {
            if (isMistriRole) {
                FloatingActionButton(
                    onClick        = { galleryLauncher.launch("image/*") },
                    containerColor = Saffron
                ) {
                    Icon(
                        Icons.Default.AddAPhoto,
                        null,
                        tint = androidx.compose.ui.graphics.Color.White
                    )
                }
            }
        }
    ) { padding ->
        when (val s = state) {
            is PhotoState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = Saffron) }
            }

            is PhotoState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.loadPhotos(projectId) },
                            colors  = ButtonDefaults.buttonColors(containerColor = Saffron)
                        ) { Text("Retry") }
                    }
                }
            }

            is PhotoState.Success -> {
                if (s.photos.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.PhotoLibrary,
                                null,
                                tint     = Saffron,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                if (isMistriRole) "No photos yet.\nTap + to upload one."
                                else "No photos uploaded yet.",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns             = GridCells.Fixed(2),
                        modifier            = Modifier.fillMaxSize().padding(padding),
                        contentPadding      = PaddingValues(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement   = Arrangement.spacedBy(8.dp)
                    ) {
                        items(s.photos) { photo ->
                            PhotoCard(
                                photo    = photo,
                                isMistri = isMistriRole,
                                onDelete = {
                                    selectedPhoto    = photo
                                    showDeleteDialog = true
                                }
                            )
                        }
                        item { Spacer(Modifier.height(80.dp)) }
                        item { Spacer(Modifier.height(80.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
fun PhotoCard(
    photo: PhotoResponse,
    isMistri: Boolean,
    onDelete: () -> Unit
) {
    ElevatedCard(
        modifier  = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(3.dp)
    ) {
        Column {
            // Photo
            AsyncImage(
                model              = photo.image_url,
                contentDescription = photo.caption,
                contentScale       = ContentScale.Crop,
                modifier           = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )

            // Caption + delete button
            Row(
                modifier          = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text     = photo.caption ?: "No caption",
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    color    = MaterialTheme.colorScheme.onSurface.copy(
                        alpha = if (photo.caption != null) 1f else 0.5f
                    )
                )
                if (isMistri) {
                    IconButton(
                        onClick  = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            null,
                            tint     = AlertRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}