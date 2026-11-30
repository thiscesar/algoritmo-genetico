package tela;

/**
 * Responsabilidade: decidir quando o algoritmo pode seguir para a próxima geração.
 * Os botões mudam o estado; a thread do algoritmo pergunta "posso continuar?".
 * Não sabe nada de desenho nem de algoritmo genético.
 */
public class Controle {

    /**
     * Lançada na thread do algoritmo quando o usuário aperta Reiniciar.
     * Sobe pelo AlgoritmoGenetico.executar (que nem sabe dela) até o Main.
     */
    public static class Reiniciado extends RuntimeException {
        public Reiniciado() {
            super("execução reiniciada pelo usuário");
        }
    }

    private boolean pausado = true;          // começa parado, esperando o Start
    private boolean avancarUmPasso = false;
    private boolean reinicioPedido = false;

    public synchronized void iniciar() {
        pausado = false;
        notifyAll(); // acorda a thread do algoritmo, se estiver esperando
    }

    public synchronized void parar() {
        pausado = true;
    }

    public synchronized void avancar() {
        avancarUmPasso = true;
        notifyAll();
    }

    /** Botão Reiniciar: acorda quem estiver esperando para que a execução atual pare. */
    public synchronized void pedirReinicio() {
        reinicioPedido = true;
        notifyAll();
    }

    /** Volta ao estado inicial (parado, sem pedidos) para uma nova execução. */
    public synchronized void reiniciarEstado() {
        pausado = true;
        avancarUmPasso = false;
        reinicioPedido = false;
    }

    /**
     * Chamado pela thread do algoritmo: fica esperando enquanto estiver pausado.
     * Se o usuário pedir para reiniciar, lança Reiniciado em vez de seguir.
     */
    public synchronized void aguardarVez() {
        while (pausado && !avancarUmPasso && !reinicioPedido) {
            esperar();
        }
        if (reinicioPedido) {
            throw new Reiniciado();
        }
        avancarUmPasso = false; // o passo foi usado
    }

    /** Depois que o AG termina: espera o usuário apertar Reiniciar. */
    public synchronized void aguardarReinicio() {
        while (!reinicioPedido) {
            esperar();
        }
    }

    private void esperar() {
        try {
            wait(); // dorme até alguém chamar notifyAll()
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Reiniciado();
        }
    }
}
