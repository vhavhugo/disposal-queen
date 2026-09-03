package com.disposal.cartel.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disposal.cartel.data.auth.AuthManager
import com.disposal.cartel.data.auth.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authManager: AuthManager
) : ViewModel() {

    val authState: StateFlow<AuthState> = authManager.authState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    @Suppress("TooGenericExceptionCaught")
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                authManager.login(email, password)
            } catch (e: Exception) {
                Timber.e(e, "Unexpected error during login process")
            } finally {
                _isLoading.value = false
            }
        }
    }
}
