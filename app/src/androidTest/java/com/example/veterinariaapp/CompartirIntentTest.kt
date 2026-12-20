package com.example.veterinariaapp

import android.Manifest
import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.os.Build
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.Intents.intending
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasData
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.espresso.intent.matcher.IntentMatchers.hasType
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.anyOf
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.`is`
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Intents implícitos para compartir una atención. Espresso-Intents captura el intent
 * y responde con un resultado falso, así no se abre el selector real del sistema.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class CompartirIntentTest {

    @get:Rule(order = 0)
    val permisos: GrantPermissionRule =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            GrantPermissionRule.grant()
        }

    @get:Rule(order = 1)
    val composeRule = createEmptyComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun iniciarIntents() {
        Intents.init()
        // Solo se interceptan el selector para compartir y el intent de correo; los demás
        // (abrir SeguimientoAtencionActivity, cerrar el ActivityScenario) siguen normales.
        intending(anyOf(hasAction(Intent.ACTION_CHOOSER), hasAction(Intent.ACTION_SENDTO)))
            .respondWith(Instrumentation.ActivityResult(Activity.RESULT_OK, null))
    }

    @After
    fun liberarIntents() {
        Intents.release()
    }

    private fun abrirSeguimientoYPulsar(textoBoton: String, verificar: () -> Unit) {
        val intent = Intent(context, SeguimientoAtencionActivity::class.java)
            .putExtra(SeguimientoAtencionActivity.EXTRA_PEDIDO_ID, 102)
        ActivityScenario.launch<SeguimientoAtencionActivity>(intent).use {
            composeRule.waitUntilAtLeastOneExists(hasText("Matias Soto"), 5_000)
            // Los botones están al final de una LazyColumn: se desplaza hasta ellos.
            composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(textoBoton))
            composeRule.onNodeWithText(textoBoton).performClick()
            composeRule.waitForIdle()
            verificar()
        }
    }

    @Test
    fun compartir_lanzaChooserConActionSend() = abrirSeguimientoYPulsar("Compartir") {
        intended(
            allOf(
                hasAction(Intent.ACTION_CHOOSER),
                hasExtra(
                    `is`(Intent.EXTRA_INTENT),
                    allOf(
                        hasAction(Intent.ACTION_SEND),
                        hasType("text/plain"),
                        hasExtra(`is`(Intent.EXTRA_SUBJECT), containsString("#102")),
                        hasExtra(`is`(Intent.EXTRA_TEXT), containsString("Atención #102")),
                        hasExtra(`is`(Intent.EXTRA_TEXT), containsString("Matias Soto"))
                    )
                )
            )
        )
    }

    @Test
    fun correo_lanzaSendToMailto() = abrirSeguimientoYPulsar("Enviar por correo") {
        intended(
            allOf(
                hasAction(Intent.ACTION_SENDTO),
                hasData("mailto:"),
                hasExtra(`is`(Intent.EXTRA_SUBJECT), containsString("#102")),
                hasExtra(`is`(Intent.EXTRA_TEXT), containsString("Matias Soto"))
            )
        )
    }
}
