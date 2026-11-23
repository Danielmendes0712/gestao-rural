package br.edu.ifba.gestaorural

import android.app.Application

/**
 * Classe Application do aplicativo.
 * Cria o [AppContainer] uma única vez, para que todas as telas usem as mesmas dependências.
 */
class GestaoRuralApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
