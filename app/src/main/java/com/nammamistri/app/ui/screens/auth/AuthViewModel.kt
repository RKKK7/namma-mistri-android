package com.nammamistri.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammamistri.app.core.datastore.TokenDataStore
import com.nammamistri.app.core.network.ApiService
import com.nammamistri.app.data.model.LoginRequest
import com.nammamistri.app.data.model.RegisterRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// All possible states the UI can be in
sealed class AuthState {
    object Idle    : AuthState()
    object Loading : AuthState()
    data class Success(val role: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val api: ApiService,
    private val tokenDataStore: TokenDataStore
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    fun login(phone: String, password: String, role: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                val response = api.login(LoginRequest(phone, password, role))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    // Save token and user info to device storage
                    tokenDataStore.saveLoginData(
                        token  = body.access_token,
                        userId = body.user_id,
                        role   = body.role,
                        name   = body.name
                    )
                    _state.value = AuthState.Success(body.role)
                } else {
                    val msg = when (response.code()) {
                        401  -> "Invalid phone or password"
                        403  -> "Role mismatch. Select correct role."
                        else -> "Login failed. Try again."
                    }
                    _state.value = AuthState.Error(msg)
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error("Network error. Check your connection.")
            }
        }
    }

    fun register(name: String, phone: String, password: String, role: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                val response = api.register(RegisterRequest(name, phone, password, role))
                if (response.isSuccessful) {
                    _state.value = AuthState.Success("registered")
                } else {
                    val msg = when (response.code()) {
                        400  -> "Phone number already registered"
                        else -> "Registration failed. Try again."
                    }
                    _state.value = AuthState.Error(msg)
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error("Network error. Check your connection.")
            }
        }
    }

    fun resetState() {
        _state.value = AuthState.Idle
    }
}