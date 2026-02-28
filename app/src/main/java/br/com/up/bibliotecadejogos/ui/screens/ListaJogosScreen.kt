package br.com.up.bibliotecadejogos.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit // 1. IMPORT NOVO (LÁPIS)
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.up.bibliotecadejogos.database.JogoComCategorias
import br.com.up.bibliotecadejogos.ui.viewmodels.JogoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaJogosScreen(
    // 2. MUDANÇA AQUI: A função agora espera um ID (Long?) ou nulo
    onNavegarParaDetalheJogo: (Long?) -> Unit,
    onNavegarParaCategorias: () -> Unit,
    viewModel: JogoViewModel = viewModel(factory = JogoViewModel.Factory)
) {
    val listaDeJogos by viewModel.jogos.collectAsState(initial = emptyList())
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Biblioteca de Jogos") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(onClick = onNavegarParaCategorias) {
                        Icon(Icons.Default.List, contentDescription = "Gerenciar Categorias")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                // 3. MUDANÇA AQUI: Clicar no "+" passa 'null' (para "Novo Jogo")
                onNavegarParaDetalheJogo(null)
            }) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar Jogo")
            }
        }
    ) { innerPadding ->
        if (listaDeJogos.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Sua biblioteca está vazia.")
                Text("Clique no + para adicionar um jogo.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(listaDeJogos) { jogoComCategorias ->
                    ItemJogo(
                        jogoComCats = jogoComCategorias,
                        onDeleteClick = { viewModel.deletarJogo(jogoComCategorias.jogo) },
                        onShareClick = {
                            compartilharJogo(context, jogoComCategorias.jogo.nome)
                        },
                        // 4. MUDANÇA AQUI: Adiciona a ação de editar
                        onEditClick = {
                            onNavegarParaDetalheJogo(jogoComCategorias.jogo.id)
                        }
                    )
                }
            }
        }
    }
}

private fun compartilharJogo(context: Context, nomeJogo: String) {
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, "Ei, dá uma olhada nesse jogo que adicionei na minha biblioteca: $nomeJogo! 🎮")
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Compartilhar jogo via...")
    context.startActivity(shareIntent)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ItemJogo(
    jogoComCats: JogoComCategorias,
    onDeleteClick: () -> Unit,
    onShareClick: () -> Unit,
    onEditClick: () -> Unit // 5. NOVO PARÂMETRO
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Coluna da Esquerda (Textos)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = jogoComCats.jogo.nome,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = jogoComCats.jogo.descricao,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    jogoComCats.categorias.forEach { categoria ->
                        SuggestionChip(
                            onClick = { /* Não faz nada */ },
                            label = { Text(categoria.nome) }
                        )
                    }
                }
            }

            // 6. Coluna da Direita (Botões de Ação)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // NOVO BOTÃO DE EDITAR
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(onClick = onShareClick) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "Compartilhar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Deletar",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}