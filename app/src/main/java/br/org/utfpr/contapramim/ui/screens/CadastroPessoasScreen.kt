package br.org.utfpr.contapramim.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.org.utfpr.contapramim.R
import br.org.utfpr.contapramim.data.model.Pessoa
import br.org.utfpr.contapramim.ui.theme.ContaPraMimTheme
import br.org.utfpr.contapramim.ui.viewmodel.CadastroPessoaResultado
import br.org.utfpr.contapramim.ui.viewmodel.ContaPraMimViewModel
import kotlinx.coroutines.launch

@Composable
fun CadastroPessoasScreen(
    viewModel: ContaPraMimViewModel,
    onVoltarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    CadastroPessoasContent(
        nomeInput = viewModel.nomePessoaInput,
        sugestoes = viewModel.sugestoesPessoas,
        pessoasParaRatear = viewModel.pessoasParaRatear,
        snackbarHostState = snackbarHostState,
        onNomeChanged = viewModel::onNomePessoaChanged,
        onSugestaoSelecionada = viewModel::onSugestaoSelecionada,
        onCadastrarClick = {
            val mensagem = when (val resultado = viewModel.cadastrarPessoa()) {
                CadastroPessoaResultado.NomeVazio ->
                    context.getString(R.string.cadastro_erro_nome_vazio)
                is CadastroPessoaResultado.JaCadastrada ->
                    context.getString(R.string.cadastro_erro_ja_cadastrada, resultado.nome)
                is CadastroPessoaResultado.Sucesso ->
                    context.getString(R.string.cadastro_sucesso, resultado.nome)
            }
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(mensagem)
            }
        },
        onRemoverPessoaClick = { pessoa ->
            viewModel.removerPessoaDoRateio(pessoa)
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    context.getString(R.string.cadastro_removida, pessoa.nome)
                )
            }
        },
        onVoltarClick = onVoltarClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastroPessoasContent(
    nomeInput: String,
    sugestoes: List<String>,
    pessoasParaRatear: List<Pessoa>,
    snackbarHostState: SnackbarHostState,
    onNomeChanged: (String) -> Unit,
    onSugestaoSelecionada: (String) -> Unit,
    onCadastrarClick: () -> Unit,
    onRemoverPessoaClick: (Pessoa) -> Unit,
    onVoltarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpandido by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val sugestoesFiltradas = remember(nomeInput, sugestoes) {
        if (nomeInput.isBlank()) {
            emptyList()
        } else {
            sugestoes.filterNot { it.equals(nomeInput.trim(), ignoreCase = true) }
        }
    }
    val exibirDropdown = menuExpandido && sugestoesFiltradas.isNotEmpty()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.cadastro_titulo),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.cadastro_subtitulo),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onVoltarClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.acao_voltar)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = stringResource(R.string.cadastro_label_nome),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        ExposedDropdownMenuBox(
                            expanded = exibirDropdown,
                            onExpandedChange = { menuExpandido = it }
                        ) {
                            OutlinedTextField(
                                value = nomeInput,
                                onValueChange = { texto ->
                                    onNomeChanged(texto)
                                    menuExpandido = texto.isNotBlank()
                                },
                                placeholder = {
                                    Text(text = stringResource(R.string.cadastro_hint_nome))
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.PersonOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        menuExpandido = false
                                        focusManager.clearFocus()
                                        onCadastrarClick()
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(
                                        type = MenuAnchorType.PrimaryEditable,
                                        enabled = true
                                    )
                            )

                            ExposedDropdownMenu(
                                expanded = exibirDropdown,
                                onDismissRequest = { menuExpandido = false }
                            ) {
                                sugestoesFiltradas.forEach { sugestao ->
                                    DropdownMenuItem(
                                        text = { Text(text = sugestao) },
                                        onClick = {
                                            onSugestaoSelecionada(sugestao)
                                            menuExpandido = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                menuExpandido = false
                                focusManager.clearFocus()
                                onCadastrarClick()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.cadastro_btn_cadastrar))
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.cadastro_participantes_titulo),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = pessoasParaRatear.size.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (pessoasParaRatear.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = stringResource(R.string.cadastro_lista_vazia),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(items = pessoasParaRatear, key = { it.id }) { pessoa ->
                    ParticipanteCard(
                        pessoa = pessoa,
                        onRemoverClick = { onRemoverPessoaClick(pessoa) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ParticipanteCard(
    pessoa: Pessoa,
    onRemoverClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iniciais = remember(pessoa.nome) { extrairIniciais(pessoa.nome) }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = iniciais,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Text(
                    text = pessoa.nome,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onRemoverClick) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.acao_remover),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun extrairIniciais(nome: String): String {
    val partes = nome.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        partes.isEmpty() -> "?"
        partes.size == 1 -> partes[0].take(2).uppercase()
        else -> "${partes.first().first()}${partes.last().first()}".uppercase()
    }
}

@Preview(showBackground = true, name = "Cadastro Pessoas - Claro")
@Composable
private fun CadastroPessoasPreviewClaro() {
    ContaPraMimTheme(darkTheme = false) {
        CadastroPessoasContent(
            nomeInput = "Maria",
            sugestoes = listOf("Maria da Silva", "Mariana Souza"),
            pessoasParaRatear = listOf(
                Pessoa(1, "Maria da Silva"),
                Pessoa(2, "José Pereira"),
                Pessoa(3, "Pedro Lima")
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onNomeChanged = {},
            onSugestaoSelecionada = {},
            onCadastrarClick = {},
            onRemoverPessoaClick = {},
            onVoltarClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Cadastro Pessoas - Escuro"
)
@Composable
private fun CadastroPessoasPreviewEscuro() {
    ContaPraMimTheme(darkTheme = true) {
        CadastroPessoasContent(
            nomeInput = "",
            sugestoes = emptyList(),
            pessoasParaRatear = listOf(Pessoa(1, "Maria da Silva")),
            snackbarHostState = remember { SnackbarHostState() },
            onNomeChanged = {},
            onSugestaoSelecionada = {},
            onCadastrarClick = {},
            onRemoverPessoaClick = {},
            onVoltarClick = {}
        )
    }
}
