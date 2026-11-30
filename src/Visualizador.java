import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsabilidade: mostrar na tela a evolução do algoritmo e conversar com o usuário.
 * Desenha o grafo com a melhor rota da geração atual destacada e um gráfico do custo
 * ao longo do tempo; pergunta se quer ver a população e se quer seguir mais gerações.
 * Não sabe nada sobre como o algoritmo funciona: só implementa o Acompanhamento.
 */
public class Visualizador extends JPanel implements Acompanhamento {
    // opções da pergunta do início de cada geração (enunciado: todos, ou só os 10 ou 20 melhores)
    private static final String[] OPCOES_POPULACAO = { "Não", "10 melhores", "20 melhores", "Todas", "Não perguntar mais" };
    private static final int[] QUANTOS_POR_OPCAO = { 0, 10, 20, Integer.MAX_VALUE };

    private static final int MARGEM = 30;
    private static final int ALTURA_TEXTO = 60;
    private static final int ALTURA_GRAFICO = 150;
    private static final int RAIO = 18;

    private static final Color FUNDO = new Color(24, 24, 32);
    private static final Color COR_ARESTA = new Color(85, 85, 105);
    private static final Color COR_ROTA = new Color(90, 170, 255);
    private static final Color COR_IMPOSSIVEL = new Color(235, 80, 80);
    private static final Color COR_NO = new Color(40, 40, 56);
    private static final Color COR_DEPOSITO = new Color(235, 150, 150);
    private static final Color COR_GRAFICO = new Color(120, 220, 140);
    private static final Color COR_TEXTO = new Color(230, 230, 240);
    private static final Color COR_TEXTO_FRACO = new Color(150, 150, 170);
    private static final Color COR_BORDA = new Color(60, 60, 75);

    private final Grafo grafo;
    private final int pausaMs;
    private final Controle controle = new Controle();
    private final List<Double> historico = new ArrayList<>();
    private final JCheckBox perguntarPopulacao = new JCheckBox("Perguntar se quer ver a população", true);
    private final JButton start = new JButton("Start");
    private final JButton parar = new JButton("Parar");
    private final JButton avancar = new JButton("Avançar");
    private final JButton reiniciar = new JButton("Reiniciar");
    private JFrame janela;
    private Rota melhorRota;
    private int geracao;
    private AlgoritmoGenetico.Resultado resultado; // preenchido só quando o AG termina

    private Visualizador(Grafo grafo, int pausaMs) {
        this.grafo = grafo;
        this.pausaMs = pausaMs;
        setPreferredSize(new Dimension(800, 900));
        setBackground(FUNDO);
    }

    /** Cria a janela. Antes de cada execução, chame prepararNovaExecucao. */
    public static Visualizador abrir(Grafo grafo, int pausaMs) {
        Visualizador visualizador = new Visualizador(grafo, pausaMs);
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame();
            visualizador.janela = janela;
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.setLayout(new BorderLayout());
            janela.add(visualizador, BorderLayout.CENTER);
            janela.add(visualizador.criarBotoes(), BorderLayout.SOUTH);
            janela.pack();
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
        return visualizador;
    }

    /**
     * Limpa a tela (rota, gráfico, resultado) e volta os botões ao estado inicial:
     * parado, esperando Start ou Avançar.
     */
    public void prepararNovaExecucao(String titulo) {
        controle.reiniciarEstado();
        naThreadDoSwing(() -> {
            historico.clear();
            melhorRota = null;
            resultado = null;
            geracao = 0;
            start.setEnabled(true);
            parar.setEnabled(false);
            avancar.setEnabled(true);
            perguntarPopulacao.setEnabled(true);
            janela.setTitle(titulo);
            repaint();
        });
    }

    /** Depois do fim da execução: espera o usuário apertar Reiniciar. */
    public void aguardarReinicio() {
        controle.aguardarReinicio();
    }

    /**
     * Antes de cada geração: espera o Start/Avançar e pergunta se quer ver a população.
     * A pergunta pode ser desligada pela caixa "Perguntar..." (ou pela opção "Não perguntar mais").
     */
    @Override
    public void inicioDaGeracao(int geracao, List<Rota> populacao) {
        controle.aguardarVez(); // se estiver parado, espera aqui até Start ou Avançar
        naThreadDoSwing(() -> {
            if (!perguntarPopulacao.isSelected()) {
                return;
            }
            int escolha = JOptionPane.showOptionDialog(this,
                    "Início da geração " + geracao + ". Quer ver os indivíduos da população?",
                    "Ver população", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, OPCOES_POPULACAO, OPCOES_POPULACAO[0]);
            if (escolha == OPCOES_POPULACAO.length - 1) {
                perguntarPopulacao.setSelected(false); // "Não perguntar mais"
            } else if (escolha > 0) { // fechar a janela (-1) ou "Não" (0): não mostra
                TelaPopulacao.mostrar(this, geracao, populacao, QUANTOS_POR_OPCAO[escolha]);
            }
        });
    }

