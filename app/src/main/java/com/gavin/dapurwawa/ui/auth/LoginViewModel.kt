package com.gavin.dapurwawa.ui.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gavin.dapurwawa.DapurWawaApp
import com.gavin.dapurwawa.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginFormState(
    val isSignUp: Boolean = false,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val error: String? = null,
)

class LoginViewModel(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _form = MutableStateFlow(
        // Argumen dari LoginRoute. Kalau dibuka di gerbang login (bukan lewat navigasi), argumennya tidak ada.
        LoginFormState(isSignUp = savedStateHandle.get<Boolean>("startWithSignUp") ?: false),
    )
    val form: StateFlow<LoginFormState> = _form.asStateFlow()

    fun onNameChange(value: String) = _form.update { it.copy(name = value.take(30), error = null) }
    fun onEmailChange(value: String) = _form.update { it.copy(email = value.trim().take(60), error = null) }
    fun onPasswordChange(value: String) = _form.update { it.copy(password = value.take(40), error = null) }

    fun toggleMode() = _form.update { it.copy(isSignUp = !it.isSignUp, error = null) }

    /** Mengembalikan true kalau berhasil login / daftar. */
    fun submit(): Boolean {
        val state = _form.value
        val result = if (state.isSignUp) {
            authRepository.register(state.name, state.email, state.password)
        } else {
            if (state.email.isBlank() || state.password.isBlank()) {
                _form.update { it.copy(error = "Please enter your email and password.") }
                return false
            }
            authRepository.login(state.email, state.password)
        }
        result.exceptionOrNull()?.let { error ->
            _form.update { it.copy(error = error.message) }
            return false
        }
        _form.value = LoginFormState() // kosongkan form, supaya password tidak tertinggal setelah sign out
        return true
    }

    fun continueAsGuest() = authRepository.continueAsGuest()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DapurWawaApp
                LoginViewModel(createSavedStateHandle(), app.container.authRepository)
            }
        }
    }
}
