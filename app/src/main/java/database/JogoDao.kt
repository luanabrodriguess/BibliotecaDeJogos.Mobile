package br.com.up.bibliotecadejogos.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface JogoDao {

    // --- CRUD Jogo (Pessoa 1) ---
    @Insert
    suspend fun inserirJogo(jogo: Jogo): Long // Retorna o ID do jogo inserido

    @Update
    suspend fun atualizarJogo(jogo: Jogo)

    @Delete
    suspend fun deletarJogo(jogo: Jogo)

    @Query("SELECT * FROM jogos ORDER BY nome ASC")
    fun buscarTodosJogos(): Flow<List<Jogo>>

    @Query("SELECT * FROM jogos WHERE id = :id")
    suspend fun buscarJogoPorId(id: Long): Jogo?

    // --- Relacionamentos (Pessoa 2) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirAssociacao(crossRef: JogoCategoriaCrossRef)

    @Query("DELETE FROM jogo_categoria_cross_ref WHERE jogoId = :jogoId AND categoriaId = :categoriaId")
    suspend fun removerAssociacao(jogoId: Long, categoriaId: Long)

    @Transaction
    @Query("SELECT * FROM jogos")
    fun buscarJogosComCategorias(): Flow<List<JogoComCategorias>>

    // --- FUNÇÕES NOVAS PARA EDIÇÃO ---

    // 1. Busca um jogo específico com suas categorias (para a tela de edição)
    @Transaction
    @Query("SELECT * FROM jogos WHERE id = :id")
    suspend fun buscarJogoComCategoriasPorId(id: Long): JogoComCategorias?

    // 2. Limpa todas as categorias de um jogo (para podermos salvar as novas)
    @Query("DELETE FROM jogo_categoria_cross_ref WHERE jogoId = :jogoId")
    suspend fun limparAssociacoesPorJogo(jogoId: Long)
}