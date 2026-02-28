package br.com.up.bibliotecadejogos.database

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

// Classe para buscar "um Jogo COM suas Categorias"
data class JogoComCategorias(
    @Embedded val jogo: Jogo,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = JogoCategoriaCrossRef::class,
            parentColumn = "jogoId",
            entityColumn = "categoriaId"
        )
    )
    val categorias: List<Categoria>
)

// Classe para buscar "uma Categoria COM seus Jogos"
data class CategoriaComJogos(
    @Embedded val categoria: Categoria,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = JogoCategoriaCrossRef::class,
            parentColumn = "categoriaId",
            entityColumn = "jogoId"
        )
    )
    val jogos: List<Jogo>
)