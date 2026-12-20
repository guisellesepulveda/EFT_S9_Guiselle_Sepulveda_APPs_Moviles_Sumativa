package com.example.veterinariaapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset

/**
 * Animaciones simples y livianas (fade in / fade out) usadas en toda la app.
 * Son cortas y animan solo la opacidad y el alto, así que no afectan el rendimiento.
 */
object Animaciones {
    const val DURACION_MS = 300

    fun <T> fundido(): FiniteAnimationSpec<T> = tween(DURACION_MS)

    /** Para animateItem() en listas: entrada y salida con fade; el reacomodo sin rebote. */
    val desplazamientoItems: FiniteAnimationSpec<IntOffset> = tween(DURACION_MS)
}

/** Ítem de LazyColumn que entra y sale con fade y se reacomoda suavemente al filtrar u ordenar. */
fun LazyItemScope.animacionItem(): Modifier = Modifier.animateItem(
    fadeInSpec = Animaciones.fundido(),
    placementSpec = Animaciones.desplazamientoItems,
    fadeOutSpec = Animaciones.fundido()
)

/** Muestra u oculta un elemento con fade in / fade out y un cambio de alto suave. */
@Composable
fun AparicionGradual(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(Animaciones.fundido()) + expandVertically(Animaciones.fundido()),
        exit = fadeOut(Animaciones.fundido()) + shrinkVertically(Animaciones.fundido())
    ) {
        content()
    }
}

/**
 * Mensaje que aparece con fade in cuando [texto] tiene valor y desaparece con fade out
 * cuando vuelve a null. Recuerda el último texto para poder animar la salida.
 */
@Composable
fun MensajeAnimado(
    texto: String?,
    modifier: Modifier = Modifier,
    content: @Composable (String) -> Unit
) {
    var ultimo by remember { mutableStateOf(texto) }
    if (texto != null) ultimo = texto
    AparicionGradual(visible = texto != null, modifier = modifier) {
        ultimo?.let { content(it) }
    }
}
