package com.nammamistri.app.ui.screens.labor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammamistri.app.core.datastore.TokenDataStore
import com.nammamistri.app.core.network.ApiService
import com.nammamistri.app.data.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── Worker list state ─────────────────────────────────────
sealed class WorkerState {
    object Loading : WorkerState()
    data class Success(val workers: List<WorkerResponse>) : WorkerState()
    data class Error(val message: String) : WorkerState()
}

// ── Worker detail state ───────────────────────────────────
sealed class WorkerDetailState {
    object Loading : WorkerDetailState()
    data class Success(
        val attendance: List<AttendanceResponse>,
        val summary: WorkerSummaryResponse
    ) : WorkerDetailState()
    data class Error(val message: String) : WorkerDetailState()
}

// ── Action state for add/edit/delete ─────────────────────
sealed class WorkerAction {
    object Idle : WorkerAction()
    object Loading : WorkerAction()
    object Success : WorkerAction()
    data class Error(val message: String) : WorkerAction()
}

@HiltViewModel
class WorkerViewModel @Inject constructor(
    private val api: ApiService,
    private val tokenDataStore: TokenDataStore
) : ViewModel() {

    private val _workerState = MutableStateFlow<WorkerState>(WorkerState.Loading)
    val workerState: StateFlow<WorkerState> = _workerState

    private val _detailState = MutableStateFlow<WorkerDetailState>(WorkerDetailState.Loading)
    val detailState: StateFlow<WorkerDetailState> = _detailState

    private val _action = MutableStateFlow<WorkerAction>(WorkerAction.Idle)
    val action: StateFlow<WorkerAction> = _action

    val role = tokenDataStore.roleFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = "user"
    )

    // ── Load all workers for a project ────────────────────
    fun loadWorkers(projectId: String) {
        viewModelScope.launch {
            _workerState.value = WorkerState.Loading
            try {
                val response = api.getWorkers(projectId)
                if (response.isSuccessful) {
                    _workerState.value = WorkerState.Success(response.body() ?: emptyList())
                } else {
                    _workerState.value = WorkerState.Error("Failed to load workers")
                }
            } catch (e: Exception) {
                _workerState.value = WorkerState.Error("Network error")
            }
        }
    }

    // ── Add worker ────────────────────────────────────────
    fun addWorker(projectId: String, name: String, phone: String?, wage: Double) {
        viewModelScope.launch {
            _action.value = WorkerAction.Loading
            try {
                val response = api.addWorker(
                    projectId,
                    WorkerRequest(name.trim(), phone?.ifBlank { null }, wage)
                )
                if (response.isSuccessful) {
                    _action.value = WorkerAction.Success
                    loadWorkers(projectId)
                } else {
                    _action.value = WorkerAction.Error("Failed to add worker")
                }
            } catch (e: Exception) {
                _action.value = WorkerAction.Error("Network error")
            }
        }
    }

    // ── Delete worker ─────────────────────────────────────
    fun deleteWorker(projectId: String, workerId: String) {
        viewModelScope.launch {
            _action.value = WorkerAction.Loading
            try {
                val response = api.deleteWorker(workerId)
                if (response.isSuccessful) {
                    _action.value = WorkerAction.Success
                    loadWorkers(projectId)
                } else {
                    _action.value = WorkerAction.Error("Failed to delete worker")
                }
            } catch (e: Exception) {
                _action.value = WorkerAction.Error("Network error")
            }
        }
    }

    // ── Load worker detail (attendance + summary) ─────────
    fun loadWorkerDetail(workerId: String) {
        viewModelScope.launch {
            _detailState.value = WorkerDetailState.Loading
            try {
                val attendanceResp = api.getAttendance(workerId)
                val summaryResp    = api.getWorkerSummary(workerId)

                if (attendanceResp.isSuccessful && summaryResp.isSuccessful) {
                    _detailState.value = WorkerDetailState.Success(
                        attendance = attendanceResp.body() ?: emptyList(),
                        summary    = summaryResp.body()!!
                    )
                } else {
                    _detailState.value = WorkerDetailState.Error("Failed to load worker details")
                }
            } catch (e: Exception) {
                _detailState.value = WorkerDetailState.Error("Network error")
            }
        }
    }

    // ── Mark attendance ───────────────────────────────────
    fun markAttendance(workerId: String, date: String, present: Boolean) {
        viewModelScope.launch {
            _action.value = WorkerAction.Loading
            try {
                val response = api.markAttendance(
                    workerId,
                    AttendanceRequest(date, present)
                )
                if (response.isSuccessful) {
                    _action.value = WorkerAction.Success
                    loadWorkerDetail(workerId)
                } else {
                    _action.value = WorkerAction.Error("Failed to mark attendance")
                }
            } catch (e: Exception) {
                _action.value = WorkerAction.Error("Network error")
            }
        }
    }

    // ── Add payment ───────────────────────────────────────
    fun addPayment(workerId: String, amount: Double, note: String?) {
        viewModelScope.launch {
            _action.value = WorkerAction.Loading
            try {
                val response = api.addPayment(
                    workerId,
                    PaymentRequest(amount, note?.ifBlank { null })
                )
                if (response.isSuccessful) {
                    _action.value = WorkerAction.Success
                    loadWorkerDetail(workerId)
                } else {
                    _action.value = WorkerAction.Error("Failed to add payment")
                }
            } catch (e: Exception) {
                _action.value = WorkerAction.Error("Network error")
            }
        }
    }

    fun resetAction() { _action.value = WorkerAction.Idle }
}