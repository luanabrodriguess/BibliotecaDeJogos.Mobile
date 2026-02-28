package br.com.up.bibliotecadejogos.data

import androidx.room.Transaction // ADICIONE ESTE IMPORT
import br.com.up.bibliotecadejogos.data.remote.JogoAPI
import br.com.up.bibliotecadejogos.data.remote.RetrofitClient
import br.com.up.bibliotecadejogos.database.Categoria
import br.com.up.bibliotecadejogos.database.CategoriaDao
import br.com.up.bibliotecadejogos.database.Jogo
import br.com.up.bibliotecadejogos.database.JogoCategoriaCrossRef
import br.com.up.bibliotecadejogos.database.JogoComCategorias
import br.com.up.bibliotecadejogos.database.JogoDao
import kotlinx.coroutines.flow.Flow

class JogosRepository(
    private val jogoDao: JogoDao,
    private val categoriaDao: CategoriaDao
) {

    // --- CATEGORIAS ---
    val todasCategorias: Flow<List<Categoria>> = categoriaDao.buscarTodas()

    suspend fun inserirCategoria(categoria: Categoria) {
        categoriaDao.inserir(categoria)
    }

    suspend fun deletarCategoria(categoria: Categoria) {
        categoriaDao.deletar(categoria)
    }

    // --- JOGOS ---
    val todosJogos: Flow<List<JogoComCategorias>> = jogoDao.buscarJogosComCategorias()

    suspend fun inserirJogo(jogo: Jogo) {
        jogoDao.inserirJogo(jogo)
    }

    suspend fun deletarJogo(jogo: Jogo) {
        jogoDao.deletarJogo(jogo)
    }

    // --- ASSOCIAÇÕES ---
    suspend fun inserirJogoRetornandoId(jogo: Jogo): Long {
        return jogoDao.inserirJogo(jogo)
    }

    suspend fun associarJogoCategoria(jogoId: Long, categoriaId: Long) {
        jogoDao.inserirAssociacao(JogoCategoriaCrossRef(jogoId, categoriaId))
    }

    // --- API ---
    suspend fun buscarJogoNaAPI(nome: String): JogoAPI? {
        return try {
            val resposta = RetrofitClient.apiService.buscarJogos(query = nome)
            resposta.results.firstOrNull()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // --- FUNÇÕES DE EDIÇÃO (Novas!) ---

    suspend fun buscarJogoComCategoriasPorId(id: Long): JogoComCategorias? {
        return jogoDao.buscarJogoComCategoriasPorId(id)
    }

    // Garante que todas as operações (Update, Delete, Insert)
    // aconteçam juntas. Se uma falhar, o banco desfaz tudo.
    @Transaction
    suspend fun atualizarJogoEAssociacoes(jogo: Jogo, categorias: List<Categoria>) {
        // 1. Atualiza os dados básicos (nome, descrição)
        jogoDao.atualizarJogo(jogo)

        // 2. Limpa todas as associações de categoria antigas
        jogoDao.limparAssociacoesPorJogo(jogo.id)

        // 3. Adiciona as novas associações (as que vieram da tela)
        categorias.forEach { categoria ->
            jogoDao.inserirAssociacao(JogoCategoriaCrossRef(jogo.id, categoria.id))
        }
    }
}