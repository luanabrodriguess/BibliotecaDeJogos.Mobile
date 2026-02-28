package br.com.up.bibliotecadejogos.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow // Para listas reativas

@Dao
interface CategoriaDao {

    // --- CRUD ---
    @Insert
    suspend fun inserir(categoria: Categoria)

    @Update
    suspend fun atualizar(categoria: Categoria)

    @Delete
    suspend fun deletar(categoria: Categoria)

    // --- Consultas (Read) ---
    @Query("SELECT * FROM categorias ORDER BY nome ASC")
    fun buscarTodas(): Flow<List<Categoria>> // Flow atualiza a UI automaticamente

    @Query("SELECT * FROM categorias WHERE id = :id")
    suspend fun buscarPorId(id: Long): Categoria?
}