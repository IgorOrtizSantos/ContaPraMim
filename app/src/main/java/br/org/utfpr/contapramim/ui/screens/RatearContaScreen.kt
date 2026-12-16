package br.org.utfpr.contapramim.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.org.utfpr.contapramim.R
import br.org.utfpr.contapramim.data.model.RateioItem
import br.org.utfpr.contapramim.domain.RateioCalculator
import br.org.utfpr.contapramim.domain.ResumoRateio
import br.org.utfpr.contapramim.ui.theme.ContaPraMimTheme
import br.org.utfpr.contapramim.ui.theme.NotaFiscalPalette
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
    val escuro = isSystemInDarkTheme()
    val corFundoMesa = if (escuro) NotaFiscalPalette.FundoMesaEscuro else NotaFiscalPalette.FundoMesaClaro
    val corPapel = if (escuro) NotaFiscalPalette.PapelEscuro else NotaFiscalPalette.PapelClaro
    val corTinta = if (escuro) NotaFiscalPalette.TintaEscuro else NotaFiscalPalette.TintaClaro
    val corTintaSecundaria = if (escuro) {
        NotaFiscalPalette.TintaSecundariaEscuro
    } else {
        NotaFiscalPalette.TintaSecundariaClaro
    }
    val corTraco = if (escuro) NotaFiscalPalette.TracoEscuro else NotaFiscalPalette.TracoClaro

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
        containerColor = corFundoMesa,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.rateio_titulo),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            if (resumo.itens.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = corPapel,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = stringResource(R.string.rateio_lista_vazia),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        color = corTintaSecundaria,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    BordaSerrilhadaRecibo(
                        corPapel = corPapel,
                        apontarParaCima = true
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(corPapel)
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.rateio_nota_estabelecimento),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                letterSpacing = 2.sp,
                                color = corTinta
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.rateio_nota_subtitulo),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = corTintaSecundaria,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        LinhaTracejadaNota(corTraco = corTraco)
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = stringResource(R.string.rateio_nota_cabecalho_itens),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = corTintaSecundaria,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        LinhaTracejadaNota(corTraco = corTraco)
                        Spacer(modifier = Modifier.height(6.dp))

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            items(items = resumo.itens, key = { it.nome }) { item ->
                                RateioNotaItemRow(
                                    item = item,
                                    corTinta = corTinta,
                                    corTintaSecundaria = corTintaSecundaria,
                                    corTraco = corTraco
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        LinhaTracejadaNota(corTraco = corTraco)
                        Spacer(modifier = Modifier.height(10.dp))

                        LinhaResumoNota(
                            rotulo = stringResource(R.string.rateio_nota_compartilhado),
                            valor = RateioCalculator.formatarMoeda(resumo.totalCompartilhado),
                            corTinta = corTintaSecundaria,
                            destaque = false
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinhaResumoNota(
                            rotulo = stringResource(R.string.rateio_nota_individual),
                            valor = RateioCalculator.formatarMoeda(resumo.totalIndividual),
                            corTinta = corTintaSecundaria,
                            destaque = false
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinhaResumoNota(
                            rotulo = stringResource(R.string.rateio_nota_total),
                            valor = RateioCalculator.formatarMoeda(resumo.totalGeral),
                            corTinta = corTinta,
                            destaque = true
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        LinhaTracejadaNota(corTraco = corTraco)
                        Spacer(modifier = Modifier.height(12.dp))

                        CodigoBarrasRecibo(
                            corBarra = corTinta.copy(alpha = 0.82f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(34.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = stringResource(R.string.rateio_nota_obrigado),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            color = corTintaSecundaria,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }

                    BordaSerrilhadaRecibo(
                        corPapel = corPapel,
                        apontarParaCima = false
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = { exibirDialogLimpar = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.rateio_btn_novo),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun RateioNotaItemRow(
    item: RateioItem,
    corTinta: Color,
    corTintaSecundaria: Color,
    corTraco: Color,
    modifier: Modifier = Modifier
) {
    val linhaPrincipal = "${item.nome} - ${RateioCalculator.formatarMoeda(item.valorTotal)}"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = linhaPrincipal,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = corTinta
        )
        if (item.valorIndividual > 0.0) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "  COMP: ${RateioCalculator.formatarMoeda(item.valorCompartilhado)} | INDIV: ${RateioCalculator.formatarMoeda(item.valorIndividual)}",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = corTintaSecundaria
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinhaTracejadaNota(corTraco = corTraco.copy(alpha = 0.45f))
    }
}

@Composable
private fun LinhaResumoNota(
    rotulo: String,
    valor: String,
    corTinta: Color,
    destaque: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = rotulo,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (destaque) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (destaque) 15.sp else 12.sp,
            color = corTinta
        )
        Text(
            text = valor,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (destaque) FontWeight.Bold else FontWeight.Medium,
            fontSize = if (destaque) 16.sp else 13.sp,
            color = corTinta
        )
    }
}

@Composable
private fun LinhaTracejadaNota(
    corTraco: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        drawLine(
            color = corTraco,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
    }
}

@Composable
private fun BordaSerrilhadaRecibo(
    corPapel: Color,
    apontarParaCima: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val larguraDente = 18.dp.toPx()
        val quantidade = (size.width / larguraDente).toInt().coerceAtLeast(1)
        val passo = size.width / quantidade

        val path = Path().apply {
            if (apontarParaCima) {
                moveTo(0f, size.height)
                for (i in 0 until quantidade) {
                    val xInicio = i * passo
                    lineTo(xInicio + passo / 2f, 0f)
                    lineTo(xInicio + passo, size.height)
                }
                close()
            } else {
                moveTo(0f, 0f)
                for (i in 0 until quantidade) {
                    val xInicio = i * passo
                    lineTo(xInicio + passo / 2f, size.height)
                    lineTo(xInicio + passo, 0f)
                }
                close()
            }
        }
        drawPath(path = path, color = corPapel)
    }
}

@Composable
private fun CodigoBarrasRecibo(
    corBarra: Color,
    modifier: Modifier = Modifier
) {
    val padrao = remember {
        listOf(
            2, 1, 1, 3, 1, 2, 1, 1, 2, 2, 1, 3, 1, 1, 2, 1,
            3, 1, 2, 1, 1, 2, 3, 1, 1, 2, 1, 2, 1, 3, 1, 1, 2
        )
    }
    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val totalUnidades = padrao.sum().toFloat()
        val larguraUnidade = size.width / totalUnidades
        var x = 0f

        padrao.forEachIndexed { indice, peso ->
            val largura = peso * larguraUnidade
            if (indice % 2 == 0) {
                drawRect(
                    color = corBarra,
                    topLeft = Offset(x, 0f),
                    size = Size(largura, size.height)
                )
            }
            x += largura
        }
    }
}

@Preview(showBackground = true, name = "Ratear Conta - Nota Fiscal Claro")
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
    name = "Ratear Conta - Nota Fiscal Escuro"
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
