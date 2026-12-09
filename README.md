# Gestão Rural

Aplicativo Android de gestão produtiva e financeira para agricultores familiares, desenvolvido como Trabalho de Conclusão de Curso (TCC) de Daniel Mendes do Nascimento, no curso de Análise e Desenvolvimento de Sistemas do IFBA.

O aplicativo permite que o produtor saiba **quanto produz, quanto gasta e quanto lucra**, por cultura e no total. Ele funciona **sem internet**: não declara a permissão `INTERNET`, o backup automático do Android está desligado e nenhum dado sai do aparelho.

A especificação completa está em [ESPECIFICACAO.md](ESPECIFICACAO.md). As boas práticas de código, testes, validação de resultados e uso de fontes ficam em [CLAUDE.md](CLAUDE.md).

## Tecnologias e versões

| Item | Versão |
|---|---|
| Kotlin | 2.4.21 |
| Android Gradle Plugin (AGP) | 9.5.2, com Kotlin embutido |
| Gradle (wrapper) | 9.9.2 |
| KSP | 2.3.14 |
| Jetpack Compose (BOM) | 2026.11.01, com Material 3 |
| Navigation Compose | 2.10.2 |
| Room | 2.8.5 |
| Lifecycle (ViewModel Compose) | 2.11.1 |
| Activity Compose | 1.13.0 |
| AndroidX Core KTX | 1.19.1 |
| Kotlin Coroutines e Flow | 1.11.0 |
| JUnit | 4.13.2 |
| AndroidX Test (ext-junit / runner) | 1.3.0 / 1.7.0 |

- `minSdk` 26 (Android 8.0), `targetSdk` 37, `compileSdk` 37.1 (exigido pelo Compose 1.13).
- Bytecode Java 17. O build foi testado com o JDK 25.
- Arquitetura MVVM com camada de repositório e injeção de dependências manual (`AppContainer`).

## Como executar

Pré-requisitos: JDK 17 ou superior e Android SDK. O Android Studio já instala os dois.

1. Abra a pasta do projeto no Android Studio, ou crie um arquivo `local.properties` com o caminho do SDK:
   ```properties
   sdk.dir=/caminho/para/Android/Sdk
   ```
2. Gere o APK de depuração:
   ```bash
   ./gradlew assembleDebug
   ```
   O arquivo é gerado em `app/build/outputs/apk/debug/app-debug.apk`.
3. Com um aparelho ou emulador conectado, instale o app:
   ```bash
   ./gradlew installDebug
   ```

## APK de teste

Gera um APK instalável (assinado com a chave de depuração do Android):

```bash
./gradlew gerarApkTeste
```

O arquivo fica em `app/build/apk-teste/gestao-rural-1.2.1-teste.apk`. Para instalar, copie-o para o celular e abra; se o Android pedir, permita a instalação de apps desta origem. Também é possível instalar pelo cabo com `adb install app/build/apk-teste/gestao-rural-1.2.1-teste.apk`.

## Aparência

O aplicativo tem tema claro e escuro. Por padrão segue o tema do celular (**Automático**); o usuário pode escolher **Claro** ou **Escuro** em Configurações → Aparência. A escolha fica guardada no aparelho.

## Como rodar os testes

Testes unitários (regras de cálculo e formatação, sem Android):

```bash
./gradlew test
```

Testes instrumentados (banco Room em memória). Precisam de um aparelho ou emulador conectado:

```bash
./gradlew connectedAndroidTest
```

Os relatórios ficam em `app/build/reports/tests/`.

Em máquinas com pouca memória, os testes instrumentados podem rodar num celular conectado por USB, sem passar pelo Gradle:

```bash
./gradlew assembleDebug assembleDebugAndroidTest
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w br.edu.ifba.gestaorural.test/androidx.test.runner.AndroidJUnitRunner
```

Se o `adb install` falhar com `INSTALL_FAILED_VERIFICATION_FAILURE`, a análise do Play Protect estourou o tempo (aparece como `Verification task timed out` no `adb logcat`). Encerrar a Play Store costuma resolver, sem desligar a verificação:

```bash
adb shell am force-stop com.android.vending
```

O esquema do banco é exportado pelo Room em `app/schemas/` (versão atual: 2). O teste de migração (`MigracaoTest`) cria um banco da versão 1 com esse esquema e o abre na versão 2.

## Estrutura de pastas

