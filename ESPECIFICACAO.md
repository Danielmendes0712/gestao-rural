# Especificação do Projeto: Aplicativo de Gestão Produtiva e Financeira Rural

Documento de especificação para desenvolvimento do aplicativo do Trabalho de Conclusão de Curso (TCC) de Daniel Mendes do Nascimento, curso de Análise e Desenvolvimento de Sistemas, IFBA.

Este documento é a referência principal do projeto. Em caso de dúvida ou conflito, pergunte antes de decidir.

---

## 1. Regras de trabalho (leia antes de qualquer ação)

1. Antes de criar, alterar ou excluir arquivos, apresente o **plano de atualização**: quais arquivos serão afetados, o motivo e a explicação da solução. Aguarde a aprovação.
2. Não faça alterações que não foram solicitadas.
3. Mantenha a estrutura de pastas definida na seção 5. Não reorganize pastas sem autorização.
4. Peça autorização antes de adicionar qualquer dependência externa que não esteja listada na seção 4.
5. Peça autorização antes de qualquer `commit`, `merge`, `push` ou abertura de pull request.
6. Trabalhe um módulo por vez, na ordem da seção 11. Ao final de cada módulo, rode os testes e informe o resultado.
7. Código, nomes de classes e comentários em **português**, exceto termos técnicos consagrados (ViewModel, Repository, DAO, Entity).
8. Textos exibidos ao usuário ficam em `strings.xml`, em português do Brasil.

---

## 2. Contexto

O aplicativo atende **agricultores familiares de baixa renda** que hoje não registram produção, gastos nem vendas, e guardam essas informações "de memória". O levantamento com produtores mostrou que:

