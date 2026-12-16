package br.org.utfpr.contapramim.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import br.org.utfpr.contapramim.data.db.ContaPraMimDataSource
import br.org.utfpr.contapramim.data.model.Despesa
import br.org.utfpr.contapramim.data.model.Pessoa
import br.org.utfpr.contapramim.domain.RateioCalculator
import br.org.utfpr.contapramim.domain.ResumoRateio

sealed interface CadastroPessoaResultado {
    data object NomeVazio : CadastroPessoaResultado
    data class JaCadastrada(val nome: String) : CadastroPessoaResultado
    data class Sucesso(val nome: String) : CadastroPessoaResultado
}

sealed interface LancarDespesaResultado {
    data object ValorInvalido : LancarDespesaResultado
    data object PaganteNaoSelecionado : LancarDespesaResultado
    data class SucessoCompartilhada(val valorFormatado: String) : LancarDespesaResultado
    data class SucessoIndividual(val valorFormatado: String, val pagante: String) : LancarDespesaResultado
}

class ContaPraMimViewModel(
    private val dataSource: ContaPraMimDataSource
) : ViewModel() {

    // Estado da tela Cadastro de Pessoas
    var nomePessoaInput by mutableStateOf("")
        private set

    var sugestoesPessoas by mutableStateOf<List<String>>(emptyList())
        private set

    var pessoasParaRatear by mutableStateOf<List<Pessoa>>(emptyList())
        private set

    // Estado da tela Lançar Despesas
    var valorDespesaInput by mutableStateOf("")
        private set

    var despesaCompartilhada by mutableStateOf(true)
        private set

    var paganteSelecionado by mutableStateOf("")
        private set

    var despesas by mutableStateOf<List<Despesa>>(emptyList())
        private set

    // Estado da tela Ratear Conta
    var resumoRateio by mutableStateOf(
        ResumoRateio(
            itens = emptyList(),
            totalCompartilhado = 0.0,
            totalIndividual = 0.0,
            totalGeral = 0.0
        )
    )
        private set

    init {
        recarregarDados()
    }

    fun recarregarDados() {
        pessoasParaRatear = dataSource.listarPessoasParaRatear()
        despesas = dataSource.listarDespesas()
        sugestoesPessoas = dataSource.buscarSugestoesPessoas(nomePessoaInput)

        // Mantém seleção válida no Spinner "Quem Paga"
        if (pessoasParaRatear.none { it.nome.equals(paganteSelecionado, ignoreCase = true) }) {
            paganteSelecionado = pessoasParaRatear.firstOrNull()?.nome.orEmpty()
        }

        resumoRateio = RateioCalculator.calcular(pessoasParaRatear, despesas)
    }

    fun onNomePessoaChanged(novoNome: String) {
        val sanitizado = novoNome
            .filterNot { it.isISOControl() }
            .take(MAX_NOME_LENGTH)
        nomePessoaInput = sanitizado
        sugestoesPessoas = dataSource.buscarSugestoesPessoas(sanitizado)
    }

    fun onSugestaoSelecionada(nome: String) {
        nomePessoaInput = nome
        sugestoesPessoas = emptyList()
    }

    fun cadastrarPessoa(): CadastroPessoaResultado {
        val nomeLimpo = nomePessoaInput.trim()
        if (nomeLimpo.isEmpty()) {
            return CadastroPessoaResultado.NomeVazio
        }

        val inseriu = dataSource.cadastrarPessoa(nomeLimpo)
        return if (inseriu) {
            nomePessoaInput = ""
            recarregarDados()
            CadastroPessoaResultado.Sucesso(nomeLimpo)
        } else {
            CadastroPessoaResultado.JaCadastrada(nomeLimpo)
        }
    }

    fun removerPessoaDoRateio(pessoa: Pessoa) {
        dataSource.removerPessoaDoRateio(pessoa)
        recarregarDados()
    }

    fun onValorDespesaChanged(novoValor: String) {
        // Permite apenas dígitos, um separador decimal (vírgula ou ponto),
        // até 7 dígitos na parte inteira e até 2 casas decimais.
        val filtrado = buildString {
            var temSeparador = false
            var digitosInteiros = 0
            var digitosDecimais = 0
            for (ch in novoValor) {
                when {
                    ch.isDigit() && !temSeparador && digitosInteiros < MAX_DIGITOS_INTEIROS -> {
                        digitosInteiros++
                        append(ch)
                    }
                    ch.isDigit() && temSeparador && digitosDecimais < MAX_CASAS_DECIMAIS -> {
                        digitosDecimais++
                        append(ch)
                    }
                    (ch == ',' || ch == '.') && !temSeparador -> {
                        temSeparador = true
                        append(ch)
                    }
                }
            }
        }
        valorDespesaInput = filtrado
    }

    fun onCompartilhadaChanged(compartilhada: Boolean) {
        despesaCompartilhada = compartilhada
        if (!compartilhada && paganteSelecionado.isEmpty()) {
            paganteSelecionado = pessoasParaRatear.firstOrNull()?.nome.orEmpty()
        }
    }

    fun onPaganteSelected(nomePagante: String) {
        paganteSelecionado = nomePagante
    }

    fun adicionarDespesa(): LancarDespesaResultado {
        val valor = RateioCalculator.parseValorMonetario(valorDespesaInput)
            ?: return LancarDespesaResultado.ValorInvalido

        if (!despesaCompartilhada && paganteSelecionado.isBlank()) {
            return LancarDespesaResultado.PaganteNaoSelecionado
        }

        val despesa = Despesa(
            valor = valor,
            compartilhada = despesaCompartilhada,
            pagante = if (despesaCompartilhada) null else paganteSelecionado
        )
        dataSource.inserirDespesa(despesa)
        valorDespesaInput = ""
        recarregarDados()

        val valorFormatado = RateioCalculator.formatarMoeda(valor)
        return if (despesa.compartilhada) {
            LancarDespesaResultado.SucessoCompartilhada(valorFormatado)
        } else {
            LancarDespesaResultado.SucessoIndividual(valorFormatado, paganteSelecionado)
        }
    }

    fun removerDespesa(id: Int) {
        dataSource.removerDespesa(id)
        recarregarDados()
    }

    fun limparRateioAtual() {
        dataSource.limparRateioAtual()
        valorDespesaInput = ""
        nomePessoaInput = ""
        despesaCompartilhada = true
        paganteSelecionado = ""
        recarregarDados()
    }

    companion object {
        const val MAX_NOME_LENGTH = 80
        private const val MAX_DIGITOS_INTEIROS = 7
        private const val MAX_CASAS_DECIMAIS = 2
    }
}

class ContaPraMimViewModelFactory(
    private val dataSource: ContaPraMimDataSource
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ContaPraMimViewModel::class.java)) {
            return ContaPraMimViewModel(dataSource) as T
        }
        throw IllegalArgumentException("ViewModel desconhecida: ${modelClass.name}")
    }
}
