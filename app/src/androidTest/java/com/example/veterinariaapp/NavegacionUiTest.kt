package com.example.veterinariaapp

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de UI (Compose) y de navegación entre Activities con intents explícitos. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class NavegacionUiTest {

    // Evita el diálogo de permiso de notificaciones sobre la Activity.
    @get:Rule(order = 0)
    val permisos: GrantPermissionRule =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            GrantPermissionRule.grant()
        }

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun principal_muestraLogoResumenYBotones() {
        composeRule.onNodeWithTag("logo").assertIsDisplayed()
        composeRule.onNodeWithText("Clínica Veterinaria Integral").assertIsDisplayed()
        listOf("boton_registrar", "boton_pedidos", "boton_clientes", "boton_seguimiento").forEach {
            composeRule.onNodeWithTag(it).assertExists()
        }
    }

    @Test
    fun principal_abrePedidosConIntentExplicito() {
        composeRule.onNodeWithTag("boton_pedidos").performClick()
        verificarListaConCamila()
    }

    @Test
    fun menuHamburguesa_abrePedidos() {
        composeRule.onNodeWithContentDescription("Abrir menú").performClick()
        composeRule.onNodeWithTag("menu_pedidos").assertIsDisplayed().performClick()
        verificarListaConCamila()
    }

    /**
     * La lista se ordena de la atención más reciente a la más antigua, así que la #101 (Camila Rojas)
     * queda al final y la LazyColumn no la compone hasta desplazarse.
     */
    private fun verificarListaConCamila() {
        composeRule.waitUntilAtLeastOneExists(hasTestTag("lista_pedidos"), 5_000)
        composeRule.waitUntilAtLeastOneExists(hasTestTag("pedido_103"), 5_000) // datos cargados
        composeRule.onNodeWithTag("lista_pedidos").performScrollToNode(hasText("Camila Rojas"))
        composeRule.onNodeWithText("Camila Rojas").assertIsDisplayed()
    }

    @Test
    fun formulario_validaEnTiempoReal() {
        composeRule.onNodeWithTag("boton_registrar").performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag("campo_telefono"), 5_000)

        composeRule.onNodeWithTag("campo_telefono").performTextInput("12")
        // El OutlinedTextField queda marcado en error (isError) y muestra el mensaje de ayuda.
        composeRule.onNodeWithTag("campo_telefono")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Error))
        composeRule.onNodeWithTag("campo_telefono_error", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("boton_confirmar").assertIsNotEnabled()
    }
}

/** El enlace externo de confirmación abre el seguimiento del pedido correcto. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class DeepLinkUiTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Test
    fun enlaceConfirmacion_muestraElPedido() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("veterinariaapp://confirmacion?id=102"))
            .setPackage(context.packageName)
        ActivityScenario.launch<SeguimientoAtencionActivity>(intent).use {
            composeRule.waitUntilAtLeastOneExists(hasText("Matias Soto"), 5_000)
            composeRule.onNodeWithText("Atención #102").assertIsDisplayed()
        }
    }
}
