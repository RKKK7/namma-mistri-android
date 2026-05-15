package com.nammamistri.app.ui.screens.material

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
import com.nammamistri.app.data.model.MaterialResponse
import com.nammamistri.app.ui.theme.AlertRed
import com.nammamistri.app.ui.theme.BalanceGreen
import com.nammamistri.app.ui.theme.Saffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialListScreen(
    projectId: String,
    onBack: () -> Unit,
    viewModel: MaterialViewModel = hiltViewModel()
) {
    val state   by viewModel.state.collectAsState()
    val action  by viewModel.action.collectAsState()
    val role    by viewModel.role.collectAsState(initial = "user")
    val isMistri = role == "mistri"

    var showAddDialog    by remember { mutableStateOf(false) }
    var showEditDialog   by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedMaterial by remember { mutableStateOf<MaterialResponse?>(null) }

    // Load on open
    LaunchedEffect(projectId) {
        viewModel.loadMaterials(projectId)
    }

    // Close dialogs on success
    LaunchedEffect(action) {
        if (action is MaterialAction.Success) {
            showAddDialog    = false
            showEditDialog   = false
            showDeleteDialog = false
            selectedMaterial = null
            viewModel.resetAction()
        }
    }

    // Add Material Dialog
    if (showAddDialog) {
        MaterialDialog(
            title     = "Add Material",
            onDismiss = { showAddDialog = false; viewModel.resetAction() },
            onSave    = { name, unit, price ->
                viewModel.addMaterial(projectId, name, unit, price)
            },
            isLoading = action is MaterialAction.Loading,
            error     = (action as? MaterialAction.Error)?.message
        )
    }

    // Edit Material Dialog
    if (showEditDialog && selectedMaterial != null) {
        MaterialDialog(
            title        = "Edit Material",
            initialName  = selectedMaterial!!.material_name,
            initialUnit  = selectedMaterial!!.unit,
            initialPrice = selectedMaterial!!.price_per_unit.toString(),
            onDismiss    = { showEditDialog = false; viewModel.resetAction() },
            onSave       = { name, unit, price ->
                viewModel.updateMaterial(projectId, selectedMaterial!!.material_id, name, unit, price)
            },
            isLoading = action is MaterialAction.Loading,
            error     = (action as? MaterialAction.Error)?.message
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && selectedMaterial != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title   = { Text("Delete Material") },
            text    = { Text("Delete ${selectedMaterial!!.material_name}?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteMaterial(projectId, selectedMaterial!!.material_id)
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
                title = { Text("Material Price List") },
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
                    onClick = { showAddDialog = true },
                    containerColor = Saffron
                ) {
                    Icon(Icons.Default.Add, null,
                        tint = androidx.compose.ui.graphics.Color.White)
                }
            }
        }
    ) { padding ->
        when (val s = state) {
            is MaterialState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = Saffron) }
            }

            is MaterialState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.loadMaterials(projectId) },
                            colors  = ButtonDefaults.buttonColors(containerColor = Saffron)
                        ) { Text("Retry") }
                    }
                }
            }

            is MaterialState.Success -> {
                if (s.materials.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.FormatListBulleted,
                                null,
                                tint = Saffron,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                if (isMistri) "No materials yet.\nTap + to add one."
                                else "No materials added yet.",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(s.materials) { material ->
                            MaterialCard(
                                material  = material,
                                isMistri  = isMistri,
                                onEdit    = { selectedMaterial = it; showEditDialog = true },
                                onDelete  = { selectedMaterial = it; showDeleteDialog = true }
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
fun MaterialCard(
    material: MaterialResponse,
    isMistri: Boolean,
    onEdit: (MaterialResponse) -> Unit,
    onDelete: (MaterialResponse) -> Unit
) {
    ElevatedCard(
        modifier  = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = material.material_name,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 16.sp
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AssistChip(
                        onClick = {},
                        label   = { Text(material.unit, fontSize = 11.sp) }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text      = "₹${material.price_per_unit} / ${material.unit}",
                        color     = BalanceGreen,
                        fontWeight = FontWeight.SemiBold,
                        fontSize  = 14.sp
                    )
                }
            }

            if (isMistri) {
                IconButton(onClick = { onEdit(material) }) {
                    Icon(Icons.Default.Edit, null, tint = Saffron)
                }
                IconButton(onClick = { onDelete(material) }) {
                    Icon(Icons.Default.Delete, null, tint = AlertRed)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialDialog(
    title: String,
    initialName: String = "",
    initialUnit: String = "bag",
    initialPrice: String = "",
    onDismiss: () -> Unit,
    onSave: (name: String, unit: String, price: Double) -> Unit,
    isLoading: Boolean = false,
    error: String? = null
) {
    var name      by remember { mutableStateOf(initialName) }
    var unit      by remember { mutableStateOf(initialUnit) }
    var price     by remember { mutableStateOf(initialPrice) }
    var nameError by remember { mutableStateOf("") }
    var priceError by remember { mutableStateOf("") }
    var expanded  by remember { mutableStateOf(false) }

    val units = listOf("kg", "bag", "piece", "sqft")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // Name field
                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it; nameError = "" },
                    label         = { Text("Material Name") },
                    isError       = nameError.isNotEmpty(),
                    supportingText = { if (nameError.isNotEmpty()) Text(nameError) },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth()
                )

                // Unit dropdown
                ExposedDropdownMenuBox(
                    expanded        = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value         = unit,
                        onValueChange = {},
                        readOnly      = true,
                        label         = { Text("Unit") },
                        trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier      = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded        = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        units.forEach { u ->
                            DropdownMenuItem(
                                text    = { Text(u) },
                                onClick = { unit = u; expanded = false }
                            )
                        }
                    }
                }

                // Price field
                OutlinedTextField(
                    value         = price,
                    onValueChange = { price = it; priceError = "" },
                    label         = { Text("Price Per Unit (₹)") },
                    isError       = priceError.isNotEmpty(),
                    supportingText = { if (priceError.isNotEmpty()) Text(priceError) },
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
                    val priceVal = price.toDoubleOrNull()
                    if (priceVal == null || priceVal <= 0) {
                        priceError = "Enter valid price"; valid = false
                    }
                    if (valid) onSave(name, unit, priceVal!!)
                },
                enabled = !isLoading,
                colors  = ButtonDefaults.buttonColors(containerColor = Saffron)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Save")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}