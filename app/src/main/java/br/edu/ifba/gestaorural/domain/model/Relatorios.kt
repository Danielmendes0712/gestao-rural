package br.edu.ifba.gestaorural.domain.model

/** Dados de uma cultura necessários para o relatório (sem dependência do Room). */
data class CulturaParaRelatorio(
    val id: Long,
    val nome: String,
    val ativa: Boolean,
    val unidadePadraoNome: String,
    val fatorUnidadePadrao: Double,
    val areaNome: String? = null,
    /** Tamanho da área em m²; nulo se a cultura não tem área ou a área não tem tamanho. */
    val areaM2: Double? = null,
)

/** Relatório de uma cultura no período. Quantidades na unidade padrão; dinheiro em centavos. */
data class RelatorioCultura(
    val culturaId: Long,
    val nome: String,
    val ativa: Boolean,
    val unidadePadraoNome: String,
    val areaNome: String?,
    val producao: Double,
    /** Nula quando a área não foi informada (regra 5). */
    val produtividade: Produtividade?,
    val receitaCentavos: Long,
    val gastosDiretosCentavos: Long,
    val resultadoCentavos: Long,
    val quantidadeVendida: Double,
    /** Centavos por unidade padrão; nulo sem vendas (regra 11). */
    val precoMedioCentavos: Long?,
)

/** Relatório da propriedade no período. */
data class RelatorioPropriedade(
    val receitaCentavos: Long,
    /** Só categorias com gasto, na ordem do enum. */
    val gastosPorCategoria: Map<CategoriaGasto, Long>,
    val gastosDiretosCentavos: Long,
    val gastosGeraisCentavos: Long,
    val gastoTotalCentavos: Long,
    val resultadoCentavos: Long,
)

data class Relatorio(
    val periodo: Periodo,
    val propriedade: RelatorioPropriedade,
    val culturas: List<RelatorioCultura>,
)
