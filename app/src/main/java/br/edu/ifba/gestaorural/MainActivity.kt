package br.edu.ifba.gestaorural

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifba.gestaorural.ui.navegacao.NavegacaoApp
import br.edu.ifba.gestaorural.ui.theme.GestaoRuralTema
import br.edu.ifba.gestaorural.ui.theme.usarTemaEscuro

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferencias = (application as GestaoRuralApp).container.preferenciasRepository
        enableEdgeToEdge()
        setContent {
            val modo by preferencias.modoTema.collectAsStateWithLifecycle()
            val escuro = usarTemaEscuro(modo)

            // Ícones da barra de status e de navegação acompanham o tema escolhido no app.
            DisposableEffect(escuro) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { escuro },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { escuro },
                )
                onDispose {}
            }

            GestaoRuralTema(temaEscuro = escuro) {
                NavegacaoApp()
            }
        }
    }
}
