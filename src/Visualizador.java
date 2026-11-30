import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsabilidade: mostrar na tela a evolução do algoritmo e conversar com o usuário.
 * Desenha o grafo com a melhor rota destacada e um gráfico do custo ao longo das gerações;
 * pergunta se quer ver a população e se quer seguir mais gerações.
 * Não sabe nada sobre como o algoritmo funciona: só implementa o Acompanhamento.
 */
public class Visualizador extends JPanel implements Acompanhamento {
    // opções da pergunta do início de cada geração (enunciado: todos, ou só os 10 ou 20 melhores)
    private static final String[] OPCOES = { "Não", "10 melhores", "20 melhores", "Todas", "Não perguntar mais" };
    private static final int[] QUANTOS = { 0, 10, 20, Integer.MAX_VALUE };

    private static final int RAIO = 18;           // raio dos círculos das cidades
    private static final int TOPO_GRAFICO = 650;  // onde começa o gráfico de custo
    private static final int ALTURA_GRAFICO = 140;

    private static final Color FUNDO = new Color(24, 24, 32);
    private static final Color COR_ARESTA = new Color(85, 85, 105);
    private static final Color COR_ROTA = new Color(90, 170, 255);
    private static final Color COR_IMPOSSIVEL = new Color(235, 80, 80);
    private static final Color COR_DEPOSITO = new Color(235, 150, 150);
    private static final Color COR_TEXTO = new Color(230, 230, 240);
    private static final Color COR_VERDE = new Color(120, 220, 140);

    private final Grafo grafo;
    private final int pausaMs;
    private final Controle controle = new Controle();
    private final List<Double> historico = new ArrayList<>(); // custo da melhor rota a cada geração
    private final JButton start = new JButton("Start");
    private final JButton parar = new JButton("Parar");
    private final JButton avancar = new JButton("Avançar");
    private final JButton reiniciar = new JButton("Reiniciar");
    private JFrame janela;
    private Rota melhorRota;
    private int geracao;
    private boolean terminou;
    private boolean perguntarPopulacao = true;

    private Visualizador(Grafo grafo, int pausaMs) {
        this.grafo = grafo;
        this.pausaMs = pausaMs;
        setPreferredSize(new Dimension(800, 820));
        setBackground(FUNDO);
    }

    /** Cria a janela. Antes de cada execução, chame prepararNovaExecucao. */
    public static Visualizador abrir(Grafo grafo, int pausaMs) {
        Visualizador visualizador = new Visualizador(grafo, pausaMs);
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame();
            visualizador.janela = janela;
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.setResizable(false); // o desenho usa posições fixas em pixels
            janela.add(visualizador, BorderLayout.CENTER);
            janela.add(visualizador.criarBotoes(), BorderLayout.SOUTH);
            janela.pack();
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
        return visualizador;
    }

    /** Limpa a tela e volta os botões ao início: parado, esperando Start ou Avançar. */
    public void prepararNovaExecucao(String titulo) {
        controle.reiniciarEstado();
        naThreadDoSwing(() -> {
            historico.clear();
            melhorRota = null;
            geracao = 0;
            terminou = false;
            perguntarPopulacao = true;
            start.setEnabled(true);
            parar.setEnabled(false);
            avancar.setEnabled(true);
            janela.setTitle(titulo);
            repaint();
        });
    }

    /** Depois do fim da execução: espera o usuário apertar Reiniciar. */
    public void aguardarReinicio() {
        controle.aguardarReinicio();
    }

    /** Antes de cada geração: espera o Start/Avançar e pergunta se quer ver a população. */
    @Override
    public void inicioDaGeracao(int geracao, List<Rota> populacao) {
        controle.aguardarVez(); // se estiver parado, espera aqui até Start ou Avançar
        if (!perguntarPopulacao) {
            return;
        }
        naThreadDoSwing(() -> {
            int escolha = JOptionPane.showOptionDialog(this,
                    "Início da geração " + geracao + ". Quer ver os indivíduos da população?",
                    "Ver população", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, OPCOES, OPCOES[0]);
            if (escolha == 4) {
                perguntarPopulacao = false; // "Não perguntar mais" (volta a perguntar ao reiniciar)
            } else if (escolha > 0) { // 0 = "Não", -1 = fechou a janela
                TelaPopulacao.mostrar(this, geracao, populacao, QUANTOS[escolha]);
            }
        });
    }

