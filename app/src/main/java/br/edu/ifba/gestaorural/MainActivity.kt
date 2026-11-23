package br.edu.ifba.gestaorural

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.edu.ifba.gestaorural.ui.navegacao.NavegacaoApp
import br.edu.ifba.gestaorural.ui.theme.GestaoRuralTema

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GestaoRuralTema {
                NavegacaoApp()
            }
        }
    }
}
