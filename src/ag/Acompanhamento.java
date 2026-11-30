package ag;

import java.util.List;

/**
 * Responsabilidade: definir o que o AG avisa (ou pergunta) a quem o acompanha.
 * O AG só conhece esta interface; quem a implementa (a tela, um teste) decide o que fazer.
 * Os três métodos são chamados na thread do algoritmo, e cada um pode bloquear
 * até o usuário responder. Para abandonar a execução (botão Reiniciar), eles podem
 * lançar uma exceção (Controle.Reiniciado), que atravessa o AG até quem chamou executar.
 */
public interface Acompanhamento {

    /** Antes de gerar a próxima geração, com a população atual (enunciado: "ver os indivíduos?"). */
    void inicioDaGeracao(int geracao, List<Rota> populacao);

    /** Depois de gerar a nova geração, com a melhor rota dela. */
    void fimDaGeracao(int geracao, Rota melhor);

    /** No limite de gerações: true para seguir mais GERACOES_EXTRAS. */
    boolean seguirMaisGeracoes(int geracao);
}
