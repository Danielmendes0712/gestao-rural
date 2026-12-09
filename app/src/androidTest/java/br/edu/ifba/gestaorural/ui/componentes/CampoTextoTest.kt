package br.edu.ifba.gestaorural.ui.componentes

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * A unidade ao lado do número não pode depender do foco do campo: no aparelho, o sufixo animado
 * do Material 3 sumia às vezes depois que o foco passava para o campo seguinte.
 */
@RunWith(AndroidJUnit4::class)
class CampoTextoTest {

    @get:Rule
    val regra = createComposeRule()

    private fun mostrarDoisCampos(quantidadeInicial: String = "") {
        regra.setContent {
            var quantidade by remember { mutableStateOf(quantidadeInicial) }
            var valor by remember { mutableStateOf("") }
            Column {
                CampoTexto(valor = quantidade, aoMudar = { quantidade = it }, rotulo = "Quantidade", sufixo = "maços")
                CampoTexto(valor = valor, aoMudar = { valor = it }, rotulo = "Valor", prefixo = "R$")
            }
        }
    }

    @Test
    fun unidadeApareceComOCampoVazioESemFoco() {
        mostrarDoisCampos()
        regra.onNodeWithText("maços").assertIsDisplayed()
    }

    @Test
    fun unidadeContinuaVisivelDepoisQueOFocoPassaParaOProximoCampo() {
        mostrarDoisCampos()
        regra.onNodeWithText("Quantidade").performClick()
        regra.onNodeWithText("Quantidade").performTextInput("200")
        regra.onNodeWithText("Valor").performClick()
        regra.onNodeWithText("Valor").performTextInput("400,00")
        regra.waitForIdle()
        regra.onNodeWithText("maços").assertIsDisplayed()
    }
}
