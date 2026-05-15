package com.nammamistri.app.ui.screens.project

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nammamistri.app.ui.theme.Saffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinProjectScreen(
    onProjectJoined: () -> Unit,
    onBack: () -> Unit,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var code      by remember { mutableStateOf("") }
    var codeError by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        if (state is ProjectState.Success) {
            onProjectJoined()
            viewModel.resetState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Join Project") },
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
            Text("Join a Project", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Saffron)
            Spacer(Modifier.height(8.dp))
            Text(
                "Enter the project code shared by your Mistri",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
            Spacer(Modifier.height(32.dp))

            OutlinedTextField(
                value = code,
                onValueChange = { code = it.uppercase(); codeError = "" },
                label = { Text("Enter Project Code") },
                placeholder = { Text("e.g. NM-7G5K9L") },
                isError = codeError.isNotEmpty(),
                supportingText = { if (codeError.isNotEmpty()) Text(codeError) },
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
                    if (code.isBlank()) codeError = "Please enter the project code"
                    else viewModel.joinProject(code)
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
                    Text("Join Project", fontSize = 16.sp)
                }
            }
        }
    }
}