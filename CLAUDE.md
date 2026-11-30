# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Contexto

Projeto acadêmico em Java puro (sem Maven/Gradle, sem dependências, sem testes) com Swing: um Algoritmo Genético para o Problema do Caixeiro Viajante (PCV) no grafo do enunciado `atividade-ag-pcv.pdf` (Trabalho M3 de Grafos, UNIVALI), na branch `t3-grafos`. Código, comentários e nomes em português.

**O código precisa ser simples, com cara de trabalho de aluno.** O aluno defende o trabalho oralmente e precisa ler e explicar tudo. Nada além do que o enunciado pede: sem validações redundantes, sem tratamentos "profissionais" (renderers customizados, detecção de colisão de rótulos, escalas automáticas etc.). Na dúvida, a solução mais direta. Explique antes de alterar e vá passo a passo.

## Comandos

Requer JDK 17+ (usa `record`; o ambiente tem o 21).

```bash
javac -d out src/*.java      # compilar
java -cp out Main            # rodar (abre janela Swing)
```

`out/` e `dist/` estão no `.gitignore`.

## Arquitetura

Cada classe tem uma responsabilidade só, escrita no Javadoc do topo.

- `Grafo`: o grafo fixo (`Grafo.doTrabalho()`), matriz `custos[idA][idB]` com `CUSTO_INFINITO = 99999` onde não há aresta, e `getArestas()` para o desenho. As posições (x, y) das cidades **já são pixels da tela** (imitam a figura do PDF), por isso o `Visualizador` não faz conta de escala e a janela não é redimensionável. Depósito = nó 1.
- `Cidade`: `id` + posição (x, y) em pixels.
- `Rota`: o indivíduo. O cromossomo guarda só as 9 cidades do meio; o depósito entra fixo nas pontas (`getCaminhoCompleto()`). Imutável; o custo é calculado no construtor. `fitness = 1/custo`; `isPossivel()` = custo < 99999. Operadores criam filhos com `rota.comOrdem(lista)`.
- `AlgoritmoGenetico`: recebe `(Parametros, Random)`. Laço: população aleatória → a cada geração, elite (os melhores, `1 - intervaloGeracao` da população, sempre ≥ 1) + filhos (torneio → cruzamento com a taxa → mutação gene a gene). Parada só por **limite de gerações**: no limite chama `seguirMaisGeracoes`, que pode estender +20 várias vezes. `executar(grafo, acompanhamento)` devolve a melhor `Rota`. O critério de 80% de convergência foi removido de propósito (o enunciado aceita um OU outro).
- `Cruzamento`: `pmx(pai1, pai2, inicio, fim)` (2 pontos) e `cx(pai1, pai2)` (ciclo a partir da posição 0), cada um devolve 2 filhos. Não usa `Random`.
- `Mutacao`: `troca(lista, i, j)` e `inversao(lista, i, j)`; enum `Tipo { TROCA, INVERSAO }`.
- `Parametros`: `record` só com os valores (taxas como fração; `semente` 0 = aleatória) e `padrao()`. As faixas do enunciado ficam como mínimo/máximo dos campos da `TelaParametros`.
- `TelaParametros`: formulário em `JOptionPane` (spinners; mutação é uma lista "0.5"…"1.0").
- `Acompanhamento`: interface pela qual o AG avisa a tela: `inicioDaGeracao`, `fimDaGeracao`, `seguirMaisGeracoes`.
- `Visualizador`: implementa `Acompanhamento`. Desenha arestas, melhor rota (azul; ligação inexistente em vermelho), pesos, cidades e um gráfico do custo (só gerações com rota possível). Pergunta no início de cada geração se quer ver a população (Não / 10 / 20 / Todas / Não perguntar mais). Botões Start, Parar, Avançar, Reiniciar.
- `TelaPopulacao`: `JTable` com rota, custo e "possível?".
- `Controle`: monitor `wait`/`notifyAll` dos botões. O Reiniciar faz `aguardarVez()` lançar `Controle.Reiniciado`, que atravessa o AG até o `Main`.
- `Main`: parâmetros → janela → laço de execuções (cada Reiniciar reabre os parâmetros com os últimos valores; Cancelar repete com os mesmos).

Threads: o AG roda na thread `main`; `Visualizador.inicioDaGeracao` espera o `Controle` (cada Avançar = uma geração); janelas abertas a partir da thread do AG passam por `naThreadDoSwing` (`invokeAndWait`).

## Referência (força bruta sobre as 9! = 362.880 ordens)

- Ótimo = **249**: `1,2,3,4,9,10,14,13,8,12,1` (e o mesmo ciclo ao contrário). A rota de exemplo do PDF custa 254.
- Só **80** das 362.880 ordens são possíveis: a população inicial aleatória sai praticamente toda impossível.
- Com os parâmetros padrão (100 indivíduos, 50 gerações, intervalo 60%, cruzamento 70%, mutação 1%, torneio 3), em 100 execuções: PMX+inversão acha o ótimo em ~74% e nunca termina impossível; com troca, ~40% e às vezes termina impossível (até 20% com CX). Motivo: a inversão muda só 2 ligações da rota, a troca até 4, e no grafo esparso cada ligação nova tende a não existir.
- O critério de 80% de convergência disparava cedo (geração ~10–20), muitas vezes numa rota ruim ou impossível; por isso ficou só o limite de gerações.
