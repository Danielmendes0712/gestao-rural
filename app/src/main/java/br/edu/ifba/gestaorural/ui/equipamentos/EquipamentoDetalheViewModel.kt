package br.edu.ifba.gestaorural.ui.equipamentos

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifba.gestaorural.data.repository.EquipamentoDetalhe
import br.edu.ifba.gestaorural.data.repository.EquipamentoRepository
import br.edu.ifba.gestaorural.data.repository.ResultadoOperacao
import br.edu.ifba.gestaorural.ui.navegacao.Rotas
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EstadoEquipamentoDetalhe(
    val carregando: Boolean = true,
    val detalhe: EquipamentoDetalhe? = null,
)

class EquipamentoDetalheViewModel(
    estadoSalvo: SavedStateHandle,
    private val equipamentoRepository: EquipamentoRepository,
) : ViewModel() {

    val id: Long = estadoSalvo.get<Long>(Rotas.ARG_ID) ?: 0L

    val estado: StateFlow<EstadoEquipamentoDetalhe> = equipamentoRepository.observarDetalhe(id)
        .map { EstadoEquipamentoDetalhe(carregando = false, detalhe = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoEquipamentoDetalhe())

    var confirmarExclusao by mutableStateOf(false)
        private set
    /** Tem gastos vinculados: avisar que não pode excluir. */
    var avisarEmUso by mutableStateOf(false)
        private set
    var excluido by mutableStateOf(false)
        private set

    fun pedirExclusao() {
        confirmarExclusao = true
    }

    fun fecharDialogos() {
        confirmarExclusao = false
        avisarEmUso = false
    }

    fun excluir() {
        confirmarExclusao = false
        viewModelScope.launch {
            when (equipamentoRepository.excluir(id)) {
                is ResultadoOperacao.Sucesso -> excluido = true
                else -> avisarEmUso = true
            }
        }
    }
}
