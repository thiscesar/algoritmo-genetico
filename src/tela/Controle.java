package tela;

public class Controle {
    public static class Reiniciado extends RuntimeException {
        public Reiniciado() {
            super("execução reiniciada pelo usuário");
        }
    }

    private boolean pausado = true; // começa parado, esperando o Start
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

    public synchronized void pedirReinicio() {
        reinicioPedido = true;
        notifyAll();
    }

    public synchronized void reiniciarEstado() {
        pausado = true;
        avancarUmPasso = false;
        reinicioPedido = false;
    }

    public synchronized void aguardarVez() {
        while (pausado && !avancarUmPasso && !reinicioPedido) {
            esperar();
        }
        if (reinicioPedido) {
            throw new Reiniciado();
        }
        avancarUmPasso = false; // o passo foi usado
    }

    public synchronized void aguardarReinicio() {
        while (!reinicioPedido) {
            esperar();
        }
    }

    private void esperar() {
        try {
            wait();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Reiniciado();
        }
    }
}
