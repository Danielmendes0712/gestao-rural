package br.edu.ifba.gestaorural.data.repository

import android.content.Context
import androidx.core.content.edit
import br.edu.ifba.gestaorural.domain.model.ModoTema
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Preferências simples do aplicativo, guardadas no próprio aparelho (SharedPreferences).
 * Começa em [ModoTema.AUTOMATICO], seguindo o tema do aparelho.
 */
class PreferenciasRepository(context: Context) {

    private val preferencias = context.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE)

    private val _modoTema = MutableStateFlow(lerModoTema())
    val modoTema: StateFlow<ModoTema> = _modoTema.asStateFlow()

    fun definirModoTema(modo: ModoTema) {
        preferencias.edit { putString(CHAVE_MODO_TEMA, modo.name) }
        _modoTema.value = modo
    }

    private fun lerModoTema(): ModoTema =
        preferencias.getString(CHAVE_MODO_TEMA, null)
            ?.let { nome -> ModoTema.entries.firstOrNull { it.name == nome } }
            ?: ModoTema.AUTOMATICO

    private companion object {
        const val ARQUIVO = "preferencias"
        const val CHAVE_MODO_TEMA = "modo_tema"
    }
}
