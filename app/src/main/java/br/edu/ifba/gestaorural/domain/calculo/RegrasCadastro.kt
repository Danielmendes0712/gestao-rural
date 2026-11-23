package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.TipoMedida

/** Regras dos cadastros de propriedade, áreas, culturas e unidades. */
object RegrasCadastro {

    const val GRAMAS_POR_QUILO = 1_000.0

    /**
     * Converte o valor que o usuário digita ao criar uma unidade no fator para a base.
     * Peso: "1 saca pesa quantos kg?" → kg × 1.000 (gramas).
     * Quantidade: "1 caixa tem quantas unidades?" → o próprio valor.
     */
    fun fatorDaEntrada(valorInformado: Double, tipo: TipoMedida): Double = when (tipo) {
        TipoMedida.MASSA -> valorInformado * GRAMAS_POR_QUILO
        TipoMedida.UNIDADE -> valorInformado
    }

    /** Caminho inverso de [fatorDaEntrada], usado para exibir e editar. */
    fun entradaDoFator(fatorParaBase: Double, tipo: TipoMedida): Double = when (tipo) {
        TipoMedida.MASSA -> fatorParaBase / GRAMAS_POR_QUILO
        TipoMedida.UNIDADE -> fatorParaBase
    }

    fun nomeValido(nome: String): Boolean = nome.isNotBlank()

    /** Valor obrigatório e maior que zero (ex.: fator de unidade). */
    fun valorPositivo(valor: Double?): Boolean = valor != null && valor > 0.0

    /** Valor opcional: vazio é aceito; se informado, deve ser maior que zero (ex.: tamanho de área). */
    fun valorOpcionalValido(valor: Double?): Boolean = valor == null || valor > 0.0

    /** O tipo de medida só pode mudar enquanto a cultura não tiver colheita nem venda. */
    fun podeAlterarTipoMedida(possuiColheitaOuVenda: Boolean): Boolean = !possuiColheitaOuVenda

    /**
     * Quantas unidades próprias serão removidas ao salvar a cultura.
     * Na troca de tipo, as unidades próprias do tipo antigo deixam de servir.
     */
    fun unidadesARemoverNaTroca(
        tipoAtual: TipoMedida,
        tipoNovo: TipoMedida,
        quantidadeUnidadesProprias: Int,
    ): Int = if (tipoAtual != tipoNovo) quantidadeUnidadesProprias else 0

    /**
     * Uma unidade já usada em colheita ou venda pode ter o nome alterado,
     * mas não o fator nem o tipo, para não distorcer o histórico gravado.
     */
    fun podeAlterarConversao(usadaEmLancamentos: Boolean): Boolean = !usadaEmLancamentos
}