    /** Recebe a melhor rota de uma geração e redesenha a tela. */
    @Override
    public void fimDaGeracao(int geracao, Rota rota) {
        // tudo que mexe na tela precisa rodar na thread do Swing
        SwingUtilities.invokeLater(() -> {
            this.geracao = geracao;
            this.melhorRota = rota;
            this.historico.add(rota.custo());
            repaint();
        });
        pausar();
    }

    /** No limite de gerações: pergunta se segue mais GERACOES_EXTRAS. */
    @Override
    public boolean seguirMaisGeracoes(int geracao) {
        boolean[] resposta = new boolean[1];
        naThreadDoSwing(() -> {
            int escolha = JOptionPane.showConfirmDialog(this,
                    String.format("Chegou à geração %d.%nSeguir mais %d gerações?",
                            geracao, AlgoritmoGenetico.GERACOES_EXTRAS),
                    "Limite de gerações", JOptionPane.YES_NO_OPTION);
            resposta[0] = escolha == JOptionPane.YES_OPTION;
        });
        return resposta[0];
    }

    /** O AG terminou: mostra a melhor rota em destaque e desliga os botões (menos o Reiniciar). */
    public void mostrarResultado(AlgoritmoGenetico.Resultado resultado) {
        SwingUtilities.invokeLater(() -> {
            this.resultado = resultado;
            this.melhorRota = resultado.melhor();
            start.setEnabled(false);
            parar.setEnabled(false);
            avancar.setEnabled(false);
            perguntarPopulacao.setEnabled(false);
            repaint();
        });
    }

    /**
     * Os métodos acima são chamados pela thread do algoritmo, mas janelas só podem
     * ser abertas na thread do Swing: roda lá e espera terminar (invokeAndWait).
     */
    private static void naThreadDoSwing(Runnable tarefa) {
        try {
            SwingUtilities.invokeAndWait(tarefa);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new RuntimeException(e.getCause());
        }
    }

    private JPanel criarBotoes() {
        parar.setEnabled(false); // começa parado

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

        // funciona a qualquer momento: parado, rodando ou depois do fim
        reiniciar.addActionListener(e -> controle.pedirReinicio());

        JPanel painel = new JPanel();
        painel.setBackground(FUNDO);
        painel.add(start);
        painel.add(parar);
        painel.add(avancar);
        painel.add(reiniciar);
        perguntarPopulacao.setBackground(FUNDO);
        perguntarPopulacao.setForeground(COR_TEXTO);
        painel.add(perguntarPopulacao);
        return painel;
    }

