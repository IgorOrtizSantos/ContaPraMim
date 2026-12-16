# ContaPraMim

Aplicativo Android desenvolvido em Kotlin como trabalho final da disciplina **Android Aplicado** (Pós-Graduação em Programação para Dispositivos Móveis — UTFPR Campus Pato Branco).

O aplicativo auxilia na partilha de contas em refeições coletivas, permitindo dividir igualmente despesas compartilhadas entre todos os participantes e somar despesas individuais apenas para quem as consumiu.

## Funcionalidades

- **Menu Principal:** navegação central para *Cadastro de Pessoas*, *Lançar Despesas* e *Ratear Conta*.
- **Cadastro de Pessoas:** campo com autocomplete em tempo real consultando o histórico salvo na tabela `todasAsPessoas` e inclusão do participante no rateio atual (`pessoaParaRatear`).
- **Lançar Despesas:** registro de valor monetário (teclado decimal), marcação de *Despesa Compartilhada* (desabilitando automaticamente o seletor *Quem Paga*) ou seleção do pagante individual, persistido na tabela `Despesas`.
- **Ratear Conta:** exibição do valor final a pagar por pessoa no formato `Nome - R$ XX,XX`, resumo dos totais e opção **Novo Rateio** (que limpa participantes e despesas atuais preservando `todasAsPessoas` para sugestões futuras).

### Exemplo de cálculo

Com 3 participantes (**Maria da Silva**, **José Pereira** e **Pedro Lima**), jantar compartilhado de **R$ 45,00**, bebida compartilhada de **R$ 15,00** e bebida individual de **R$ 10,00** para José Pereira:

- Total compartilhado: R$ 60,00 / 3 = **R$ 20,00** por pessoa
- Resultado exibido:
  - `Maria da Silva - R$ 20,00`
  - `José Pereira - R$ 30,00`
  - `Pedro Lima - R$ 20,00`

## Tecnologias e Arquitetura

- **Kotlin** + **Jetpack Compose** (Material 3 com tema claro/escuro e `@Preview`)
- **Arquitetura MVVM** (`ViewModel` com estado reativo `mutableStateOf` e encapsulamento `private set`)
- **Jetpack Navigation Compose** (Single Activity com `NavController`, `NavHost` e transições animadas)
- **SQLite** com `SQLiteOpenHelper`, padrão **Singleton** (`@Volatile` + `synchronized`), consultas parametrizadas, escape de curingas em `LIKE` e transações **ACID**
- **Segurança de armazenamento:** `android:allowBackup="false"` e exclusão de banco de dados nas regras de backup/extração

## Estrutura do Projeto

```text
app/src/main/java/br/org/utfpr/contapramim/
├── MainActivity.kt
├── data/
│   ├── db/
│   │   ├── ContaPraMimDataSource.kt
│   │   └── DatabaseHandler.kt
│   └── model/
│       ├── Despesa.kt
│       ├── Pessoa.kt
│       └── RateioItem.kt
├── domain/
│   └── RateioCalculator.kt
└── ui/
    ├── navigation/
    │   ├── AppRoutes.kt
    │   └── ContaPraMimNavHost.kt
    ├── screens/
    │   ├── CadastroPessoasScreen.kt
    │   ├── LancarDespesasScreen.kt
    │   ├── MenuPrincipalScreen.kt
    │   └── RatearContaScreen.kt
    ├── theme/
    │   └── ContaPraMimTheme.kt
    └── viewmodel/
        └── ContaPraMimViewModel.kt
```

## Banco de Dados (SQLite)

Arquivo `contapramim.db` com as três tabelas:

| Tabela | Colunas | Finalidade |
| :--- | :--- | :--- |
| `todasAsPessoas` | `_id`, `nome` | Histórico de pessoas cadastradas usado no autocomplete |
| `pessoaParaRatear` | `_id`, `nome` | Pessoas participantes do rateio atual |
| `Despesas` | `_id`, `valor`, `compartilhada`, `pagante` | Despesas compartilhadas e individuais do rateio atual |

## Como Executar

1. Abra o projeto no **Android Studio** e aguarde a sincronização do Gradle.
2. Execute o módulo `app` em um emulador ou dispositivo físico (Android 13 / API 33+).
3. Para rodar os testes unitários via terminal:

```bash
./gradlew testDebugUnitTest
```
