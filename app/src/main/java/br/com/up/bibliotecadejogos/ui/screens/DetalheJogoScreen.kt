package br.com.up.bibliotecadejogos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.up.bibliotecadejogos.database.Categoria
import br.com.up.bibliotecadejogos.ui.viewmodels.JogoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalheJogoScreen(
    jogoId: Long?, // Pode ser nulo (Novo Jogo) ou ter um ID (Editar)
    onVoltar: () -> Unit,
    viewModel: JogoViewModel = viewModel(factory = JogoViewModel.Factory)
) {
    // Define se estamos em modo de Edição ou Criação
    val isEditing = jogoId != null

    // --- Estados locais para os campos de texto ---
    var nomeJogo by remember { mutableStateOf("") }
    var descricaoJogo by remember { mutableStateOf("") }

    // --- Estados da API e do Banco ---
    val todasCategorias by viewModel.todasCategorias.collectAsState(initial = emptyList())
    val categoriasSelecionadas = remember { mutableStateListOf<Categoria>() }
    val carregando by viewModel.carregandoAPI.collectAsState()
    val resultadoAPI by viewModel.resultadoAPI.collectAsState()
    val jogoParaEdicao by viewModel.jogoParaEdicao.collectAsState()

    // --- LÓGICA DE CARREGAMENTO (EDIÇÃO) ---
    LaunchedEffect(key1 = jogoId) {
        if (isEditing) {
            // 1. Se estamos editando, manda o ViewModel carregar o jogo
            viewModel.carregarJogoParaEdicao(jogoId!!)
        } else {
            // 2. Se é um jogo novo, limpa qualquer lixo de edição anterior
            viewModel.limparEstadoEdicao()
        }
    }

    // --- EFEITO: Preenche os campos quando o jogo para edição é carregado ---
    LaunchedEffect(key1 = jogoParaEdicao) {
        jogoParaEdicao?.let { jogoComCats ->
            nomeJogo = jogoComCats.jogo.nome
            descricaoJogo = jogoComCats.jogo.descricao
            categoriasSelecionadas.clear()
            categoriasSelecionadas.addAll(jogoComCats.categorias)
        }
    }

    // --- EFEITO: Preenche os campos quando a API retorna (só no modo de criação) ---
    LaunchedEffect(key1 = resultadoAPI) {
        if (!isEditing) { // Só preenche da API se for um Jogo Novo
            resultadoAPI?.let { jogoEncontrado ->
                nomeJogo = jogoEncontrado.name
                descricaoJogo = "Lançado em: ${jogoEncontrado.released ?: "Data desconhecida"}"
                viewModel.limparResultadoAPI()
            }
        }
    }

    // Limpa o estado de edição quando o usuário sai da tela
    DisposableEffect(key1 = Unit) {
        onDispose {
            viewModel.limparEstadoEdicao()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                // O título muda se for "Novo Jogo" ou "Editar Jogo"
                title = { Text(if (isEditing) "Editar Jogo" else "Novo Jogo") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // --- CAMPO NOME + BOTÃO DE BUSCA ---
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = nomeJogo,
                    onValueChange = { nomeJogo = it },
                    label = { Text("Nome do Jogo") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                // Botão de busca só aparece se for um Jogo Novo
                if (!isEditing) {
                    OutlinedButton(
                        onClick = { if (nomeJogo.isNotBlank()) viewModel.buscarJogoOnline(nomeJogo) },
                        enabled = !carregando
                    ) {
                        if (carregando) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        } else {
                            Icon(Icons.Default.Search, contentDescription = "Buscar Online")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = descricaoJogo,
                onValueChange = { descricaoJogo = it },
                label = { Text("Descrição (ou Data de Lançamento)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )
            Spacer(modifier = Modifier.height(16.dp))

            // --- SELEÇÃO DE CATEGORIAS ---
            Text("Selecione as Categorias:", style = MaterialTheme.typography.titleMedium)
            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                items(todasCategorias) { categoria ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            // Verifica se a categoria está na nossa lista de selecionadas
                            checked = categoriasSelecionadas.any { it.id == categoria.id },
                            onCheckedChange = { isChecked ->
                                if (isChecked) {
                                    categoriasSelecionadas.add(categoria)
                                } else {
                                    categoriasSelecionadas.removeIf { it.id == categoria.id }
                                }
                            }
                        )
                        Text(text = categoria.nome)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- BOTÃO SALVAR (AGORA É INTELIGENTE) ---
            Button(
                onClick = {
                    if (nomeJogo.isNotBlank()) {
                        if (isEditing) {
                            // Chama a função de ATUALIZAR
                            viewModel.atualizarJogo(
                                id = jogoId!!,
                                nome = nomeJogo,
                                descricao = descricaoJogo,
                                categoriasSelecionadas = categoriasSelecionadas.toList()
                            )
                        } else {
                            // Chama a função de SALVAR NOVO
                            viewModel.salvarJogo(
                                nome = nomeJogo,
                                descricao = descricaoJogo,
                                categoriasSelecionadas = categoriasSelecionadas.toList()
                            )
                        }
                        onVoltar() // Volta para a lista em ambos os casos
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = nomeJogo.isNotBlank() && !carregando
            ) {
                Text(if (isEditing) "ATUALIZAR" else "SALVAR JOGO")
            }
        }
    }
}