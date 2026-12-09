package br.edu.ifba.gestaorural.ui.navegacao

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.edu.ifba.gestaorural.GestaoRuralApp
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import br.edu.ifba.gestaorural.ui.componentes.ConfiguracaoBarra
import br.edu.ifba.gestaorural.ui.componentes.LocalBarrasSuperiores
import br.edu.ifba.gestaorural.ui.componentes.LocalMostrarMensagem
import br.edu.ifba.gestaorural.ui.componentes.LocalMostrarMensagemComAcao
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.configuracoes.TelaConfiguracoes
import br.edu.ifba.gestaorural.ui.configuracoes.TelaPrimeiroAcesso
import br.edu.ifba.gestaorural.ui.configuracoes.TelaPropriedadeFormulario
import br.edu.ifba.gestaorural.ui.culturas.TelaCulturaDetalhe
import br.edu.ifba.gestaorural.ui.culturas.TelaCulturaFormulario
import br.edu.ifba.gestaorural.ui.culturas.TelaCulturas
import br.edu.ifba.gestaorural.ui.equipamentos.TelaEquipamentoDetalhe
import br.edu.ifba.gestaorural.ui.equipamentos.TelaEquipamentoFormulario
import br.edu.ifba.gestaorural.ui.equipamentos.TelaEquipamentos
import br.edu.ifba.gestaorural.ui.inicio.TelaInicio
import br.edu.ifba.gestaorural.ui.lancamento.TelaLancamento
import br.edu.ifba.gestaorural.ui.relatorios.TelaRelatorios
import kotlinx.coroutines.launch

/**
 * Ponto de entrada da interface. Decide uma única vez a tela inicial:
 * primeiro acesso (sem propriedade cadastrada) ou Início.
 */
@Composable
fun NavegacaoApp() {
    val container = (LocalContext.current.applicationContext as GestaoRuralApp).container
    var destinoInicial by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        if (destinoInicial == null) {
            val existe = container.propriedadeRepository.buscarPrincipal() != null
            destinoInicial = if (existe) Rotas.INICIO else Rotas.PRIMEIRO_ACESSO
        }
    }
    val inicial = destinoInicial
    if (inicial == null) TelaCarregando() else EstruturaApp(inicial)
}

