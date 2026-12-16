package br.org.utfpr.contapramim.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.org.utfpr.contapramim.R
import br.org.utfpr.contapramim.data.model.Despesa
import br.org.utfpr.contapramim.data.model.Pessoa
import br.org.utfpr.contapramim.domain.RateioCalculator
import br.org.utfpr.contapramim.ui.theme.ContaPraMimTheme
import br.org.utfpr.contapramim.ui.viewmodel.ContaPraMimViewModel
import br.org.utfpr.contapramim.ui.viewmodel.LancarDespesaResultado
import kotlinx.coroutines.launch

@Composable
fun LancarDespesasScreen(
    viewModel: ContaPraMimViewModel,
    onVoltarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    LancarDespesasContent(
        valorInput = viewModel.valorDespesaInput,
        compartilhada = viewModel.despesaCompartilhada,
        paganteSelecionado = viewModel.paganteSelecionado,
        pessoasParaRatear = viewModel.pessoasParaRatear,
        despesas = viewModel.despesas,
        snackbarHostState = snackbarHostState,
        onValorChanged = viewModel::onValorDespesaChanged,
        onCompartilhadaChanged = viewModel::onCompartilhadaChanged,
        onPaganteSelected = viewModel::onPaganteSelected,
        onAdicionarClick = {
            val mensagem = when (val resultado = viewModel.adicionarDespesa()) {
                LancarDespesaResultado.ValorInvalido ->
                    context.getString(R.string.despesa_erro_valor_invalido)
                LancarDespesaResultado.PaganteNaoSelecionado ->
                    context.getString(R.string.despesa_erro_selecione_pagante)
                is LancarDespesaResultado.SucessoCompartilhada ->
                    context.getString(R.string.despesa_sucesso_compartilhada, resultado.valorFormatado)
                is LancarDespesaResultado.SucessoIndividual ->
                    context.getString(
                        R.string.despesa_sucesso_individual,
                        resultado.valorFormatado,
                        resultado.pagante
                    )
            }
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(mensagem)
            }
        },
        onRemoverDespesaClick = viewModel::removerDespesa,
        onVoltarClick = onVoltarClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LancarDespesasContent(
    valorInput: String,
    compartilhada: Boolean,
    paganteSelecionado: String,
    pessoasParaRatear: List<Pessoa>,
    despesas: List<Despesa>,
    snackbarHostState: SnackbarHostState,
    onValorChanged: (String) -> Unit,
    onCompartilhadaChanged: (Boolean) -> Unit,
    onPaganteSelected: (String) -> Unit,
    onAdicionarClick: () -> Unit,
    onRemoverDespesaClick: (Int) -> Unit,
    onVoltarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var spinnerExpandido by remember { mutableStateOf(false) }
    val quemPagaHabilitado = !compartilhada && pessoasParaRatear.isNotEmpty()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.despesa_titulo)) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text(
                text = stringResource(R.string.despesa_label_valor),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = valorInput,
                onValueChange = onValorChanged,
                prefix = { Text(text = "R$ ") },
                placeholder = { Text(text = stringResource(R.string.despesa_hint_valor)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val novoEstado = !compartilhada
                        if (novoEstado) spinnerExpandido = false
                        onCompartilhadaChanged(novoEstado)
                    }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = compartilhada,
                    onCheckedChange = { marcado ->
                        if (marcado) spinnerExpandido = false
                        onCompartilhadaChanged(marcado)
                    }
                )
                Text(
                    text = stringResource(R.string.despesa_compartilhada),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.despesa_label_quem_paga),
                style = MaterialTheme.typography.titleMedium,
                color = if (quemPagaHabilitado) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            val textoSpinner = when {
                pessoasParaRatear.isEmpty() -> stringResource(R.string.despesa_sem_pessoas)
                paganteSelecionado.isBlank() -> stringResource(R.string.despesa_hint_quem_paga)
                else -> paganteSelecionado
            }

            ExposedDropdownMenuBox(
                expanded = spinnerExpandido && quemPagaHabilitado,
                onExpandedChange = {
                    if (quemPagaHabilitado) {
                        spinnerExpandido = it
                    }
                }
            ) {
                OutlinedTextField(
                    value = textoSpinner,
                    onValueChange = {},
                    readOnly = true,
                    enabled = quemPagaHabilitado,
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = spinnerExpandido && quemPagaHabilitado
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            type = MenuAnchorType.PrimaryNotEditable,
                            enabled = quemPagaHabilitado
                        )
                )

                ExposedDropdownMenu(
                    expanded = spinnerExpandido && quemPagaHabilitado,
                    onDismissRequest = { spinnerExpandido = false }
                ) {
                    pessoasParaRatear.forEach { pessoa ->
                        DropdownMenuItem(
                            text = { Text(text = pessoa.nome) },
                            onClick = {
                                onPaganteSelected(pessoa.nome)
                                spinnerExpandido = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onAdicionarClick,
                modifier = Modifier.widthIn(min = 180.dp)
            ) {
                Text(text = stringResource(R.string.despesa_btn_adicionar))
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.despesa_historico_titulo),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (despesas.isEmpty()) {
                Text(
                    text = stringResource(R.string.despesa_lista_vazia),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(items = despesas, key = { it.id }) { despesa ->
                        DespesaRow(
                            despesa = despesa,
                            onRemoverClick = { onRemoverDespesaClick(despesa.id) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun DespesaRow(
    despesa: Despesa,
    onRemoverClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val descricao = if (despesa.compartilhada) {
        stringResource(R.string.despesa_compartilhada)
    } else {
        despesa.pagante.orEmpty()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = RateioCalculator.formatarMoeda(despesa.valor),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = descricao,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Preview(showBackground = true, name = "Lançar Despesas - Claro")
@Composable
private fun LancarDespesasPreviewClaro() {
    ContaPraMimTheme(darkTheme = false) {
        LancarDespesasContent(
            valorInput = "45,00",
            compartilhada = false,
            paganteSelecionado = "Maria da Silva",
            pessoasParaRatear = listOf(
                Pessoa(1, "Maria da Silva"),
                Pessoa(2, "José Pereira"),
                Pessoa(3, "Pedro Lima")
            ),
            despesas = listOf(
                Despesa(1, 45.0, compartilhada = true),
                Despesa(2, 10.0, compartilhada = false, pagante = "José Pereira")
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onValorChanged = {},
            onCompartilhadaChanged = {},
            onPaganteSelected = {},
            onAdicionarClick = {},
            onRemoverDespesaClick = {},
            onVoltarClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Lançar Despesas - Escuro"
)
@Composable
private fun LancarDespesasPreviewEscuro() {
    ContaPraMimTheme(darkTheme = true) {
        LancarDespesasContent(
            valorInput = "15,00",
            compartilhada = true,
            paganteSelecionado = "Maria da Silva",
            pessoasParaRatear = listOf(Pessoa(1, "Maria da Silva")),
            despesas = emptyList(),
            snackbarHostState = remember { SnackbarHostState() },
            onValorChanged = {},
            onCompartilhadaChanged = {},
            onPaganteSelected = {},
            onAdicionarClick = {},
            onRemoverDespesaClick = {},
            onVoltarClick = {}
        )
    }
}
