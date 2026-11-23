package br.edu.ifba.gestaorural.ui.culturas

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.local.entity.Propriedade
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.data.repository.CulturaDetalhe
import br.edu.ifba.gestaorural.data.repository.CulturaRepository
import br.edu.ifba.gestaorural.data.repository.LancamentoRepository
import br.edu.ifba.gestaorural.data.repository.LancamentosDaCultura
import br.edu.ifba.gestaorural.data.repository.PropriedadeRepository
import br.edu.ifba.gestaorural.data.repository.ResultadoOperacao
import br.edu.ifba.gestaorural.data.repository.UnidadeMedidaRepository
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.ui.componentes.EdicaoUnidade
import br.edu.ifba.gestaorural.ui.navegacao.Rotas
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class EstadoCulturaDetalhe(
    val carregando: Boolean = true,
    val detalhe: CulturaDetalhe? = null,
    val propriedade: Propriedade? = null,
    val lancamentos: LancamentosDaCultura = LancamentosDaCultura(emptyList(), emptyList(), emptyList()),
)

class CulturaDetalheViewModel(
    estadoSalvo: SavedStateHandle,
    propriedadeRepository: PropriedadeRepository,
    private val culturaRepository: CulturaRepository,
    private val unidadeRepository: UnidadeMedidaRepository,
    lancamentoRepository: LancamentoRepository,
) : ViewModel() {

    val id: Long = estadoSalvo.get<Long>(Rotas.ARG_ID) ?: 0L

    val estado: StateFlow<EstadoCulturaDetalhe> = combine(
        culturaRepository.observarDetalhe(id, Periodo.mesDe(LocalDate.now())),
        propriedadeRepository.observarPrincipal(),
        lancamentoRepository.observarDaCultura(id),
    ) { detalhe, propriedade, lancamentos -> EstadoCulturaDetalhe(false, detalhe, propriedade, lancamentos) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoCulturaDetalhe())

    private val canalMensagens = Channel<Int>(Channel.BUFFERED)
    val mensagens: Flow<Int> = canalMensagens.receiveAsFlow()

    var confirmarExclusao by mutableStateOf(false)
        private set
    /** A cultura tem registros: oferecer inativar em vez de excluir. */
    var oferecerInativar by mutableStateOf(false)
        private set
    var excluida by mutableStateOf(false)
        private set
    var edicaoUnidade by mutableStateOf<EdicaoUnidade?>(null)
        private set

    fun alternarAtiva() {
        val cultura = estado.value.detalhe?.resumo?.cultura ?: return
        viewModelScope.launch {
            culturaRepository.definirAtiva(cultura.id, !cultura.ativa)
            canalMensagens.send(if (cultura.ativa) R.string.msg_cultura_inativada else R.string.msg_cultura_reativada)
        }
    }

    fun pedirExclusao() {
        confirmarExclusao = true
    }

    fun cancelarExclusao() {
        confirmarExclusao = false
        oferecerInativar = false
    }

    fun excluir() {
        confirmarExclusao = false
        viewModelScope.launch {
            when (culturaRepository.excluir(id)) {
                is ResultadoOperacao.Sucesso -> excluida = true
                ResultadoOperacao.EmUso -> oferecerInativar = true
                else -> canalMensagens.send(R.string.msg_erro_salvar)
            }
        }
    }

    fun inativarNoLugarDeExcluir() {
        oferecerInativar = false
        viewModelScope.launch {
            culturaRepository.definirAtiva(id, false)
            canalMensagens.send(R.string.msg_cultura_inativada)
        }
    }

    // --- Unidades próprias ---

    fun abrirUnidade(unidade: UnidadeMedida?) {
        val tipo = estado.value.detalhe?.resumo?.cultura?.tipoMedida ?: return
        viewModelScope.launch {
            val bloqueada = unidade != null && unidadeRepository.usadaEmLancamentos(unidade.id)
            edicaoUnidade = EdicaoUnidade(unidade, tipoFixo = tipo, conversaoBloqueada = bloqueada)
        }
    }

    fun fecharUnidade() {
        edicaoUnidade = null
    }

    fun salvarUnidade(nome: String, tipo: TipoMedida, fator: Double) {
        val atual = edicaoUnidade?.unidade
        viewModelScope.launch {
            val unidade = atual?.copy(nome = nome, fatorParaBase = fator)
                ?: UnidadeMedida(culturaId = id, nome = nome, tipoMedida = tipo, fatorParaBase = fator)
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
