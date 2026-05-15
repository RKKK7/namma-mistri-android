package com.nammamistri.app.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nammamistri.app.data.model.ProjectResponse
import com.nammamistri.app.ui.theme.Saffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToCreate: () -> Unit,
    onNavigateToJoin: () -> Unit,
    onOpenProject: (projectId: String, projectName: String, role: String) -> Unit,
    onNavigateToLanguage: () -> Unit,
    onLogout: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state    by viewModel.state.collectAsState()
    val role     by viewModel.role.collectAsState(initial = "user")
    val userName by viewModel.name.collectAsState(initial = "")
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadProjects()
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title   = { Text("Logout") },
            text    = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.logout()
                    showLogoutDialog = false
                    onLogout()
                }) { Text("Logout", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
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
                            "Namma Mistri",
                            fontWeight = FontWeight.Bold,
                            color      = Saffron
                        )
                        if (!userName.isNullOrEmpty()) {
                            Text(
                                "Hello, $userName",
                                fontSize = 12.sp,
                                color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToLanguage) {
                        Icon(Icons.Default.Language, contentDescription = "Language")
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            Column(
                horizontalAlignment   = Alignment.End,
                verticalArrangement   = Arrangement.spacedBy(8.dp)
            ) {
                if (role == "mistri") {
                    ExtendedFloatingActionButton(
                        onClick        = onNavigateToCreate,
                        icon           = { Icon(Icons.Default.Add, null) },
                        text           = { Text("Create Project") },
                        containerColor = Saffron,
                        contentColor   = androidx.compose.ui.graphics.Color.White
                    )
                }
                ExtendedFloatingActionButton(
                    onClick        = onNavigateToJoin,
                    icon           = { Icon(Icons.Default.Login, null) },
                    text           = { Text("Join Project") },
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor   = androidx.compose.ui.graphics.Color.White
                )
            }
        }
    ) { padding ->
        when (val s = state) {
            is HomeState.Loading -> {
                Box(
                    modifier         = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Saffron)
                }
            }

            is HomeState.Error -> {
                Box(
                    modifier         = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.loadProjects() },
                            colors  = ButtonDefaults.buttonColors(containerColor = Saffron)
                        ) { Text("Retry") }
                    }
                }
            }

            is HomeState.Success -> {
                if (s.projects.isEmpty()) {
                    Box(
                        modifier         = Modifier.fillMaxSize().padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier            = Modifier.padding(32.dp)
                        ) {
                            Icon(
                                imageVector        = Icons.Default.Home,
                                contentDescription = null,
                                tint               = Saffron,
                                modifier           = Modifier.size(80.dp)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text      = "No projects yet.\nCreate or join one!",
                                textAlign = TextAlign.Center,
                                color     = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier            = Modifier.fillMaxSize().padding(padding),
                        contentPadding      = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(s.projects) { project ->
                            ProjectCard(
                                project = project,
                                role    = role ?: "user",
                                onClick = {
                                    onOpenProject(
                                        project.project_id,
                                        project.name,
                                        role ?: "user"
                                    )
                                }
                            )
                        }
                        item { Spacer(Modifier.height(120.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
fun ProjectCard(
    project: ProjectResponse,
    role: String,
    onClick: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var showCopied by remember { mutableStateOf(false) }

    ElevatedCard(
        onClick   = onClick,
        modifier  = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text       = project.name,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 18.sp,
                    modifier   = Modifier.weight(1f)
                )
                Icon(
                    imageVector        = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint               = Saffron
                )
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text       = project.project_code,
                    fontSize   = 15.sp,
                    color      = Saffron,
                    fontWeight = FontWeight.SemiBold,
                    modifier   = Modifier.weight(1f)
                )

                if (role == "mistri") {
                    IconButton(
                        onClick  = {
                            clipboard.setText(AnnotatedString(project.project_code))
                            showCopied = true
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector        = if (showCopied) Icons.Default.Check
                            else Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            tint               = if (showCopied)
                                androidx.compose.ui.graphics.Color(0xFF2E7D32)
                            else Saffron,
                            modifier           = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}