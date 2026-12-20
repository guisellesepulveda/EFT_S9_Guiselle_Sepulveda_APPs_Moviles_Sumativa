package com.example.veterinariaapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.veterinariaapp.data.model.ResumenVeterinaria
import com.example.veterinariaapp.ui.screens.AnchoMaximoContenido
import com.example.veterinariaapp.ui.screens.PantallaPrincipal
import com.example.veterinariaapp.ui.theme.VeterinariaAppTheme
import org.junit.Assert.assertTrue
import kotlin.math.abs
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de diseño adaptable: la pantalla principal se dibuja con anchos de teléfono y de tablet
 * (DeviceConfigurationOverride.ForcedSize) y se revisa que cambie de una a dos columnas.
 * Corren igual en un emulador de teléfono o de tablet, porque el tamaño se fuerza en la prueba.
 */
@RunWith(AndroidJUnit4::class)
class DisenoAdaptableUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun mostrarPrincipal(ancho: Dp, alto: Dp) {
        composeRule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(ancho, alto))) {
                VeterinariaAppTheme(dynamicColor = false) {
                    Box(Modifier.fillMaxSize().testTag("area_forzada")) {
                        PantallaPrincipal(
                            logoResId = R.drawable.logo_veterinaria,
                            resumen = ResumenVeterinaria(totalClientes = 3, totalPedidos = 3, ultimoCliente = "Diego Munoz"),
                            cargando = false,
                            wifiConectado = true,
                            mensajeRed = "Conectado a Wi-Fi",
                            onNuevoPedido = {},
                            onVerPedidos = {},
                            onVerClientes = {},
                            onVerSeguimiento = {}
                        )
                    }
                }
            }
        }
    }

    @Test
    fun telefono_360dp_usaLayoutCompacto() {
        mostrarPrincipal(360.dp, 640.dp)

        composeRule.onNodeWithTag("layout_compacto").assertIsDisplayed()
        composeRule.onNodeWithTag("layout_expandido").assertDoesNotExist()

        // Una sola columna: los atajos quedan debajo de la cabecera con el logo.
        val logo = composeRule.onNodeWithTag("logo").getUnclippedBoundsInRoot()
        val boton = composeRule.onNodeWithTag("boton_registrar").getUnclippedBoundsInRoot()
        assertTrue("El botón debería estar bajo el logo", boton.top >= logo.bottom)
    }

    @Test
    fun tablet_840dp_usaDosColumnas() {
        mostrarPrincipal(840.dp, 1280.dp)

        composeRule.onNodeWithTag("layout_expandido").assertIsDisplayed()
        composeRule.onNodeWithTag("layout_compacto").assertDoesNotExist()

        // Dos columnas: cabecera a la izquierda y atajos a la derecha, a la misma altura.
        val logo = composeRule.onNodeWithTag("logo").getUnclippedBoundsInRoot()
        val boton = composeRule.onNodeWithTag("boton_registrar").getUnclippedBoundsInRoot()
        assertTrue("El botón debería estar a la derecha del logo", boton.left >= logo.right)
        assertTrue("El botón debería estar a la altura de la cabecera", boton.top < logo.bottom)
    }

    @Test
    fun tablet_1280dp_limitaAnchoContenido() {
        val anchoPantalla = 1280.dp
        mostrarPrincipal(anchoPantalla, 800.dp)

        // Se compara en proporción con el área forzada: si el emulador es más chico que 1280dp,
        // ForcedSize reduce la densidad y las medidas absolutas cambian, pero las proporciones no.
        val area = composeRule.onNodeWithTag("area_forzada").getUnclippedBoundsInRoot()
        val contenido = composeRule.onNodeWithTag("layout_expandido").getUnclippedBoundsInRoot()
        val proporcionMaxima = AnchoMaximoContenido / anchoPantalla // 840 / 1280
        val proporcion = contenido.width / area.width

        assertTrue(
            "El contenido debería ocupar como máximo $proporcionMaxima del ancho (ocupa $proporcion)",
            proporcion <= proporcionMaxima + 0.01f
        )
        assertTrue("En 1280dp debería quedar espacio libre a los lados", proporcion < 0.95f)

        // Centrado: mismo espacio libre a cada lado.
        val izquierda = (contenido.left - area.left) / area.width
        val derecha = (area.right - contenido.right) / area.width
        assertTrue("El contenido debería quedar centrado ($izquierda / $derecha)", abs(izquierda - derecha) < 0.01f)
    }
}
