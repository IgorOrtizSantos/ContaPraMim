package br.org.utfpr.contapramim.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.org.utfpr.contapramim.R
import br.org.utfpr.contapramim.data.model.RateioItem
import br.org.utfpr.contapramim.domain.RateioCalculator
import br.org.utfpr.contapramim.domain.ResumoRateio
import br.org.utfpr.contapramim.ui.theme.ContaPraMimTheme
import br.org.utfpr.contapramim.ui.viewmodel.ContaPraMimViewModel
import kotlinx.coroutines.launch

@Composable
fun RatearContaScreen(
    viewModel: ContaPraMimViewModel,
    onVoltarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    RatearContaContent(
        resumo = viewModel.resumoRateio,
        snackbarHostState = snackbarHostState,
        onConfirmarNovoRateio = {
            viewModel.limparRateioAtual()
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    context.getString(R.string.rateio_limpo_sucesso)
                )
            }
        },
        onVoltarClick = onVoltarClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatearContaContent(
    resumo: ResumoRateio,
    snackbarHostState: SnackbarHostState,
    onConfirmarNovoRateio: () -> Unit,
    onVoltarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var exibirDialogLimpar by remember { mutableStateOf(false) }

    if (exibirDialogLimpar) {
        AlertDialog(
            onDismissRequest = { exibirDialogLimpar = false },
            title = { Text(text = stringResource(R.string.rateio_dialog_titulo)) },
            text = { Text(text = stringResource(R.string.rateio_dialog_mensagem)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        exibirDialogLimpar = false
                        onConfirmarNovoRateio()
                    }
                ) {
                    Text(text = stringResource(R.string.rateio_dialog_confirmar))
                }
            },
            dismissButton = {
                TextButton(onClick = { exibirDialogLimpar = false }) {
                    Text(text = stringResource(R.string.rateio_dialog_cancelar))
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.rateio_titulo)) },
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
            if (resumo.itens.isEmpty()) {
                Text(
                    text = stringResource(R.string.rateio_lista_vazia),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(items = resumo.itens, key = { it.nome }) { item ->
                            RateioPessoaRow(item = item)
                            HorizontalDivider()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.rateio_total_conta,
                                RateioCalculator.formatarMoeda(resumo.totalGeral)
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(
                                R.string.rateio_compartilhado_resumo,
                                RateioCalculator.formatarMoeda(resumo.totalCompartilhado)
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(
                                R.string.rateio_especifico_resumo,
                                RateioCalculator.formatarMoeda(resumo.totalIndividual)
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = { exibirDialogLimpar = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(text = stringResource(R.string.rateio_btn_novo))
                }
            }
        }
    }
}

@Composable
private fun RateioPessoaRow(
    item: RateioItem,
    modifier: Modifier = Modifier
) {
    val linhaPrincipal = "${item.nome} - ${RateioCalculator.formatarMoeda(item.valorTotal)}"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = linhaPrincipal,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (item.valorIndividual > 0.0) {
            Text(
                text = "Compartilhado: ${RateioCalculator.formatarMoeda(item.valorCompartilhado)} + Individual: ${RateioCalculator.formatarMoeda(item.valorIndividual)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, name = "Ratear Conta - Claro")
@Composable
private fun RatearContaPreviewClaro() {
    ContaPraMimTheme(darkTheme = false) {
        RatearContaContent(
            resumo = ResumoRateio(
                itens = listOf(
                    RateioItem("Maria da Silva", 20.0, 20.0, 0.0),
                    RateioItem("José Pereira", 30.0, 20.0, 10.0),
                    RateioItem("Pedro Lima", 20.0, 20.0, 0.0)
                ),
                totalCompartilhado = 60.0,
                totalIndividual = 10.0,
                totalGeral = 70.0
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onConfirmarNovoRateio = {},
            onVoltarClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Ratear Conta - Escuro"
)
@Composable
private fun RatearContaPreviewEscuro() {
    ContaPraMimTheme(darkTheme = true) {
        RatearContaContent(
            resumo = ResumoRateio(
                itens = listOf(
                    RateioItem("Maria da Silva", 20.0, 20.0, 0.0),
                    RateioItem("José Pereira", 30.0, 20.0, 10.0),
                    RateioItem("Pedro Lima", 20.0, 20.0, 0.0)
                ),
                totalCompartilhado = 60.0,
                totalIndividual = 10.0,
                totalGeral = 70.0
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onConfirmarNovoRateio = {},
            onVoltarClick = {}
        )
    }
}
