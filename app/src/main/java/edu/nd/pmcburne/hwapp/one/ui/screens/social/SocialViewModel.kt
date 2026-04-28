package edu.nd.pmcburne.hwapp.one.ui.screens.social

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SocialViewModel(
    private val repository: SocialRepository
) : ViewModel() {
    val posts: StateFlow<List<Post>> = repository.getPosts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUserId: String? = repository.getCurrentUserId()

    private val _isUploading = MutableStateFlow(false)
    val isUploading = _isUploading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    fun uploadPost(imageUri: Uri, caption: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isUploading.value = true
            _errorMessage.value = null
            try {
                repository.uploadPost(imageUri, caption)
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = "Upload failed: ${e.localizedMessage ?: "Unknown error"}. Firestore rules might be blocking the save."
            } finally {
                _isUploading.value = false
            }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            try {
                repository.deletePost(postId)
            } catch (e: Exception) {
                _errorMessage.value = "Delete failed: ${e.localizedMessage}"
            }
        }
    }

    fun updateCaption(postId: String, newCaption: String) {
        viewModelScope.launch {
            try {
                repository.updatePostCaption(postId, newCaption)
            } catch (e: Exception) {
                _errorMessage.value = "Update failed: ${e.localizedMessage}"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
