import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Responsabilidade: mostrar os indivíduos de uma geração (rota e custo) numa tabela.
 * Serve para acompanhar a convergência: dá para ver as rotas impossíveis sumindo
 * e a mesma rota se repetindo cada vez mais.
 * Precisa ser chamada na thread do Swing.
 */
public final class TelaPopulacao {

    private TelaPopulacao() {
    }

    /** Mostra os "quantos" melhores (ou todos, se quantos >= tamanho) e espera fechar. */
    public static void mostrar(Component pai, int geracao, List<Rota> populacao, int quantos) {
        List<Rota> ordenada = new ArrayList<>(populacao);
        ordenada.sort(Comparator.comparingDouble(Rota::custo));
        List<Rota> exibidas = ordenada.subList(0, Math.min(quantos, ordenada.size()));

        DefaultTableModel modelo = new DefaultTableModel(new Object[] { "#", "Rota", "Custo", "Possível?" }, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        for (int i = 0; i < exibidas.size(); i++) {
            Rota r = exibidas.get(i);
            int inexistentes = r.ligacoesInexistentes();
            String possivel = r.isPossivel() ? "sim"
                    : inexistentes == 1 ? "não (1 ligação inexistente)"
                    : "não (" + inexistentes + " ligações inexistentes)";
            modelo.addRow(new Object[] { i + 1, r.caminhoComoTexto(), String.format("%.0f", r.custo()), possivel });
        }

        JTable tabela = new JTable(modelo);
        tabela.getColumnModel().getColumn(0).setMaxWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(230);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(70);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(230);
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setPreferredSize(new Dimension(640, 400));

        long possiveis = populacao.stream().filter(Rota::isPossivel).count();
        JLabel resumo = new JLabel(String.format(
                "<html>Geração %d (início) — mostrando %d de %d indivíduos<br>"
                        + "Rotas possíveis: %d &nbsp;&nbsp; Convergência: %.0f%% da população na mesma rota</html>",
                geracao, exibidas.size(), populacao.size(), possiveis,
                AlgoritmoGenetico.convergencia(populacao) * 100));
        resumo.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JPanel painel = new JPanel(new BorderLayout());
        painel.add(resumo, BorderLayout.NORTH);
        painel.add(rolagem, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(pai, painel, "População da geração " + geracao, JOptionPane.PLAIN_MESSAGE);
    }
}
