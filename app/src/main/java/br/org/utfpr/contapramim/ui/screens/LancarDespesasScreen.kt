package br.org.utfpr.contapramim.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.org.utfpr.contapramim.R
import br.org.utfpr.contapramim.data.model.Despesa
import br.org.utfpr.contapramim.data.model.Pessoa
import br.org.utfpr.contapramim.domain.RateioCalculator
import br.org.utfpr.contapramim.ui.theme.AzulejoPalette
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
                LancarDespesaResultado.SemPessoasCadastradas ->
                    context.getString(R.string.despesa_erro_sem_pessoas)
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
    val escuro = isSystemInDarkTheme()
    val corFundoMesa = if (escuro) AzulejoPalette.FundoMesaEscuro else AzulejoPalette.FundoMesaClaro
    val corPapel = if (escuro) AzulejoPalette.PapelEmentaEscuro else AzulejoPalette.PapelEmentaClaro
    val corAzul = if (escuro) AzulejoPalette.AzulClaro else AzulejoPalette.AzulCobalto
    val corTopo = if (escuro) AzulejoPalette.AzulProfundo else AzulejoPalette.AzulCobalto
    val corDourado = if (escuro) AzulejoPalette.DouradoClaro else AzulejoPalette.Dourado
    val corTinta = if (escuro) AzulejoPalette.TintaEscura else AzulejoPalette.TintaClara

    var spinnerExpandido by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val quemPagaHabilitado = !compartilhada && pessoasParaRatear.isNotEmpty()

    val campoColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = corAzul,
        unfocusedBorderColor = corAzul.copy(alpha = 0.45f),
        disabledBorderColor = corTinta.copy(alpha = 0.22f),
        focusedTextColor = corTinta,
        unfocusedTextColor = corTinta,
        disabledTextColor = corTinta.copy(alpha = 0.45f),
        cursorColor = corAzul,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = corTinta.copy(alpha = 0.04f)
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = corFundoMesa,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.despesa_titulo),
                        fontFamily = FontFamily.Serif,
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
                    containerColor = corTopo,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(6.dp),
                color = corPapel,
                shadowElevation = 6.dp,
                border = BorderStroke(2.dp, corAzul)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    FaixaAzulejoPortugues(
                        corAzul = corTopo,
                        corFundo = if (escuro) Color(0xFF1F2B40) else Color.White,
                        corDourado = corDourado
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                            .border(
                                width = 1.dp,
                                color = corDourado.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(3.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "✦  ❖  ✦",
                                    color = corDourado,
                                    fontSize = 13.sp,
                                    letterSpacing = 4.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.despesa_ementa_cabecalho),
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    letterSpacing = 2.5.sp,
                                    color = corAzul,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = stringResource(R.string.despesa_ementa_subtitulo),
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 12.sp,
                                    color = corTinta.copy(alpha = 0.75f),
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            DivisorOrnamental(corLinha = corDourado)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = stringResource(R.string.despesa_label_valor),
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = corTinta
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = valorInput,
                                onValueChange = onValorChanged,
                                prefix = {
                                    Text(
                                        text = "R$ ",
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        color = corAzul
                                    )
                                },
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.despesa_hint_valor),
                                        fontFamily = FontFamily.Serif
                                    )
                                },
                                textStyle = TextStyle(
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 16.sp
                                ),
                                singleLine = true,
                                shape = RoundedCornerShape(6.dp),
                                colors = campoColors,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        onAdicionarClick()
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val novoEstado = !compartilhada
                                        if (novoEstado) spinnerExpandido = false
                                        onCompartilhadaChanged(novoEstado)
                                    }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = compartilhada,
                                    onCheckedChange = { marcado ->
                                        if (marcado) spinnerExpandido = false
                                        onCompartilhadaChanged(marcado)
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = corAzul,
                                        uncheckedColor = corAzul.copy(alpha = 0.7f),
                                        checkmarkColor = if (escuro) AzulejoPalette.AzulProfundo else Color.White
                                    )
                                )
                                Text(
                                    text = stringResource(R.string.despesa_compartilhada),
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 15.sp,
                                    color = corTinta
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = stringResource(R.string.despesa_label_quem_paga),
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = if (quemPagaHabilitado) corTinta else corTinta.copy(alpha = 0.45f)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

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
                                    textStyle = TextStyle(
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 15.sp
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = campoColors,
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
                                            text = {
                                                Text(
                                                    text = pessoa.nome,
                                                    fontFamily = FontFamily.Serif
                                                )
                                            },
                                            onClick = {
                                                onPaganteSelected(pessoa.nome)
                                                spinnerExpandido = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    spinnerExpandido = false
                                    focusManager.clearFocus()
                                    onAdicionarClick()
                                },
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = corTopo,
                                    contentColor = Color.White
                                ),
                                border = BorderStroke(1.dp, corDourado),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestaurantMenu,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.despesa_btn_adicionar),
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            DivisorOrnamental(corLinha = corDourado)
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = stringResource(R.string.despesa_historico_titulo),
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = corAzul,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            if (despesas.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.despesa_lista_vazia),
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.sp,
                                    color = corTinta.copy(alpha = 0.65f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                )
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    despesas.forEach { despesa ->
                                        ItemEmentaRow(
                                            despesa = despesa,
                                            corTinta = corTinta,
                                            corAzul = corAzul,
                                            corDourado = corDourado,
                                            onRemoverClick = { onRemoverDespesaClick(despesa.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    FaixaAzulejoPortugues(
                        corAzul = corTopo,
                        corFundo = if (escuro) Color(0xFF1F2B40) else Color.White,
                        corDourado = corDourado
                    )
                }
            }
        }
    }
}

