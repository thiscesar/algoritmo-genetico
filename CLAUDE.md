# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Contexto

Projeto acadêmico em Java puro (sem Maven/Gradle, sem dependências, sem testes) com Swing: um Algoritmo Genético para o Problema do Caixeiro Viajante (PCV). Código, comentários e nomes estão em português; mantenha esse padrão.

A branch `t3-grafos` serve para adaptar o projeto ao enunciado em `atividade-ag-pcv.pdf` (Trabalho M3 de Grafos, UNIVALI). O usuário quer ir **passo a passo** e entender cada mudança: explique antes de alterar e evite reescrever tudo de uma vez.

## Comandos

Requer JDK 17+ (usa `record` e pattern matching; o ambiente tem o 21).

```bash
javac -d out src/*.java      # compilar
java -cp out Main            # rodar (abre janela Swing)
```

`out/` e `dist/` estão no `.gitignore`.

## Arquitetura atual

Cada classe tem uma responsabilidade só, documentada no Javadoc do topo:

- `Cidade`: nó com `id` (rótulo do enunciado) e posição (x, y) usada só para desenho. `toString()` devolve só o id.
- `Grafo`: o grafo fixo do enunciado (`Grafo.doTrabalho()`), com matriz `custos[idA][idB]` preenchida com `CUSTO_INFINITO = 99999` onde não há aresta, e a lista `getArestas()` (record `Aresta`) usada no desenho. As posições (x, y) imitam a figura do PDF. Depósito = nó 1; `getCidadesVisitaveis()` devolve as outras 9 (é isso que o cromossomo embaralha).
- `Rota`: o indivíduo. O cromossomo (`getCidades()`) guarda só as 9 cidades do meio; o depósito entra fixo nas pontas em `getCaminhoCompleto()` e no cálculo do custo. É **imutável**: o custo é calculado uma vez, no construtor, via `Grafo.custo`. `fitness = 1/custo`; `isPossivel()` = não usa aresta inexistente. Operadores criam filhos com `rota.comOrdem(lista)` (mantém o grafo).
- `AlgoritmoGenetico`: o laço do AG; não imprime nada nem conhece a tela. Usa população aleatória, **intervalo de geração** (a fração `intervaloGeracao` vira filhos; o resto são os melhores da geração atual, sempre pelo menos 1 de elite), seleção por **torneio**, taxa de cruzamento (cada par cruza com essa chance; senão os 2 filhos são cópias dos pais), mutação **gene a gene** (cada posição, com chance `taxaMutacao`, sofre troca ou inversão junto com outra posição sorteada). Sorteia os pontos de corte do PMX. Critério de parada escolhido por `CriterioParada` (o enunciado diz um OU outro): `LIMITE_DE_GERACOES` (padrão; no limite chama `seguirMaisGeracoes`, que pode estender +20 repetidas vezes) ou `CONVERGENCIA` (80% da população com a mesma `Rota.chaveCiclo()`, que trata rota e rota invertida como iguais; trava de segurança em 1000 gerações). `executar(grafo, acompanhamento)` devolve um `Resultado` (melhor, geração, convergência, motivo).
- `Acompanhamento`: interface pela qual o AG avisa quem o acompanha: `inicioDaGeracao(g, populacao)` (cópia imutável, antes da reprodução), `fimDaGeracao(g, melhor)` e `seguirMaisGeracoes(g)`. O `Visualizador` implementa; testes podem passar uma classe anônima. Os métodos podem lançar `Controle.Reiniciado` para abandonar a execução.
- `Cruzamento`: `pmx(pai1, pai2, inicio, fim)` e `cx(pai1, pai2)`, cada um devolve 2 filhos; o tipo é escolhido por `Cruzamento.Tipo`. Não usa `Random`, por isso dá para testar com cortes fixos. O CX usa o ciclo que começa na posição 0 (CX não tem pontos de corte).
- `Mutacao`: `troca(lista, i, j)` e `inversao(lista, i, j)`, escolhidas por `Mutacao.Tipo` (padrão: INVERSAO). Também não usa `Random`.
- `Parametros`: `record` com toda a configuração do AG (taxas como fração, 0.70 = 70%) e a `semente` (`Long`, `null` = aleatória; o `Main` sorteia 0–999.999 e mostra no título da janela para poder repetir a execução). As faixas do enunciado são constantes e o construtor compacto lança `IllegalArgumentException` fora delas. `Parametros.padrao()` = 100 indivíduos, 50 gerações, intervalo 60%, cruzamento 70% PMX, mutação 1% inversão, torneio 3, limite de gerações. O construtor do AG recebe `(Parametros, Random)`.
- `TelaParametros`: formulário (`JOptionPane` com spinners/combos limitados às constantes de `Parametros`) aberto pelo `Main` antes da tela principal; `perguntar()` devolve `null` se o usuário cancelar. Mutação é uma lista fechada 0,5%…1,0% para evitar erro de ponto flutuante no spinner. Os enums `Mutacao.Tipo` e `CriterioParada` têm `toString()` com rótulo legível para os combos.
- `Visualizador`: `JPanel` que implementa `Acompanhamento`; `abrir(grafo, pausaMs)` cria a janela e `prepararNovaExecucao(titulo)` a limpa antes de cada execução. Desenha o grafo inteiro (nós numerados, depósito em rosa, arestas cinza com peso; um peso que colidiria com outro é deslocado ao longo da aresta), a melhor rota por cima em azul com setas de sentido (ligação inexistente em vermelho tracejado) e o gráfico custo × geração (escala só das rotas possíveis; impossíveis viram pontos vermelhos no topo). `mostrarResultado(resultado)`, chamado pelo `Main` no fim, troca o cabeçalho pelo destaque "Melhor rota … Custo …" e desliga os botões, menos o Reiniciar; no início de cada geração espera o `Controle` e pergunta se quer ver a população (Não / 10 / 20 / Todas / Não perguntar mais; a caixa "Perguntar..." na barra de botões religa). Janelas abertas a partir da thread do AG passam por `naThreadDoSwing` (`invokeAndWait`).
- `TelaPopulacao`: tabela (rota, custo, possível? com nº de ligações inexistentes) + resumo com nº de rotas possíveis e convergência.
- `Controle`: monitor (`wait`/`notifyAll`) para Start/Parar/Avançar/Reiniciar. Começa pausado. `pedirReinicio()` acorda quem espera; `aguardarVez()` então lança `Controle.Reiniciado` (RuntimeException), que atravessa `AlgoritmoGenetico.executar` (que não a conhece) até o `Main`. `aguardarReinicio()` é a espera depois do fim; `reiniciarEstado()` zera tudo para a próxima execução.
- `Main`: abre `TelaParametros` (Cancelar na 1ª vez = sair), abre a janela e entra num laço: `tela.prepararNovaExecucao(titulo)` → `ag.executar(grafo, tela)` → `tela.mostrarResultado` → `tela.aguardarReinicio()`; `Controle.Reiniciado` no meio pula direto para o fim da volta. A cada volta reabre `TelaParametros` com os últimos valores (Cancelar = repetir com os mesmos parâmetros; semente vazia sorteia outra).

