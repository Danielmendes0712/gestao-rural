package br.edu.ifba.gestaorural.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Espaçamentos padronizados (escala de 8dp). */
object Espaco {
    val pequeno = 8.dp
    val medio = 16.dp
    val grande = 24.dp
}

/** Espaçamento padrão entre os blocos de um formulário. */
val EspacoFormulario = Arrangement.spacedBy(Espaco.medio)

@Composable
fun TituloSecao(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.padding(top = Espaco.pequeno, bottom = 4.dp),
    )
}

/** Linha "rótulo / valor" usada em cartões de informação. */
@Composable
fun LinhaInformacao(rotulo: String, valor: String, modifier: Modifier = Modifier, corValor: Color = Color.Unspecified) {
    Column(modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(rotulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.bodyLarge, color = corValor)
    }
}

/** Ícone dentro de um círculo suave, usado à esquerda dos itens de lista. */
@Composable
fun IconeCircular(
    @DrawableRes icone: Int,
    modifier: Modifier = Modifier,
    fundo: Color = MaterialTheme.colorScheme.primaryContainer,
    cor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    tamanho: Dp = 40.dp,
) {
    Box(
        modifier
            .size(tamanho)
            .background(fundo, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icone), contentDescription = null, tint = cor, modifier = Modifier.size(tamanho / 2))
    }
}

/** Mensagem de lista vazia, com ícone e ação opcional. */
@Composable
fun EstadoVazio(
    texto: String,
    modifier: Modifier = Modifier,
    @DrawableRes icone: Int? = null,
    acao: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth().padding(vertical = Espaco.grande, horizontal = Espaco.medio),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        icone?.let {
            IconeCircular(
                it,
                tamanho = 56.dp,
                fundo = MaterialTheme.colorScheme.surfaceContainerHigh,
                cor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        acao?.invoke()
    }
}

@Composable
fun TelaCarregando(modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

/**
 * Formulário com conteúdo rolável e o botão principal fixo no rodapé, sempre visível.
 * Sobe junto com o teclado.
 */
@Composable
fun LayoutFormulario(
    textoBotao: String,
    aoConfirmar: () -> Unit,
    modifier: Modifier = Modifier,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxSize().imePadding()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Espaco.medio, vertical = Espaco.medio),
            verticalArrangement = EspacoFormulario,
            content = conteudo,
        )
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                BotaoPrincipal(
                    texto = textoBotao,
                    aoClicar = aoConfirmar,
                    modifier = Modifier.padding(Espaco.medio),
                )
            }
        }
    }
}
