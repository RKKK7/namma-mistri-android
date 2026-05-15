package com.nammamistri.app.ui.screens.photo

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammamistri.app.core.datastore.TokenDataStore
import com.nammamistri.app.core.network.ApiService
import com.nammamistri.app.data.model.PhotoResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

sealed class PhotoState {
    object Loading : PhotoState()
    data class Success(val photos: List<PhotoResponse>) : PhotoState()
    data class Error(val message: String) : PhotoState()
}

sealed class PhotoAction {
    object Idle : PhotoAction()
    object Loading : PhotoAction()
    object Success : PhotoAction()
    data class Error(val message: String) : PhotoAction()
}

@HiltViewModel
class PhotoViewModel @Inject constructor(
    private val api: ApiService,
    private val tokenDataStore: TokenDataStore
) : ViewModel() {

    private val _state = MutableStateFlow<PhotoState>(PhotoState.Loading)
    val state: StateFlow<PhotoState> = _state

    private val _action = MutableStateFlow<PhotoAction>(PhotoAction.Idle)
    val action: StateFlow<PhotoAction> = _action

    val role = tokenDataStore.roleFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = "user"
    )

    fun loadPhotos(projectId: String) {
        viewModelScope.launch {
            _state.value = PhotoState.Loading
            try {
                val response = api.getPhotos(projectId)
                if (response.isSuccessful) {
                    _state.value = PhotoState.Success(response.body() ?: emptyList())
                } else {
                    _state.value = PhotoState.Error("Failed to load photos")
                }
            } catch (e: Exception) {
                _state.value = PhotoState.Error("Network error")
            }
        }
    }

    fun uploadPhoto(
        context: Context,
        projectId: String,
        imageUri: Uri,
        caption: String
    ) {
        viewModelScope.launch {
            _action.value = PhotoAction.Loading
            try {
                // Convert Uri to File
                val inputStream = context.contentResolver.openInputStream(imageUri)
                val tempFile    = File.createTempFile("photo", ".jpg", context.cacheDir)
                val outputStream = FileOutputStream(tempFile)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                // Create multipart body
                val requestFile = tempFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
                val imagePart   = MultipartBody.Part.createFormData("image", tempFile.name, requestFile)
                val captionPart = caption.toRequestBody("text/plain".toMediaTypeOrNull())

                val response = api.uploadPhoto(projectId, imagePart, captionPart)
                if (response.isSuccessful) {
                    _action.value = PhotoAction.Success
                    loadPhotos(projectId)
                } else {
                    _action.value = PhotoAction.Error("Failed to upload photo")
                }
            } catch (e: Exception) {
                _action.value = PhotoAction.Error("Upload failed: ${e.message}")
            }
        }
    }

    fun deletePhoto(projectId: String, photoId: String) {
        viewModelScope.launch {
            _action.value = PhotoAction.Loading
            try {
                val response = api.deletePhoto(photoId)
                if (response.isSuccessful) {
                    _action.value = PhotoAction.Success
                    loadPhotos(projectId)
                } else {
                    _action.value = PhotoAction.Error("Failed to delete photo")
                }
            } catch (e: Exception) {
                _action.value = PhotoAction.Error("Network error")
            }
        }
    }

    fun resetAction() { _action.value = PhotoAction.Idle }
}