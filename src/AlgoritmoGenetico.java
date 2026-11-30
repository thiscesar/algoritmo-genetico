import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Responsabilidade: fazer a população de rotas evoluir.
 * Aqui ficam todos os operadores genéticos: seleção, cruzamento e mutação.
 * Não imprime nada: quem quiser acompanhar o progresso passa um Acompanhamento.
 */
public class AlgoritmoGenetico {
    /** Critério CONVERGENCIA: para quando essa fração da população for a mesma rota. */
    public static final double CONVERGENCIA_PARADA = 0.80;
    /** Critério CONVERGENCIA: trava de segurança, caso a população nunca convirja. */
    public static final int LIMITE_SEGURANCA = 1000;
    /** Critério LIMITE_DE_GERACOES: quantas gerações a mais rodam cada vez que o usuário pede. */
    public static final int GERACOES_EXTRAS = 20;

    /** O enunciado pede um critério OU outro; o usuário escolhe qual. */
    public enum CriterioParada {
        LIMITE_DE_GERACOES("Limite de gerações (+20)"),
        CONVERGENCIA("Convergência (80% iguais)");

        private final String rotulo;

        CriterioParada(String rotulo) {
            this.rotulo = rotulo;
        }

        @Override
        public String toString() {
            return rotulo;
        }
    }

    /** O que o algoritmo devolve no fim: a melhor rota e por que parou. */
    public record Resultado(Rota melhor, int geracoes, double convergencia, CriterioParada motivo) {
    }

    private final int tamanhoPopulacao;
    private final int maxGeracoes;
    private final double intervaloGeracao;
    private final double taxaCruzamento;
    private final double taxaMutacao;
    private final int tamanhoTorneio;
    private final Cruzamento.Tipo tipoCruzamento;
    private final Mutacao.Tipo tipoMutacao;
    private final CriterioParada criterioParada;
    private final Random random;

    public AlgoritmoGenetico(Parametros p, Random random) {
        this.tamanhoPopulacao = p.tamanhoPopulacao();
        this.maxGeracoes = p.maxGeracoes();
        this.intervaloGeracao = p.intervaloGeracao();
        this.taxaCruzamento = p.taxaCruzamento();
        this.taxaMutacao = p.taxaMutacao();
        this.tamanhoTorneio = p.tamanhoTorneio();
        this.tipoCruzamento = p.tipoCruzamento();
        this.tipoMutacao = p.tipoMutacao();
        this.criterioParada = p.criterioParada();
        this.random = random;
    }

    /**
     * Roda o algoritmo até o critério de parada escolhido:
     * - CONVERGENCIA: para quando CONVERGENCIA_PARADA da população for a mesma rota
     *   (com LIMITE_SEGURANCA gerações como trava, para nunca rodar para sempre);
     * - LIMITE_DE_GERACOES: para em maxGeracoes, mas pergunta se quer seguir mais
     *   GERACOES_EXTRAS (e pergunta de novo a cada novo limite).
     *
     * O acompanhamento é avisado no início e no fim de cada geração e
     * consultado no limite de gerações.
     */
    public Resultado executar(Grafo grafo, Acompanhamento acompanhamento) {
        List<Rota> populacao = populacaoInicial(grafo);
        int limite = criterioParada == CriterioParada.CONVERGENCIA ? LIMITE_SEGURANCA : maxGeracoes;
        int g = 0;

        while (true) {
            g++;
            acompanhamento.inicioDaGeracao(g, List.copyOf(populacao)); // cópia: quem recebe não altera a nossa
            populacao = proximaGeracao(populacao);
            Rota melhor = melhorDe(populacao);
            acompanhamento.fimDaGeracao(g, melhor);

            double convergencia = convergencia(populacao);
            if (criterioParada == CriterioParada.CONVERGENCIA) {
                if (convergencia >= CONVERGENCIA_PARADA) {
                    return new Resultado(melhor, g, convergencia, CriterioParada.CONVERGENCIA);
                }
                if (g == limite) { // trava de segurança: não pergunta, só para
                    return new Resultado(melhor, g, convergencia, CriterioParada.LIMITE_DE_GERACOES);
                }
            } else if (g == limite) {
                if (!acompanhamento.seguirMaisGeracoes(g)) {
                    return new Resultado(melhor, g, convergencia, CriterioParada.LIMITE_DE_GERACOES);
                }
                limite += GERACOES_EXTRAS;
            }
        }
    }