/** Barra superior, barra inferior, mensagens curtas e o grafo de navegação. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EstruturaApp(
    destinoInicial: String,
    navController: NavHostController = rememberNavController(),
) {
    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route
    val itemAtual = ItemBarraInferior.entries.firstOrNull { it.rota == rotaAtual }
    val ehAba = itemAtual != null
    val mostrarVoltar = !ehAba && rotaAtual != null && rotaAtual != Rotas.PRIMEIRO_ACESSO

    val snackbar = remember { SnackbarHostState() }
    val escopo = rememberCoroutineScope()
    val mostrarMensagem: (String) -> Unit = remember {
        { texto -> escopo.launch { snackbar.showSnackbar(texto) } }
    }
    val mostrarMensagemComAcao: (String, String, suspend () -> Unit) -> Unit = remember {
        { texto, acao, aoAgir ->
            escopo.launch {
                // Duração longa: o padrão com botão seria indefinido e a mensagem nunca sairia sozinha.
                val resultado = snackbar.showSnackbar(texto, acao, duration = SnackbarDuration.Long)
                if (resultado == SnackbarResult.ActionPerformed) aoAgir()
            }
        }
    }

    // Título e ação que cada tela pede para a barra superior (ex.: nome da cultura, Excluir).
    val barras = remember { mutableStateMapOf<String, ConfiguracaoBarra>() }
    val configuracao = entradaAtual?.id?.let { barras[it] }
    val cores = MaterialTheme.colorScheme

    CompositionLocalProvider(
        LocalMostrarMensagem provides mostrarMensagem,
        LocalMostrarMensagemComAcao provides mostrarMensagemComAcao,
        LocalBarrasSuperiores provides barras,
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            configuracao?.titulo ?: stringResource(tituloDaTela(entradaAtual, itemAtual)),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        if (mostrarVoltar) {
                            // Passa pelo mesmo caminho do voltar do sistema, para que uma tela com dados
                            // não salvos possa perguntar antes de sair (BackHandler).
                            val despachante = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
                            IconButton(onClick = { despachante?.onBackPressed() ?: navController.navigateUp() }) {
                                Icon(painterResource(R.drawable.ic_voltar), stringResource(R.string.acao_voltar))
                            }
                        }
                    },
                    actions = {
                        configuracao?.acao?.let { acao ->
                            IconButton(onClick = acao.aoClicar) {
                                Icon(painterResource(acao.icone), acao.descricao)
                            }
                        }
                        if (ehAba) {
                            IconButton(onClick = { navController.navigate(Rotas.CONFIGURACOES) }) {
                                Icon(
                                    painterResource(R.drawable.ic_configuracoes),
                                    stringResource(R.string.menu_configuracoes),
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = cores.surface),
                )
            },
            bottomBar = {
                if (ehAba) {
                    NavigationBar(containerColor = cores.surfaceContainerLow, tonalElevation = 0.dp) {
                        ItemBarraInferior.entries.forEach { item ->
                            NavigationBarItem(
                                selected = item == itemAtual,
                                onClick = { navegarParaAba(navController, item.rota) },
                                icon = { Icon(painterResource(item.icone), contentDescription = null) },
                                label = {
                                    // Uma linha só: "Equipamentos" quebrava com a fonte maior.
                                    Text(
                                        stringResource(item.titulo),
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = cores.primaryContainer,
                                    selectedIconColor = cores.onPrimaryContainer,
                                    selectedTextColor = cores.onSurface,
                                    unselectedIconColor = cores.onSurfaceVariant,
                                    unselectedTextColor = cores.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            },
        ) { espacamento ->
            NavHost(
                navController = navController,
                startDestination = destinoInicial,
                modifier = Modifier
                    .padding(espacamento)
                    .consumeWindowInsets(espacamento),
            ) {
                composable(Rotas.PRIMEIRO_ACESSO) {
                    TelaPrimeiroAcesso(aoConcluir = {
                        navController.navigate(Rotas.INICIO) {
                            popUpTo(Rotas.PRIMEIRO_ACESSO) { inclusive = true }
                        }
                    })
                }
                composable(Rotas.INICIO) {
                    TelaInicio(
                        aoRegistrar = { navController.navigate(Rotas.lancamento(it)) },
                        aoAbrirLancamento = { tipo, id -> navController.navigate(Rotas.lancamento(tipo, id)) },
                        aoAbrirEquipamento = { navController.navigate(Rotas.equipamentoDetalhe(it)) },
                        aoCadastrarCultura = { navController.navigate(Rotas.culturaFormulario()) },
                    )
                }
                composable(
                    Rotas.LANCAMENTO,
                    arguments = listOf(
                        navArgument(Rotas.ARG_TIPO) { type = NavType.StringType },
                        navArgument(Rotas.ARG_ID) {
                            type = NavType.LongType
                            defaultValue = 0L
                        },
                    ),
                ) {
                    TelaLancamento(
                        aoConcluir = { navController.navigateUp() },
                        aoCadastrarCultura = { navController.navigate(Rotas.culturaFormulario()) },
                    )
                }
                composable(Rotas.CULTURAS) {
                    TelaCulturas(
                        aoAbrirCultura = { navController.navigate(Rotas.culturaDetalhe(it)) },
                        aoNovaCultura = { navController.navigate(Rotas.culturaFormulario()) },
                    )
                }
                composable(
                    Rotas.CULTURA_DETALHE,
                    arguments = listOf(navArgument(Rotas.ARG_ID) { type = NavType.LongType }),
                ) {
                    TelaCulturaDetalhe(
                        aoEditar = { navController.navigate(Rotas.culturaFormulario(it)) },
                        aoAbrirLancamento = { tipo, id -> navController.navigate(Rotas.lancamento(tipo, id)) },
                        aoVoltar = { navController.navigateUp() },
                    )
                }
                composable(
                    Rotas.CULTURA_FORMULARIO,
                    arguments = listOf(navArgument(Rotas.ARG_ID) {
                        type = NavType.LongType
                        defaultValue = 0L
                    }),
                ) {
                    TelaCulturaFormulario(aoConcluir = { navController.navigateUp() })
                }
                composable(Rotas.EQUIPAMENTOS) {
                    TelaEquipamentos(
                        aoAbrirEquipamento = { navController.navigate(Rotas.equipamentoDetalhe(it)) },
                        aoNovoEquipamento = { navController.navigate(Rotas.equipamentoFormulario()) },
                    )
                }
                composable(
                    Rotas.EQUIPAMENTO_DETALHE,
                    arguments = listOf(navArgument(Rotas.ARG_ID) { type = NavType.LongType }),
                ) {
                    TelaEquipamentoDetalhe(
                        aoEditar = { navController.navigate(Rotas.equipamentoFormulario(it)) },
                        aoAbrirLancamento = { tipo, id -> navController.navigate(Rotas.lancamento(tipo, id)) },
                        aoVoltar = { navController.navigateUp() },
                    )
                }
                composable(
                    Rotas.EQUIPAMENTO_FORMULARIO,
                    arguments = listOf(navArgument(Rotas.ARG_ID) {
                        type = NavType.LongType
                        defaultValue = 0L
                    }),
                ) {
                    TelaEquipamentoFormulario(aoConcluir = { navController.navigateUp() })
                }
                composable(Rotas.RELATORIOS) { TelaRelatorios() }
                composable(Rotas.CONFIGURACOES) {
                    TelaConfiguracoes(aoEditarPropriedade = { navController.navigate(Rotas.PROPRIEDADE_FORMULARIO) })
                }
                composable(Rotas.PROPRIEDADE_FORMULARIO) {
                    TelaPropriedadeFormulario(aoConcluir = { navController.navigateUp() })
                }
            }
        }
    }
}

/** Título da barra superior para a tela atual. */
private fun tituloDaTela(entrada: NavBackStackEntry?, aba: ItemBarraInferior?): Int {
    aba?.let { return it.titulo }
    return when (entrada?.destination?.route) {
        Rotas.PRIMEIRO_ACESSO -> R.string.app_name
        Rotas.CONFIGURACOES -> R.string.menu_configuracoes
        Rotas.PROPRIEDADE_FORMULARIO -> R.string.titulo_propriedade
        Rotas.CULTURA_DETALHE -> R.string.titulo_cultura
        Rotas.LANCAMENTO -> tituloLancamento(entrada)
        Rotas.EQUIPAMENTO_DETALHE -> R.string.titulo_equipamento
        Rotas.EQUIPAMENTO_FORMULARIO ->
            if ((entrada.arguments?.getLong(Rotas.ARG_ID) ?: 0L) == 0L) R.string.equipamento_novo else R.string.titulo_editar_equipamento
        Rotas.CULTURA_FORMULARIO ->
            if ((entrada.arguments?.getLong(Rotas.ARG_ID) ?: 0L) == 0L) R.string.cultura_nova else R.string.titulo_editar_cultura
        else -> R.string.app_name
    }
}

/**
 * Troca de aba sem empilhar telas repetidas, preservando o estado de cada aba.
 * Volta até o Início (e não até o destino inicial do grafo), porque depois do
 * primeiro acesso essa tela é removida da pilha.
 */
private fun navegarParaAba(navController: NavHostController, rota: String) {
    navController.navigate(rota) {
        popUpTo(Rotas.INICIO) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** "Registrar colheita", "Editar venda" etc., conforme o tipo e se há id. */
private fun tituloLancamento(entrada: NavBackStackEntry): Int {
    val tipo = entrada.arguments?.getString(Rotas.ARG_TIPO)?.let(TipoLancamento::valueOf) ?: TipoLancamento.COLHEITA
    val edicao = (entrada.arguments?.getLong(Rotas.ARG_ID) ?: 0L) != 0L
    return when (tipo) {
        TipoLancamento.COLHEITA -> if (edicao) R.string.editar_colheita else R.string.registrar_colheita
        TipoLancamento.VENDA -> if (edicao) R.string.editar_venda else R.string.registrar_venda
        TipoLancamento.GASTO -> if (edicao) R.string.editar_gasto else R.string.registrar_gasto
    }
}
