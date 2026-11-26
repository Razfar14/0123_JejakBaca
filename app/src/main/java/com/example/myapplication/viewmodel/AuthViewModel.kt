package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    // Login form
    val loginEmail: String = "",
    val loginPassword: String = "",
    val loginEmailError: String? = null,
    val loginPasswordError: String? = null,
    // Register form
    val registerUsername: String = "",
    val registerEmail: String = "",
    val registerPassword: String = "",
    val registerConfirmPassword: String = "",
    val registerUsernameError: String? = null,
    val registerEmailError: String? = null,
    val registerPasswordError: String? = null,
    val registerConfirmPasswordError: String? = null,
    // Common state
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    // --- Input handlers Login ---
    fun onLoginEmailChange(value: String) {
        _uiState.update { it.copy(loginEmail = value, loginEmailError = null, errorMessage = null) }
    }

    fun onLoginPasswordChange(value: String) {
        _uiState.update { it.copy(loginPassword = value, loginPasswordError = null, errorMessage = null) }
    }

    fun fillDemoReader() {
        _uiState.update {
            it.copy(
                loginEmail = "reader@jejakbaca.com",
                loginPassword = "password123",
                loginEmailError = null,
                loginPasswordError = null,
                errorMessage = null
            )
        }
    }

    fun fillDemoAdmin() {
        _uiState.update {
            it.copy(
                loginEmail = "admin@jejakbaca.com",
                loginPassword = "admin123",
                loginEmailError = null,
                loginPasswordError = null,
                errorMessage = null
            )
        }
    }

    // --- Input handlers Register ---
    fun onRegisterUsernameChange(value: String) {
        _uiState.update { it.copy(registerUsername = value, registerUsernameError = null, errorMessage = null) }
    }

    fun onRegisterEmailChange(value: String) {
        _uiState.update { it.copy(registerEmail = value, registerEmailError = null, errorMessage = null) }
    }

    fun onRegisterPasswordChange(value: String) {
        _uiState.update { it.copy(registerPassword = value, registerPasswordError = null, errorMessage = null) }
    }

    fun onRegisterConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(registerConfirmPassword = value, registerConfirmPasswordError = null, errorMessage = null) }
    }

    fun clearGeneralError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // --- Validasi & Submit Login ---
    fun submitLogin() {
        val s = _uiState.value
        val email = s.loginEmail.trim()
        val emailErr = when {
            email.isEmpty() -> "Email wajib diisi"
            !emailRegex.matches(email) -> "Format email tidak valid"
            else -> null
        }
        val passErr = when {
            s.loginPassword.isBlank() -> "Password wajib diisi"
            s.loginPassword.length < 6 -> "Password minimal 6 karakter"
            else -> null
        }

        if (emailErr != null || passErr != null) {
            _uiState.update { it.copy(loginEmailError = emailErr, loginPasswordError = passErr) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.login(email, s.loginPassword)
                .onSuccess {
                    _uiState.update { AuthUiState() }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.message ?: "Gagal masuk")
                    }
                }
        }
    }

    // --- Validasi & Submit Register ---
    fun submitRegister() {
        val s = _uiState.value
        val username = s.registerUsername.trim()
        val email = s.registerEmail.trim()

        val usernameErr = when {
            username.isEmpty() -> "Username wajib diisi"
            username.length < 3 -> "Username minimal 3 karakter"
            else -> null
        }
        val emailErr = when {
            email.isEmpty() -> "Email wajib diisi"
            !emailRegex.matches(email) -> "Format email tidak valid"
            else -> null
        }
        val passErr = when {
            s.registerPassword.isBlank() -> "Password wajib diisi"
            s.registerPassword.length < 6 -> "Password minimal 6 karakter"
            else -> null
        }
        val confirmErr = when {
            s.registerConfirmPassword.isBlank() -> "Konfirmasi password wajib diisi"
            s.registerConfirmPassword != s.registerPassword -> "Password tidak cocok"
            else -> null
        }

        if (usernameErr != null || emailErr != null || passErr != null || confirmErr != null) {
            _uiState.update {
                it.copy(
                    registerUsernameError = usernameErr,
                    registerEmailError = emailErr,
                    registerPasswordError = passErr,
                    registerConfirmPasswordError = confirmErr
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.register(username, email, s.registerPassword)
                .onSuccess {
                    _uiState.update { AuthUiState() }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.message ?: "Gagal mendaftar")
                    }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
