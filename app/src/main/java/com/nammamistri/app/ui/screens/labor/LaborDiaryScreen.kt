package com.nammamistri.app.ui.screens.labor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nammamistri.app.data.model.WorkerResponse
import com.nammamistri.app.ui.theme.AlertRed
import com.nammamistri.app.ui.theme.BalanceGreen
import com.nammamistri.app.ui.theme.EarthBrown
import com.nammamistri.app.ui.theme.Saffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaborDiaryScreen(
    projectId: String,
    onWorkerClick: (workerId: String, workerName: String, projectId: String) -> Unit,
    onBack: () -> Unit,
    viewModel: WorkerViewModel = hiltViewModel()
) {
    val state    by viewModel.workerState.collectAsState()
    val action   by viewModel.action.collectAsState()
    val role     by viewModel.role.collectAsState()
    val isMistri = role == "mistri"

    var showAddDialog    by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedWorker   by remember { mutableStateOf<WorkerResponse?>(null) }

    LaunchedEffect(projectId) {
        viewModel.loadWorkers(projectId)
    }

    LaunchedEffect(action) {
        if (action is WorkerAction.Success) {
            showAddDialog    = false
            showDeleteDialog = false
            selectedWorker   = null
            viewModel.resetAction()
        }
    }

    // Add Worker Dialog
    if (showAddDialog) {
        AddWorkerDialog(
            onDismiss = { showAddDialog = false; viewModel.resetAction() },
            onSave    = { name, phone, wage ->
                viewModel.addWorker(projectId, name, phone, wage)
            },
            isLoading = action is WorkerAction.Loading,
            error     = (action as? WorkerAction.Error)?.message
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && selectedWorker != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title   = { Text("Delete Worker") },
            text    = { Text("Delete ${selectedWorker!!.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteWorker(projectId, selectedWorker!!.worker_id)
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
                title = { Text("Labour Diary") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        },
        floatingActionButton = {
            if (isMistri) {
                FloatingActionButton(
                    onClick        = { showAddDialog = true },
                    containerColor = Saffron
                ) {
                    Icon(
                        Icons.Default.PersonAdd,
                        null,
                        tint = androidx.compose.ui.graphics.Color.White
                    )
                }
            }
        }
    ) { padding ->
        when (val s = state) {
            is WorkerState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = Saffron) }
            }

            is WorkerState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.loadWorkers(projectId) },
                            colors  = ButtonDefaults.buttonColors(containerColor = Saffron)
                        ) { Text("Retry") }
                    }
                }
            }

            is WorkerState.Success -> {
                if (s.workers.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.People,
                                null,
                                tint     = Saffron,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                if (isMistri) "No workers yet.\nTap + to add one."
                                else "No workers added yet.",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier       = Modifier.fillMaxSize().padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(s.workers) { worker ->
                            WorkerCard(
                                worker    = worker,
                                isMistri  = isMistri,
                                onClick   = {
                                    onWorkerClick(worker.worker_id, worker.name, projectId)
                                },
                                onDelete  = {
                                    selectedWorker   = worker
                                    showDeleteDialog = true
                                }
                            )
                        }
                        item { Spacer(Modifier.height(80.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkerCard(
    worker: WorkerResponse,
    isMistri: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        onClick   = onClick,
        modifier  = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier          = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Worker icon
            Icon(
                Icons.Default.Person,
                null,
                tint     = Saffron,
                modifier = Modifier.size(40.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = worker.name,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 16.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text     = "₹${worker.wage_per_day}/day",
                    color    = BalanceGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                worker.phone?.let {
                    Text(
                        text     = it,
                        fontSize = 12.sp,
                        color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            Icon(
                Icons.Default.ChevronRight,
                null,
                tint = Saffron
            )

            if (isMistri) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, null, tint = AlertRed)
                }
            }
        }
    }
}

@Composable
fun AddWorkerDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String?, wage: Double) -> Unit,
    isLoading: Boolean = false,
    error: String? = null
) {
    var name      by remember { mutableStateOf("") }
    var phone     by remember { mutableStateOf("") }
    var wage      by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf("") }
    var wageError by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Worker", fontWeight = FontWeight.Bold) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it; nameError = "" },
                    label         = { Text("Worker Name") },
                    isError       = nameError.isNotEmpty(),
                    supportingText = { if (nameError.isNotEmpty()) Text(nameError) },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value         = phone,
                    onValueChange = { phone = it },
                    label         = { Text("Phone (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value         = wage,
                    onValueChange = { wage = it; wageError = "" },
                    label         = { Text("Wage Per Day (₹)") },
                    isError       = wageError.isNotEmpty(),
                    supportingText = { if (wageError.isNotEmpty()) Text(wageError) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    var valid = true
                    if (name.isBlank()) { nameError = "Name required"; valid = false }
                    val wageVal = wage.toDoubleOrNull()
                    if (wageVal == null || wageVal <= 0) {
                        wageError = "Enter valid wage"; valid = false
                    }
                    if (valid) onSave(name, phone.ifBlank { null }, wageVal!!)
                },
                enabled = !isLoading,
                colors  = ButtonDefaults.buttonColors(containerColor = Saffron)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color       = androidx.compose.ui.graphics.Color.White,
                        modifier    = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Add Worker")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}