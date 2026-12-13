package com.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogapp.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Resultado de una operación de autenticación que la vista debe atender una sola vez.
 */
enum class AuthStatus { SUCCESS, LOGIN_ERROR, REGISTER_ERROR }

/**
 * ViewModel de la ventana Login y Registro (HU 1.0).
 * Recibe AuthRepository por constructor mediante Dagger Hilt.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _isFormComplete = MutableLiveData(false)
    val isFormComplete: LiveData<Boolean> = _isFormComplete

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _authStatus = MutableLiveData<AuthStatus?>()
    val authStatus: LiveData<AuthStatus?> = _authStatus

    /**
     * Indica si Email y Password están llenos, para habilitar Login y Regístrate.
     */
    fun onFieldsChanged(email: String, password: String) {
        _isFormComplete.value = email.isNotBlank() && password.isNotBlank()
    }

    /**
     * Valida las credenciales contra Firebase Auth.
     */
    fun login(email: String, password: String) =
        authenticate(AuthStatus.LOGIN_ERROR) { repository.login(email.trim(), password) }

    /**
     * Registra un usuario nuevo en Firebase Auth.
     */
    fun register(email: String, password: String) =
        authenticate(AuthStatus.REGISTER_ERROR) { repository.register(email.trim(), password) }

    /**
     * Limpia el resultado ya atendido por la vista, para que no se repita al rotar la pantalla.
     */
    fun resetAuthStatus() {
        _authStatus.value = null
    }

    private fun authenticate(errorStatus: AuthStatus, request: suspend () -> Result<Unit>) {
        if (_isLoading.value == true) return
        _isLoading.value = true
        viewModelScope.launch {
            val result = request()
            _isLoading.value = false
            _authStatus.value = if (result.isSuccess) AuthStatus.SUCCESS else errorStatus
        }
    }
}
