package com.example.veterinariaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.veterinariaapp.data.repository.VeterinariaRepositoryImpl
import com.example.veterinariaapp.data.repository.VeterinariaServiceLocator

class VeterinariaViewModelFactory(
    private val repository: VeterinariaRepositoryImpl = VeterinariaServiceLocator.repositorioCompartido
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(
                    authRepository = repository
                ) as T
            }
            modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                MainViewModel(
                    clienteRepository = repository,
                    pedidoRepository = repository
                ) as T
            }
            modelClass.isAssignableFrom(ConsultaViewModel::class.java) -> {
                ConsultaViewModel(
                    productoRepository = repository
                ) as T
            }
            modelClass.isAssignableFrom(RegistroViewModel::class.java) -> {
                RegistroViewModel(
                    pedidoRepository = repository
                ) as T
            }
            modelClass.isAssignableFrom(SeguimientoViewModel::class.java) -> {
                SeguimientoViewModel(
                    pedidoRepository = repository
                ) as T
            }
            modelClass.isAssignableFrom(PortalClienteViewModel::class.java) -> {
                PortalClienteViewModel(
                    clienteRepository = repository,
                    pedidoRepository = repository
                ) as T
            }
            else -> throw IllegalArgumentException("ViewModel no soportado: ${modelClass.name}")
        }
    }
}
