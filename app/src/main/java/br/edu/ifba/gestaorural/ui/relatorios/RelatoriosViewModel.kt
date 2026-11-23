package br.edu.ifba.gestaorural.ui.relatorios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifba.gestaorural.data.repository.PropriedadeRepository
import br.edu.ifba.gestaorural.data.repository.RelatorioRepository
import br.edu.ifba.gestaorural.domain.model.FiltroPeriodo
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.Relatorio
import br.edu.ifba.gestaorural.domain.model.UnidadeArea
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class EstadoRelatorios(
    val carregando: Boolean = true,
    val filtro: FiltroPeriodo = FiltroPeriodo.MES_ATUAL,
    val personalizado: Periodo = Periodo.mesDe(LocalDate.now()),
    val relatorio: Relatorio? = null,
    val unidadeArea: UnidadeArea = UnidadeArea.TAREFA,
    val erroDatas: Boolean = false,
)

/** Relatórios por cultura e da propriedade com filtro de período (seção 8.6). */
@OptIn(ExperimentalCoroutinesApi::class)
class RelatoriosViewModel(
    propriedadeRepository: PropriedadeRepository,
    private val relatorioRepository: RelatorioRepository,
) : ViewModel() {

    private val filtro = MutableStateFlow(FiltroPeriodo.MES_ATUAL)
    private val personalizado = MutableStateFlow(Periodo.mesDe(LocalDate.now()))
    private val erroDatas = MutableStateFlow(false)

    val estado: StateFlow<EstadoRelatorios> = combine(
        propriedadeRepository.observarPrincipal().filterNotNull(),
        filtro,
        personalizado,
    ) { propriedade, f, p -> Triple(propriedade, f, p) }
        .flatMapLatest { (propriedade, f, p) ->
            val periodo = f.periodo(LocalDate.now(), p)
            combine(relatorioRepository.observar(propriedade.id, periodo), erroDatas) { relatorio, erro ->
                EstadoRelatorios(
                    carregando = false,
                    filtro = f,
                    personalizado = p,
                    relatorio = relatorio,
                    unidadeArea = propriedade.unidadeAreaPreferida,
                    erroDatas = erro,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoRelatorios())

    fun escolherFiltro(novo: FiltroPeriodo) {
        filtro.value = novo
        erroDatas.value = false
    }

    /** A data inicial não pode passar da final; nesse caso o período não muda e aparece o aviso. */
    fun aoMudarInicio(data: LocalDate) {
        val atual = personalizado.value
        if (data.isAfter(atual.fim)) {
            erroDatas.value = true
        } else {
            erroDatas.value = false
            personalizado.value = atual.copy(inicio = data)
        }
    }

    fun aoMudarFim(data: LocalDate) {
        val atual = personalizado.value
        if (data.isBefore(atual.inicio)) {
            erroDatas.value = true
        } else {
            erroDatas.value = false
            personalizado.value = atual.copy(fim = data)
        }
    }
}
