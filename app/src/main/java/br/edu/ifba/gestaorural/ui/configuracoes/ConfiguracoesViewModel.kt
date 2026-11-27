package br.edu.ifba.gestaorural.ui.configuracoes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.local.entity.Area
import br.edu.ifba.gestaorural.data.local.entity.Propriedade
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.data.repository.AreaRepository
import br.edu.ifba.gestaorural.data.repository.PreferenciasRepository
import br.edu.ifba.gestaorural.data.repository.PropriedadeRepository
import br.edu.ifba.gestaorural.data.repository.ResultadoOperacao
import br.edu.ifba.gestaorural.data.repository.UnidadeMedidaRepository
import br.edu.ifba.gestaorural.domain.model.ModoTema
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.ui.componentes.EdicaoUnidade
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EstadoConfiguracoes(
    val carregando: Boolean = true,
    val propriedade: Propriedade? = null,
    val areas: List<Area> = emptyList(),
    val unidadesGerais: List<UnidadeMedida> = emptyList(),
)

/** Área em edição: [area] nulo = nova área. */
data class EdicaoArea(val area: Area?)

@OptIn(ExperimentalCoroutinesApi::class)
class ConfiguracoesViewModel(
    propriedadeRepository: PropriedadeRepository,
    private val areaRepository: AreaRepository,
    private val unidadeRepository: UnidadeMedidaRepository,
    private val preferenciasRepository: PreferenciasRepository,
) : ViewModel() {

    /** Aparência escolhida (automático segue o tema do aparelho). */
    val modoTema: StateFlow<ModoTema> = preferenciasRepository.modoTema

    fun definirModoTema(modo: ModoTema) = preferenciasRepository.definirModoTema(modo)

    val estado: StateFlow<EstadoConfiguracoes> = propriedadeRepository.observarPrincipal()
        .filterNotNull()
        .flatMapLatest { propriedade ->
            combine(
                areaRepository.observarDaPropriedade(propriedade.id),
                unidadeRepository.observarGerais(),
            ) { areas, unidades ->
                EstadoConfiguracoes(false, propriedade, areas, unidades)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoConfiguracoes())

    private val canalMensagens = Channel<Int>(Channel.BUFFERED)
    val mensagens: Flow<Int> = canalMensagens.receiveAsFlow()

    var edicaoArea by mutableStateOf<EdicaoArea?>(null)
        private set
    var edicaoUnidade by mutableStateOf<EdicaoUnidade?>(null)
        private set

    // --- Áreas ---

    fun abrirArea(area: Area?) {
        edicaoArea = EdicaoArea(area)
    }

    fun fecharArea() {
        edicaoArea = null
    }

    fun salvarArea(nome: String, tamanhoM2: Double?) {
        val propriedade = estado.value.propriedade ?: return
        val atual = edicaoArea?.area
        viewModelScope.launch {
            val area = atual?.copy(nome = nome, tamanhoM2 = tamanhoM2)
                ?: Area(propriedadeId = propriedade.id, nome = nome, tamanhoM2 = tamanhoM2)
            if (areaRepository.salvar(area) is ResultadoOperacao.Sucesso) {
                edicaoArea = null
                canalMensagens.send(R.string.msg_area_salva)
            }
        }
    }

    fun excluirArea(area: Area) {
        viewModelScope.launch {
            areaRepository.excluir(area)
            edicaoArea = null
            canalMensagens.send(R.string.msg_area_excluida)
        }
    }

    // --- Unidades gerais ---

    fun abrirUnidade(unidade: UnidadeMedida?) {
        viewModelScope.launch {
            val bloqueada = unidade != null && unidadeRepository.usadaEmLancamentos(unidade.id)
            edicaoUnidade = EdicaoUnidade(unidade, tipoFixo = null, conversaoBloqueada = bloqueada)
        }
    }

    fun fecharUnidade() {
        edicaoUnidade = null
    }

    fun salvarUnidade(nome: String, tipo: TipoMedida, fator: Double) {
        val atual = edicaoUnidade?.unidade
        viewModelScope.launch {
            val unidade = atual?.copy(nome = nome, tipoMedida = tipo, fatorParaBase = fator)
                ?: UnidadeMedida(nome = nome, tipoMedida = tipo, fatorParaBase = fator)
            when (unidadeRepository.salvar(unidade)) {
                is ResultadoOperacao.Sucesso -> {
                    edicaoUnidade = null
                    canalMensagens.send(R.string.msg_unidade_salva)
                }
                ResultadoOperacao.EmUso -> canalMensagens.send(R.string.msg_unidade_em_uso_alterar)
                else -> canalMensagens.send(R.string.msg_erro_salvar)
            }
        }
    }

    fun excluirUnidade(unidade: UnidadeMedida) {
        viewModelScope.launch {
            when (unidadeRepository.excluir(unidade)) {
                is ResultadoOperacao.Sucesso -> {
                    edicaoUnidade = null
                    canalMensagens.send(R.string.msg_unidade_excluida)
                }
                else -> canalMensagens.send(R.string.msg_unidade_em_uso_excluir)
            }
        }
    }
}
