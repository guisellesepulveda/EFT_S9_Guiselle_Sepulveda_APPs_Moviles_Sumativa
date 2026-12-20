package com.example.veterinariaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.veterinariaapp.ui.screens.PantallaClientes
import com.example.veterinariaapp.ui.theme.VeterinariaAppTheme
import com.example.veterinariaapp.ui.viewmodel.MainViewModel
import com.example.veterinariaapp.ui.viewmodel.VeterinariaViewModelFactory

/** Listado y gestión completa (CRUD) de clientes (tutores) y mascotas (pacientes). */
class ClientesActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels { VeterinariaViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            VeterinariaAppTheme {
                val clientes by mainViewModel.clientes.observeAsState(emptyList())
                val mascotas by mainViewModel.mascotas.observeAsState(emptyList())
                val cargando by mainViewModel.cargando.observeAsState(false)

                PantallaClientes(
                    clientes = clientes,
                    mascotas = mascotas,
                    cargando = cargando,
                    onAgregarCliente = mainViewModel::agregarCliente,
                    onEditarCliente = mainViewModel::actualizarCliente,
                    onEliminarCliente = mainViewModel::eliminarCliente,
                    onAgregarMascota = mainViewModel::agregarMascota,
                    onEditarMascota = mainViewModel::actualizarMascota,
                    onEliminarMascota = mainViewModel::eliminarMascota,
                    onVolver = { finish() }
                )
            }
        }
    }
}
