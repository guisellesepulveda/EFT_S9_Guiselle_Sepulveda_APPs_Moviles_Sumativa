package com.example.veterinariaapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.veterinariaapp.data.model.ResumenVeterinaria
import com.example.veterinariaapp.ui.screens.PantallaPrincipal
import com.example.veterinariaapp.ui.theme.VeterinariaAppTheme
import com.example.veterinariaapp.ui.viewmodel.AuthUiState
import com.example.veterinariaapp.ui.viewmodel.AuthViewModel
import com.example.veterinariaapp.ui.viewmodel.MainViewModel
import com.example.veterinariaapp.ui.viewmodel.VeterinariaViewModelFactory

/** Pantalla principal: logo, resumen, sesión de personal y navegación a las demás vistas. */
class MainActivity : ComponentActivity() {

    private val factory = VeterinariaViewModelFactory()
    private val mainViewModel: MainViewModel by viewModels { factory }
    private val authViewModel: AuthViewModel by viewModels { factory }

    private val permisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* opcional */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Android 13+: las notificaciones del Service y del Receiver requieren permiso en tiempo de ejecución.
        if (savedInstanceState == null &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !Notificaciones.puedeNotificar(this)
        ) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        observarPedidos(this) { mainViewModel.refrescarDatos() }

        setContent {
            VeterinariaAppTheme {
                val resumen by mainViewModel.resumen.observeAsState(ResumenVeterinaria())
                val cargando by mainViewModel.cargando.observeAsState(false)
                val red by MonitorRed.estado.collectAsStateWithLifecycle()
                val authUi by authViewModel.uiState.observeAsState(AuthUiState())

                PantallaPrincipal(
                    logoResId = R.drawable.logo_veterinaria,
                    resumen = resumen,
                    cargando = cargando,
                    wifiConectado = red.wifiConectado,
                    mensajeRed = red.mensaje,
                    usuarioActual = authUi.usuarioAutenticado,
                    onNuevoPedido = { abrirFormularioPedido() },
                    onVerPedidos = { abrirPedidos() },
                    onVerClientes = { abrirClientes() },
                    onVerSeguimiento = { abrirSeguimiento() },
                    onVerPortalCliente = { abrirPortalCliente() },
                    onCerrarSesion = {
                        authViewModel.cerrarSesion()
                        abrirLogin()
                        finish()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Si no hay personal autenticado, redirigir al Login para proteger los datos sensibles.
        if (authViewModel.uiState.value?.usuarioAutenticado == null) {
            abrirLogin()
            finish()
        }
    }
}
