package br.com.up.bibliotecadejogos.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.up.bibliotecadejogos.MainApplication
import br.com.up.bibliotecadejogos.data.JogosRepository
import br.com.up.bibliotecadejogos.database.Categoria
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CategoriaViewModel(private val repository: JogosRepository) : ViewModel() {

    // Esta é a lista que a tela vai "observar".
    // Ela vem direto do banco de dados através do repositório.
    val categorias: Flow<List<Categoria>> = repository.todasCategorias

    // Função para salvar uma nova categoria
    fun salvarCategoria(nome: String) {
        // "viewModelScope.launch" significa: faça isso em segundo plano (sem travar a tela)
        viewModelScope.launch {
            repository.inserirCategoria(Categoria(nome = nome))
        }
    }

    // Função para deletar
    fun deletarCategoria(categoria: Categoria) {
        viewModelScope.launch {
            repository.deletarCategoria(categoria)
        }
    }

    // --- FÁBRICA DO VIEWMODEL ---
    // Isso é necessário porque nosso ViewModel precisa receber o Repositório como parâmetro.
    // É um código meio "padrão" do Android moderno.
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                // Pega a aplicação "MainApplication" que criamos
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MainApplication)
                // Pega o repositório
                val repository = JogosRepository(application.db.jogoDao(), application.db.categoriaDao())
                // Cria o ViewModel com o repositório
                CategoriaViewModel(repository)
            }
        }
    }
}