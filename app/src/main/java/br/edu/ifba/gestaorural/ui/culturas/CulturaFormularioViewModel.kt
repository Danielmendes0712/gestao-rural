package br.edu.ifba.gestaorural.ui.culturas

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.local.entity.Area
import br.edu.ifba.gestaorural.data.local.entity.Cultura
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.data.repository.AreaRepository
import br.edu.ifba.gestaorural.data.repository.CulturaRepository
import br.edu.ifba.gestaorural.data.repository.PropriedadeRepository
import br.edu.ifba.gestaorural.data.repository.ResultadoOperacao
import br.edu.ifba.gestaorural.data.repository.UnidadeMedidaRepository
import br.edu.ifba.gestaorural.domain.calculo.RegrasCadastro
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.ui.navegacao.Rotas
import kotlinx.coroutines.launch

/** Cadastro e edição de cultura: nome, tipo de medida, unidade padrão e área. */
class CulturaFormularioViewModel(
    estadoSalvo: SavedStateHandle,
    private val propriedadeRepository: PropriedadeRepository,
    private val culturaRepository: CulturaRepository,
    private val unidadeRepository: UnidadeMedidaRepository,
    private val areaRepository: AreaRepository,
) : ViewModel() {

    val id: Long = estadoSalvo.get<Long>(Rotas.ARG_ID) ?: 0L
    val novaCultura: Boolean get() = id == 0L

    var carregando by mutableStateOf(true)
        private set
    var nome by mutableStateOf("")
        private set
    var tipo by mutableStateOf<TipoMedida?>(null)
        private set
    var unidadePadrao by mutableStateOf<UnidadeMedida?>(null)
        private set
    var area by mutableStateOf<Area?>(null)
        private set
    var unidadesDisponiveis by mutableStateOf<List<UnidadeMedida>>(emptyList())
        private set
    var areas by mutableStateOf<List<Area>>(emptyList())
        private set
    /** Já tem colheita ou venda: o tipo de medida não pode mudar. */
    var tipoBloqueado by mutableStateOf(false)
        private set

    @get:StringRes var erroNome by mutableStateOf<Int?>(null)
        private set
    @get:StringRes var erroTipo by mutableStateOf<Int?>(null)
        private set
    @get:StringRes var erroUnidade by mutableStateOf<Int?>(null)
        private set
    @get:StringRes var erroGeral by mutableStateOf<Int?>(null)
        private set
    /** Diálogo de nova unidade própria aberto (ex.: maço, cacho, caixa). */
    var criandoUnidade by mutableStateOf(false)
        private set
    /** Quantidade de unidades próprias que serão removidas; não nulo = pedir confirmação. */
    var confirmarRemocao by mutableStateOf<Int?>(null)
        private set
    var salvo by mutableStateOf(false)
        private set

    private var propriedadeId = 0L
    private var tipoOriginal: TipoMedida? = null
    private var ativa = true

    init {
        viewModelScope.launch {
            val propriedade = propriedadeRepository.buscarPrincipal()
            propriedadeId = propriedade?.id ?: 0L
            areas = areaRepository.listarDaPropriedade(propriedadeId)
            if (!novaCultura) {
                culturaRepository.buscar(id)?.let { c ->
                    nome = c.nome
                    tipo = c.tipoMedida
                    tipoOriginal = c.tipoMedida
                    ativa = c.ativa
                    area = areas.firstOrNull { it.id == c.areaId }
                    tipoBloqueado = !RegrasCadastro.podeAlterarTipoMedida(culturaRepository.possuiColheitaOuVenda(id))
                    carregarUnidades(c.tipoMedida, c.unidadePadraoId)
                }
            }
            carregando = false
        }
    }

    fun aoMudarNome(valor: String) {
        nome = valor
        erroNome = null
    }

    fun aoMudarTipo(novo: TipoMedida) {
        if (tipoBloqueado || novo == tipo) return
        tipo = novo
        erroTipo = null
        viewModelScope.launch { carregarUnidades(novo, unidadePadraoIdAtual = null) }
    }

    fun aoMudarUnidade(unidade: UnidadeMedida) {
        unidadePadrao = unidade
        erroUnidade = null
    }

    fun abrirNovaUnidade() {
        criandoUnidade = true
    }

    fun fecharNovaUnidade() {
        criandoUnidade = false
    }

    /**
     * A unidade própria só é gravada junto com a cultura, ao salvar. Até lá ela fica na lista com
     * id 0 e já selecionada como padrão; escolher outra unidade ou outro tipo a descarta.
     */
    fun aoCriarUnidade(nomeUnidade: String, tipoUnidade: TipoMedida, fatorParaBase: Double) {
        val nova = UnidadeMedida(
            id = NOVA_UNIDADE, culturaId = id, nome = nomeUnidade, tipoMedida = tipoUnidade, fatorParaBase = fatorParaBase,
        )
        unidadesDisponiveis = unidadesDisponiveis.filter { it.id != NOVA_UNIDADE } + nova
        unidadePadrao = nova
        erroUnidade = null
        criandoUnidade = false
    }

    fun aoMudarArea(nova: Area?) {
        area = nova
    }

    /** Unidades do tipo escolhido; as próprias só entram se o tipo for o original da cultura. */
    private suspend fun carregarUnidades(tipoEscolhido: TipoMedida, unidadePadraoIdAtual: Long?) {
        val culturaId = if (!novaCultura && tipoEscolhido == tipoOriginal) id else null
        val lista = unidadeRepository.listarParaCultura(tipoEscolhido, culturaId)
        unidadesDisponiveis = lista
        unidadePadrao = lista.firstOrNull { it.id == unidadePadraoIdAtual } ?: sugestaoPadrao(tipoEscolhido, lista)
    }

    /** Sugere "quilo (kg)" para peso e "unidade" para quantidade. */
    private fun sugestaoPadrao(tipoEscolhido: TipoMedida, lista: List<UnidadeMedida>): UnidadeMedida? {
        val fatorSugerido = if (tipoEscolhido == TipoMedida.MASSA) RegrasCadastro.GRAMAS_POR_QUILO else 1.0
        return lista.firstOrNull { it.culturaId == null && it.fatorParaBase == fatorSugerido } ?: lista.firstOrNull()
    }

    fun salvar(confirmado: Boolean = false) {
        val tipoEscolhido = tipo
        val unidade = unidadePadrao
        erroNome = if (RegrasCadastro.nomeValido(nome)) null else R.string.erro_informe_nome
        erroTipo = if (tipoEscolhido == null) R.string.erro_escolha_tipo else null
        erroUnidade = if (unidade == null && tipoEscolhido != null) R.string.erro_escolha_unidade else null
        if (erroNome != null || erroTipo != null || erroUnidade != null || tipoEscolhido == null || unidade == null) return

        val novaUnidade = unidade.takeIf { it.id == NOVA_UNIDADE }
        // Com unidade própria nova, a cultura é gravada antes com uma unidade geral do mesmo tipo.
        val unidadeInicial = novaUnidade?.let { sugestaoPadrao(tipoEscolhido, unidadesDisponiveis.filter { u -> u.culturaId == null }) }
            ?: unidade
        val cultura = Cultura(
            id = id,
            propriedadeId = propriedadeId,
            areaId = area?.id,
            nome = nome,
            tipoMedida = tipoEscolhido,
            unidadePadraoId = unidadeInicial.id,
            ativa = ativa,
        )
        viewModelScope.launch {
            if (!confirmado) {
                val aRemover = culturaRepository.contarUnidadesARemover(cultura)
                if (aRemover > 0) {
                    confirmarRemocao = aRemover
                    return@launch
                }
            }
            confirmarRemocao = null
            val resultado = if (novaUnidade != null) {
                culturaRepository.salvarComUnidadePropria(cultura, novaUnidade.nome, novaUnidade.fatorParaBase)
            } else {
                culturaRepository.salvar(cultura)
            }
            when (resultado) {
                is ResultadoOperacao.Sucesso -> salvo = true
                ResultadoOperacao.TipoNaoPodeMudar -> erroGeral = R.string.cultura_tipo_bloqueado
                ResultadoOperacao.UnidadeIncompativel -> erroUnidade = R.string.erro_unidade_incompativel
                else -> erroGeral = R.string.msg_erro_salvar
            }
        }
    }

    fun cancelarConfirmacao() {
        confirmarRemocao = null
    }

    private companion object {
        /** Id provisório da unidade própria ainda não gravada. */
        const val NOVA_UNIDADE = 0L
    }
}
