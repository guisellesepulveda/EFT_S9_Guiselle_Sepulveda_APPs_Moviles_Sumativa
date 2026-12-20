package com.example.veterinariaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaapp.data.model.Usuario
import com.example.veterinariaapp.data.repository.AuthRepository
import com.example.veterinariaapp.utils.ValidacionesUtils
import kotlinx.coroutines.launch

data class AuthUiState(
    val usuarioOEmail: String = "",
    val clave: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val usuarioAutenticado: Usuario? = null,
    val mostrarDialogoRecuperacion: Boolean = false,
    val emailRecuperacion: String = "",
    val mensajeRecuperacion: String? = null,
    val cargandoRecuperacion: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableLiveData(AuthUiState(usuarioAutenticado = authRepository.obtenerUsuarioActual()))
    val uiState: LiveData<AuthUiState> = _uiState

    private val actual get() = _uiState.value ?: AuthUiState()

    fun onUsuarioChange(valor: String) {
        _uiState.value = actual.copy(usuarioOEmail = valor, error = null)
    }

    fun onClaveChange(valor: String) {
        _uiState.value = actual.copy(clave = valor, error = null)
    }

    fun iniciarSesion(onExito: (Usuario) -> Unit) {
        val u = actual.usuarioOEmail.trim()
        val c = actual.clave.trim()

        if (u.isBlank() || c.isBlank()) {
            _uiState.value = actual.copy(error = "Por favor ingresa tu usuario/correo y contraseña.")
            return
        }

        viewModelScope.launch {
            _uiState.value = actual.copy(cargando = true, error = null)
            val usuario = authRepository.iniciarSesion(u, c)
            if (usuario != null) {
                _uiState.value = actual.copy(cargando = false, usuarioAutenticado = usuario)
                onExito(usuario)
            } else {
                _uiState.value = actual.copy(
                    cargando = false,
                    error = "Credenciales inválidas. Verifica usuario/correo y contraseña."
                )
            }
        }
    }

    fun abrirDialogoRecuperacion() {
        _uiState.value = actual.copy(
            mostrarDialogoRecuperacion = true,
            emailRecuperacion = actual.usuarioOEmail,
            mensajeRecuperacion = null
        )
    }

    fun cerrarDialogoRecuperacion() {
        _uiState.value = actual.copy(
            mostrarDialogoRecuperacion = false,
            mensajeRecuperacion = null
        )
    }

    fun onEmailRecuperacionChange(valor: String) {
        _uiState.value = actual.copy(emailRecuperacion = valor, mensajeRecuperacion = null)
    }

    fun solicitarRecuperacionPassword() {
        val target = actual.emailRecuperacion.trim()
        val error = ValidacionesUtils.errorTextoRequerido(target, "Usuario o Correo", 3)
        if (error != null) {
            _uiState.value = actual.copy(mensajeRecuperacion = error)
            return
        }

        viewModelScope.launch {
            _uiState.value = actual.copy(cargandoRecuperacion = true, mensajeRecuperacion = null)
            val resultado = authRepository.recuperarPassword(target)
            _uiState.value = actual.copy(
                cargandoRecuperacion = false,
                mensajeRecuperacion = resultado
            )
        }
    }

    fun cerrarSesion() {
        authRepository.cerrarSesion()
        _uiState.value = AuthUiState()
    }
}
