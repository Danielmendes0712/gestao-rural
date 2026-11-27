# CLAUDE.md

Orientações para trabalhar neste projeto (app Gestão Rural e documentos do TCC). As regras de trabalho da seção 1 de [ESPECIFICACAO.md](ESPECIFICACAO.md) continuam valendo e têm prioridade sobre este arquivo.

## Escrita de código

- Siga a arquitetura já existente: MVVM, repositórios em `data/repository/` e injeção manual pelo `AppContainer`. Não crie camadas, padrões ou pastas novas sem autorização.
- Regras de cálculo ficam em `domain/calculo/`, como funções puras, sem Android e sem Room. A tela só exibe o que o ViewModel entrega.
- Mantenha as convenções de dados: quantidade na unidade base (`quantidadeBase`), dinheiro em centavos (`Long`) e datas como `LocalDate`. Nunca use `Double` para dinheiro.
- Nomes, comentários e mensagens de commit em português. Termos técnicos consagrados (ViewModel, Repository, DAO, Entity) ficam em inglês.
- Textos exibidos ao usuário ficam em `strings.xml` (pt-BR), nunca escritos direto no código.
- Antes de criar uma função ou componente, procure um equivalente em `util/` e `ui/componentes/` e reaproveite.
- Funções curtas, com um objetivo só. Comente o porquê de uma decisão, não o que a linha faz.
- Não adicione dependências sem autorização. O app não pode declarar a permissão `INTERNET`.
- Faça só a mudança pedida. Melhorias percebidas no caminho são sugeridas ao autor, não aplicadas.

## Testes

- Toda regra nova ou alterada em `domain/calculo/` ou `util/` ganha teste unitário em `app/src/test`.
- Toda consulta, DAO ou repositório novo ganha teste instrumentado em `app/src/androidTest`, com Room em memória (classe base `BancoEmMemoriaTeste`).
- Cubra os casos de limite: primeiro e último dia do período, valor zero, resultado negativo, área ausente e unidade de tipo incompatível.
- Ao corrigir um bug, escreva primeiro um teste que reproduz o erro e confirme que ele falha.
- Nomeie os testes descrevendo o comportamento esperado, em português.
- Não altere um teste existente só para fazê-lo passar. Se o teste estiver errado, explique o motivo antes de mudar.
- Não rode o emulador: ele estoura a memória da máquina. Os testes instrumentados rodam no Galaxy A73 por `adb`, como descrito no README.

## Validação de resultados

- Depois de cada mudança, rode `./gradlew test` e os testes instrumentados no celular. Informe quantos testes passaram e quantos falharam, com a saída do erro quando houver falha.
- Nunca diga que algo funciona sem ter verificado. Se uma parte não foi testada, diga qual e por quê.
- Mudanças de tela são conferidas no aparelho, nos temas claro e escuro.
- Qualquer mudança em cálculo ou relatório é conferida contra o cenário 10.1 da especificação (produção de 200 maços, resultado da Alface de R$ 240,00, resultado da propriedade de R$ 150,00, preço médio de R$ 2,00).
- Rode o lint (`./gradlew lint`) antes de dar uma etapa por concluída.
- Números que vão para o texto do TCC (quantidade de testes, resultados, tempos) saem da última execução, com a data.

## Download de fontes confiáveis

- Prefira fontes primárias e oficiais: IBGE, Embrapa, periódicos científicos com DOI, repositórios institucionais de universidades e institutos federais, SciELO, Periódicos CAPES e a documentação oficial das tecnologias (Android Developers, Kotlin).
- Evite blogs, sites de resumo, agregadores de PDF sem autoria e conteúdo gerado por IA como fonte de citação.
- Baixe só material de acesso aberto. Livros pagos e normas ABNT são consultados pela biblioteca do IFBA, nunca por cópias não autorizadas.
- Peça autorização antes de cada download, informando o arquivo, a origem e o tamanho.
- Depois de baixar, confira que o arquivo é um PDF válido (`pdfinfo`) e que título, autores e ano batem com a referência do TCC.
- Se o arquivo vier de um espelho e não do site do editor, avise e registre isso.
- Os PDFs ficam em `Arquivos_documentos_tcc/Documentos_TCC/referencias/pdfs/` (fora do Git). Registre a origem de cada um em `referencias/REFERENCIAS.md`.
- Não invente citação, página ou dado. Se não encontrar a fonte de uma afirmação, marque como pendente no texto.

## Busca nas fontes do TCC (RAG)

Para encontrar trechos das referências do TCC, rode:

```bash
/home/daniel-mendes/Projetos/RAG-TCC/.venv/bin/python /home/daniel-mendes/Projetos/RAG-TCC/src/busca.py "pergunta objetiva"
```

Opcional: `--secao "Metodologia"` (veja as seções com `--listar-secoes`).
Faça perguntas sobre um assunto por vez. Use os trechos como fonte e cite título, ano e página.
Antes de afirmar algo no texto do TCC, confira o trecho no PDF em /home/daniel-mendes/Projetos/RAG-TCC/fontes/.

## README a cada push

- Antes de todo push, atualize o [README.md](README.md) com o que mudou: funcionalidades, versões de tecnologias, comandos de execução e teste, estrutura de pastas, tabela de andamento e o resultado mais recente dos testes, com a data.
- Se nada no README precisar mudar, diga isso explicitamente ao pedir autorização para o push.
- A atualização do README entra no mesmo push, num commit `docs: ...` ou junto do commit da funcionalidade.
- Commit e push continuam dependendo de autorização do autor.
