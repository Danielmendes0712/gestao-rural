package br.edu.ifba.gestaorural.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavBackStackEntry

/** Botão de ação exibido à direita da barra superior (ex.: Editar, Excluir). */
data class AcaoBarra(
    @DrawableRes val icone: Int,
    val descricao: String,
    val aoClicar: () -> Unit,
)

/** O que cada tela pede para a barra superior: título próprio e uma ação. */
data class ConfiguracaoBarra(
    val titulo: String? = null,
    val acao: AcaoBarra? = null,
)

/** Configurações da barra superior por tela (chave = id da entrada da navegação). */
val LocalBarrasSuperiores = staticCompositionLocalOf<SnapshotStateMap<String, ConfiguracaoBarra>?> { null }

/**
 * Permite que uma tela mostre um título próprio (ex.: o nome da cultura) e uma ação
 * na barra superior. A configuração some quando a tela sai da composição.
 */
@Composable
fun ConfigurarBarraSuperior(titulo: String? = null, acao: AcaoBarra? = null) {
    val mapa = LocalBarrasSuperiores.current ?: return
    val chave = (LocalViewModelStoreOwner.current as? NavBackStackEntry)?.id ?: return
    val aoClicarAtual by rememberUpdatedState(acao?.aoClicar)
    val configuracao = remember(titulo, acao?.icone, acao?.descricao) {
        ConfiguracaoBarra(
            titulo = titulo,
            acao = acao?.let { AcaoBarra(it.icone, it.descricao) { aoClicarAtual?.invoke() } },
        )
    }
    DisposableEffect(chave, configuracao) {
        mapa[chave] = configuracao
        onDispose { mapa.remove(chave) }
    }
}
