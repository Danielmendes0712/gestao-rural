package br.edu.ifba.gestaorural.data.local

import androidx.room.TypeConverter
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.domain.model.UnidadeArea
import java.time.LocalDate

/** Conversores do Room: LocalDate ↔ Long (epochDay) e enums ↔ String (nome). */
class Converters {

    @TypeConverter
    fun dataParaLong(data: LocalDate?): Long? = data?.toEpochDay()

    @TypeConverter
    fun longParaData(epochDay: Long?): LocalDate? = epochDay?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun tipoMedidaParaTexto(tipo: TipoMedida?): String? = tipo?.name

    @TypeConverter
    fun textoParaTipoMedida(texto: String?): TipoMedida? = texto?.let(TipoMedida::valueOf)

    @TypeConverter
    fun unidadeAreaParaTexto(unidade: UnidadeArea?): String? = unidade?.name

    @TypeConverter
    fun textoParaUnidadeArea(texto: String?): UnidadeArea? = texto?.let(UnidadeArea::valueOf)

    @TypeConverter
    fun categoriaParaTexto(categoria: CategoriaGasto?): String? = categoria?.name

    @TypeConverter
    fun textoParaCategoria(texto: String?): CategoriaGasto? = texto?.let(CategoriaGasto::valueOf)
}
