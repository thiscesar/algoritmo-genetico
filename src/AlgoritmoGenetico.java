import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Responsabilidade: fazer a população de rotas evoluir.
 * Aqui ficam as etapas do AG: seleção, cruzamento, mutação e nova geração.
 * Não desenha nada: quem quiser acompanhar o progresso passa um Acompanhamento.
 */
public class AlgoritmoGenetico {
    public static final int GERACOES_EXTRAS = 20; // quantas a mais quando o usuário pede para seguir

    private final Parametros p;
    private final Random random;

    public AlgoritmoGenetico(Parametros p, Random random) {
        this.p = p;
        this.random = random;
    }

    /**
     * Roda o AG até o máximo de gerações. Nesse ponto pergunta se quer seguir
     * mais 20 (e pergunta de novo a cada novo limite). Devolve a melhor rota.
     */
    public Rota executar(Grafo grafo, Acompanhamento acompanhamento) {
        List<Rota> populacao = populacaoInicial(grafo);
        Rota melhor = melhorDe(populacao);
        int limite = p.maxGeracoes();
        int g = 0;

        while (true) {
            g++;
            acompanhamento.inicioDaGeracao(g, populacao);
            populacao = proximaGeracao(populacao);
            melhor = melhorDe(populacao);
            acompanhamento.fimDaGeracao(g, melhor);

            if (g == limite) {
                if (acompanhamento.seguirMaisGeracoes(g)) {
                    limite += GERACOES_EXTRAS;
                } else {
                    return melhor;
                }
            }
        }
    }

    private List<Rota> populacaoInicial(Grafo grafo) {
        List<Rota> populacao = new ArrayList<>();
        for (int i = 0; i < p.tamanhoPopulacao(); i++) {
            populacao.add(Rota.aleatoria(grafo, random));
        }
        return populacao;
    }

    /**
     * Intervalo de geração: só essa fração da população é trocada por filhos.
     * O resto é a elite (os melhores da geração atual), que passa direto.
     * Ex.: 100 indivíduos e intervalo 60% -> 40 de elite + 60 filhos novos.
     */
    private List<Rota> proximaGeracao(List<Rota> atual) {
        int tamanho = p.tamanhoPopulacao();
        int quantidadeFilhos = (int) Math.round(p.intervaloGeracao() * tamanho);
        quantidadeFilhos = Math.min(quantidadeFilhos, tamanho - 1); // sempre sobra pelo menos 1 de elite

        // elitismo: ordena do menor para o maior custo e mantém os primeiros
        List<Rota> ordenada = new ArrayList<>(atual);
        ordenada.sort(Comparator.comparingDouble(Rota::custo));
        List<Rota> nova = new ArrayList<>(ordenada.subList(0, tamanho - quantidadeFilhos));

        // o resto é preenchido com filhos (os pais podem ser qualquer um da geração atual)
        while (nova.size() < tamanho) {
            Rota pai1 = torneio(atual);
            Rota pai2 = torneio(atual);
            for (Rota filho : cruzar(pai1, pai2)) {
                if (nova.size() < tamanho) { // o 2º filho pode não caber
                    nova.add(mutar(filho));
                }
            }
        }
        return nova;
    }

    /** Seleção por torneio: sorteia algumas rotas e devolve a melhor. */
    private Rota torneio(List<Rota> populacao) {
        Rota melhor = null;
        for (int i = 0; i < p.tamanhoTorneio(); i++) {
            Rota candidata = populacao.get(random.nextInt(populacao.size()));
            if (melhor == null || candidata.fitness() > melhor.fitness()) {
                melhor = candidata;
            }
        }
        return melhor;
    }

    /**
     * Com chance "taxa de cruzamento" os pais cruzam (PMX ou CX) e geram 2 filhos novos;
     * senão, os 2 filhos são cópias dos pais.
     */
    private List<Rota> cruzar(Rota pai1, Rota pai2) {
        if (random.nextDouble() >= p.taxaCruzamento()) {
            return List.of(pai1, pai2);
        }
        if (p.tipoCruzamento() == Cruzamento.Tipo.CX) {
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
     * Mutação gene a gene: cada posição tem chance "taxa de mutação" de sofrer
     * a mutação (troca ou inversão) junto com outra posição sorteada.
     */
    private Rota mutar(Rota rota) {
        List<Cidade> cidades = new ArrayList<>(rota.getCidades());
        for (int i = 0; i < cidades.size(); i++) {
            if (random.nextDouble() < p.taxaMutacao()) {
                int j = random.nextInt(cidades.size());
                if (p.tipoMutacao() == Mutacao.Tipo.INVERSAO) {
                    Mutacao.inversao(cidades, i, j);
                } else {
                    Mutacao.troca(cidades, i, j);
                }
            }
        }
        return rota.comOrdem(cidades);
    }

    private Rota melhorDe(List<Rota> populacao) {
        return Collections.min(populacao, Comparator.comparingDouble(Rota::custo));
    }
}
