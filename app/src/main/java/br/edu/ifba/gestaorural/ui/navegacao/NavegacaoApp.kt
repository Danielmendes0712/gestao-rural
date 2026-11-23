package br.edu.ifba.gestaorural.ui.navegacao

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.ui.configuracoes.TelaConfiguracoes
import br.edu.ifba.gestaorural.ui.culturas.TelaCulturas
import br.edu.ifba.gestaorural.ui.equipamentos.TelaEquipamentos
import br.edu.ifba.gestaorural.ui.inicio.TelaInicio
import br.edu.ifba.gestaorural.ui.relatorios.TelaRelatorios

/**
 * Estrutura principal: barra superior (com acesso a Configurações),
 * barra de navegação inferior e o grafo de navegação.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavegacaoApp(navController: NavHostController = rememberNavController()) {
    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route
    val itemAtual = ItemBarraInferior.entries.firstOrNull { it.rota == rotaAtual }
    val emConfiguracoes = rotaAtual == Rotas.CONFIGURACOES

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    val titulo = itemAtual?.titulo
                        ?: if (emConfiguracoes) R.string.menu_configuracoes else R.string.app_name
                    Text(stringResource(titulo))
                },
                navigationIcon = {
                    if (emConfiguracoes) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_voltar),
                                contentDescription = stringResource(R.string.acao_voltar),
                            )
                        }
                    }
                },
                actions = {
                    if (!emConfiguracoes) {
                        IconButton(onClick = { navController.navigate(Rotas.CONFIGURACOES) }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_configuracoes),
                                contentDescription = stringResource(R.string.menu_configuracoes),
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (!emConfiguracoes) {
                NavigationBar {
                    ItemBarraInferior.entries.forEach { item ->
                        NavigationBarItem(
                            selected = item == itemAtual,
                            onClick = { navegarParaAba(navController, item.rota) },
                            icon = { Icon(painterResource(item.icone), contentDescription = null) },
                            label = { Text(stringResource(item.titulo)) },
                        )
                    }
                }
            }
        },
    ) { espacamento ->
        NavHost(
            navController = navController,
            startDestination = Rotas.INICIO,
            modifier = Modifier.padding(espacamento),
        ) {
            composable(Rotas.INICIO) { TelaInicio() }
            composable(Rotas.CULTURAS) { TelaCulturas() }
            composable(Rotas.EQUIPAMENTOS) { TelaEquipamentos() }
            composable(Rotas.RELATORIOS) { TelaRelatorios() }
            composable(Rotas.CONFIGURACOES) { TelaConfiguracoes() }
        }
    }
}

/** Troca de aba sem empilhar telas repetidas, preservando o estado de cada aba. */
private fun navegarParaAba(navController: NavHostController, rota: String) {
    navController.navigate(rota) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
