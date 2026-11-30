package ag;

import java.util.Collections;
import java.util.List;

public class Mutacao {
    public enum Tipo {
        TROCA, INVERSAO
    }

    public static void troca(List<Cidade> cidades, int i, int j) {
        Collections.swap(cidades, i, j);
    }

    public static void inversao(List<Cidade> cidades, int i, int j) {
        Collections.reverse(cidades.subList(Math.min(i, j), Math.max(i, j) + 1));
    }
}
