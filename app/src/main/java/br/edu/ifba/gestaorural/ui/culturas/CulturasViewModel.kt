package br.edu.ifba.gestaorural.ui.culturas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifba.gestaorural.data.repository.CulturaRepository
import br.edu.ifba.gestaorural.data.repository.CulturaResumo
import br.edu.ifba.gestaorural.data.repository.PropriedadeRepository
import br.edu.ifba.gestaorural.domain.model.Periodo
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

data class EstadoCulturas(
    val carregando: Boolean = true,
    val culturas: List<CulturaResumo> = emptyList(),
    val mostrarInativas: Boolean = false,
)

/** Lista de culturas com a produção do mês atual (seção 8.4). */
@OptIn(ExperimentalCoroutinesApi::class)
class CulturasViewModel(
    propriedadeRepository: PropriedadeRepository,
    private val culturaRepository: CulturaRepository,
) : ViewModel() {

    private val mostrarInativas = MutableStateFlow(false)

    val estado: StateFlow<EstadoCulturas> = combine(
        propriedadeRepository.observarPrincipal().filterNotNull(),
        mostrarInativas,
    ) { propriedade, inativas -> propriedade.id to inativas }
        .flatMapLatest { (propriedadeId, inativas) ->
            culturaRepository
                .observarResumos(propriedadeId, Periodo.mesDe(LocalDate.now()), inativas)
                .map { EstadoCulturas(carregando = false, culturas = it, mostrarInativas = inativas) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoCulturas())

    fun alternarInativas() {
        mostrarInativas.value = !mostrarInativas.value
    }
}
