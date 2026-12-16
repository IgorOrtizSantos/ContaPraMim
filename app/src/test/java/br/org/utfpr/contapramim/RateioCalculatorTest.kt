package br.org.utfpr.contapramim

import br.org.utfpr.contapramim.data.db.ContaPraMimDataSource
import br.org.utfpr.contapramim.data.model.Despesa
import br.org.utfpr.contapramim.data.model.Pessoa
import br.org.utfpr.contapramim.domain.RateioCalculator
import br.org.utfpr.contapramim.ui.viewmodel.CadastroPessoaResultado
import br.org.utfpr.contapramim.ui.viewmodel.ContaPraMimViewModel
import br.org.utfpr.contapramim.ui.viewmodel.LancarDespesaResultado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RateioCalculatorTest {

    @Test
    fun `exemplo da avaliacao calcula valores corretos para Maria Jose e Pedro`() {
        val pessoas = listOf(
            Pessoa(1, "Maria da Silva"),
            Pessoa(2, "José Pereira"),
            Pessoa(3, "Pedro Lima")
        )
        val despesas = listOf(
            Despesa(1, valor = 45.0, compartilhada = true, pagante = null),
            Despesa(2, valor = 15.0, compartilhada = true, pagante = null),
            Despesa(3, valor = 10.0, compartilhada = false, pagante = "José Pereira")
        )

        val resumo = RateioCalculator.calcular(pessoas, despesas)

        assertEquals(60.0, resumo.totalCompartilhado, 0.001)
        assertEquals(10.0, resumo.totalIndividual, 0.001)
        assertEquals(70.0, resumo.totalGeral, 0.001)

        assertEquals(3, resumo.itens.size)
        assertEquals("Maria da Silva", resumo.itens[0].nome)
        assertEquals(20.0, resumo.itens[0].valorTotal, 0.001)
        assertEquals("R$ 20,00", RateioCalculator.formatarMoeda(resumo.itens[0].valorTotal))

        assertEquals("José Pereira", resumo.itens[1].nome)
        assertEquals(30.0, resumo.itens[1].valorTotal, 0.001)
        assertEquals("R$ 30,00", RateioCalculator.formatarMoeda(resumo.itens[1].valorTotal))

        assertEquals("Pedro Lima", resumo.itens[2].nome)
        assertEquals(20.0, resumo.itens[2].valorTotal, 0.001)
        assertEquals("R$ 20,00", RateioCalculator.formatarMoeda(resumo.itens[2].valorTotal))
    }

    @Test
    fun `quando nao ha pessoas o resumo retorna vazio`() {
        val despesas = listOf(Despesa(1, 50.0, compartilhada = true))
        val resumo = RateioCalculator.calcular(emptyList(), despesas)

        assertTrue(resumo.itens.isEmpty())
        assertEquals(0.0, resumo.totalGeral, 0.001)
    }

    @Test
    fun `parseValorMonetario aceita virgula e ponto e rejeita valores invalidos ou acima do limite`() {
        assertEquals(45.5, RateioCalculator.parseValorMonetario("45,50")!!, 0.001)
        assertEquals(15.0, RateioCalculator.parseValorMonetario("15.00")!!, 0.001)
        assertEquals(1_000_000.0, RateioCalculator.parseValorMonetario("1000000")!!, 0.001)
        assertNull(RateioCalculator.parseValorMonetario(""))
        assertNull(RateioCalculator.parseValorMonetario("0"))
        assertNull(RateioCalculator.parseValorMonetario("-10"))
        assertNull(RateioCalculator.parseValorMonetario("1000000.01"))
        assertNull(RateioCalculator.parseValorMonetario("Infinity"))
        assertNull(RateioCalculator.parseValorMonetario("NaN"))
    }

    @Test
    fun `ViewModel sanitiza nome e limita casas decimais do valor`() {
        val viewModel = ContaPraMimViewModel(FakeContaPraMimDataSource())

        viewModel.onNomePessoaChanged("Maria\n\t" + "a".repeat(120))
        assertEquals(ContaPraMimViewModel.MAX_NOME_LENGTH, viewModel.nomePessoaInput.length)
        assertTrue(viewModel.nomePessoaInput.none { it.isISOControl() })

        viewModel.onValorDespesaChanged("123,4567")
        assertEquals("123,45", viewModel.valorDespesaInput)
    }

    @Test
    fun `fluxo completo da ViewModel preserva historico de autocomplete ao limpar rateio`() {
        val fakeDb = FakeContaPraMimDataSource()
        val viewModel = ContaPraMimViewModel(fakeDb)

        // 1. Cadastra Maria, José e Pedro
        viewModel.onNomePessoaChanged("Maria da Silva")
        assertTrue(viewModel.cadastrarPessoa() is CadastroPessoaResultado.Sucesso)

        viewModel.onNomePessoaChanged("Maria da Silva")
        assertTrue(viewModel.cadastrarPessoa() is CadastroPessoaResultado.JaCadastrada)

        viewModel.onNomePessoaChanged("José Pereira")
        assertTrue(viewModel.cadastrarPessoa() is CadastroPessoaResultado.Sucesso)

        viewModel.onNomePessoaChanged("Pedro Lima")
        assertTrue(viewModel.cadastrarPessoa() is CadastroPessoaResultado.Sucesso)

        // 2. Lança despesas compartilhadas (45 + 15) e individual (10 para José)
        viewModel.onValorDespesaChanged("45,00")
        viewModel.onCompartilhadaChanged(true)
        assertTrue(viewModel.adicionarDespesa() is LancarDespesaResultado.SucessoCompartilhada)

        viewModel.onValorDespesaChanged("15.00")
        viewModel.onCompartilhadaChanged(true)
        assertTrue(viewModel.adicionarDespesa() is LancarDespesaResultado.SucessoCompartilhada)

        viewModel.onValorDespesaChanged("10,00")
        viewModel.onCompartilhadaChanged(false)
        viewModel.onPaganteSelected("José Pereira")
        assertTrue(viewModel.adicionarDespesa() is LancarDespesaResultado.SucessoIndividual)

        // 3. Verifica rateio calculado
        val itens = viewModel.resumoRateio.itens
        assertEquals(20.0, itens.first { it.nome == "Maria da Silva" }.valorTotal, 0.001)
        assertEquals(30.0, itens.first { it.nome == "José Pereira" }.valorTotal, 0.001)
        assertEquals(20.0, itens.first { it.nome == "Pedro Lima" }.valorTotal, 0.001)

        // 4. Novo rateio limpa pessoaParaRatear e Despesas, mantendo todasAsPessoas para autocomplete
        viewModel.limparRateioAtual()
        assertTrue(viewModel.pessoasParaRatear.isEmpty())
        assertTrue(viewModel.despesas.isEmpty())

        viewModel.onNomePessoaChanged("Mar")
        assertEquals(listOf("Maria da Silva"), viewModel.sugestoesPessoas)
    }

    private class FakeContaPraMimDataSource : ContaPraMimDataSource {
        private var nextId = 1
        private val todasAsPessoas = mutableListOf<Pessoa>()
        private val pessoasParaRatear = mutableListOf<Pessoa>()
        private val despesas = mutableListOf<Despesa>()

        override fun cadastrarPessoa(nome: String): Boolean {
            val limpo = nome.trim()
            if (todasAsPessoas.none { it.nome.equals(limpo, ignoreCase = true) }) {
                todasAsPessoas.add(Pessoa(nextId++, limpo))
            }
            if (pessoasParaRatear.any { it.nome.equals(limpo, ignoreCase = true) }) {
                return false
            }
            pessoasParaRatear.add(Pessoa(nextId++, limpo))
            return true
        }

        override fun buscarSugestoesPessoas(termo: String): List<String> {
            val filtro = termo.trim()
            return todasAsPessoas
                .map { it.nome }
                .filter { filtro.isEmpty() || it.contains(filtro, ignoreCase = true) }
                .sorted()
        }

        override fun listarTodasAsPessoas(): List<Pessoa> = todasAsPessoas.toList()

        override fun listarPessoasParaRatear(): List<Pessoa> = pessoasParaRatear.toList()

        override fun removerPessoaDoRateio(pessoa: Pessoa) {
            pessoasParaRatear.removeAll { it.id == pessoa.id }
            despesas.removeAll { !it.compartilhada && it.pagante.equals(pessoa.nome, ignoreCase = true) }
        }

        override fun inserirDespesa(despesa: Despesa): Long {
            val id = nextId++
            despesas.add(despesa.copy(id = id))
            return id.toLong()
        }

        override fun listarDespesas(): List<Despesa> = despesas.toList()

        override fun removerDespesa(id: Int) {
            despesas.removeAll { it.id == id }
        }

        override fun limparRateioAtual() {
            despesas.clear()
            pessoasParaRatear.clear()
        }
    }
}