    /** Recebe a melhor rota da geração e redesenha a tela. */
    @Override
    public void fimDaGeracao(int geracao, Rota rota) {
        SwingUtilities.invokeLater(() -> {
            this.geracao = geracao;
            this.melhorRota = rota;
            this.historico.add(rota.custo());
            repaint();
        });
        try {
            Thread.sleep(pausaMs); // dá tempo de ver a evolução
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** No limite de gerações: pergunta se segue mais 20. */
    @Override
    public boolean seguirMaisGeracoes(int geracao) {
        boolean[] resposta = new boolean[1];
        naThreadDoSwing(() -> {
            int escolha = JOptionPane.showConfirmDialog(this,
                    "Chegou à geração " + geracao + ". Seguir mais " + AlgoritmoGenetico.GERACOES_EXTRAS + " gerações?",
                    "Limite de gerações", JOptionPane.YES_NO_OPTION);
            resposta[0] = escolha == JOptionPane.YES_OPTION;
        });
        return resposta[0];
    }

    /** O AG terminou: mostra a melhor rota em destaque. */
    public void mostrarResultado(Rota melhor) {
        SwingUtilities.invokeLater(() -> {
            melhorRota = melhor;
            terminou = true;
            start.setEnabled(false);
            parar.setEnabled(false);
            avancar.setEnabled(false);
            repaint();
        });
    }

    /**
     * Os métodos acima são chamados pela thread do algoritmo, mas janelas só podem
     * ser abertas na thread do Swing: roda lá e espera terminar.
     */
    private static void naThreadDoSwing(Runnable tarefa) {
        try {
            SwingUtilities.invokeAndWait(tarefa);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private JPanel criarBotoes() {
        start.addActionListener(e -> {
            controle.iniciar();
            start.setEnabled(false);
            parar.setEnabled(true);
            avancar.setEnabled(false);
        });
        parar.addActionListener(e -> {
            controle.parar();
            start.setEnabled(true);
            parar.setEnabled(false);
            avancar.setEnabled(true);
        });
        avancar.addActionListener(e -> controle.avancar());
        reiniciar.addActionListener(e -> controle.pedirReinicio()); // funciona a qualquer momento

        JPanel painel = new JPanel();
        painel.setBackground(FUNDO);
        painel.add(start);
        painel.add(parar);
        painel.add(avancar);
        painel.add(reiniciar);
        return painel;
    }

    // ---------- desenho ----------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        desenharTexto(g2);
        desenharGrafo(g2);
        desenharGrafico(g2);
    }

    private void desenharTexto(Graphics2D g2) {
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        if (melhorRota == null) {
            g2.setColor(COR_TEXTO);
            g2.drawString("Aperte Start (ou Avançar para ir uma geração por vez)", 30, 40);
        } else if (terminou) {
            g2.setColor(COR_VERDE);
            g2.drawString("FIM - Melhor rota: " + melhorRota.caminhoComoTexto()
                    + "   Custo: " + (int) melhorRota.custo(), 30, 40);
        } else {
            g2.setColor(melhorRota.isPossivel() ? COR_TEXTO : COR_IMPOSSIVEL);
            g2.drawString("Geração " + geracao + "   Custo: " + (int) melhorRota.custo()
                    + "   Rota: " + melhorRota.caminhoComoTexto(), 30, 40);
        }
    }

    private void desenharGrafo(Graphics2D g2) {
        // 1. todas as arestas do grafo, em cinza
        g2.setColor(COR_ARESTA);
        g2.setStroke(new BasicStroke(1.5f));
        for (Grafo.Aresta a : grafo.getArestas()) {
            g2.drawLine(a.a().getX(), a.a().getY(), a.b().getX(), a.b().getY());
        }

        // 2. a melhor rota por cima: azul; ligação que não existe, em vermelho
        if (melhorRota != null) {
            g2.setStroke(new BasicStroke(4f));
            List<Cidade> caminho = melhorRota.getCaminhoCompleto();
            for (int i = 0; i < caminho.size() - 1; i++) {
                Cidade de = caminho.get(i);
                Cidade para = caminho.get(i + 1);
                g2.setColor(grafo.temAresta(de, para) ? COR_ROTA : COR_IMPOSSIVEL);
                g2.drawLine(de.getX(), de.getY(), para.getX(), para.getY());
            }
        }

        // 3. o peso no meio de cada aresta, com um fundo escuro para dar para ler
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        for (Grafo.Aresta a : grafo.getArestas()) {
            int x = (a.a().getX() + a.b().getX()) / 2;
            int y = (a.a().getY() + a.b().getY()) / 2;
            g2.setColor(FUNDO);
            g2.fillRect(x - 10, y - 8, 20, 16);
            g2.setColor(COR_TEXTO);
            g2.drawString(String.valueOf((int) a.peso()), x - 7, y + 5);
        }

        // 4. as cidades: círculos com o número; o depósito (1) em rosa
        g2.setStroke(new BasicStroke(2f));
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        for (Cidade c : grafo.getCidades()) {
            g2.setColor(c == grafo.getDeposito() ? COR_DEPOSITO : FUNDO);
            g2.fillOval(c.getX() - RAIO, c.getY() - RAIO, 2 * RAIO, 2 * RAIO);
            g2.setColor(COR_ROTA);
            g2.drawOval(c.getX() - RAIO, c.getY() - RAIO, 2 * RAIO, 2 * RAIO);
            g2.setColor(c == grafo.getDeposito() ? FUNDO : COR_TEXTO);
            g2.drawString(String.valueOf(c.getId()), c.getX() - (c.getId() < 10 ? 4 : 8), c.getY() + 5);
        }
    }

    /**
     * Custo da melhor rota a cada geração. Só entram as gerações em que a melhor rota
     * já era possível: as impossíveis (custo perto de 99999) achatariam o gráfico.
     */
    private void desenharGrafico(Graphics2D g2) {
        int esquerda = 30;
        int largura = getWidth() - 60;
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(COR_ARESTA);
        g2.drawRect(esquerda, TOPO_GRAFICO, largura, ALTURA_GRAFICO);
        g2.setColor(COR_TEXTO);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g2.drawString("Custo da melhor rota ao longo das gerações (só rotas possíveis)", esquerda + 8, TOPO_GRAFICO + 16);

        // menor e maior custo possível, para a escala vertical
        double min = Double.MAX_VALUE;
        double max = 0;
        for (double custo : historico) {
            if (custo < Grafo.CUSTO_INFINITO) {
                min = Math.min(min, custo);
                max = Math.max(max, custo);
            }
        }
        if (max == 0 || historico.size() < 2) {
            return; // ainda não há rota possível para desenhar
        }
        g2.drawString("" + (int) max, esquerda + largura - 35, TOPO_GRAFICO + 32);
        g2.drawString("" + (int) min, esquerda + largura - 35, TOPO_GRAFICO + ALTURA_GRAFICO - 8);

        g2.setColor(COR_VERDE);
        g2.setStroke(new BasicStroke(2f));
        int xAnterior = -1;
        int yAnterior = -1;
        for (int i = 0; i < historico.size(); i++) {
            double custo = historico.get(i);
            if (custo >= Grafo.CUSTO_INFINITO) {
                continue;
            }
            int x = esquerda + i * largura / (historico.size() - 1);
            int y = TOPO_GRAFICO + ALTURA_GRAFICO - 15 - (int) ((custo - min) / Math.max(max - min, 1) * (ALTURA_GRAFICO - 45));
            if (xAnterior >= 0) {
                g2.drawLine(xAnterior, yAnterior, x, y);
            }
            xAnterior = x;
            yAnterior = y;
        }
    }
}