@Composable
private fun FaixaAzulejoPortugues(
    corAzul: Color,
    corFundo: Color,
    corDourado: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
            .background(corFundo)
    ) {
        if (size.height <= 0f || size.width <= 0f) return@Canvas
        val tamanhoAzulejo = size.height
        val quantidade = (size.width / tamanhoAzulejo).toInt() + 1

        for (i in 0 until quantidade) {
            val left = i * tamanhoAzulejo
            val cx = left + tamanhoAzulejo / 2f
            val cy = tamanhoAzulejo / 2f
            val r = tamanhoAzulejo * 0.36f

            drawRect(
                color = corAzul.copy(alpha = 0.28f),
                topLeft = Offset(left, 0f),
                size = Size(tamanhoAzulejo, tamanhoAzulejo),
                style = Stroke(width = 1.2f)
            )

            val losango = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r, cy)
                close()
            }
            drawPath(path = losango, color = corAzul)

            drawCircle(
                color = corFundo,
                radius = r * 0.42f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = corDourado,
                radius = r * 0.18f,
                center = Offset(cx, cy)
            )

            val canto = tamanhoAzulejo * 0.14f
            drawCircle(color = corAzul, radius = canto, center = Offset(left, 0f))
            drawCircle(color = corAzul, radius = canto, center = Offset(left + tamanhoAzulejo, 0f))
            drawCircle(color = corAzul, radius = canto, center = Offset(left, tamanhoAzulejo))
            drawCircle(color = corAzul, radius = canto, center = Offset(left + tamanhoAzulejo, tamanhoAzulejo))
        }
    }
}

@Composable
private fun DivisorOrnamental(corLinha: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = corLinha.copy(alpha = 0.6f)
        )
        Text(
            text = "  ◆  ",
            color = corLinha,
            fontSize = 10.sp
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = corLinha.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun ItemEmentaRow(
    despesa: Despesa,
    corTinta: Color,
    corAzul: Color,
    corDourado: Color,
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
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = descricao,
            fontFamily = FontFamily.Serif,
            fontStyle = if (despesa.compartilhada) FontStyle.Normal else FontStyle.Italic,
            fontSize = 14.sp,
            color = corTinta,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
                .padding(horizontal = 8.dp)
        ) {
            drawLine(
                color = corDourado.copy(alpha = 0.7f),
                start = Offset(0f, size.height * 0.75f),
                end = Offset(size.width, size.height * 0.75f),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 6f), 0f)
            )
        }

        Text(
            text = RateioCalculator.formatarMoeda(despesa.valor),
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = corAzul
        )

        IconButton(
            onClick = onRemoverClick,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = stringResource(R.string.acao_remover),
                tint = corTinta.copy(alpha = 0.55f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "Lançar Despesas - Menu Português Claro")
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
                Despesa(2, 15.0, compartilhada = true),
                Despesa(3, 10.0, compartilhada = false, pagante = "José Pereira")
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
    name = "Lançar Despesas - Menu Português Escuro"
)
@Composable
private fun LancarDespesasPreviewEscuro() {
    ContaPraMimTheme(darkTheme = true) {
        LancarDespesasContent(
            valorInput = "15,00",
            compartilhada = true,
            paganteSelecionado = "Maria da Silva",
            pessoasParaRatear = listOf(Pessoa(1, "Maria da Silva")),
            despesas = listOf(Despesa(1, 45.0, compartilhada = true)),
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
