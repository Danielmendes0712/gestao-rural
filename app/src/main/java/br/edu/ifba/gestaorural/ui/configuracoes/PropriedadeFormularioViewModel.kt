package br.edu.ifba.gestaorural.ui.configuracoes

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.local.entity.Propriedade
import br.edu.ifba.gestaorural.data.repository.PropriedadeRepository
import br.edu.ifba.gestaorural.data.repository.ResultadoOperacao
import br.edu.ifba.gestaorural.domain.calculo.ConversaoArea
import br.edu.ifba.gestaorural.domain.calculo.RegrasCadastro
import br.edu.ifba.gestaorural.domain.model.UnidadeArea
import br.edu.ifba.gestaorural.util.FormatacaoQuantidade
import kotlinx.coroutines.launch

/** Formulário da propriedade, usado no primeiro acesso e nas configurações. */
class PropriedadeFormularioViewModel(
    private val repositorio: PropriedadeRepository,
) : ViewModel() {

    var carregando by mutableStateOf(true)
        private set
    var nome by mutableStateOf("")
        private set
    var unidadeArea by mutableStateOf<UnidadeArea?>(null)
        private set
    var areaTexto by mutableStateOf("")
        private set

    @get:StringRes var erroNome by mutableStateOf<Int?>(null)
        private set
    @get:StringRes var erroUnidade by mutableStateOf<Int?>(null)
        private set
    @get:StringRes var erroArea by mutableStateOf<Int?>(null)
        private set
    var salvo by mutableStateOf(false)
        private set

    private var id = 0L

    init {
        viewModelScope.launch {
            repositorio.buscarPrincipal()?.let { p ->
                id = p.id
                nome = p.nome
                unidadeArea = p.unidadeAreaPreferida
                areaTexto = p.areaTotalM2?.let {
                    FormatacaoQuantidade.formatar(ConversaoArea.deM2(it, p.unidadeAreaPreferida))
                } ?: ""
            }
            carregando = false
        }
    }

    fun aoMudarNome(valor: String) {
        nome = valor
        erroNome = null
    }

    fun aoMudarArea(valor: String) {
        areaTexto = valor
        erroArea = null
    }

    /** Ao trocar a unidade, converte o valor já digitado para a nova unidade. */
    fun aoMudarUnidade(nova: UnidadeArea) {
        val anterior = unidadeArea
        val valor = FormatacaoQuantidade.lerQuantidade(areaTexto)
        if (anterior != null && valor != null && anterior != nova) {
            val m2 = ConversaoArea.paraM2(valor, anterior)
            areaTexto = FormatacaoQuantidade.formatar(ConversaoArea.deM2(m2, nova))
        }
        unidadeArea = nova
        erroUnidade = null
    }

    fun salvar() {
        val unidade = unidadeArea
        val area = if (areaTexto.isBlank()) null else FormatacaoQuantidade.lerQuantidade(areaTexto)

        erroNome = if (RegrasCadastro.nomeValido(nome)) null else R.string.erro_informe_nome
        erroUnidade = if (unidade == null) R.string.erro_escolha_unidade_area else null
        erroArea = if (areaTexto.isNotBlank() && !RegrasCadastro.valorPositivo(area)) {
            R.string.erro_numero_maior_zero
        } else {
            null
        }
        if (erroNome != null || erroUnidade != null || erroArea != null || unidade == null) return

        viewModelScope.launch {
            val resultado = repositorio.salvar(
                Propriedade(
                    id = id,
                    nome = nome,
                    areaTotalM2 = area?.let { ConversaoArea.paraM2(it, unidade) },
                    unidadeAreaPreferida = unidade,
                )
            )
            if (resultado is ResultadoOperacao.Sucesso) salvo = true
        }
    }
}
