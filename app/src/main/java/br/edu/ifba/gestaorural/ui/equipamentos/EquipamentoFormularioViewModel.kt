package br.edu.ifba.gestaorural.ui.equipamentos

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.data.repository.EquipamentoRepository
import br.edu.ifba.gestaorural.data.repository.PropriedadeRepository
import br.edu.ifba.gestaorural.data.repository.ResultadoOperacao
import br.edu.ifba.gestaorural.domain.calculo.RegrasCadastro
import br.edu.ifba.gestaorural.ui.navegacao.Rotas
import kotlinx.coroutines.launch
import java.time.LocalDate

class EquipamentoFormularioViewModel(
    estadoSalvo: SavedStateHandle,
    private val propriedadeRepository: PropriedadeRepository,
    private val equipamentoRepository: EquipamentoRepository,
) : ViewModel() {

    val id: Long = estadoSalvo.get<Long>(Rotas.ARG_ID) ?: 0L

    var carregando by mutableStateOf(true)
        private set
    var nome by mutableStateOf("")
        private set
    var tipo by mutableStateOf("")
        private set
    var dataAquisicao by mutableStateOf<LocalDate?>(null)
        private set
    var proximaManutencao by mutableStateOf<LocalDate?>(null)
        private set
    @get:StringRes var erroNome by mutableStateOf<Int?>(null)
        private set
    var salvo by mutableStateOf(false)
        private set

    private var propriedadeId = 0L

    init {
        viewModelScope.launch {
            propriedadeId = propriedadeRepository.buscarPrincipal()?.id ?: 0L
            if (id != 0L) {
                equipamentoRepository.buscar(id)?.let {
                    nome = it.nome
                    tipo = it.tipo
                    dataAquisicao = it.dataAquisicao
                    proximaManutencao = it.proximaManutencao
                }
            }
            carregando = false
        }
    }

    fun aoMudarNome(valor: String) {
        nome = valor
        erroNome = null
    }

    fun aoMudarTipo(valor: String) {
        tipo = valor
    }

    fun aoMudarAquisicao(data: LocalDate?) {
        dataAquisicao = data
    }

    fun aoMudarProximaManutencao(data: LocalDate?) {
        proximaManutencao = data
    }

    fun salvar() {
        erroNome = if (RegrasCadastro.nomeValido(nome)) null else R.string.erro_informe_nome
        if (erroNome != null) return
        viewModelScope.launch {
            val resultado = equipamentoRepository.salvar(
                Equipamento(
                    id = id,
                    propriedadeId = propriedadeId,
                    nome = nome,
                    tipo = tipo,
                    dataAquisicao = dataAquisicao,
                    proximaManutencao = proximaManutencao,
                )
            )
            if (resultado is ResultadoOperacao.Sucesso) salvo = true
        }
    }
}
