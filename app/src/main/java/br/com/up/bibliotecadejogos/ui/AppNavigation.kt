package br.com.up.bibliotecadejogos.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType // 1. IMPORT NOVO
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument // 2. IMPORT NOVO
import br.com.up.bibliotecadejogos.ui.screens.DetalheCategoriaScreen
import br.com.up.bibliotecadejogos.ui.screens.DetalheJogoScreen
import br.com.up.bibliotecadejogos.ui.screens.ListaCategoriasScreen
import br.com.up.bibliotecadejogos.ui.screens.ListaJogosScreen

// Define os "links" (rotas) do nosso app
object AppRoutes {
    const val LISTA_JOGOS = "lista_jogos"
    // 3. ROTA ATUALIZADA: Agora aceita um argumento opcional "id"
    // Se id = -1, é "Novo Jogo". Se id = 5, é "Editar Jogo 5".
    const val DETALHE_JOGO = "detalhe_jogo?id={id}"
    const val LISTA_CATEGORIAS = "lista_categorias"
    const val DETALHE_CATEGORIA = "detalhe_categoria"

    // 4. FUNÇÃO AUXILIAR: Facilita a criação da rota correta
    fun rotaParaDetalheJogo(id: Long? = null): String {
        return "detalhe_jogo?id=${id ?: -1L}" // Envia -1 como padrão se o ID for nulo
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.LISTA_JOGOS
    ) {
        // --- Tela 1: Lista de Jogos ---
        composable(AppRoutes.LISTA_JOGOS) {
            ListaJogosScreen(
                // 5. ATUALIZADO: Agora passa o ID (ou nulo)
                onNavegarParaDetalheJogo = { idDoJogo ->
                    navController.navigate(AppRoutes.rotaParaDetalheJogo(idDoJogo))
                },
                onNavegarParaCategorias = {
                    navController.navigate(AppRoutes.LISTA_CATEGORIAS)
                }
            )
        }

        // --- Tela 2: Detalhe (Add/Edit) Jogo ---
        // 6. ATUALIZADO: Define o argumento e o tipo
        composable(
            route = AppRoutes.DETALHE_JOGO,
            arguments = listOf(navArgument("id") {
                type = NavType.LongType
                defaultValue = -1L // O valor padrão se nenhum ID for passado
            })
        ) { backStackEntry ->
            // 7. Pega o ID que veio pela rota
            val jogoId = backStackEntry.arguments?.getLong("id") ?: -1L

            DetalheJogoScreen(
                // 8. Passa o ID para a tela (ou nulo se for -1L)
                jogoId = if (jogoId == -1L) null else jogoId,
                onVoltar = {
                    navController.popBackStack()
                }
            )
        }

        // --- Tela 3: Lista de Categorias ---
        composable(AppRoutes.LISTA_CATEGORIAS) {
            ListaCategoriasScreen(
                onNavegarParaDetalheCategoria = {
                    navController.navigate(AppRoutes.DETALHE_CATEGORIA)
                },
                onVoltar = {
                    navController.popBackStack()
                }
            )
        }

        // --- Tela 4: Detalhe (Add/Edit) Categoria ---
        composable(AppRoutes.DETALHE_CATEGORIA) {
            DetalheCategoriaScreen(
                onVoltar = {
                    navController.popBackStack()
                }
            )
        }
    }
}