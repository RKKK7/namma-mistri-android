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
import com.nammamistri.app.ui.theme.AlertRed
import com.nammamistri.app.ui.theme.BalanceGreen
import com.nammamistri.app.ui.theme.EarthBrown
import com.nammamistri.app.ui.theme.Saffron
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDetailScreen(
    workerId: String,
    workerName: String,
    projectId: String,
    onBack: () -> Unit,
    viewModel: WorkerViewModel = hiltViewModel()
) {
    val detailState by viewModel.detailState.collectAsState()
    val action      by viewModel.action.collectAsState()
    val role        by viewModel.role.collectAsState()
    val isMistri    = role == "mistri"

    var showPaymentDialog    by remember { mutableStateOf(false) }
    var showAttendanceDialog by remember { mutableStateOf(false) }

    LaunchedEffect(workerId) {
        viewModel.loadWorkerDetail(workerId)
    }

    LaunchedEffect(action) {
        if (action is WorkerAction.Success) {
            showPaymentDialog    = false
            showAttendanceDialog = false
            viewModel.resetAction()
        }
    }

    // Add Payment Dialog
    if (showPaymentDialog) {
        AddPaymentDialog(
            onDismiss = { showPaymentDialog = false; viewModel.resetAction() },
            onSave    = { amount, note ->
                viewModel.addPayment(workerId, amount, note)
            },
            isLoading = action is WorkerAction.Loading,
            error     = (action as? WorkerAction.Error)?.message
        )
    }

    // Mark Attendance Dialog
    if (showAttendanceDialog) {
        MarkAttendanceDialog(
            onDismiss = { showAttendanceDialog = false; viewModel.resetAction() },
            onSave    = { date, present ->
                viewModel.markAttendance(workerId, date, present)
            },
            isLoading = action is WorkerAction.Loading,
            error     = (action as? WorkerAction.Error)?.message
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(workerName) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        },
        floatingActionButton = {
            if (isMistri) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmallFloatingActionButton(
                        onClick        = { showAttendanceDialog = true },
                        containerColor = EarthBrown
                    ) {
                        Icon(
                            Icons.Default.CalendarToday,
                            null,
                            tint = androidx.compose.ui.graphics.Color.White
                        )
                    }
                    FloatingActionButton(
                        onClick        = { showPaymentDialog = true },
                        containerColor = Saffron
                    ) {
                        Icon(
                            Icons.Default.CurrencyRupee,
                            null,
                            tint = androidx.compose.ui.graphics.Color.White
                        )
                    }
                }
            }
        }
    ) { padding ->
        when (val s = detailState) {
            is WorkerDetailState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = Saffron) }
            }

            is WorkerDetailState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.loadWorkerDetail(workerId) },
                            colors  = ButtonDefaults.buttonColors(containerColor = Saffron)
                        ) { Text("Retry") }
                    }
                }
            }

            is WorkerDetailState.Success -> {
                LazyColumn(
                    modifier       = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // ── Wage Summary Card ─────────────────────────────
                    item {
                        ElevatedCard(
                            modifier  = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.elevatedCardElevation(6.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Wage Summary",
                                    fontWeight = FontWeight.Bold,
                                    fontSize   = 16.sp,
                                    color      = EarthBrown
                                )
                                Spacer(Modifier.height(12.dp))

                                SummaryRow("Wage Per Day",    "₹${s.summary.wage_per_day}")
                                SummaryRow("Days Present",    "${s.summary.total_days_present}")
                                SummaryRow("Total Wage",      "₹${s.summary.total_wage}",  BalanceGreen)
                                SummaryRow("Total Advance",   "₹${s.summary.total_advance}", AlertRed)

                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Balance Due", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        "₹${s.summary.balance_due}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize   = 16.sp,
                                        color      = if (s.summary.balance_due >= 0) BalanceGreen else AlertRed
                                    )
                                }
                            }
                        }
                    }

                    // ── Attendance Section ────────────────────────────
                    item {
                        Text(
                            "Attendance Records",
                            fontWeight = FontWeight.Bold,
                            fontSize   = 16.sp,
                            color      = EarthBrown
                        )
                    }

                    if (s.attendance.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors   = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Text(
                                    "No attendance records yet.",
                                    modifier = Modifier.padding(16.dp),
                                    color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    } else {
                        items(s.attendance.sortedByDescending { it.date }) { record ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(record.date, fontWeight = FontWeight.Medium)
                                    AssistChip(
                                        onClick = {},
                                        label   = {
                                            Text(
                                                if (record.present) "Present" else "Absent",
                                                color = if (record.present) BalanceGreen else AlertRed
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                if (record.present) Icons.Default.Check else Icons.Default.Close,
                                                null,
                                                tint = if (record.present) BalanceGreen else AlertRed,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        Text(value, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}

@Composable
fun AddPaymentDialog(
    onDismiss: () -> Unit,
    onSave: (amount: Double, note: String?) -> Unit,
    isLoading: Boolean = false,
    error: String? = null
) {
    var amount      by remember { mutableStateOf("") }
    var note        by remember { mutableStateOf("") }
    var amountError by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Advance Payment", fontWeight = FontWeight.Bold) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value         = amount,
                    onValueChange = { amount = it; amountError = "" },
                    label         = { Text("Amount (₹)") },
                    isError       = amountError.isNotEmpty(),
                    supportingText = { if (amountError.isNotEmpty()) Text(amountError) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value         = note,
                    onValueChange = { note = it },
                    label         = { Text("Note (optional)") },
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
                    val amountVal = amount.toDoubleOrNull()
                    if (amountVal == null || amountVal <= 0) {
                        amountError = "Enter valid amount"
                    } else {
                        onSave(amountVal, note.ifBlank { null })
                    }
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
                } else { Text("Save") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun MarkAttendanceDialog(
    onDismiss: () -> Unit,
    onSave: (date: String, present: Boolean) -> Unit,
    isLoading: Boolean = false,
    error: String? = null
) {
    val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
    var date    by remember { mutableStateOf(today) }
    var present by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mark Attendance", fontWeight = FontWeight.Bold) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value         = date,
                    onValueChange = { date = it },
                    label         = { Text("Date (YYYY-MM-DD)") },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth()
                )

                Text("Status:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = present,
                        onClick  = { present = true },
                        label    = { Text("Present") },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BalanceGreen,
                            selectedLabelColor     = androidx.compose.ui.graphics.Color.White
                        )
                    )
                    FilterChip(
                        selected = !present,
                        onClick  = { present = false },
                        label    = { Text("Absent") },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AlertRed,
                            selectedLabelColor     = androidx.compose.ui.graphics.Color.White
                        )
                    )
                }

                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(date, present) },
                enabled = !isLoading,
                colors  = ButtonDefaults.buttonColors(containerColor = Saffron)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color       = androidx.compose.ui.graphics.Color.White,
                        modifier    = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else { Text("Save") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}