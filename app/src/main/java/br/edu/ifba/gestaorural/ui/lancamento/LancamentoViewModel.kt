package br.edu.ifba.gestaorural.ui.lancamento

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.local.entity.Cultura
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.data.repository.CulturaRepository
import br.edu.ifba.gestaorural.data.repository.LancamentoApagado
import br.edu.ifba.gestaorural.data.repository.LancamentoRepository
import br.edu.ifba.gestaorural.data.repository.PropriedadeRepository
import br.edu.ifba.gestaorural.data.repository.ResultadoOperacao
import br.edu.ifba.gestaorural.data.repository.UnidadeMedidaRepository
import br.edu.ifba.gestaorural.domain.calculo.ConversaoQuantidade
import br.edu.ifba.gestaorural.domain.calculo.Indicadores
import br.edu.ifba.gestaorural.domain.calculo.RegrasLancamento
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import br.edu.ifba.gestaorural.ui.navegacao.Rotas
import br.edu.ifba.gestaorural.util.FormatacaoMoeda
import br.edu.ifba.gestaorural.util.FormatacaoQuantidade
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Formulário de colheita, venda ou gasto, para registrar ou editar (seções 8.3 e 8.8). */
class LancamentoViewModel(
    estadoSalvo: SavedStateHandle,
    private val propriedadeRepository: PropriedadeRepository,
    private val culturaRepository: CulturaRepository,
    private val unidadeRepository: UnidadeMedidaRepository,
    private val lancamentoRepository: LancamentoRepository,
) : ViewModel() {

    val tipo: TipoLancamento = TipoLancamento.valueOf(estadoSalvo.get<String>(Rotas.ARG_TIPO) ?: TipoLancamento.COLHEITA.name)
    val id: Long = estadoSalvo.get<Long>(Rotas.ARG_ID) ?: 0L
    val edicao: Boolean get() = id != 0L

    var carregando by mutableStateOf(true)
        private set
    var data by mutableStateOf(LocalDate.now())
        private set

    // Colheita e venda
    var culturas by mutableStateOf<List<Cultura>>(emptyList())
        private set
    var cultura by mutableStateOf<Cultura?>(null)
        private set
    var unidades by mutableStateOf<List<UnidadeMedida>>(emptyList())
        private set
    var unidade by mutableStateOf<UnidadeMedida?>(null)
        private set
    var quantidadeTexto by mutableStateOf("")
        private set

    // Venda e gasto
    var valorTexto by mutableStateOf("")
        private set

    // Gasto
    var categoria by mutableStateOf<CategoriaGasto?>(null)
        private set
    /** Nulo = gasto geral. */
    var culturaDoGasto by mutableStateOf<Cultura?>(null)
        private set
    var equipamentos by mutableStateOf<List<Equipamento>>(emptyList())
        private set
    var equipamento by mutableStateOf<Equipamento?>(null)
        private set
    var descricao by mutableStateOf("")
        private set

    @get:StringRes var erroCultura by mutableStateOf<Int?>(null)
        private set
    @get:StringRes var erroUnidade by mutableStateOf<Int?>(null)
        private set
    @get:StringRes var erroQuantidade by mutableStateOf<Int?>(null)
        private set
    @get:StringRes var erroValor by mutableStateOf<Int?>(null)
        private set
    @get:StringRes var erroCategoria by mutableStateOf<Int?>(null)
        private set
    @get:StringRes var erroGeral by mutableStateOf<Int?>(null)
        private set

    var confirmarExclusao by mutableStateOf(false)
        private set
    /** Mensagem a mostrar ao concluir (salvar ou excluir); não nulo = voltar. */
    @get:StringRes var concluido by mutableStateOf<Int?>(null)
        private set

    /** Preenchido quando a conclusão foi uma exclusão: a mensagem ganha o botão "Desfazer". */
    var apagado by mutableStateOf<LancamentoApagado?>(null)
        private set

    /**
     * Verdadeiro depois que o usuário mexe em algum campo. O que o formulário preenche sozinho
     * (data do dia, cultura única, unidade padrão) não conta, para não perguntar à toa ao voltar.
     */
    var alterado by mutableStateOf(false)
        private set
    var confirmarDescarte by mutableStateOf(false)
        private set

    /** Unidade ao lado da quantidade, concordando com o número digitado ("50 maços"). */
    val sufixoQuantidade: String?
        get() = unidade?.let { FormatacaoQuantidade.sufixoDoCampo(it.nome, quantidadeTexto) }

    /**
     * Preço por unidade da venda que está sendo digitada, para o produtor perceber se lançou o preço
     * de um maço no lugar do total. Usa a mesma regra do preço médio dos relatórios (regra 11).
     */
    val precoPorUnidadeCentavos: Long?
        get() {
            if (tipo != TipoLancamento.VENDA) return null
            val u = unidade ?: return null
            val quantidade = FormatacaoQuantidade.lerQuantidade(quantidadeTexto)
                ?.takeIf { RegrasLancamento.quantidadeValida(it) } ?: return null
            val valor = FormatacaoMoeda.lerCentavos(valorTexto)?.takeIf { RegrasLancamento.valorValido(it) } ?: return null
            return Indicadores.precoMedioCentavos(
                receitaCentavos = valor,
                quantidadeVendidaBase = ConversaoQuantidade.paraBase(quantidade, u.fatorParaBase),
                fatorUnidadePadrao = u.fatorParaBase,
            )
        }

    private var propriedadeId = 0L

    init {
        viewModelScope.launch {
            propriedadeId = propriedadeRepository.buscarPrincipal()?.id ?: 0L
            val todas = culturaRepository.listarDaPropriedade(propriedadeId)
            equipamentos = lancamentoRepository.listarEquipamentos(propriedadeId)
            if (edicao) carregarLancamento(todas)

            // Culturas inativas não recebem lançamentos novos, mas a do lançamento editado continua na lista.
            val atual = cultura ?: culturaDoGasto
            culturas = todas.filter { it.ativa || it.id == atual?.id }

            if (!edicao && tipo != TipoLancamento.GASTO && culturas.size == 1) aplicarCultura(culturas.first())
            carregando = false
        }
    }

    private suspend fun carregarLancamento(todas: List<Cultura>) {
        when (tipo) {
            TipoLancamento.COLHEITA -> lancamentoRepository.buscarColheita(id)?.let { c ->
                data = c.data
                cultura = todas.firstOrNull { it.id == c.culturaId }
                cultura?.let { carregarUnidades(it, c.unidadeId) }
                quantidadeTexto = FormatacaoQuantidade.formatar(c.quantidade, casasDecimais = 3)
            }
            TipoLancamento.VENDA -> lancamentoRepository.buscarVenda(id)?.let { v ->
                data = v.data
                cultura = todas.firstOrNull { it.id == v.culturaId }
                cultura?.let { carregarUnidades(it, v.unidadeId) }
                quantidadeTexto = FormatacaoQuantidade.formatar(v.quantidade, casasDecimais = 3)
                valorTexto = FormatacaoMoeda.formatarParaCampo(v.valorTotalCentavos)
            }
            TipoLancamento.GASTO -> lancamentoRepository.buscarGasto(id)?.let { g ->
                data = g.data
                valorTexto = FormatacaoMoeda.formatarParaCampo(g.valorCentavos)
                categoria = g.categoria
                culturaDoGasto = todas.firstOrNull { it.id == g.culturaId }
                equipamento = equipamentos.firstOrNull { it.id == g.equipamentoId }
                descricao = g.descricao ?: ""
            }
        }
    }

    /** Lista só as unidades compatíveis e já sugere a unidade padrão da cultura. */
    private suspend fun carregarUnidades(c: Cultura, unidadeIdAtual: Long?) {
        val lista = unidadeRepository.listarParaCultura(c.tipoMedida, c.id)
        unidades = lista
        unidade = lista.firstOrNull { it.id == (unidadeIdAtual ?: c.unidadePadraoId) } ?: lista.firstOrNull()
    }

    fun aoMudarData(nova: LocalDate) {
        data = nova
        alterado = true
    }

    fun selecionarCultura(nova: Cultura) {
        alterado = true
        aplicarCultura(nova)
    }

    private fun aplicarCultura(nova: Cultura) {
        cultura = nova
        erroCultura = null
        erroUnidade = null
        viewModelScope.launch { carregarUnidades(nova, unidadeIdAtual = null) }
    }

    fun aoMudarUnidade(nova: UnidadeMedida) {
        alterado = true
        unidade = nova
        erroUnidade = null
    }

    fun aoMudarQuantidade(texto: String) {
        alterado = true
        quantidadeTexto = texto
        erroQuantidade = null
    }

    fun aoMudarValor(texto: String) {
        alterado = true
        valorTexto = texto
        erroValor = null
    }

    fun aoMudarCategoria(nova: CategoriaGasto) {
        alterado = true
        categoria = nova
        erroCategoria = null
    }

    fun aoMudarCulturaDoGasto(nova: Cultura?) {
        alterado = true
        culturaDoGasto = nova
    }

    fun aoMudarEquipamento(novo: Equipamento?) {
        alterado = true
        equipamento = novo
    }

    fun aoMudarDescricao(texto: String) {
        alterado = true
        descricao = texto
    }

    fun salvar() {
        erroGeral = null
        when (tipo) {
            TipoLancamento.COLHEITA, TipoLancamento.VENDA -> salvarColheitaOuVenda()
            TipoLancamento.GASTO -> salvarGasto()
        }
    }

    private fun salvarColheitaOuVenda() {
        val c = cultura
        val u = unidade
        val quantidade = FormatacaoQuantidade.lerQuantidade(quantidadeTexto)
        val valor = FormatacaoMoeda.lerCentavos(valorTexto)

        erroCultura = if (c == null) R.string.erro_escolha_cultura else null
        erroUnidade = if (c != null && u == null) R.string.erro_escolha_unidade else null
        erroQuantidade = erroDeNumero(quantidadeTexto, RegrasLancamento.quantidadeValida(quantidade), R.string.erro_informe_quantidade)
        erroValor = if (tipo == TipoLancamento.VENDA) {
            erroDeNumero(valorTexto, RegrasLancamento.valorValido(valor), R.string.erro_informe_valor)
        } else {
            null
        }
        if (listOf(erroCultura, erroUnidade, erroQuantidade, erroValor).any { it != null }) return
        if (c == null || u == null || quantidade == null) return

        viewModelScope.launch {
            val resultado = if (tipo == TipoLancamento.COLHEITA) {
                lancamentoRepository.salvarColheita(id, c.id, u.id, data, quantidade)
            } else {
                lancamentoRepository.salvarVenda(id, c.id, u.id, data, quantidade, valor ?: 0)
            }
            tratarResultado(resultado)
        }
    }

    private fun salvarGasto() {
        val valor = FormatacaoMoeda.lerCentavos(valorTexto)
        val cat = categoria
        erroValor = erroDeNumero(valorTexto, RegrasLancamento.valorValido(valor), R.string.erro_informe_valor)
        erroCategoria = if (cat == null) R.string.erro_escolha_categoria else null
        if (erroValor != null || erroCategoria != null || valor == null || cat == null) return

        viewModelScope.launch {
            tratarResultado(
                lancamentoRepository.salvarGasto(
                    id = id,
                    propriedadeId = propriedadeId,
                    culturaId = culturaDoGasto?.id,
                    equipamentoId = equipamento?.id,
                    data = data,
                    categoria = cat,
                    descricao = descricao,
                    valorCentavos = valor,
                )
            )
        }
    }

    /** Campo vazio → "Informe ..."; preenchido mas inválido → "maior que zero". */
    @StringRes
    private fun erroDeNumero(texto: String, valido: Boolean, @StringRes vazio: Int): Int? = when {
        texto.isBlank() -> vazio
        !valido -> R.string.erro_numero_maior_zero
        else -> null
    }

    private fun tratarResultado(resultado: ResultadoOperacao) {
        when (resultado) {
            is ResultadoOperacao.Sucesso -> concluido = when {
                edicao -> R.string.msg_lancamento_atualizado
                tipo == TipoLancamento.COLHEITA -> R.string.msg_colheita_registrada
                tipo == TipoLancamento.VENDA -> R.string.msg_venda_registrada
                else -> R.string.msg_gasto_registrado
            }
            ResultadoOperacao.UnidadeIncompativel -> erroUnidade = R.string.erro_unidade_incompativel
            ResultadoOperacao.QuantidadeInvalida -> erroQuantidade = R.string.erro_numero_maior_zero
            ResultadoOperacao.ValorInvalido -> erroValor = R.string.erro_numero_maior_zero
            else -> erroGeral = R.string.msg_erro_salvar
        }
    }

    fun pedirExclusao() {
        confirmarExclusao = true
    }

    /**
     * Desfaz a exclusão. É chamada depois que esta tela já fechou, por isso não usa o viewModelScope
     * (cancelado ao sair) e roda no escopo de quem mostrou a mensagem.
     */
    suspend fun desfazerExclusao(): ResultadoOperacao =
        apagado?.let { lancamentoRepository.restaurar(it) } ?: ResultadoOperacao.NaoEncontrado

    fun pedirDescarte() {
        confirmarDescarte = true
    }

    fun cancelarDescarte() {
        confirmarDescarte = false
    }

    fun cancelarExclusao() {
        confirmarExclusao = false
    }

    fun excluir() {
        confirmarExclusao = false
        viewModelScope.launch {
            apagado = lancamentoRepository.excluirGuardando(tipo, id)
            concluido = R.string.msg_lancamento_excluido
        }
    }
}
