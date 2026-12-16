package br.org.utfpr.contapramim.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import br.org.utfpr.contapramim.data.model.Despesa
import br.org.utfpr.contapramim.data.model.Pessoa

class DatabaseHandler private constructor(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION),
    ContaPraMimDataSource {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_TODAS_AS_PESSOAS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NOME TEXT NOT NULL UNIQUE COLLATE NOCASE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_PESSOA_PARA_RATEAR (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NOME TEXT NOT NULL UNIQUE COLLATE NOCASE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_DESPESAS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_VALOR REAL NOT NULL,
                $COL_COMPARTILHADA INTEGER NOT NULL,
                $COL_PAGANTE TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DESPESAS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PESSOA_PARA_RATEAR")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TODAS_AS_PESSOAS")
        onCreate(db)
    }

    /**
     * Persiste a pessoa em todasAsPessoas (histórico para AutoComplete)
     * e em pessoaParaRatear (participantes do rateio atual).
     * Retorna false se a pessoa já estiver cadastrada no rateio atual.
     */
    override fun cadastrarPessoa(nome: String): Boolean {
        val nomeLimpo = nome.trim()
        if (nomeLimpo.isEmpty()) return false

        val db = writableDatabase
        db.beginTransaction()
        return try {
            val valoresHistorico = ContentValues().apply {
                put(COL_NOME, nomeLimpo)
            }
            db.insertWithOnConflict(
                TABLE_TODAS_AS_PESSOAS,
                null,
                valoresHistorico,
                SQLiteDatabase.CONFLICT_IGNORE
            )

            val valoresRateio = ContentValues().apply {
                put(COL_NOME, nomeLimpo)
            }
            val rowId = db.insertWithOnConflict(
                TABLE_PESSOA_PARA_RATEAR,
                null,
                valoresRateio,
                SQLiteDatabase.CONFLICT_IGNORE
            )
            db.setTransactionSuccessful()
            rowId != -1L
        } finally {
            db.endTransaction()
        }
    }

    override fun buscarSugestoesPessoas(termo: String): List<String> {
        val db = readableDatabase
        val filtro = termo.trim()
        val sugestoes = mutableListOf<String>()

        val cursor = if (filtro.isEmpty()) {
            db.query(
                TABLE_TODAS_AS_PESSOAS,
                arrayOf(COL_NOME),
                null,
                null,
                null,
                null,
                "$COL_NOME COLLATE NOCASE ASC"
            )
        } else {
            val filtroEscapado = escaparLike(filtro)
            db.query(
                TABLE_TODAS_AS_PESSOAS,
                arrayOf(COL_NOME),
                "$COL_NOME LIKE ? ESCAPE '\\'",
                arrayOf("%$filtroEscapado%"),
                null,
                null,
                "$COL_NOME COLLATE NOCASE ASC"
            )
        }

        cursor.use {
            while (it.moveToNext()) {
                sugestoes.add(it.getString(0))
            }
        }
        return sugestoes
    }

    override fun listarTodasAsPessoas(): List<Pessoa> {
        return listarTabelaPessoas(TABLE_TODAS_AS_PESSOAS)
    }

    override fun listarPessoasParaRatear(): List<Pessoa> {
        return listarTabelaPessoas(TABLE_PESSOA_PARA_RATEAR)
    }

    private fun listarTabelaPessoas(tabela: String): List<Pessoa> {
        val db = readableDatabase
        val lista = mutableListOf<Pessoa>()

        db.query(
            tabela,
            arrayOf(COL_ID, COL_NOME),
            null,
            null,
            null,
            null,
            "$COL_ID ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(
                    Pessoa(
                        id = cursor.getInt(IDX_ID),
                        nome = cursor.getString(IDX_NOME)
                    )
                )
            }
        }
        return lista
    }

    override fun removerPessoaDoRateio(pessoa: Pessoa) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(
                TABLE_PESSOA_PARA_RATEAR,
                "$COL_ID = ?",
                arrayOf(pessoa.id.toString())
            )
            db.delete(
                TABLE_DESPESAS,
                "$COL_COMPARTILHADA = 0 AND $COL_PAGANTE = ? COLLATE NOCASE",
                arrayOf(pessoa.nome)
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun inserirDespesa(despesa: Despesa): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_VALOR, despesa.valor)
            put(COL_COMPARTILHADA, if (despesa.compartilhada) 1 else 0)
            if (despesa.compartilhada) {
                putNull(COL_PAGANTE)
            } else {
                put(COL_PAGANTE, despesa.pagante?.trim())
            }
        }
        return db.insert(TABLE_DESPESAS, null, values)
    }

    override fun listarDespesas(): List<Despesa> {
        val db = readableDatabase
        val despesas = mutableListOf<Despesa>()

        db.query(
            TABLE_DESPESAS,
            arrayOf(COL_ID, COL_VALOR, COL_COMPARTILHADA, COL_PAGANTE),
            null,
            null,
            null,
            null,
            "$COL_ID DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val compartilhada = cursor.getInt(IDX_DESPESA_COMPARTILHADA) == 1
                val pagante = if (cursor.isNull(IDX_DESPESA_PAGANTE)) {
                    null
                } else {
                    cursor.getString(IDX_DESPESA_PAGANTE)
                }
                despesas.add(
                    Despesa(
                        id = cursor.getInt(IDX_ID),
                        valor = cursor.getDouble(IDX_DESPESA_VALOR),
                        compartilhada = compartilhada,
                        pagante = pagante
                    )
                )
            }
        }
        return despesas
    }

    override fun removerDespesa(id: Int) {
        writableDatabase.delete(
            TABLE_DESPESAS,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
    }

    /**
     * Limpa os participantes e despesas do rateio atual,
     * preservando a tabela todasAsPessoas para sugestões futuras.
     */
    override fun limparRateioAtual() {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_DESPESAS, null, null)
            db.delete(TABLE_PESSOA_PARA_RATEAR, null, null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun escaparLike(termo: String): String {
        return termo
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
    }

    companion object {
        private const val DATABASE_NAME = "contapramim.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_TODAS_AS_PESSOAS = "todasAsPessoas"
        const val TABLE_PESSOA_PARA_RATEAR = "pessoaParaRatear"
        const val TABLE_DESPESAS = "Despesas"

        const val COL_ID = "_id"
        const val COL_NOME = "nome"
        const val COL_VALOR = "valor"
        const val COL_COMPARTILHADA = "compartilhada"
        const val COL_PAGANTE = "pagante"

        private const val IDX_ID = 0
        private const val IDX_NOME = 1
        private const val IDX_DESPESA_VALOR = 1
        private const val IDX_DESPESA_COMPARTILHADA = 2
        private const val IDX_DESPESA_PAGANTE = 3

        @Volatile
        private var INSTANCE: DatabaseHandler? = null

        fun getInstance(context: Context): DatabaseHandler {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DatabaseHandler(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}
