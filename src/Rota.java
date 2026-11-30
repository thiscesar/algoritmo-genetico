import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Um indivíduo: uma ordem de visita às cidades.
 *
 * Responsabilidade: representar uma rota e dizer o quão boa ela é.
 * Ela NÃO sabe nada de seleção, cruzamento ou mutação.
 *
 * O cromossomo guarda só as cidades do MEIO (todas menos o depósito).
 * O depósito (nó 1) é fixo: entra no começo e no fim na hora de calcular o custo.
 * Assim nenhum operador genético consegue tirar o 1 da ponta.
 *
 * É imutável: depois de criada, a ordem nunca muda. Para "alterar" uma rota,
 * cria-se uma nova. Por isso o custo pode ser calculado uma única vez,
 * no construtor.
 */
public final class Rota {
    private final Grafo grafo;
    private final List<Cidade> cidades; // só o meio: sem o depósito
    private final double custo;

    public Rota(Grafo grafo, List<Cidade> cidades) {
        this.grafo = grafo;
        this.cidades = List.copyOf(cidades); // cópia que não pode ser modificada
        this.custo = calcularCusto();
    }

    public static Rota aleatoria(Grafo grafo, Random random) {
        List<Cidade> copia = new ArrayList<>(grafo.getCidadesVisitaveis());
        Collections.shuffle(copia, random);
        return new Rota(grafo, copia);
    }

    /** Uma nova rota no mesmo grafo, com outra ordem. Usado pelos operadores genéticos. */
    public Rota comOrdem(List<Cidade> novaOrdem) {
        return new Rota(grafo, novaOrdem);
    }

    /** depósito -> 1ª -> ... -> última -> depósito. Ligação inexistente soma CUSTO_INFINITO. */
    private double calcularCusto() {
        double total = 0;
        List<Cidade> caminho = getCaminhoCompleto();
        for (int i = 0; i < caminho.size() - 1; i++) {
            total += grafo.custo(caminho.get(i), caminho.get(i + 1));
        }
        return total;
    }

    public double custo() {
        return custo;
    }

    // menor custo, maior fitness
    public double fitness() {
        return 1.0 / custo;
    }

    /** Possível = não usa nenhuma ligação inexistente. */
    public boolean isPossivel() {
        return custo < Grafo.CUSTO_INFINITO;
    }

    /** Quantas ligações do caminho não existem no grafo (cada uma custou CUSTO_INFINITO). */
    public int ligacoesInexistentes() {
        int total = 0;
        List<Cidade> caminho = getCaminhoCompleto();
        for (int i = 0; i < caminho.size() - 1; i++) {
            if (!grafo.temAresta(caminho.get(i), caminho.get(i + 1))) {
                total++;
            }
        }
        return total;
    }

    public int tamanho() {
        return cidades.size();
    }

    public Cidade cidadeEm(int posicao) {
        return cidades.get(posicao);
    }

    /** Só o cromossomo (as cidades do meio). */
    public List<Cidade> getCidades() {
        return cidades; // seguro: a lista não pode ser modificada
    }

    /** O caminho de verdade: com o depósito no começo e no fim. */
    public List<Cidade> getCaminhoCompleto() {
        List<Cidade> caminho = new ArrayList<>();
        caminho.add(grafo.getDeposito());
        caminho.addAll(cidades);
        caminho.add(grafo.getDeposito());
        return caminho;
    }

    /** Ex.: "1,2,3,4,9,10,14,13,12,8,1" */
    public String caminhoComoTexto() {
        return getCaminhoCompleto().stream().map(Cidade::toString).collect(Collectors.joining(","));
    }

    /**
     * Identifica o ciclo, sem importar o sentido: 1,2,3,...,8,1 e 1,8,...,3,2,1 dão a mesma chave.
     * Truque: das duas leituras, usa sempre a que começa pela cidade de número menor
     * (a 1ª e a última do meio nunca são a mesma, então só uma das leituras serve).
     */
    public String chaveCiclo() {
        List<Cidade> sentido = new ArrayList<>(cidades);
        if (sentido.get(0).getId() > sentido.get(sentido.size() - 1).getId()) {
            Collections.reverse(sentido);
        }
        return sentido.toString();
    }

    @Override
    public String toString() {
        return String.format("%s (custo %.0f)", caminhoComoTexto(), custo);
    }
}
