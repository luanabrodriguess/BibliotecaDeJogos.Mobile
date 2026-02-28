package br.com.up.bibliotecadejogos.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// --- MODELOS (Como o JSON vem da internet) ---
data class ResultadoBuscaAPI(
    val results: List<JogoAPI>
)

data class JogoAPI(
    val id: Int,
    val name: String,
    // O JSON usa "background_image", mas queremos chamar de "imagemUrl" no Kotlin
    @SerializedName("background_image")
    val imagemUrl: String?,
    // A RAWG não manda descrição na busca simples, então vamos pegar a data de lançamento como exemplo de dado extra
    val released: String?
)

// --- INTERFACE DA API ---
interface GamesApiService {
    @GET("games")
    suspend fun buscarJogos(
        @Query("key") apiKey: String = "5382458b6f6f4a61b06780872f87c0ad", // <--- COLE SUA CHAVE AQUI DENTRO DAS ASPAS
        @Query("search") query: String,
        @Query("page_size") pageSize: Int = 1 // Só queremos o primeiro resultado para simplificar
    ): ResultadoBuscaAPI
}

// --- OBJETO SINGLETON (Para usar a API no app todo) ---
object RetrofitClient {
    private const val BASE_URL = "https://api.rawg.io/api/"

    val apiService: GamesApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GamesApiService::class.java)
    }
}