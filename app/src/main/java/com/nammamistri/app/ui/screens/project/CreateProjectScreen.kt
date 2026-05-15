package com.nammamistri.app.ui.screens.project

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nammamistri.app.ui.theme.Saffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProjectScreen(
    onProjectCreated: () -> Unit,
    onBack: () -> Unit,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var projectName by remember { mutableStateOf("") }
    var nameError   by remember { mutableStateOf("") }
    var createdCode by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        if (state is ProjectState.Success) {
            createdCode = (state as ProjectState.Success).message
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Project") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (createdCode.isEmpty()) {
                Text("Create New Project", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Saffron)
                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = projectName,
                    onValueChange = { projectName = it; nameError = "" },
                    label = { Text("Project Name") },
                    placeholder = { Text("e.g. Ravi House - Mysuru") },
                    isError = nameError.isNotEmpty(),
                    supportingText = { if (nameError.isNotEmpty()) Text(nameError) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))

                if (state is ProjectState.Error) {
                    Text(
                        (state as ProjectState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        if (projectName.isBlank()) nameError = "Project name cannot be empty"
                        else viewModel.createProject(projectName.trim())
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    enabled = state !is ProjectState.Loading,
                    colors = ButtonDefaults.buttonColors(containerColor = Saffron)
                ) {
                    if (state is ProjectState.Loading) {
                        CircularProgressIndicator(
                            color = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Create Project", fontSize = 16.sp)
                    }
                }
            } else {
                Text("Project Created!", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Share this code with the House Owner:")
                Spacer(Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Saffron.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = createdCode.substringAfter("Code: "),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Saffron,
                        modifier = Modifier.padding(24.dp).align(Alignment.CenterHorizontally)
                    )
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.resetState(); onProjectCreated() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Saffron)
                ) { Text("Go to My Projects", fontSize = 16.sp) }
            }
        }
    }
}