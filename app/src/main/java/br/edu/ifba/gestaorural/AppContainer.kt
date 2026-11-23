package br.edu.ifba.gestaorural

import android.content.Context
import br.edu.ifba.gestaorural.data.local.AppDatabase

/**
 * Injeção manual de dependências.
 * O banco é criado na primeira vez que for usado. Os repositórios entram na etapa 3.
 */
class AppContainer(private val context: Context) {

    val banco: AppDatabase by lazy { AppDatabase.criar(context) }
}
