package br.edu.ifba.gestaorural.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.data.repository.CulturaRepository
import br.edu.ifba.gestaorural.data.repository.EquipamentoRepository
import br.edu.ifba.gestaorural.data.repository.ItemLancamento
import br.edu.ifba.gestaorural.data.repository.LancamentoRepository
import br.edu.ifba.gestaorural.data.repository.PropriedadeRepository
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.ResumoFinanceiro
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class EstadoInicio(
    val carregando: Boolean = true,
    val mes: Periodo = Periodo.mesDe(LocalDate.now()),
    val resumo: ResumoFinanceiro = ResumoFinanceiro(0, 0, 0),
    val lancamentos: List<ItemLancamento> = emptyList(),
    /** O seletor não avança além do mês atual. */
    val podeAvancar: Boolean = false,
    /** Equipamentos com manutenção nos próximos 7 dias ou atrasada (RF09). */
    val manutencoes: List<Equipamento> = emptyList(),
    /** Sem nenhuma cultura, o Início mostra os primeiros passos. */
    val primeiroUso: Boolean = false,
)

/** Tela inicial: resumo do mês escolhido e lançamentos do mês (seção 8.2). */
@OptIn(ExperimentalCoroutinesApi::class)
class InicioViewModel(
    propriedadeRepository: PropriedadeRepository,
    private val culturaRepository: CulturaRepository,
    private val lancamentoRepository: LancamentoRepository,
    private val equipamentoRepository: EquipamentoRepository,
) : ViewModel() {

    private val mes = MutableStateFlow(Periodo.mesDe(LocalDate.now()))

    val estado: StateFlow<EstadoInicio> = combine(
        propriedadeRepository.observarPrincipal().filterNotNull(),
        mes,
    ) { propriedade, periodo -> propriedade.id to periodo }
        .flatMapLatest { (propriedadeId, periodo) ->
            combine(
                lancamentoRepository.observarResumo(periodo),
                lancamentoRepository.observarLancamentos(propriedadeId, periodo),
                equipamentoRepository.observarManutencaoProxima(LocalDate.now()),
                culturaRepository.observarPossuiCulturas(propriedadeId),
            ) { resumo, lancamentos, manutencoes, possuiCulturas ->
                EstadoInicio(
                    carregando = false,
                    mes = periodo,
                    resumo = resumo,
                    lancamentos = lancamentos,
                    podeAvancar = periodo.inicio.isBefore(Periodo.mesDe(LocalDate.now()).inicio),
                    manutencoes = manutencoes,
                    primeiroUso = !possuiCulturas,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoInicio())

    fun mesAnterior() {
        mes.value = mes.value.mesAnterior()
    }

    fun mesSeguinte() {
        if (estado.value.podeAvancar) mes.value = mes.value.mesSeguinte()
    }
}
