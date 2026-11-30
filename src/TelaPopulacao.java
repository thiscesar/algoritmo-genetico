import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Responsabilidade: mostrar os indivíduos de uma geração (rota e custo) numa tabela,
 * do melhor para o pior. Serve para acompanhar a convergência.
 */
public final class TelaPopulacao {

    private TelaPopulacao() {
    }

    /** Mostra os "quantos" melhores (ou todos) e espera o usuário fechar. */
    public static void mostrar(Component pai, int geracao, List<Rota> populacao, int quantos) {
        List<Rota> ordenada = new ArrayList<>(populacao);
        ordenada.sort(Comparator.comparingDouble(Rota::custo));
        int n = Math.min(quantos, ordenada.size());

        String[] colunas = { "#", "Rota", "Custo", "Possível?" };
        Object[][] linhas = new Object[n][];
        for (int i = 0; i < n; i++) {
            Rota r = ordenada.get(i);
            linhas[i] = new Object[] { i + 1, r.caminhoComoTexto(), (int) r.custo(), r.isPossivel() ? "sim" : "não" };
        }

        JTable tabela = new JTable(linhas, colunas);
        tabela.setEnabled(false); // só para ver, sem editar
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setPreferredSize(new Dimension(550, 400));

        JOptionPane.showMessageDialog(pai, rolagem,
                "Geração " + geracao + " - " + n + " de " + populacao.size() + " indivíduos",
                JOptionPane.PLAIN_MESSAGE);
    }
}
