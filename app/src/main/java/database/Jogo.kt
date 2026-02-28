package br.com.up.bibliotecadejogos.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jogos")
data class Jogo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nome: String,
    val descricao: String,
    val imagemUrl: String? // Pode ser nulo, caso o usuário não busque na API
)