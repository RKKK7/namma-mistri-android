package com.nammamistri.app.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nammamistri.app.ui.theme.Saffron

@Composable
fun LoginScreen(
    onLoginSuccess: (role: String) -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    var phone        by remember { mutableStateOf("") }
    var password     by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("mistri") }
    var phoneError   by remember { mutableStateOf("") }
    var passError    by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        if (state is AuthState.Success) {
            onLoginSuccess((state as AuthState.Success).role)
            viewModel.resetState()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Namma Mistri",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = Saffron
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "Construction Assistant",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(Modifier.height(40.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it; phoneError = "" },
            label = { Text("Phone Number") },
            isError = phoneError.isNotEmpty(),
            supportingText = { if (phoneError.isNotEmpty()) Text(phoneError) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; passError = "" },
            label = { Text("Password") },
            isError = passError.isNotEmpty(),
            supportingText = { if (passError.isNotEmpty()) Text(passError) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Select Your Role",
            style = MaterialTheme.typography.labelLarge
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedRole == "mistri",
                onClick = { selectedRole = "mistri" },
                label = { Text("Mistri (Builder)") },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Saffron,
                    selectedLabelColor = androidx.compose.ui.graphics.Color.White
                )
            )
            FilterChip(
                selected = selectedRole == "user",
                onClick = { selectedRole = "user" },
                label = { Text("House Owner") },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Saffron,
                    selectedLabelColor = androidx.compose.ui.graphics.Color.White
                )
            )
        }

        Spacer(Modifier.height(24.dp))

        if (state is AuthState.Error) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = (state as AuthState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        Button(
            onClick = {
                var valid = true
                if (phone.length != 10 || !phone.all { it.isDigit() }) {
                    phoneError = "Enter valid 10-digit phone number"
                    valid = false
                }
                if (password.length < 8) {
                    passError = "Password must be at least 8 characters"
                    valid = false
                }
                if (valid) viewModel.login(phone, password, selectedRole)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = state !is AuthState.Loading,
            colors = ButtonDefaults.buttonColors(containerColor = Saffron)
        ) {
            if (state is AuthState.Loading) {
                CircularProgressIndicator(
                    color = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Login", fontSize = 16.sp)
            }
        }

        Spacer(Modifier.height(16.dp))

        TextButton(onClick = onNavigateToRegister) {
            Text("Don't have an account? Register", color = Saffron)
        }
    }
}