Modelo de threads: o AG roda na thread `main`. `Visualizador.inicioDaGeracao` bloqueia em `controle.aguardarVez()` (cada Avançar = uma geração, incluindo a pergunta da população); `fimDaGeracao` empurra o estado para a EDT com `invokeLater` e dorme `pausaMs`. Logo, o AG só avança quando o usuário libera. Qualquer interação nova com o usuário durante a execução precisa respeitar essa separação entre thread do AG e EDT.

## O que o enunciado pede (todos os itens já implementados)

- **Grafo fixo, não euclidiano.** São 10 nós: 1, 2, 3, 4, 8, 9, 10, 12, 13, 14 (não existem 5, 6, 7 e 11). O depósito é o nó 1: toda rota começa e termina nele. Arestas lidas da imagem do PDF (confira na imagem antes de usar):
  `1-2:20, 1-8:29, 1-12:29, 1-13:37, 2-3:25, 2-8:28, 2-12:39, 3-4:25, 3-8:30, 3-13:54, 4-9:23, 4-10:33, 4-14:56, 8-12:25, 8-13:22, 9-10:26, 9-13:34, 9-14:32, 10-14:30, 12-13:27, 13-14:24`
- Arestas inexistentes devem ter custo "infinito" (muito alto), para que as rotas impossíveis continuem na população mas sejam eliminadas pela seleção.
- Parâmetros configuráveis: população (mín. 100), intervalo de geração (% substituída por geração), taxa de cruzamento (60–80%), taxa de mutação (0,5–1%). (Feito: `TelaParametros`.)
- Seleção: torneio OU roleta (feito: torneio).
- Cruzamento: **CX ou PMX** com 2 pontos (feito: os dois, escolhidos por `Cruzamento.Tipo`).
- Nova população: elitista (feito: intervalo de geração, os melhores passam direto).
- Parada: 80% da população com a mesma solução OU máximo de gerações (mín. 50), com opção de seguir mais 20. (Feito. A pergunta "seguir mais 20?" é `Visualizador.seguirMaisGeracoes`, com `JOptionPane` via `invokeAndWait`.)
- No início de cada geração, perguntar se o usuário quer ver os indivíduos e seus custos (pode limitar aos 10 ou 20 melhores). (Feito: `Visualizador.inicioDaGeracao` + `TelaPopulacao`.)
- Ao final, mostrar a melhor rota graficamente com o custo. (Feito: `Visualizador.mostrarResultado`.)
- Exibir rotas no formato `1,2,3,...,1` (já feito: `Rota.toString()` / `caminhoComoTexto()`).

## Referência (força bruta sobre as 9! = 362.880 ordens)

- Ótimo = **249**: `1,2,3,4,9,10,14,13,8,12,1` (e o mesmo ciclo ao contrário). A rota de exemplo do PDF custa 254.
- Só **80** das 362.880 ordens são possíveis, ou seja, a população inicial aleatória é praticamente toda de rotas impossíveis.
- Consequência medida: com população 100 e mutação 0,5–1%, uma parte das execuções termina presa numa rota impossível (pouca diversidade). Torneio menor (2–3) e população maior (300) reduzem muito isso; torneio 5 piora. A mutação por **inversão** resolve: em 1.200 execuções de teste nenhuma terminou impossível e o ótimo apareceu em 75–95% delas (troca: 31–81%). Motivo: a inversão muda só 2 ligações da rota, a troca muda até 4, e no grafo esparso cada ligação nova tende a não existir.
- O critério de 80% dispara cedo (geração ~10–20) porque a elite e o cruzamento de pais iguais multiplicam a mesma rota; com população 100 ele derruba o acerto do ótimo (PMX: 77% → 35%) e, com CX, chega a parar em rota impossível em ~50% das execuções. Por isso `LIMITE_DE_GERACOES` é o padrão.
