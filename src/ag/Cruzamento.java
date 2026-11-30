package ag;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Cruzamento {

    public enum Tipo {
        PMX, CX
    }

    public static List<Rota> pmx(Rota pai1, Rota pai2, int inicio, int fim) {
        Rota filho1 = pai1.comOrdem(List.of(pmxUmFilho(pai1, pai2, inicio, fim)));
        Rota filho2 = pai2.comOrdem(List.of(pmxUmFilho(pai2, pai1, inicio, fim)));
        return List.of(filho1, filho2);
    }

    private static Cidade[] pmxUmFilho(Rota doTrecho, Rota doResto, int inicio, int fim) {
        int n = doTrecho.tamanho();
        Cidade[] filho = new Cidade[n];

        Map<Cidade, Integer> posicaoNoTrecho = new HashMap<>();
        for (int i = inicio; i <= fim; i++) {
            filho[i] = doTrecho.cidadeEm(i);
            posicaoNoTrecho.put(filho[i], i);
        }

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

    public static List<Rota> cx(Rota pai1, Rota pai2) {
        int n = pai1.tamanho();

        Map<Cidade, Integer> posicaoNoPai1 = new HashMap<>();
        for (int i = 0; i < n; i++) {
            posicaoNoPai1.put(pai1.cidadeEm(i), i);
        }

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