- a propriedade tem cerca de 2,5 hectares e produz muitas culturas ao mesmo tempo (hortaliças, frutas, mandioca, milho, cacau, ovos e outras);
- a produção é medida de formas diferentes: quilo, arroba, saca, unidade, dúzia, maço, cacho;
- várias culturas produzem de forma contínua, sem uma "safra" única;
- há gastos gerais da propriedade (energia das bombas, água, funcionários) e gastos de uma cultura específica (insumos);
- há poucos equipamentos (bomba d'água, roçadeira, arado pequeno);
- **o sinal de internet existe apenas perto da casa e não cobre a área de cultivo**;
- os produtores usam celulares Android recentes e nenhum aplicativo de gestão.

**Objetivo do aplicativo:** permitir que o produtor saiba **quanto produz, quanto gasta e quanto lucra**, por cultura e no total, sem depender de internet.

---

## 3. Requisitos

### 3.1 Funcionais

| Código | Requisito |
|---|---|
| RF01 | Cadastrar a propriedade e, opcionalmente, áreas internas com tamanho |
| RF02 | Cadastrar culturas com tipo de medida (MASSA ou UNIDADE), unidade padrão e unidades personalizadas com fator de conversão |
| RF03 | Registrar colheitas com data, cultura, quantidade e unidade |
| RF04 | Registrar vendas com data, cultura, quantidade, unidade e valor total |
| RF05 | Registrar gastos com data, valor, categoria e descrição, classificados como gerais (sem cultura) ou diretos (com cultura) |
| RF06 | Cadastrar equipamentos e vincular gastos a eles |
| RF07 | Exibir, por período, a produção de cada cultura e a produtividade por área quando a área for informada |
| RF08 | Exibir, por período, receitas, gastos e resultado por cultura e da propriedade |
| RF09 | (Desejável) Exibir lembrete de manutenção de equipamento por data |

### 3.2 Não funcionais

| Código | Requisito |
|---|---|
| RNF01 | Funcionar integralmente sem internet. O aplicativo **não** deve declarar a permissão `INTERNET` |
| RNF02 | Lançar colheita, venda ou gasto a partir da tela inicial em no máximo 3 toques mais o preenchimento |
| RNF03 | Linguagem simples, sem jargão técnico; ícones de fácil reconhecimento; botões e áreas de toque com no mínimo 48dp; fonte confortável para leitura |
| RNF04 | Rodar em Android 8.0 (API 26) ou superior |
| RNF05 | Valores monetários exibidos no formato brasileiro (R$ 1.234,56) e datas no formato dd/MM/aaaa |
| RNF06 | Nenhum dado é enviado para fora do aparelho. O backup automático do Android fica desligado (`allowBackup="false"` e regras de extração que excluem a nuvem e a transferência entre aparelhos) |

### 3.3 Fora do escopo desta versão

Login e múltiplos usuários; backend e sincronização; previsão do tempo; georreferenciamento; IoT; controle de funcionários como módulo (funcionários entram apenas como categoria de gasto); estoque; produção medida em volume (leite); indicadores de pecuária; horas de uso, rateio e depreciação de equipamentos; exportação de relatórios.

---

## 4. Tecnologias

Use as versões estáveis mais recentes compatíveis entre si no momento da criação do projeto, e informe as versões escolhidas no README.

- Linguagem: **Kotlin**
- Interface: **Jetpack Compose** com **Material 3**
- Navegação: **Navigation Compose**
- Banco local: **Room** (com **KSP**)
- Assincronismo: **Kotlin Coroutines** e **Flow**
- Arquitetura: **MVVM** com camada de repositório
- Injeção de dependências: **manual**, por meio de uma classe `AppContainer` (sem Hilt, para reduzir a complexidade)
- Testes: **JUnit 4** (unitários) e **AndroidX Test** com banco Room em memória (instrumentados)
- Build: Gradle com Kotlin DSL e catálogo de versões (`libs.versions.toml`)
- `minSdk = 26` (permite usar `java.time` sem bibliotecas extras)

---

## 5. Estrutura de pastas

Pacote base sugerido: `br.edu.ifba.gestaorural` (confirmar com o autor antes de criar).

```
app/src/main/java/br/edu/ifba/gestaorural/
├── GestaoRuralApp.kt            // Application, cria o AppContainer
├── AppContainer.kt              // injeção manual de dependências
├── MainActivity.kt
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt
│   │   ├── Converters.kt        // LocalDate <-> Long (epochDay), enums <-> String
│   │   ├── SeedDados.kt         // unidades padrão inseridas na criação do banco
│   │   ├── entity/              // classes @Entity
│   │   └── dao/                 // interfaces @Dao
│   └── repository/              // repositórios
├── domain/
│   ├── model/                   // enums e classes de resultado (relatórios)
│   └── calculo/                 // regras de negócio puras (conversão, indicadores)
├── ui/
│   ├── theme/
│   ├── navegacao/
│   ├── componentes/             // componentes reutilizáveis
│   ├── inicio/
│   ├── lancamento/              // colheita, venda e gasto
│   ├── culturas/
│   ├── equipamentos/
│   ├── relatorios/
│   └── configuracoes/
└── util/                        // formatação de moeda, data e quantidade

app/src/test/        // testes unitários (domain/calculo, util)
app/src/androidTest/ // testes de DAO e repositório com Room em memória
```

Regra importante: **a pasta `domain/calculo` não pode depender de Android nem do Room.** Ela contém funções puras, testáveis com JUnit simples.

---

## 6. Modelo de dados

### 6.1 Enums

```kotlin
enum class TipoMedida { MASSA, UNIDADE }

enum class UnidadeArea { METRO_QUADRADO, HECTARE, TAREFA }

enum class CategoriaGasto {
    INSUMOS, AGUA, ENERGIA, MAO_DE_OBRA, FERRAMENTAS,
    MANUTENCAO, COMBUSTIVEL, OUTROS
}
```

### 6.2 Entidades

Todas as chaves primárias são `Long` autogeradas. Datas são `LocalDate`, gravadas como `Long` (epochDay) via `TypeConverter`.

**Propriedade**
| Campo | Tipo | Regra |
|---|---|---|
| id | Long | PK |
| nome | String | obrigatório |
| areaTotalM2 | Double? | opcional, sempre em m² |
| unidadeAreaPreferida | UnidadeArea | usada para exibir áreas |

**Area**
| Campo | Tipo | Regra |
|---|---|---|
| id | Long | PK |
| propriedadeId | Long | FK Propriedade |
| nome | String | obrigatório |
| tamanhoM2 | Double? | opcional, sempre em m² |

**Cultura**
| Campo | Tipo | Regra |
|---|---|---|
| id | Long | PK |
| propriedadeId | Long | FK Propriedade |
| areaId | Long? | FK Area, opcional |
| nome | String | obrigatório |
| tipoMedida | TipoMedida | obrigatório, não pode mudar depois que houver colheita ou venda |
| unidadePadraoId | Long | FK UnidadeMedida, deve ter o mesmo tipoMedida da cultura |
| ativa | Boolean | padrão `true` |

**UnidadeMedida**
| Campo | Tipo | Regra |
|---|---|---|
| id | Long | PK |
| culturaId | Long? | nulo = unidade geral; preenchido = unidade só daquela cultura |
| nome | String | ex.: "kg", "arroba", "maço", "saca de cacau" |
| tipoMedida | TipoMedida | obrigatório |
| fatorParaBase | Double | quantas unidades base cabem em 1 desta unidade; deve ser > 0 |

Unidade base: **grama** para MASSA e **unidade** para UNIDADE.

**Colheita**
| Campo | Tipo | Regra |
|---|---|---|
| id | Long | PK |
| culturaId | Long | FK Cultura |
| unidadeId | Long | FK UnidadeMedida, mesmo tipo da cultura |
| data | LocalDate | padrão: hoje |
| quantidade | Double | > 0, na unidade informada |
| quantidadeBase | Double | calculada ao salvar: quantidade × fatorParaBase |

**Venda**
| Campo | Tipo | Regra |
|---|---|---|
| id | Long | PK |
| culturaId | Long | FK Cultura |
| unidadeId | Long | FK UnidadeMedida, mesmo tipo da cultura |
| data | LocalDate | padrão: hoje |
| quantidade | Double | > 0 |
| quantidadeBase | Double | calculada ao salvar |
| valorTotalCentavos | Long | > 0 |

**Equipamento**
| Campo | Tipo | Regra |
|---|---|---|
| id | Long | PK |
| propriedadeId | Long | FK Propriedade |
| nome | String | obrigatório |
| tipo | String | ex.: "bomba d'água", "roçadeira" |
| dataAquisicao | LocalDate? | opcional |
| proximaManutencao | LocalDate? | opcional |

**Gasto**
| Campo | Tipo | Regra |
|---|---|---|
| id | Long | PK |
| propriedadeId | Long | FK Propriedade |
| culturaId | Long? | FK Cultura; nulo = gasto geral |
| equipamentoId | Long? | FK Equipamento; opcional |
| data | LocalDate | padrão: hoje |
| categoria | CategoriaGasto | obrigatório |
| descricao | String? | opcional |
| valorCentavos | Long | > 0 |

### 6.3 Chaves estrangeiras e exclusão

- Use `ForeignKey.RESTRICT` nas relações de Colheita, Venda e Gasto. Uma cultura ou equipamento com registros **não pode ser excluído**; o aplicativo deve oferecer **inativar** (cultura) ou avisar o usuário.
- Crie índices em todas as colunas de chave estrangeira e na coluna `data` de Colheita, Venda e Gasto.

### 6.4 Dados iniciais (seed)

Na criação do banco, inserir as unidades gerais (`culturaId = null`):

| Nome | Tipo | fatorParaBase |
|---|---|---|
| grama | MASSA | 1 |
| quilo (kg) | MASSA | 1.000 |
| arroba | MASSA | 15.000 |
| saca (60 kg) | MASSA | 60.000 |
| tonelada | MASSA | 1.000.000 |
| unidade | UNIDADE | 1 |
| dúzia | UNIDADE | 12 |
| cento | UNIDADE | 100 |

O usuário pode criar unidades próprias por cultura (ex.: "maço de alface" = 1 unidade, "maço de coentro" = 6 unidades, "cacho de banana" = 12 unidades, "saca de cacau" com outro peso, "caixa de mamão" = 20 unidades), inclusive no próprio cadastro da cultura, já como unidade padrão.

O maço não é unidade geral desde a versão 1.2.0 (banco versão 2): quantas unidades ele tem muda de uma cultura para outra. A migração 1 → 2 cria um maço próprio, com o mesmo fator, para cada cultura que usava o maço geral e aponta os lançamentos para ele; as quantidades gravadas não mudam.

### 6.5 Conversão de área

| Unidade | Fator para m² |
|---|---|
| METRO_QUADRADO | 1 |
| HECTARE | 10.000 |
| TAREFA | 4.356 (valor usual na Bahia; manter em uma constante única e de fácil alteração) |

---

## 7. Regras de negócio (domain/calculo)

Implementar como funções puras, cobertas por testes unitários.

1. **Conversão de quantidade:** `quantidadeBase = quantidade × fatorParaBase`. Para exibir, `quantidade = quantidadeBase ÷ fatorParaBase` da unidade de exibição.
2. **Validação de tipo:** só é permitido usar uma unidade do mesmo `tipoMedida` da cultura. Tentativa contrária deve gerar erro tratado com mensagem clara.
3. **Conversão de área:** `areaM2 = valor × fator` da tabela 6.5.
4. **Produção no período:** soma de `quantidadeBase` das colheitas da cultura com `data` entre início e fim (inclusive).
5. **Produtividade por área:** `produçãoBase ÷ areaM2`, exibida por hectare e por tarefa. **Só calcular se a cultura tiver área com tamanho informado**; caso contrário, retornar nulo e a tela exibe "informe o tamanho da área para ver a produtividade".
6. **Receita no período:** soma de `valorTotalCentavos` das vendas.
7. **Gastos diretos da cultura:** soma dos gastos com `culturaId` igual ao da cultura no período.
8. **Gastos gerais:** soma dos gastos com `culturaId` nulo no período.
9. **Resultado da cultura:** receita da cultura − gastos diretos da cultura.
10. **Resultado da propriedade:** receita total − (todos os gastos diretos + gastos gerais).
11. **Preço médio de venda:** `receita ÷ quantidade vendida` na unidade padrão da cultura, quando houver vendas.
12. **Dinheiro sempre em centavos (Long).** Converter para texto apenas na camada de exibição. Nunca usar `Double` para dinheiro.
13. **Entrada de valores:** aceitar vírgula como separador decimal (ex.: "12,50").
14. **Manutenção pendente:** equipamento com `proximaManutencao` igual ou anterior a hoje + 7 dias aparece como "manutenção próxima" na tela inicial.

---

## 8. Telas

### 8.1 Primeiro acesso
Se não houver propriedade cadastrada, abrir o cadastro da propriedade (nome e, opcionalmente, área total e unidade de área preferida).

### 8.2 Início
- Seletor de mês (padrão: mês atual).
- Cartões de resumo do mês: **Recebido** (receitas), **Gasto**, **Resultado** (verde se positivo, vermelho se negativo).
- Três botões grandes: **Registrar colheita**, **Registrar venda**, **Registrar gasto**.
- Aviso de manutenção próxima, quando houver (RF09).
- Barra de navegação inferior: Início, Culturas, Equipamentos, Relatórios. Configurações acessível pelo topo.

### 8.3 Lançamentos (colheita, venda, gasto)
- Formulários curtos, com data já preenchida com hoje.
- Colheita e venda: escolher cultura → unidade (já sugere a unidade padrão; lista só unidades compatíveis) → quantidade → (venda) valor total.
- Gasto: valor → categoria (com ícones) → cultura (opcional, "gasto geral" como primeira opção) → equipamento (opcional) → descrição (opcional).
- Ao salvar, voltar para a tela anterior e mostrar confirmação curta ("Colheita registrada").
- Validação com mensagens simples ("Informe a quantidade").

### 8.4 Culturas
- Lista das culturas ativas, com a produção do mês atual.
- Cadastro e edição: nome, tipo de medida, unidade padrão, área (opcional).
- Detalhe da cultura: últimas colheitas, vendas e gastos; unidades próprias (criar e editar).
- Permitir inativar e reativar.

### 8.5 Equipamentos
- Lista, cadastro e edição.
- Detalhe: total gasto com o equipamento e histórico de gastos; próxima manutenção.

### 8.6 Relatórios
- Filtro de período: mês atual, mês anterior, últimos 3 meses, ano atual, período personalizado.
- **Por cultura:** produção (na unidade padrão), produtividade por área (quando houver), receita, gastos diretos, resultado, preço médio.
- **Propriedade:** receita total, gastos por categoria, gastos gerais, resultado total.
- Apresentação em listas e cartões. Gráficos são opcionais e só devem ser adicionados com autorização.

### 8.7 Configurações
Dados da propriedade, áreas (cadastro e edição) e unidades gerais.

### 8.8 Histórico
Em cada tela de detalhe, permitir **editar e excluir** lançamentos, com confirmação antes de excluir.

---

## 9. Testes

### 9.1 Unitários (obrigatórios, `app/src/test`)
- Conversão de unidades: kg → g, arroba → kg, dúzia → unidades, ida e volta sem perda.
- Rejeição de unidade de tipo incompatível.
- Conversão de área: hectare e tarefa para m².
- Produção no período, incluindo limites de data (primeiro e último dia).
- Produtividade com área informada e retorno nulo sem área.
- Receita, gastos diretos, gastos gerais e resultados (cultura e propriedade), incluindo resultado negativo.
- Preço médio de venda.
- Leitura de valor monetário com vírgula ("12,50" → 1250 centavos) e formatação ("R$ 1.250,00").

### 9.2 Instrumentados (`app/src/androidTest`)
- Inserção e consulta de cada entidade com Room em memória.
- Consultas por período.
- Bloqueio de exclusão de cultura com colheitas (RESTRICT).
- Seed das unidades padrão.

Ao final de cada módulo, executar os testes e relatar quantos passaram. Os resultados serão usados no capítulo de resultados do TCC.

---

## 10. Critérios de aceite

- O aplicativo funciona com o modo avião ativado, do primeiro acesso aos relatórios.
- O arquivo `AndroidManifest.xml` não contém a permissão `INTERNET`.
- Todos os testes da seção 9 passam.
- Os relatórios batem com cálculos feitos à mão em um cenário de exemplo (ver 10.1).
- Os dados permanecem após fechar e reabrir o aplicativo.

### 10.1 Cenário de exemplo para conferência
- Propriedade com área "Horta" de 1 tarefa (4.356 m²).
- Cultura "Alface", tipo UNIDADE, unidade padrão "maço" (unidade própria da Alface, 1 maço = 1 unidade), área "Horta".
- Colheitas no mês: 120 maços e 80 maços.
- Venda: 150 maços por R$ 300,00.
- Gasto direto (insumos, Alface): R$ 60,00. Gasto geral (energia): R$ 90,00.
- Esperado: produção 200 maços; produtividade 200 maços por tarefa (≈ 459,1 por hectare); receita R$ 300,00; resultado da Alface R$ 240,00; resultado da propriedade R$ 150,00; preço médio R$ 2,00 por maço.

---

## 11. Ordem de desenvolvimento

| Etapa | Conteúdo | Prazo |
|---|---|---|
| 1 | Criação do projeto, dependências, tema, navegação vazia, README | 24/11 a 26/11 |
| 2 | Camada de dados: enums, entidades, conversores, DAOs, banco, seed, `domain/calculo` com testes | 26/11 a 30/11 |
| 3 | Primeiro acesso, configurações, áreas, culturas e unidades | 01/12 a 05/12 |
| 4 | Início e lançamentos (colheita, venda, gasto), com edição e exclusão | 06/12 a 10/12 |
| 5 | Equipamentos e aviso de manutenção | 11/12 a 14/12 |
| 6 | Relatórios e testes finais | 15/12 a 18/12 |
| 7 | Revisão de usabilidade, correções e geração do APK de teste | 19/12 a 20/12 |

Ao terminar cada etapa, apresente: o que foi feito, os arquivos criados, o resultado dos testes e o que falta.

---

## 12. Versionamento

- Repositório Git criado do zero.
- Mensagens de commit em português, no formato `tipo: descrição` (ex.: `feat: cadastro de culturas`, `test: cálculo de produtividade`, `fix: conversão de arroba`).
- Um commit por funcionalidade concluída e testada.
- **Nenhum commit ou push sem autorização do autor.**
- `README.md` com: descrição do projeto, tecnologias e versões, como executar, como rodar os testes e estrutura de pastas.

---

## 13. Material para o TCC

Ao longo do desenvolvimento, quando solicitado, gere:
- capturas das telas principais;
- relatório da execução dos testes;
- trechos de código relevantes (entidades, regras de cálculo) para ilustrar o capítulo de desenvolvimento.