    private void pausar() {
        try {
            Thread.sleep(pausaMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ---------- desenho ----------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        desenharTexto(g2);
        desenharGrafo(g2); // o grafo aparece desde o começo, antes mesmo do Start
        desenharGrafico(g2);
    }

    private void desenharTexto(Graphics2D g2) {
        int y = MARGEM + 10;
        if (resultado != null) {
            g2.setColor(COR_GRAFICO);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
            g2.drawString(String.format("Melhor rota: %s    Custo: %.0f",
                    resultado.melhor().caminhoComoTexto(), resultado.melhor().custo()), MARGEM, y);
            g2.setColor(COR_TEXTO_FRACO);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            g2.drawString(String.format("Fim na geração %d — critério: %s — %.0f%% da população na mesma rota",
                    resultado.geracoes(), resultado.motivo(), resultado.convergencia() * 100), MARGEM, y + 24);
            return;
        }

        g2.setColor(COR_TEXTO);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        if (melhorRota == null) {
            g2.drawString("Aperte Start (ou Avançar para ir uma geração por vez)", MARGEM, y);
            return;
        }
        g2.drawString(String.format("Geração %d    Custo: %.0f", geracao, melhorRota.custo()), MARGEM, y);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        int inexistentes = melhorRota.ligacoesInexistentes();
        String situacao = melhorRota.isPossivel() ? ""
                : inexistentes == 1 ? "   (impossível: 1 ligação inexistente, em vermelho)"
                : "   (impossível: " + inexistentes + " ligações inexistentes, em vermelho)";
        g2.setColor(melhorRota.isPossivel() ? COR_TEXTO_FRACO : COR_IMPOSSIVEL);
        g2.drawString("Melhor rota: " + melhorRota.caminhoComoTexto() + situacao, MARGEM, y + 24);
    }

    /** Converte as posições (x, y) das cidades para pixels, mantendo a proporção do desenho. */
    private Point naTela(Cidade c) {
        float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE;
        float minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (Cidade k : grafo.getCidades()) {
            minX = Math.min(minX, k.getX());
            maxX = Math.max(maxX, k.getX());
            minY = Math.min(minY, k.getY());
            maxY = Math.max(maxY, k.getY());
        }
        int folga = RAIO + 20; // espaço para o círculo e os números não saírem da área
        int largura = getWidth() - 2 * MARGEM - 2 * folga;
        int altura = getHeight() - (MARGEM + ALTURA_TEXTO) - ALTURA_GRAFICO - 2 * MARGEM - 2 * folga;
        double escala = Math.min(largura / Math.max(maxX - minX, 1f), altura / Math.max(maxY - minY, 1f));

        // centraliza o desenho na área
        double sobraX = largura - (maxX - minX) * escala;
        double sobraY = altura - (maxY - minY) * escala;
        int x = (int) (MARGEM + folga + sobraX / 2 + (c.getX() - minX) * escala);
        int y = (int) (MARGEM + ALTURA_TEXTO + folga + sobraY / 2 + (c.getY() - minY) * escala);
        return new Point(x, y);
    }

    private void desenharGrafo(Graphics2D g2) {
        // 1. todas as arestas do grafo, em cinza, com o peso no meio
        g2.setStroke(new BasicStroke(1.5f));
        for (Grafo.Aresta a : grafo.getArestas()) {
            Point p = naTela(a.a());
            Point q = naTela(a.b());
            g2.setColor(COR_ARESTA);
            g2.drawLine(p.x, p.y, q.x, q.y);
        }

        // 2. a melhor rota por cima: azul com setas; ligação inexistente em vermelho tracejado
        if (melhorRota != null) {
            List<Cidade> caminho = melhorRota.getCaminhoCompleto();
            for (int i = 0; i < caminho.size() - 1; i++) {
                Cidade de = caminho.get(i);
                Cidade para = caminho.get(i + 1);
                boolean existe = grafo.temAresta(de, para);
                g2.setColor(existe ? COR_ROTA : COR_IMPOSSIVEL);
                g2.setStroke(existe ? new BasicStroke(4f)
                        : new BasicStroke(3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 10f, 8f }, 0f));
                Point p = naTela(de);
                Point q = naTela(para);
                g2.drawLine(p.x, p.y, q.x, q.y);
                desenharSeta(g2, p, q);
            }
        }

        // 3. os pesos (depois da rota, para ficarem legíveis por cima das linhas)
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        List<Rectangle> ocupados = new ArrayList<>();
        for (Grafo.Aresta a : grafo.getArestas()) {
            desenharPeso(g2, a, ocupados);
        }

        // 4. os nós: círculos numerados, o depósito em destaque
        g2.setStroke(new BasicStroke(2f));
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        FontMetrics fm = g2.getFontMetrics();
        for (Cidade c : grafo.getCidades()) {
            Point p = naTela(c);
            boolean deposito = c == grafo.getDeposito();
            g2.setColor(deposito ? COR_DEPOSITO : COR_NO);
            g2.fillOval(p.x - RAIO, p.y - RAIO, 2 * RAIO, 2 * RAIO);
            g2.setColor(COR_ROTA);
            g2.drawOval(p.x - RAIO, p.y - RAIO, 2 * RAIO, 2 * RAIO);
            String rotulo = String.valueOf(c.getId());
            g2.setColor(deposito ? FUNDO : COR_TEXTO);
            g2.drawString(rotulo, p.x - fm.stringWidth(rotulo) / 2, p.y + fm.getAscent() / 2 - 2);
        }
    }

    /** Uma ponta de seta a 70% do caminho de p até q, mostrando o sentido da rota. */
    private void desenharSeta(Graphics2D g2, Point p, Point q) {
        double angulo = Math.atan2(q.y - p.y, q.x - p.x);
        double x = p.x + (q.x - p.x) * 0.7;
        double y = p.y + (q.y - p.y) * 0.7;
        int tamanho = 12;
        int[] xs = {
                (int) x,
                (int) (x - tamanho * Math.cos(angulo - Math.PI / 7)),
                (int) (x - tamanho * Math.cos(angulo + Math.PI / 7)) };
        int[] ys = {
                (int) y,
                (int) (y - tamanho * Math.sin(angulo - Math.PI / 7)),
                (int) (y - tamanho * Math.sin(angulo + Math.PI / 7)) };
        Stroke antes = g2.getStroke();
        g2.setStroke(new BasicStroke(1f));
        g2.fillPolygon(xs, ys, 3);
        g2.setStroke(antes);
    }

    /**
     * O peso de uma aresta, com um fundo escuro atrás. Fica no meio da aresta; se ali
     * já houver outro peso (duas arestas que se cruzam no meio), tenta mais para um dos lados.
     */
    private void desenharPeso(Graphics2D g2, Grafo.Aresta aresta, List<Rectangle> ocupados) {
        String texto = String.format("%.0f", aresta.peso());
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(texto) + 6;
        int h = fm.getAscent() + 2;
        Point p = naTela(aresta.a());
        Point q = naTela(aresta.b());

        Rectangle caixa = null;
        for (double fracao : new double[] { 0.5, 0.4, 0.6, 0.3, 0.7 }) {
            int x = (int) (p.x + (q.x - p.x) * fracao);
            int y = (int) (p.y + (q.y - p.y) * fracao);
            caixa = new Rectangle(x - w / 2, y - h / 2, w, h);
            if (ocupados.stream().noneMatch(caixa::intersects)) {
                break; // achou um lugar livre
            }
        }
        ocupados.add(caixa);

        g2.setColor(FUNDO);
        g2.fillRoundRect(caixa.x, caixa.y, caixa.width, caixa.height, 6, 6);
        g2.setColor(COR_TEXTO_FRACO);
        g2.drawString(texto, caixa.x + 3, caixa.y + fm.getAscent() - 1);
    }

    /**
     * Custo da melhor rota a cada geração. A escala usa só as rotas possíveis:
     * as impossíveis (custo perto de 99999 ou mais) achatariam todo o resto do gráfico,
     * então elas aparecem como pontos vermelhos presos no topo.
     */
    private void desenharGrafico(Graphics2D g2) {
        int x0 = MARGEM;
        int y0 = getHeight() - ALTURA_GRAFICO - MARGEM;
        int largura = getWidth() - 2 * MARGEM;
        int altura = ALTURA_GRAFICO;

        g2.setStroke(new BasicStroke(1f));
        g2.setColor(COR_BORDA);
        g2.drawRect(x0, y0, largura, altura);

        g2.setColor(COR_TEXTO);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g2.drawString("Custo da melhor rota ao longo das gerações (vermelho no topo = ainda impossível)", x0 + 8, y0 + 16);

        int n = historico.size();
        if (n < 2) {
            return;
        }

        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (double custo : historico) {
            if (custo < Grafo.CUSTO_INFINITO) {
                min = Math.min(min, custo);
                max = Math.max(max, custo);
            }
        }
        boolean temPossivel = min <= max;
        double faixa = Math.max(max - min, 1);

        int topo = y0 + 28;           // linha das impossíveis
        int baseUtil = y0 + altura - 10;
        int alturaUtil = baseUtil - (topo + 12);

        int xAnterior = -1;
        int yAnterior = -1;
        for (int i = 0; i < n; i++) {
            double custo = historico.get(i);
            int x = x0 + 5 + (int) ((double) i / (n - 1) * (largura - 10));
            if (custo >= Grafo.CUSTO_INFINITO) {
                g2.setColor(COR_IMPOSSIVEL);
                g2.fillOval(x - 2, topo - 2, 4, 4);
                xAnterior = -1; // não liga impossível com possível
                continue;
            }
            int y = baseUtil - (int) ((custo - min) / faixa * alturaUtil);
            g2.setColor(COR_GRAFICO);
            g2.setStroke(new BasicStroke(2f));
            if (xAnterior >= 0) {
                g2.drawLine(xAnterior, yAnterior, x, y);
            } else {
                g2.fillOval(x - 2, y - 2, 4, 4);
            }
            xAnterior = x;
            yAnterior = y;
        }

        if (temPossivel) {
            g2.setColor(COR_TEXTO_FRACO);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            String textoMax = String.format("%.0f", max);
            String textoMin = String.format("%.0f", min);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(textoMax, x0 + largura - fm.stringWidth(textoMax) - 6, topo + 14);
            g2.drawString(textoMin, x0 + largura - fm.stringWidth(textoMin) - 6, baseUtil);
        }
    }
}
