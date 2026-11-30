import java.util.Collections;
import java.util.List;

/**
 * Responsabilidade: os dois operadores de mutação (troca e inversão).
 * Mexem numa lista de cidades (o cromossomo) entre as posições i e j.
 * Não sorteia nada: quem escolhe as posições é o AlgoritmoGenetico.
 */
public final class Mutacao {

    public enum Tipo { TROCA, INVERSAO }

    private Mutacao() {
    }

    /**
     * Troca as cidades das posições i e j.
     * Muda os vizinhos das duas: até 4 ligações da rota são trocadas.
     */
    public static void troca(List<Cidade> cidades, int i, int j) {
        Collections.swap(cidades, i, j);
    }

    /**
     * Inverte o trecho entre i e j (inclusive).
     * Só as 2 ligações das pontas do trecho mudam; o miolo é percorrido ao contrário,
     * com as mesmas ligações (o grafo não é direcionado). É a ideia do 2-opt.
     */
    public static void inversao(List<Cidade> cidades, int i, int j) {
        Collections.reverse(cidades.subList(Math.min(i, j), Math.max(i, j) + 1));
    }
}
