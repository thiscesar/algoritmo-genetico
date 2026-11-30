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
            // semente: a digitada, ou uma sorteada (mostrada no título para poder repetir a execução)
            long semente = parametros.semente() != null ? parametros.semente() : new Random().nextInt(1_000_000);
            tela.prepararNovaExecucao("Caixeiro-viajante com Algoritmo Genético — semente " + semente);
            AlgoritmoGenetico ag = new AlgoritmoGenetico(parametros, new Random(semente));

            try {
                // a tela acompanha o algoritmo (ver Acompanhamento)
                AlgoritmoGenetico.Resultado resultado = ag.executar(grafo, tela);

                // o fim: melhor rota em destaque na tela (e no terminal)
                tela.mostrarResultado(resultado);
                System.out.printf("Fim na geração %d — critério: %s — %.0f%% da população na mesma rota%n",
                        resultado.geracoes(), resultado.motivo(), resultado.convergencia() * 100);
                System.out.println("Melhor rota encontrada: " + resultado.melhor());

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
