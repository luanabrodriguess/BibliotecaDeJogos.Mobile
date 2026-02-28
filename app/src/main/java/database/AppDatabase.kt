package br.com.up.bibliotecadejogos.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Jogo::class, Categoria::class, JogoCategoriaCrossRef::class],
    version = 1 // Mude para 2 se fizer alterações na estrutura futuramente
)
abstract class AppDatabase : RoomDatabase() {

    // O Room vai implementar estes métodos para nós
    abstract fun jogoDao(): JogoDao
    abstract fun categoriaDao(): CategoriaDao

    // Padrão "Singleton" para garantir que só exista UMA instância do banco
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "biblioteca_jogos_db" // Nome do arquivo do banco
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}