```
app/src/main/java/br/edu/ifba/gestaorural/
├── GestaoRuralApp.kt            // Application, cria o AppContainer
├── AppContainer.kt              // injeção manual de dependências
├── MainActivity.kt
├── data/
│   ├── local/                   // banco Room: AppDatabase, conversores, seed, entity/, dao/
│   └── repository/              // repositórios
├── domain/
│   ├── model/                   // enums e classes de resultado (relatórios)
│   └── calculo/                 // regras de negócio puras (sem Android/Room)
├── ui/
│   ├── theme/                   // cores, tipografia e tema
│   ├── navegacao/               // rotas e estrutura de navegação
│   ├── componentes/             // componentes reutilizáveis
│   ├── inicio/
│   ├── lancamento/              // colheita, venda e gasto
│   ├── culturas/
│   ├── equipamentos/
│   ├── relatorios/
│   └── configuracoes/
└── util/                        // formatação de moeda, data e quantidade

app/src/test/        // testes unitários
app/src/androidTest/ // testes de DAO e repositório com Room em memória e de componentes de interface
```

## Andamento

| Etapa | Conteúdo | Situação |
|---|---|---|
| 1 | Criação do projeto, dependências, tema, navegação vazia, README | Concluída |
| 2 | Camada de dados e `domain/calculo` com testes | Concluída (30 unitários e 15 instrumentados passando) |
| 3 | Primeiro acesso, configurações, áreas, culturas e unidades | Concluída (40 unitários e 30 instrumentados passando) |
| 4 | Início e lançamentos | Concluída (51 unitários e 36 instrumentados passando) |
| 5 | Equipamentos e aviso de manutenção | Concluída (52 unitários e 40 instrumentados passando) |
| 6 | Relatórios e testes finais | Concluída (62 unitários e 42 instrumentados passando) |
| 7 | Revisão de usabilidade, redesign (tema claro/escuro) e APK de teste | Concluída (62 unitários e 42 instrumentados passando) |
| 8 | Correção dos problemas da avaliação heurística: unidade no plural ("200 maços"), aviso "Manutenção atrasada", Desfazer na exclusão de lançamentos, opções de período sempre visíveis nos Relatórios e cartão de primeiros passos no Início | Concluída na versão 1.1.1 (77 unitários e 49 instrumentados passando; cartão de primeiros passos conferido no aparelho com os dados apagados) |
| 9 | Observações do orientador: backup automático do Android desligado; maço como unidade própria de cada cultura ("Quantas unidades tem 1 maço?"), criada já no cadastro da cultura; migração do banco 1 → 2; novos testes de cenário com várias culturas e unidades, valores inválidos e migração | Concluída na versão 1.2.0 (77 unitários e 58 instrumentados passando; migração e cenário 10.1 conferidos no aparelho) |
| 10 | Correção dos problemas da inspeção dos formulários de colheita e venda: unidade concordando com a quantidade digitada ("50 maços"); aviso "Descartar o lançamento?" ao voltar com dados não salvos; unidade própria da cultura mostrada com a equivalência na lista ("maço (6 unidades)"); preço por unidade abaixo do valor da venda ("R$ 2,00 por maço"); unidade do campo sempre visível (o sufixo animado do Material 3 sumia às vezes ao trocar de campo) | Concluída na versão 1.2.1 (79 unitários e 60 instrumentados passando; 28 casos de digitação repetidos no aparelho, nos temas claro e escuro) |

## Testes e critérios de aceite

Resultado da execução em 09/12/2026 (versão 1.2.1), com os testes instrumentados rodando num Samsung Galaxy A73 (Android 16).

| Tipo | Classes | Testes | Resultado |
|---|---|---|---|
| Unitários (`app/src/test`) | 12 | 79 | 79 passaram |
| Instrumentados (`app/src/androidTest`) | 13 | 60 | 60 passaram |

Critérios de aceite (seção 10 da especificação):

| Critério | Como foi verificado | Situação |
|---|---|---|
| Funciona com o modo avião ativado | App fechado e reaberto com o modo avião ligado; navegação do Início aos relatórios | Atendido |
| Manifest sem a permissão `INTERNET` | `aapt dump permissions` no APK final: só a permissão interna do AndroidX | Atendido |
| Backup automático desligado | Teste `ConfiguracaoBackupTest` (falhou antes da correção, com `FLAG_ALLOW_BACKUP` ligado; passa na 1.2.0) | Atendido |
| Todos os testes da seção 9 passam | Tabela acima | Atendido |
| Relatórios batem com o cenário 10.1 | Testes `GeradorRelatorioTest` e `RelatorioRepositoryTest` (passando na 1.2.1) e conferência na tela da versão 1.2.0, com o maço criado como unidade própria da Alface: produção 200 maços; 200 maços/tarefa (459,1/ha); receita R$ 300,00; resultado da Alface R$ 240,00; resultado da propriedade R$ 150,00; preço médio R$ 2,00/maço | Atendido |
| Dados permanecem após fechar e reabrir | App encerrado à força (`am force-stop`) e reaberto com os dados intactos | Atendido |
