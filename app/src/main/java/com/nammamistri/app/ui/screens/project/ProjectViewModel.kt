package com.nammamistri.app.ui.screens.project

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammamistri.app.core.network.ApiService
import com.nammamistri.app.data.model.CreateProjectRequest
import com.nammamistri.app.data.model.JoinProjectRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ProjectState {
    object Idle    : ProjectState()
    object Loading : ProjectState()
    data class Success(val message: String = "") : ProjectState()
    data class Error(val message: String) : ProjectState()
}

@HiltViewModel
class ProjectViewModel @Inject constructor(
    private val api: ApiService
) : ViewModel() {

    private val _state = MutableStateFlow<ProjectState>(ProjectState.Idle)
    val state: StateFlow<ProjectState> = _state

    fun createProject(name: String) {
        viewModelScope.launch {
            _state.value = ProjectState.Loading
            try {
                val response = api.createProject(CreateProjectRequest(name))
                if (response.isSuccessful && response.body() != null) {
                    _state.value = ProjectState.Success(
                        "Project created! Code: ${response.body()!!.project_code}"
                    )
                } else {
                    _state.value = ProjectState.Error("Failed to create project")
                }
            } catch (e: Exception) {
                _state.value = ProjectState.Error("Network error. Try again.")
            }
        }
    }

    fun joinProject(code: String) {
        viewModelScope.launch {
            _state.value = ProjectState.Loading
            try {
                val response = api.joinProject(JoinProjectRequest(code.trim().uppercase()))
                if (response.isSuccessful) {
                    _state.value = ProjectState.Success("Joined successfully!")
                } else {
                    _state.value = ProjectState.Error(
                        if (response.code() == 404) "Invalid project code" else "Failed to join"
                    )
                }
            } catch (e: Exception) {
                _state.value = ProjectState.Error("Network error. Try again.")
            }
        }
    }

    fun resetState() { _state.value = ProjectState.Idle }
}