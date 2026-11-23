package br.edu.ifba.gestaorural.ui.equipamentos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.data.repository.EquipamentoRepository
import br.edu.ifba.gestaorural.data.repository.PropriedadeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class EstadoEquipamentos(
    val carregando: Boolean = true,
    val equipamentos: List<Equipamento> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class EquipamentosViewModel(
    propriedadeRepository: PropriedadeRepository,
    equipamentoRepository: EquipamentoRepository,
) : ViewModel() {

    val estado: StateFlow<EstadoEquipamentos> = propriedadeRepository.observarPrincipal()
        .filterNotNull()
        .flatMapLatest { equipamentoRepository.observarDaPropriedade(it.id) }
        .map { EstadoEquipamentos(carregando = false, equipamentos = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoEquipamentos())
}
