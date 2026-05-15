package com.nammamistri.app.ui.screens.material

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nammamistri.app.data.model.MaterialBreakdownItem
import com.nammamistri.app.data.model.SaveCalculationRequest
import com.nammamistri.app.ui.theme.BalanceGreen
import com.nammamistri.app.ui.theme.EarthBrown
import com.nammamistri.app.ui.theme.Saffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    projectId: String,
    onBack: () -> Unit,
    viewModel: MaterialViewModel = hiltViewModel()
) {
    val state  by viewModel.state.collectAsState()
    val action by viewModel.action.collectAsState()

    var length         by remember { mutableStateOf("") }
    var width          by remember { mutableStateOf("") }
    var height         by remember { mutableStateOf("") }
    var volume         by remember { mutableStateOf(0.0) }
    var showResult     by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var calcLabel      by remember { mutableStateOf("") }
    var labelError     by remember { mutableStateOf("") }
    var breakdown      by remember { mutableStateOf<List<MaterialBreakdownItem>>(emptyList()) }
    var totalCost      by remember { mutableStateOf(0.0) }

    LaunchedEffect(projectId) {
        viewModel.loadMaterials(projectId)
    }

    LaunchedEffect(action) {
        if (action is MaterialAction.Success) {
            showSaveDialog = false
            calcLabel      = ""
            viewModel.resetAction()
        }
    }

    // Save Calculation Dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Calculation", fontWeight = FontWeight.Bold) },
            text  = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter a label for this calculation:")
                    OutlinedTextField(
                        value          = calcLabel,
                        onValueChange  = { calcLabel = it; labelError = "" },
                        label          = { Text("Label (e.g. Foundation)") },
                        isError        = labelError.isNotEmpty(),
                        supportingText = { if (labelError.isNotEmpty()) Text(labelError) },
                        singleLine     = true,
                        modifier       = Modifier.fillMaxWidth()
                    )
                    (action as? MaterialAction.Error)?.let {
                        Text(it.message, color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (calcLabel.isBlank()) {
                            labelError = "Label cannot be empty"
                        } else {
                            viewModel.saveCalculation(
                                projectId,
                                SaveCalculationRequest(
                                    label              = calcLabel.trim(),
                                    length             = length.toDouble(),
                                    width              = width.toDouble(),
                                    height             = height.toDouble(),
                                    thickness          = null,
                                    volume             = volume,
                                    material_breakdown = breakdown,
                                    total_cost         = totalCost
                                )
                            )
                        }
                    },
                    enabled = action !is MaterialAction.Loading,
                    colors  = ButtonDefaults.buttonColors(containerColor = Saffron)
                ) {
                    if (action is MaterialAction.Loading) {
                        CircularProgressIndicator(
                            color       = androidx.compose.ui.graphics.Color.White,
                            modifier    = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Save")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Material Calculator") },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // ── Section title ─────────────────────────────
            Text(
                "Enter Dimensions",
                fontWeight = FontWeight.Bold,
                fontSize   = 18.sp,
                color      = EarthBrown
            )

            // ── Length + Width row ─────────────────────────
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value           = length,
                    onValueChange   = { length = it; showResult = false },
                    label           = { Text("Length (ft)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine      = true,
                    modifier        = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value           = width,
                    onValueChange   = { width = it; showResult = false },
                    label           = { Text("Width (ft)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine      = true,
                    modifier        = Modifier.weight(1f)
                )
            }

            // ── Height ────────────────────────────────────
            OutlinedTextField(
                value           = height,
                onValueChange   = { height = it; showResult = false },
                label           = { Text("Height (ft)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine      = true,
                modifier        = Modifier.fillMaxWidth()
            )

            // ── Calculate button ──────────────────────────
            Button(
                onClick = {
                    val l = length.toDoubleOrNull() ?: 0.0
                    val w = width.toDoubleOrNull()  ?: 0.0
                    val h = height.toDoubleOrNull() ?: 0.0

                    if (l > 0 && w > 0 && h > 0) {
                        volume = l * w * h

                        val materials = (state as? MaterialState.Success)?.materials
                            ?: emptyList()

                        breakdown = materials.map { material ->
                            val ratio    = getMaterialRatio(material.material_name, material.unit)
                            val quantity = volume * ratio
                            val lineCost = quantity * material.price_per_unit
                            MaterialBreakdownItem(
                                material_name = material.material_name,
                                quantity      = quantity,
                                unit_cost     = material.price_per_unit,
                                total_cost    = lineCost
                            )
                        }

                        totalCost  = breakdown.sumOf { it.total_cost }
                        showResult = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Saffron)
            ) {
                Text("Calculate", fontSize = 16.sp)
            }

            // ── Results ───────────────────────────────────
            if (showResult) {
                HorizontalDivider()

                // Volume card
                Card(
                    colors   = CardDefaults.cardColors(
                        containerColor = Saffron.copy(alpha = 0.1f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier              = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Volume", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "%.2f cu.ft".format(volume),
                            fontWeight = FontWeight.Bold,
                            fontSize   = 16.sp,
                            color      = Saffron
                        )
                    }
                }

                if (breakdown.isEmpty()) {
                    // No materials warning
                    Card(
                        colors   = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "No materials in price list.\nAdd materials first.",
                            modifier = Modifier.padding(16.dp),
                            color    = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    // Material breakdown section
                    Text(
                        "Material Breakdown",
                        fontWeight = FontWeight.Bold,
                        fontSize   = 16.sp,
                        color      = EarthBrown
                    )

                    breakdown.forEach { item ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                // Material name
                                Text(
                                    item.material_name,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize   = 15.sp
                                )
                                Spacer(Modifier.height(6.dp))

                                // Qty | Unit price | Total
                                Row(
                                    modifier              = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Qty: %.2f".format(item.quantity),
                                        fontSize = 13.sp,
                                        color    = MaterialTheme.colorScheme.onSurface
                                            .copy(alpha = 0.6f)
                                    )
                                    Text(
                                        "@ ₹%.2f".format(item.unit_cost),
                                        fontSize = 13.sp,
                                        color    = MaterialTheme.colorScheme.onSurface
                                            .copy(alpha = 0.6f)
                                    )
                                    Text(
                                        "₹%.2f".format(item.total_cost),
                                        fontWeight = FontWeight.Bold,
                                        color      = BalanceGreen,
                                        fontSize   = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    // Grand Total card
                    Card(
                        colors   = CardDefaults.cardColors(
                            containerColor = BalanceGreen.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier              = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Text(
                                "Grand Total",
                                fontWeight = FontWeight.Bold,
                                fontSize   = 18.sp
                            )
                            Text(
                                "₹%.2f".format(totalCost),
                                fontWeight = FontWeight.Bold,
                                fontSize   = 18.sp,
                                color      = BalanceGreen
                            )
                        }
                    }

                    // Save Calculation button
                    Button(
                        onClick  = { showSaveDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EarthBrown)
                    ) {
                        Text("Save Calculation", fontSize = 16.sp)
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ── Material quantity ratio helper ────────────────────────────────────────────
/**
 * Returns how much of a material is needed per cubic foot of construction.
 * Standard Indian construction ratios.
 */
fun getMaterialRatio(materialName: String, unit: String): Double {
    val name = materialName.lowercase().trim()
    return when {
        // Cement
        name.contains("cement")        -> 0.40

        // Sand
        name.contains("sand")          -> 0.45

        // Aggregate / Gravel / Jelly
        name.contains("aggregate")     -> 0.90
        name.contains("gravel")        -> 0.90
        name.contains("jelly")         -> 0.90

        // Steel / Iron / Rod
        name.contains("steel")         -> 2.50
        name.contains("iron")          -> 2.50
        name.contains("rod")           -> 2.50

        // Bricks
        name.contains("brick")         -> 14.0

        // Water
        name.contains("water")         -> 30.0

        // Paint
        name.contains("paint")         -> 0.10
        name.contains("primer")        -> 0.10
        name.contains("putty")         -> 0.15

        // Wood / Timber / Plywood
        name.contains("wood")          -> 1.0
        name.contains("timber")        -> 1.0
        name.contains("plywood")       -> 1.0

        // Tiles / Flooring / Marble / Granite
        name.contains("tile")          -> 1.0
        name.contains("floor")         -> 1.0
        name.contains("marble")        -> 1.0
        name.contains("granite")       -> 1.0
        name.contains("mosaic")        -> 1.0

        // Glass
        name.contains("glass")         -> 1.0

        // Wire / Cable
        name.contains("wire")          -> 3.0
        name.contains("cable")         -> 3.0

        // Pipe
        name.contains("pipe")          -> 0.50

        // Default — based on unit
        else -> when (unit) {
            "kg"    -> 2.50
            "bag"   -> 0.40
            "piece" -> 14.0
            "sqft"  -> 1.0
            else    -> 1.0
        }
    }
}