    /**
     * Fração da população ocupada pela rota mais repetida (0.0 a 1.0).
     * Rota e rota ao contrário contam como a mesma (ver Rota.chaveCiclo).
     */
    public static double convergencia(List<Rota> populacao) {
        Map<String, Integer> contagem = new HashMap<>();
        int maisRepetida = 0;
        for (Rota r : populacao) {
            int vezes = contagem.merge(r.chaveCiclo(), 1, Integer::sum);
            maisRepetida = Math.max(maisRepetida, vezes);
        }
        return (double) maisRepetida / populacao.size();
    }

    // ---------- etapas do algoritmo ----------

    private List<Rota> populacaoInicial(Grafo grafo) {
        List<Rota> populacao = new ArrayList<>();
        for (int i = 0; i < tamanhoPopulacao; i++) {
            populacao.add(Rota.aleatoria(grafo, random));
        }
        return populacao;
    }

    /**
     * Intervalo de geração: só essa fração da população é trocada por filhos.
     * O resto é a elite (os melhores da geração atual), que passa direto.
     * Ex.: 100 indivíduos e intervalo 0.4 -> 60 de elite + 40 filhos novos.
     */
    private List<Rota> proximaGeracao(List<Rota> atual) {
        int quantidadeFilhos = (int) Math.round(intervaloGeracao * tamanhoPopulacao);
        quantidadeFilhos = Math.min(quantidadeFilhos, tamanhoPopulacao - 1); // sempre sobra 1 de elite

        // elitismo: ordena do menor para o maior custo e mantém os primeiros
        List<Rota> ordenada = new ArrayList<>(atual);
        ordenada.sort(Comparator.comparingDouble(Rota::custo));
        List<Rota> nova = new ArrayList<>(ordenada.subList(0, tamanhoPopulacao - quantidadeFilhos));

        // os lugares que sobraram são dos filhos (os pais podem ser qualquer um da geração atual)
        while (nova.size() < tamanhoPopulacao) {
            Rota pai1 = torneio(atual);
            Rota pai2 = torneio(atual);
            for (Rota filho : cruzar(pai1, pai2)) {
                if (nova.size() < tamanhoPopulacao) { // o 2º filho pode não caber
                    nova.add(mutar(filho));
                }
            }
        }
        return nova;
    }

    // ---------- operadores genéticos ----------

    /** Seleção por torneio: sorteia algumas rotas e devolve a melhor. */
    private Rota torneio(List<Rota> populacao) {
        Rota melhor = null;
        for (int i = 0; i < tamanhoTorneio; i++) {
            Rota candidata = populacao.get(random.nextInt(populacao.size()));
            if (melhor == null || candidata.fitness() > melhor.fitness()) {
                melhor = candidata;
            }
        }
        return melhor;
    }

    /**
     * Com chance "taxaCruzamento" os pais cruzam (PMX ou CX) e geram 2 filhos novos;
     * senão, os 2 filhos são cópias dos pais.
     */
    private List<Rota> cruzar(Rota pai1, Rota pai2) {
        if (random.nextDouble() >= taxaCruzamento) {
            return List.of(pai1, pai2); // sem cruzamento: cópias (Rota é imutável)
        }
        if (tipoCruzamento == Cruzamento.Tipo.CX) {
            return Cruzamento.cx(pai1, pai2);
        }

        // PMX: sorteia os 2 pontos de corte
        int n = pai1.tamanho();
        int inicio = random.nextInt(n);
        int fim = random.nextInt(n);
        if (inicio > fim) {
            int temp = inicio;
            inicio = fim;
            fim = temp;
        }
        return Cruzamento.pmx(pai1, pai2, inicio, fim);
    }

    /**
     * Mutação gene a gene: cada posição tem chance "taxaMutacao" de sofrer
     * a mutação (troca ou inversão) junto com outra posição sorteada.
     * Devolve uma NOVA rota (ou a mesma, se nada mudou).
     */
    private Rota mutar(Rota rota) {
        List<Cidade> cidades = new ArrayList<>(rota.getCidades());
        boolean mudou = false;
        for (int i = 0; i < cidades.size(); i++) {
            if (random.nextDouble() < taxaMutacao) {
                int j = random.nextInt(cidades.size() - 1);
                if (j >= i) {
                    j++; // garante j != i, senão a mutação não mudaria nada
                }
                Mutacao.aplicar(tipoMutacao, cidades, i, j);
                mudou = true;
            }
        }
        return mudou ? rota.comOrdem(cidades) : rota;
    }

    private Rota melhorDe(List<Rota> populacao) {
        return Collections.min(populacao, Comparator.comparingDouble(Rota::custo));
    }
}