package br.com.up.bibliotecadejogos.database

import androidx.room.Entity

// Tabela de Junção para o relacionamento N-para-N
@Entity(tableName = "jogo_categoria_cross_ref", primaryKeys = ["jogoId", "categoriaId"])
data class JogoCategoriaCrossRef(
    val jogoId: Long,
    val categoriaId: Long
)