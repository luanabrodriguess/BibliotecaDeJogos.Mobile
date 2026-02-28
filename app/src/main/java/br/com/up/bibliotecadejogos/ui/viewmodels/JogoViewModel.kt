package br.com.up.bibliotecadejogos.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.up.bibliotecadejogos.MainApplication
import br.com.up.bibliotecadejogos.data.JogosRepository
import br.com.up.bibliotecadejogos.data.remote.JogoAPI
import br.com.up.bibliotecadejogos.database.Categoria
import br.com.up.bibliotecadejogos.database.Jogo
import br.com.up.bibliotecadejogos.database.JogoComCategorias // Importante
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class JogoViewModel(private val repository: JogosRepository) : ViewModel() {

    // --- Listas Principais ---
    val jogos: Flow<List<JogoComCategorias>> = repository.todosJogos
    val todasCategorias: Flow<List<Categoria>> = repository.todasCategorias

    // --- API States ---
    private val _carregandoAPI = MutableStateFlow(false)
    val carregandoAPI = _carregandoAPI.asStateFlow()
    private val _resultadoAPI = MutableStateFlow<JogoAPI?>(null)
    val resultadoAPI = _resultadoAPI.asStateFlow()

    // --- ESTADOS DE EDIÇÃO (Novos!) ---
    // Guarda o jogo que está sendo editado (se houver)
    private val _jogoParaEdicao = MutableStateFlow<JogoComCategorias?>(null)
    val jogoParaEdicao = _jogoParaEdicao.asStateFlow()

    fun carregarJogoParaEdicao(id: Long) {
        viewModelScope.launch {
            _jogoParaEdicao.value = repository.buscarJogoComCategoriasPorId(id)
        }
    }

    // Limpa o estado de edição quando o usuário sai da tela
    fun limparEstadoEdicao() {
        _jogoParaEdicao.value = null
    }

    // --- FUNÇÕES DE CRUD E API ---
    fun buscarJogoOnline(nome: String) {
        viewModelScope.launch {
            _carregandoAPI.value = true
            val jogoEncontrado = repository.buscarJogoNaAPI(nome)
            _resultadoAPI.value = jogoEncontrado
            _carregandoAPI.value = false
        }
    }

    fun limparResultadoAPI() {
        _resultadoAPI.value = null
    }

    // Função para CRIAR um novo jogo
    fun salvarJogo(nome: String, descricao: String, categoriasSelecionadas: List<Categoria>) {
        viewModelScope.launch {
            val novoJogo = Jogo(nome = nome, descricao = descricao, imagemUrl = null)
            val novoJogoId = repository.inserirJogoRetornandoId(novoJogo)

            categoriasSelecionadas.forEach { categoria ->
                repository.associarJogoCategoria(novoJogoId, categoria.id)
            }
        }
    }

    // NOVO: Função para ATUALIZAR um jogo existente
    fun atualizarJogo(
        id: Long,
        nome: String,
        descricao: String,
        categoriasSelecionadas: List<Categoria>
    ) {
        viewModelScope.launch {
            //TODO: manter a imagemUrl se ela já existir
            val jogoAtualizado = Jogo(id = id, nome = nome, descricao = descricao, imagemUrl = null)
            repository.atualizarJogoEAssociacoes(jogoAtualizado, categoriasSelecionadas)
        }
    }

    fun deletarJogo(jogo: Jogo) {
        viewModelScope.launch {
            repository.deletarJogo(jogo)
        }
    }

    // --- Factory ---
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MainApplication)
                val repository = JogosRepository(application.db.jogoDao(), application.db.categoriaDao())
                JogoViewModel(repository)
            }
        }
    }
}