package br.org.utfpr.contapramim.domain

import br.org.utfpr.contapramim.data.model.Despesa
import br.org.utfpr.contapramim.data.model.Pessoa
import br.org.utfpr.contapramim.data.model.RateioItem
import java.util.Locale

data class ResumoRateio(
    val itens: List<RateioItem>,
    val totalCompartilhado: Double,
    val totalIndividual: Double,
    val totalGeral: Double
)

object RateioCalculator {

    private val localeBr = Locale.forLanguageTag("pt-BR")

    fun calcular(pessoas: List<Pessoa>, despesas: List<Despesa>): ResumoRateio {
        if (pessoas.isEmpty()) {
            return ResumoRateio(
                itens = emptyList(),
                totalCompartilhado = 0.0,
                totalIndividual = 0.0,
                totalGeral = 0.0
            )
        }

        val totalCompartilhado = despesas
            .filter { it.compartilhada }
            .sumOf { it.valor }

        val cotaCompartilhada = totalCompartilhado / pessoas.size

        val despesasIndividuais = despesas.filter { !it.compartilhada }

        val itens = pessoas.map { pessoa ->
            val valorIndividual = despesasIndividuais
                .filter { it.pagante.equals(pessoa.nome, ignoreCase = true) }
                .sumOf { it.valor }

            RateioItem(
                nome = pessoa.nome,
                valorTotal = cotaCompartilhada + valorIndividual,
                valorCompartilhado = cotaCompartilhada,
                valorIndividual = valorIndividual
            )
        }

        val totalIndividual = itens.sumOf { it.valorIndividual }

        return ResumoRateio(
            itens = itens,
            totalCompartilhado = totalCompartilhado,
            totalIndividual = totalIndividual,
            totalGeral = totalCompartilhado + totalIndividual
        )
    }

    fun formatarMoeda(valor: Double): String {
        return String.format(localeBr, "R$ %.2f", valor)
    }

    const val VALOR_MAXIMO_DESPESA = 1_000_000.0

    fun parseValorMonetario(texto: String): Double? {
        val limpo = texto.trim().replace(",", ".")
        if (limpo.isEmpty()) return null
        return limpo.toDoubleOrNull()?.takeIf {
            it.isFinite() && it > 0.0 && it <= VALOR_MAXIMO_DESPESA
        }
    }
}
