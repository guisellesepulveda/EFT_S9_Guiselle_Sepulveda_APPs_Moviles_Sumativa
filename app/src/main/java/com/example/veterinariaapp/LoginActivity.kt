package com.example.veterinariaapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.veterinariaapp.ui.screens.PantallaLogin
import com.example.veterinariaapp.ui.theme.VeterinariaAppTheme
import com.example.veterinariaapp.ui.viewmodel.AuthUiState
import com.example.veterinariaapp.ui.viewmodel.AuthViewModel
import com.example.veterinariaapp.ui.viewmodel.VeterinariaViewModelFactory

/** Activity de inicio de sesión y recuperación de contraseña para personal autorizado. */
class LoginActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels { VeterinariaViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            VeterinariaAppTheme {
                val uiState by authViewModel.uiState.observeAsState(AuthUiState())

                PantallaLogin(
                    logoResId = R.drawable.logo_veterinaria,
                    uiState = uiState,
                    onUsuarioChange = authViewModel::onUsuarioChange,
                    onClaveChange = authViewModel::onClaveChange,
                    onIniciarSesion = {
                        authViewModel.iniciarSesion { usuario ->
                            Toast.makeText(this, "Bienvenido(a), ${usuario.nombre}", Toast.LENGTH_SHORT).show()
                            abrirPrincipal()
                            finish()
                        }
                    },
                    onAbrirRecuperacion = authViewModel::abrirDialogoRecuperacion,
                    onCerrarRecuperacion = authViewModel::cerrarDialogoRecuperacion,
                    onEmailRecuperacionChange = authViewModel::onEmailRecuperacionChange,
                    onSolicitarRecuperacion = authViewModel::solicitarRecuperacionPassword
                )
            }
        }
    }
}
