package com.nammamistri.app.ui.screens.material

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammamistri.app.core.datastore.TokenDataStore
import com.nammamistri.app.core.network.ApiService
import com.nammamistri.app.data.model.MaterialRequest
import com.nammamistri.app.data.model.MaterialResponse
import com.nammamistri.app.data.model.SaveCalculationRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── State for loading material list ──────────────────────
sealed class MaterialState {
    object Loading : MaterialState()
    data class Success(val materials: List<MaterialResponse>) : MaterialState()
    data class Error(val message: String) : MaterialState()
}

// ── State for add/edit/delete/save actions ────────────────
sealed class MaterialAction {
    object Idle : MaterialAction()
    object Loading : MaterialAction()
    object Success : MaterialAction()
    data class Error(val message: String) : MaterialAction()
}

@HiltViewModel
class MaterialViewModel @Inject constructor(
    private val api: ApiService,
    private val tokenDataStore: TokenDataStore
) : ViewModel() {

    private val _state = MutableStateFlow<MaterialState>(MaterialState.Loading)
    val state: StateFlow<MaterialState> = _state

    private val _action = MutableStateFlow<MaterialAction>(MaterialAction.Idle)
    val action: StateFlow<MaterialAction> = _action

    // Role from DataStore — used to show/hide edit buttons
    val role = tokenDataStore.roleFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = "user"
    )

    // ── Load all materials for a project ─────────────────
    fun loadMaterials(projectId: String) {
        viewModelScope.launch {
            _state.value = MaterialState.Loading
            try {
                val response = api.getMaterials(projectId)
                if (response.isSuccessful) {
                    _state.value = MaterialState.Success(response.body() ?: emptyList())
                } else {
                    _state.value = MaterialState.Error("Failed to load materials")
                }
            } catch (e: Exception) {
                _state.value = MaterialState.Error("Network error. Check connection.")
            }
        }
    }

    // ── Add new material ──────────────────────────────────
    fun addMaterial(projectId: String, name: String, unit: String, price: Double) {
        viewModelScope.launch {
            _action.value = MaterialAction.Loading
            try {
                val response = api.addMaterial(
                    projectId,
                    MaterialRequest(
                        material_name  = name.trim(),
                        unit           = unit,
                        price_per_unit = price
                    )
                )
                if (response.isSuccessful) {
                    _action.value = MaterialAction.Success
                    loadMaterials(projectId)
                } else {
                    _action.value = MaterialAction.Error("Failed to add material")
                }
            } catch (e: Exception) {
                _action.value = MaterialAction.Error("Network error.")
            }
        }
    }

    // ── Update existing material ──────────────────────────
    fun updateMaterial(
        projectId: String,
        materialId: String,
        name: String,
        unit: String,
        price: Double
    ) {
        viewModelScope.launch {
            _action.value = MaterialAction.Loading
            try {
                val response = api.updateMaterial(
                    materialId,
                    MaterialRequest(
                        material_name  = name.trim(),
                        unit           = unit,
                        price_per_unit = price
                    )
                )
                if (response.isSuccessful) {
                    _action.value = MaterialAction.Success
                    loadMaterials(projectId)
                } else {
                    _action.value = MaterialAction.Error("Failed to update material")
                }
            } catch (e: Exception) {
                _action.value = MaterialAction.Error("Network error.")
            }
        }
    }

    // ── Delete material ───────────────────────────────────
    fun deleteMaterial(projectId: String, materialId: String) {
        viewModelScope.launch {
            _action.value = MaterialAction.Loading
            try {
                val response = api.deleteMaterial(materialId)
                if (response.isSuccessful) {
                    _action.value = MaterialAction.Success
                    loadMaterials(projectId)
                } else {
                    _action.value = MaterialAction.Error("Failed to delete material")
                }
            } catch (e: Exception) {
                _action.value = MaterialAction.Error("Network error.")
            }
        }
    }

    // ── Save a calculation ────────────────────────────────
    fun saveCalculation(projectId: String, request: SaveCalculationRequest) {
        viewModelScope.launch {
            _action.value = MaterialAction.Loading
            try {
                val response = api.saveCalculation(projectId, request)
                if (response.isSuccessful) {
                    _action.value = MaterialAction.Success
                } else {
                    _action.value = MaterialAction.Error("Failed to save calculation")
                }
            } catch (e: Exception) {
                _action.value = MaterialAction.Error("Network error.")
            }
        }
    }

    // ── Reset action state ────────────────────────────────
    fun resetAction() {
        _action.value = MaterialAction.Idle
    }
}