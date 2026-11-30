package ag;

import java.util.List;

public interface Acompanhamento {
    void inicioDaGeracao(int geracao, List<Rota> populacao);

    void fimDaGeracao(int geracao, Rota melhor);

    boolean seguirMaisGeracoes(int geracao);
}
