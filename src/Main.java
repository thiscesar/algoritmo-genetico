import ag.*;
import tela.*;

import java.util.Random;

public class Main {
    public static void main(String[] args) {
        Grafo grafo = Grafo.gerarPadrao();

        Parametros parametros = TelaParametros.perguntar(Parametros.padrao());
        if (parametros == null) {
            System.exit(0);
        }

        int pausaEntreGeracoes = 600;
        Visualizador tela = Visualizador.abrir(grafo, pausaEntreGeracoes);

        while (true) {
            int semente = parametros.semente();
            if (semente == 0) {
                semente = 1 + new Random().nextInt(999999);
            }
            tela.prepararNovaExecucao("Caixeiro-viajante com Algoritmo Genético - semente " + semente);

            AlgoritmoGenetico ag = new AlgoritmoGenetico(parametros, new Random(semente));

            try {
                Rota melhor = ag.executar(grafo, tela);
                tela.mostrarResultado(melhor);
                System.out.println("Melhor rota encontrada: " + melhor);
                tela.aguardarReinicio();
            } catch (Controle.Reiniciado e) {
                // 
            }

            Parametros novos = TelaParametros.perguntar(parametros);
            if (novos != null) {
                parametros = novos;
            }
        }
    }
}
