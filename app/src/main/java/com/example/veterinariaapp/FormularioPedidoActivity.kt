package com.example.veterinariaapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.veterinariaapp.data.repository.VeterinariaServiceLocator
import com.example.veterinariaapp.ui.screens.PantallaFormularioPedido
import com.example.veterinariaapp.ui.theme.VeterinariaAppTheme
import com.example.veterinariaapp.ui.viewmodel.ConsultaViewModel
import com.example.veterinariaapp.ui.viewmodel.FormularioPedidoUi
import com.example.veterinariaapp.ui.viewmodel.RegistroViewModel
import com.example.veterinariaapp.ui.viewmodel.VeterinariaViewModelFactory

/** Formulario de nueva atención o pedido. Al confirmar, abre el listado y se cierra. */
class FormularioPedidoActivity : ComponentActivity() {

    private val factory = VeterinariaViewModelFactory()
    private val registroViewModel: RegistroViewModel by viewModels { factory }
    private val consultaViewModel: ConsultaViewModel by viewModels { factory }
    private val repo = VeterinariaServiceLocator.repositorioCompartido

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        registroViewModel.preseleccionarServicio(consultaViewModel.catalogo.value?.firstOrNull())
        registroViewModel.preseleccionarVeterinario(repo.obtenerVeterinarios().firstOrNull())

        setContent {
            VeterinariaAppTheme {
                val formulario by registroViewModel.formulario.observeAsState(FormularioPedidoUi())
                val registrando by registroViewModel.registrando.observeAsState(false)
                val error by registroViewModel.errorFormulario.observeAsState(null)
                val catalogo by consultaViewModel.catalogo.observeAsState(emptyList())

                PantallaFormularioPedido(
                    formulario = formulario,
                    catalogo = catalogo,
                    veterinarios = repo.obtenerVeterinarios(),
                    registrando = registrando,
                    errorGeneral = error,
                    onNombreDuenoChange = registroViewModel::onNombreDuenoChange,
                    onTelefonoChange = registroViewModel::onTelefonoChange,
                    onDireccionChange = registroViewModel::onDireccionChange,
                    onNombreMascotaChange = registroViewModel::onNombreMascotaChange,
                    onEspecieChange = registroViewModel::onEspecieChange,
                    onAntecedentesChange = registroViewModel::onAntecedentesChange,
                    onMotivoChange = registroViewModel::onMotivoChange,
                    onServicioChange = registroViewModel::onServicioChange,
                    onDiagnosticoChange = registroViewModel::onDiagnosticoChange,
                    onIndicacionesChange = registroViewModel::onIndicacionesChange,
                    onVeterinarioChange = registroViewModel::onVeterinarioChange,
                    onHorarioCitaChange = registroViewModel::onHorarioCitaChange,
                    onConfirmar = {
                        registroViewModel.registrarPedido { pedido ->
                            contentResolver.notifyChange(VeterinariaContentProvider.CONTENT_URI, null)
                            Toast.makeText(this, "Atención médica #${pedido.id} agendada", Toast.LENGTH_SHORT).show()
                            abrirPedidos()
                            finish()
                        }
                    },
                    onVolver = { finish() }
                )
            }
        }
    }
}
