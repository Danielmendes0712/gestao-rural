package br.edu.ifba.gestaorural.ui.componentes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ifba.gestaorural.AppContainer
import br.edu.ifba.gestaorural.GestaoRuralApp

/**
 * Cria ViewModels recebendo o [AppContainer] (injeção manual).
 * Dentro do bloco é possível chamar createSavedStateHandle() para ler argumentos da rota.
 */
inline fun <reified VM : ViewModel> fabricaViewModel(
    crossinline criar: CreationExtras.(AppContainer) -> VM,
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GestaoRuralApp
        criar(app.container)
    }
}
