package br.com.up.bibliotecadejogos

import android.app.Application
import androidx.room.Room
import br.com.up.bibliotecadejogos.database.AppDatabase

// Esta classe roda antes de qualquer coisa no seu app.
// É o lugar perfeito para criar o banco de dados.
class MainApplication : Application() {

    // Criação do banco de dados de forma "preguiçosa" (só cria quando precisar)
    val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "biblioteca_jogos.db"
        ).build()
    }
}