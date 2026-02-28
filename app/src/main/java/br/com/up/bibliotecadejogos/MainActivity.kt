package br.com.up.bibliotecadejogos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import br.com.up.bibliotecadejogos.ui.AppNavigation // Importe nosso mapa!
import br.com.up.bibliotecadejogos.ui.theme.BibliotecaDeJogosTheme // Importe seu tema

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BibliotecaDeJogosTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Aqui está a mudança:
                    // Chamamos o AppNavigation, que controla todas as telas
                    AppNavigation()
                }
            }
        }
    }
}