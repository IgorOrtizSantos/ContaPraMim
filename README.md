# ContaPraMim

Aplicativo Android desenvolvido em Kotlin como trabalho final da disciplina **Android Aplicado** (Pós-Graduação em Programação para Dispositivos Móveis — UTFPR Campus Pato Branco).

O aplicativo auxilia na partilha de contas em refeições coletivas, permitindo dividir igualmente despesas compartilhadas entre todos os participantes e somar despesas individuais apenas para quem as consumiu.

## Funcionalidades

- **Menu Principal:** navegação central com visual moderno para *Cadastro de Pessoas*, *Lançar Despesas* e *Ratear Conta*, exibindo contadores em tempo real do rateio atual.
- **Cadastro de Pessoas:** campo com autocomplete em tempo real consultando o histórico salvo na tabela `todasAsPessoas`, inclusão do participante no rateio atual (`pessoaParaRatear`) e lista com avatares de iniciais.
- **Lançar Despesas:** interface inspirada em ementa de restaurante português (azulejos desenhados em `Canvas`, borda dupla e tipografia serifada) para registro de valor monetário (teclado decimal), marcação de *Despesa Compartilhada* (desabilitando automaticamente o seletor *Quem Paga*) ou seleção do pagante individual na tabela `Despesas`.
- **Ratear Conta:** interface de cupom/nota fiscal (papel térmico com bordas serrilhadas e código de barras em `Canvas` e fonte monoespaçada) exibindo o valor final por pessoa no formato `Nome - R$ XX,XX`, resumo de totais e opção **Novo Rateio** (que limpa participantes e despesas atuais preservando `todasAsPessoas` para sugestões futuras).

### Exemplo de cálculo

Com 3 participantes (**Maria da Silva**, **José Pereira** e **Pedro Lima**), jantar compartilhado de **R$ 45,00**, bebida compartilhada de **R$ 15,00** e bebida individual de **R$ 10,00** para José Pereira:

- Total compartilhado: R$ 60,00 / 3 = **R$ 20,00** por pessoa
- Resultado exibido:
  - `Maria da Silva - R$ 20,00`
  - `José Pereira - R$ 30,00`
  - `Pedro Lima - R$ 20,00`

## Tecnologias e Arquitetura

- **Kotlin** + **Jetpack Compose** (Material 3 com suporte a modo claro/escuro e `@Preview`)
- **Arquitetura MVVM** (`ViewModel` com estado reativo `mutableStateOf` e encapsulamento `private set`)
- **Jetpack Navigation Compose** (Single Activity com `NavController`, `NavHost` e transições animadas)
- **SQLite** com `SQLiteOpenHelper`, padrão **Singleton** (`@Volatile` + `synchronized`) e transações **ACID**

## Segurança e Boas Práticas

O aplicativo segue práticas defensivas alinhadas ao **OWASP MASVS** para aplicações Android:

- **Proteção de Armazenamento Local (MASVS-STORAGE):**
  - `android:allowBackup="false"` no `AndroidManifest.xml`, impedindo extração do banco SQLite via backup automático ou ADB.
  - Exclusão explícita de `database` e `sharedpref` em `backup_rules.xml` e `data_extraction_rules.xml` (`cloud-backup` e `device-transfer`).
  - Ausência total de logs (`Log.*` / `println`) para evitar vazamento de dados no Logcat.
- **Prevenção contra SQL Injection e Integridade ACID:**
  - Todas as consultas e gravações no SQLite utilizam `ContentValues` e placeholders parametrizados (`?` com `selectionArgs`), sem concatenação de entrada do usuário em SQL.
  - Escape explícito dos caracteres curinga `\`, `%` e `_` na busca de autocomplete (`LIKE ? ESCAPE '\'`).
  - Operações multi-tabela (`cadastrarPessoa`, `removerPessoaDoRateio` e `limparRateioAtual`) protegidas por transações explícitas (`beginTransaction` / `setTransactionSuccessful` / `endTransaction`).
- **Validação e Sanitização de Entradas:**
  - Nomes sanitizados removendo caracteres de controle (`isISOControl`) e limitados a 80 caracteres.
  - Valores monetários restritos a dígitos, um separador decimal, até 2 casas decimais e validação `Double.isFinite()` com limite máximo definido (`R$ 1.000.000,00`), prevenindo `NaN`, `Infinity` ou overflow.
  - Proteções contra dimensões nulas/zero nos componentes gráficos `Canvas`.
- **Menor Privilégio e Superfície Mínima de Ataque:**
  - Nenhuma permissão de sistema declarada no manifesto (nem acesso à rede/`INTERNET`).
  - Nenhum `Service`, `BroadcastReceiver`, `ContentProvider` ou `WebView` exposto; apenas `MainActivity` possui `android:exported="true"` por exigência do `LAUNCHER`.
- **Cadeia de Suprimentos e Build Segura:**
  - `RepositoriesMode.FAIL_ON_PROJECT_REPOS` no `settings.gradle.kts`, restringindo resolução apenas aos repositórios oficiais (`google()`, `mavenCentral()` e `gradlePluginPortal()`).
  - Dependências de runtime compostas exclusivamente por bibliotecas oficiais **AndroidX/Jetpack**, **Google** e **JetBrains/Kotlin** (ferramentas de inspeção `ui-tooling` isoladas em `debugImplementation`).
  - Otimização/R8 habilitada na build `release`.
  - Nenhum segredo, token, keystore ou caminho local versionado no repositório Git.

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
