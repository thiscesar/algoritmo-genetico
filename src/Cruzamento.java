import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Responsabilidade: os dois operadores de cruzamento do trabalho (PMX e CX).
 * Cada um recebe dois pais e devolve dois filhos.
 * Não sorteia nada: quem escolhe os pontos de corte é o AlgoritmoGenetico.
 * Trabalha só com o cromossomo (as cidades do meio), então o depósito nunca sai da ponta.
 */
public final class Cruzamento {

    public enum Tipo { PMX, CX }

    private Cruzamento() {
    }

    // ---------- PMX ----------

    /**
     * Partially Mapped Crossover com 2 pontos de corte (inicio e fim, inclusive).
     * filho1 = trecho do pai1 + resto do pai2 (corrigido pelo mapeamento).
     * filho2 = trecho do pai2 + resto do pai1 (corrigido pelo mapeamento).
     */
    public static List<Rota> pmx(Rota pai1, Rota pai2, int inicio, int fim) {
        Rota filho1 = pai1.comOrdem(List.of(pmxUmFilho(pai1, pai2, inicio, fim)));
        Rota filho2 = pai2.comOrdem(List.of(pmxUmFilho(pai2, pai1, inicio, fim)));
        return List.of(filho1, filho2);
    }

    /** Um filho: o trecho vem de "doTrecho", o resto vem de "doResto". */
    private static Cidade[] pmxUmFilho(Rota doTrecho, Rota doResto, int inicio, int fim) {
        int n = doTrecho.tamanho();
        Cidade[] filho = new Cidade[n];

        // 1. copia o trecho e anota em que posição do trecho cada cidade está
        Map<Cidade, Integer> posicaoNoTrecho = new HashMap<>();
        for (int i = inicio; i <= fim; i++) {
            filho[i] = doTrecho.cidadeEm(i);
            posicaoNoTrecho.put(filho[i], i);
        }

        // 2. fora do trecho: pega do outro pai; se a cidade já foi usada no trecho,
        //    troca pelo par dela no mapeamento (repetindo até achar uma livre)
        for (int i = 0; i < n; i++) {
            if (i >= inicio && i <= fim) {
                continue;
            }
            Cidade c = doResto.cidadeEm(i);
            while (posicaoNoTrecho.containsKey(c)) {
                c = doResto.cidadeEm(posicaoNoTrecho.get(c));
            }
            filho[i] = c;
        }
        return filho;
    }

    // ---------- CX ----------

    /**
     * Cycle Crossover: acha o ciclo que começa na posição 0.
     * filho1 = posições do ciclo vindas do pai1, o resto do pai2.
     * filho2 = posições do ciclo vindas do pai2, o resto do pai1.
     */
    public static List<Rota> cx(Rota pai1, Rota pai2) {
        int n = pai1.tamanho();

        // onde cada cidade está no pai1, para achar o ciclo sem ficar procurando
        Map<Cidade, Integer> posicaoNoPai1 = new HashMap<>();
        for (int i = 0; i < n; i++) {
            posicaoNoPai1.put(pai1.cidadeEm(i), i);
        }

        // marca as posições do ciclo: pai2 nesta posição -> onde essa cidade está no pai1 -> ...
        boolean[] noCiclo = new boolean[n];
        int pos = 0;
        while (!noCiclo[pos]) {
            noCiclo[pos] = true;
            pos = posicaoNoPai1.get(pai2.cidadeEm(pos));
        }

        Cidade[] filho1 = new Cidade[n];
        Cidade[] filho2 = new Cidade[n];
        for (int i = 0; i < n; i++) {
            filho1[i] = noCiclo[i] ? pai1.cidadeEm(i) : pai2.cidadeEm(i);
            filho2[i] = noCiclo[i] ? pai2.cidadeEm(i) : pai1.cidadeEm(i);
        }
        return List.of(pai1.comOrdem(List.of(filho1)), pai2.comOrdem(List.of(filho2)));
    }
}
