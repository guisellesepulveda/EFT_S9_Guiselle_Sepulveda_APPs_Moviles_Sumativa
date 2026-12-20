package com.example.veterinariaapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.ui.viewmodel.AuthUiState

@Composable
fun PantallaLogin(
    logoResId: Int,
    uiState: AuthUiState,
    onUsuarioChange: (String) -> Unit,
    onClaveChange: (String) -> Unit,
    onIniciarSesion: () -> Unit,
    onAbrirRecuperacion: () -> Unit,
    onCerrarRecuperacion: () -> Unit,
    onEmailRecuperacionChange: (String) -> Unit,
    onSolicitarRecuperacion: () -> Unit
) {
    var mostrarClave by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Acceso Personal Autorizado",
                subtitulo = "Clínica Veterinaria",
                onVolver = null,
                mostrarProgreso = uiState.cargando
            )
        }
    ) { innerPadding ->
        ContenidoCentrado(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = logoResId),
                    contentDescription = "Logotipo Clínica Veterinaria",
                    modifier = Modifier
                        .size(112.dp)
                        .testTag("logo_login")
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Iniciar Sesión",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Acceso seguro exclusivo para el personal autorizado",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.usuarioOEmail,
                            onValueChange = onUsuarioChange,
                            label = { Text("Usuario o Correo") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                capitalization = KeyboardCapitalization.None,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("campo_usuario")
                        )

                        OutlinedTextField(
                            value = uiState.clave,
                            onValueChange = onClaveChange,
                            label = { Text("Contraseña") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { mostrarClave = !mostrarClave }) {
                                    Icon(
                                        imageVector = if (mostrarClave) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (mostrarClave) "Ocultar clave" else "Mostrar clave"
                                    )
                                }
                            },
                            visualTransformation = if (mostrarClave) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("campo_clave")
                        )

                        MensajeAnimado(uiState.error) { AlertaErrorGlobal(it) }

                        Button(
                            onClick = onIniciarSesion,
                            enabled = !uiState.cargando,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("boton_iniciar_sesion")
                        ) {
                            if (uiState.cargando) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Ingresar al sistema")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = onAbrirRecuperacion,
                                modifier = Modifier.testTag("boton_olvido_clave")
                            ) {
                                Text("¿Olvidaste tu contraseña?")
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.mostrarDialogoRecuperacion) {
        DialogoRecuperarPassword(
            email = uiState.emailRecuperacion,
            mensaje = uiState.mensajeRecuperacion,
            cargando = uiState.cargandoRecuperacion,
            onEmailChange = onEmailRecuperacionChange,
            onSolicitar = onSolicitarRecuperacion,
            onCerrar = onCerrarRecuperacion
        )
    }
}

@Composable
private fun DialogoRecuperarPassword(
    email: String,
    mensaje: String?,
    cargando: Boolean,
    onEmailChange: (String) -> Unit,
    onSolicitar: () -> Unit,
    onCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text(
                text = "Recuperar Contraseña",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Ingresa tu nombre de usuario o correo electrónico registrado para recuperar el acceso:")
                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = { Text("Usuario o Correo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                MensajeAnimado(mensaje) {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (it.startsWith("Se han enviado")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSolicitar,
                enabled = !cargando && email.isNotBlank()
            ) {
                Text(if (cargando) "Enviando..." else "Enviar instrucciones")
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Cerrar")
            }
        }
    )
}
