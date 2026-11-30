import java.util.Random;

/**
 * Responsabilidade: montar o problema, configurar o algoritmo e escolher como mostrar o resultado.
 * Não contém nenhuma lógica do algoritmo genético nem de desenho.
 */
public class Main {
    public static void main(String[] args) {
        // 1. o problema: o grafo do enunciado, saindo e voltando ao nó 1
        Grafo grafo = Grafo.doTrabalho();

        // 2. a configuração: o usuário escolhe, partindo dos valores padrão
        Parametros parametros = TelaParametros.perguntar(Parametros.padrao());
        if (parametros == null) {
            System.exit(0); // cancelou
        }

        // 3. a tela (600 ms de pausa entre gerações, para dar tempo de ver a evolução)
        Visualizador tela = Visualizador.abrir(grafo, 600);

        // 4. cada volta do laço é uma execução; o botão Reiniciar começa a próxima
        while (true) {
            // semente: a digitada, ou uma sorteada se for 0 (mostrada no título para poder repetir a execução)
            int semente = parametros.semente();
            if (semente == 0) {
                semente = 1 + new Random().nextInt(999999);
            }
            tela.prepararNovaExecucao("Caixeiro-viajante com Algoritmo Genético - semente " + semente);
            AlgoritmoGenetico ag = new AlgoritmoGenetico(parametros, new Random(semente));

            try {
                // a tela acompanha o algoritmo (ver Acompanhamento)
                Rota melhor = ag.executar(grafo, tela);

                // o fim: melhor rota em destaque na tela (e no terminal)
                tela.mostrarResultado(melhor);
                System.out.println("Melhor rota encontrada: " + melhor);

                tela.aguardarReinicio();
            } catch (Controle.Reiniciado e) {
                // Reiniciar apertado no meio da execução: ela é abandonada
            }

            // nova configuração, partindo da última; Cancelar = repetir com os mesmos parâmetros
            Parametros novos = TelaParametros.perguntar(parametros);
            if (novos != null) {
                parametros = novos;
            }
        }
    }
}
