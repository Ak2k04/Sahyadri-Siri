package com.sahyadrisiri.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadrisiri.app.data.auth.AuthRepository
import com.sahyadrisiri.app.domain.model.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val authState: AuthState = AuthState.Loading,
    val isUpgrading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        observeAuthState()
        autoSignInAnonymously()
    }

    private fun observeAuthState() {
        authRepository.authStateFlow
            .onEach { state ->
                _uiState.value = _uiState.value.copy(authState = state)
            }
            .launchIn(viewModelScope)
    }

    private fun autoSignInAnonymously() {
        viewModelScope.launch {
            val currentState = authRepository.authStateFlow
            if (authRepository.currentUid() == null) {
                authRepository.signInAnonymously().onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Sign-in failed: ${e.message}"
                    )
                }
            }
        }
    }

    fun upgradeWithGoogleToken(idToken: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUpgrading = true)
            authRepository.upgradeToGoogle(idToken)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isUpgrading = false,
                        errorMessage = null
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isUpgrading = false,
                        errorMessage = e.message
                    )
                }
        }
    }

    fun signOut() = authRepository.signOut()

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
