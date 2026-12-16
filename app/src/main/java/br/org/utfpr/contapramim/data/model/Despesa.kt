package br.org.utfpr.contapramim.data.model

data class Despesa(
    val id: Int = 0,
    val valor: Double,
    val compartilhada: Boolean,
    val pagante: String? = null
)
