package br.org.utfpr.contapramim.data.db

import br.org.utfpr.contapramim.data.model.Despesa
import br.org.utfpr.contapramim.data.model.Pessoa

interface ContaPraMimDataSource {
    fun cadastrarPessoa(nome: String): Boolean
    fun buscarSugestoesPessoas(termo: String): List<String>
    fun listarTodasAsPessoas(): List<Pessoa>
    fun listarPessoasParaRatear(): List<Pessoa>
    fun removerPessoaDoRateio(pessoa: Pessoa)
    fun inserirDespesa(despesa: Despesa): Long
    fun listarDespesas(): List<Despesa>
    fun removerDespesa(id: Int)
    fun limparRateioAtual()
}
