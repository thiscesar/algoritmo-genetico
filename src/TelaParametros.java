import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import java.awt.GridLayout;
import java.util.Locale;

/**
 * Responsabilidade: perguntar ao usuário os parâmetros do AG.
 * Os campos com setinhas já têm mínimo e máximo, então não aceitam
 * valores fora das faixas do enunciado.
 */
public final class TelaParametros {

    private static final String[] TAXAS_MUTACAO = { "0.5", "0.6", "0.7", "0.8", "0.9", "1.0" }; // em %

    private TelaParametros() {
    }

    /** Abre o formulário e devolve os parâmetros escolhidos, ou null se cancelar. */
    public static Parametros perguntar(Parametros atual) {
        Parametros[] resposta = new Parametros[1];
        try {
            // janelas do Swing devem ser criadas na thread do Swing
            SwingUtilities.invokeAndWait(() -> resposta[0] = mostrar(atual));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return resposta[0];
    }

    private static Parametros mostrar(Parametros atual) {
        //                                                    valor inicial, mínimo, máximo, passo
        JSpinner populacao = new JSpinner(new SpinnerNumberModel(atual.tamanhoPopulacao(), 100, 10000, 10));
        JSpinner geracoes = new JSpinner(new SpinnerNumberModel(atual.maxGeracoes(), 50, 10000, 10));
        JSpinner intervalo = new JSpinner(new SpinnerNumberModel((int) Math.round(atual.intervaloGeracao() * 100), 1, 100, 5));
        JSpinner cruzamento = new JSpinner(new SpinnerNumberModel((int) Math.round(atual.taxaCruzamento() * 100), 60, 80, 1));
        JComboBox<String> mutacao = new JComboBox<>(TAXAS_MUTACAO);
        mutacao.setSelectedItem(String.format(Locale.US, "%.1f", atual.taxaMutacao() * 100));
        JSpinner torneio = new JSpinner(new SpinnerNumberModel(atual.tamanhoTorneio(), 2, 10, 1));
        JComboBox<Cruzamento.Tipo> tipoCruzamento = new JComboBox<>(Cruzamento.Tipo.values());
        tipoCruzamento.setSelectedItem(atual.tipoCruzamento());
        JComboBox<Mutacao.Tipo> tipoMutacao = new JComboBox<>(Mutacao.Tipo.values());
        tipoMutacao.setSelectedItem(atual.tipoMutacao());
        JSpinner semente = new JSpinner(new SpinnerNumberModel(atual.semente(), 0, 999999, 1));

        JPanel painel = new JPanel(new GridLayout(0, 2, 10, 6));
        painel.add(new JLabel("Tamanho da população (mín. 100)"));
        painel.add(populacao);
        painel.add(new JLabel("Máximo de gerações (mín. 50)"));
        painel.add(geracoes);
        painel.add(new JLabel("Intervalo de geração (% substituída)"));
        painel.add(intervalo);
        painel.add(new JLabel("Taxa de cruzamento % (60 a 80)"));
        painel.add(cruzamento);
        painel.add(new JLabel("Operador de cruzamento"));
        painel.add(tipoCruzamento);
        painel.add(new JLabel("Taxa de mutação por gene % (0.5 a 1)"));
        painel.add(mutacao);
        painel.add(new JLabel("Operador de mutação"));
        painel.add(tipoMutacao);
        painel.add(new JLabel("Tamanho do torneio"));
        painel.add(torneio);
        painel.add(new JLabel("Semente (0 = aleatória)"));
        painel.add(semente);

        int escolha = JOptionPane.showConfirmDialog(null, painel, "Parâmetros do Algoritmo Genético",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (escolha != JOptionPane.OK_OPTION) {
            return null;
        }
        return new Parametros(
                (Integer) populacao.getValue(),
                (Integer) geracoes.getValue(),
                (Integer) intervalo.getValue() / 100.0,
                (Integer) cruzamento.getValue() / 100.0,
                Double.parseDouble((String) mutacao.getSelectedItem()) / 100.0,
                (Integer) torneio.getValue(),
                (Cruzamento.Tipo) tipoCruzamento.getSelectedItem(),
                (Mutacao.Tipo) tipoMutacao.getSelectedItem(),
                (Integer) semente.getValue());
    }
}
