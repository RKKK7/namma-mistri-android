package com.nammamistri.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammamistri.app.core.datastore.TokenDataStore
import com.nammamistri.app.core.network.ApiService
import com.nammamistri.app.data.model.ProjectResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class HomeState {
    object Loading : HomeState()
    data class Success(val projects: List<ProjectResponse>) : HomeState()
    data class Error(val message: String) : HomeState()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val api: ApiService,
    private val tokenDataStore: TokenDataStore
) : ViewModel() {

    private val _state = MutableStateFlow<HomeState>(HomeState.Loading)
    val state: StateFlow<HomeState> = _state

    val role = tokenDataStore.roleFlow
    val name = tokenDataStore.nameFlow

    init {
        loadProjects()
    }

    fun loadProjects() {
        viewModelScope.launch {
            _state.value = HomeState.Loading
            try {
                val response = api.getMyProjects()
                if (response.isSuccessful) {
                    _state.value = HomeState.Success(response.body() ?: emptyList())
                } else {
                    _state.value = HomeState.Error("Failed to load projects")
                }
            } catch (e: Exception) {
                _state.value = HomeState.Error("Network error. Check connection.")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenDataStore.clearAll()
        }
    }
}