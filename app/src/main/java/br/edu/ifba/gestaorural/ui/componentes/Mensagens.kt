package br.edu.ifba.gestaorural.ui.componentes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalResources
import kotlinx.coroutines.flow.Flow

/** Mostra uma mensagem curta (snackbar) na parte de baixo da tela. Fornecida pela NavegacaoApp. */
val LocalMostrarMensagem = staticCompositionLocalOf<(String) -> Unit> { {} }

/**
 * Mensagem com um botão (ex.: "Desfazer"). [aoAgir] só roda se o produtor tocar no botão.
 * Roda no escopo da navegação, que continua vivo depois que a tela que pediu a mensagem fecha.
 */
val LocalMostrarMensagemComAcao =
    staticCompositionLocalOf<(texto: String, acao: String, aoAgir: suspend () -> Unit) -> Unit> { { _, _, _ -> } }

/** Exibe as mensagens (ids de string) emitidas por um ViewModel. */
@Composable
fun ColetarMensagens(mensagens: Flow<Int>) {
    val mostrar = LocalMostrarMensagem.current
    val recursos = LocalResources.current
    LaunchedEffect(mensagens) {
        mensagens.collect { mostrar(recursos.getString(it)) }
    }
}
