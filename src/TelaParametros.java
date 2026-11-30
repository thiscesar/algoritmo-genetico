import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.GridLayout;
import java.lang.reflect.InvocationTargetException;

/**
 * Responsabilidade: perguntar ao usuário os parâmetros do AG antes de começar.
 * Cada campo só aceita valores dentro das faixas de Parametros, então não há
 * como confirmar uma configuração fora do enunciado.
 * Não sabe nada de como o AG funciona.
 */
public final class TelaParametros {
    private final JSpinner populacao;
    private final JSpinner geracoes;
    private final JSpinner intervalo;    // em %
    private final JSpinner cruzamento;   // em %
    private final JComboBox<Double> mutacao; // em fração, mostrada como %
    private final JSpinner torneio;
    private final JComboBox<Cruzamento.Tipo> tipoCruzamento;
    private final JComboBox<Mutacao.Tipo> tipoMutacao;
    private final JComboBox<AlgoritmoGenetico.CriterioParada> criterio;
    private final JTextField semente;    // vazio = aleatória

    private TelaParametros(Parametros inicial) {
        populacao = new JSpinner(new SpinnerNumberModel(inicial.tamanhoPopulacao(),
                Parametros.POPULACAO_MIN, Parametros.POPULACAO_MAX, 10));
        geracoes = new JSpinner(new SpinnerNumberModel(inicial.maxGeracoes(),
                Parametros.GERACOES_MIN, Parametros.GERACOES_MAX, 10));
        intervalo = new JSpinner(new SpinnerNumberModel(emPorcento(inicial.intervaloGeracao()),
                emPorcento(Parametros.INTERVALO_MIN), emPorcento(Parametros.INTERVALO_MAX), 5));
        cruzamento = new JSpinner(new SpinnerNumberModel(emPorcento(inicial.taxaCruzamento()),
                emPorcento(Parametros.CRUZAMENTO_MIN), emPorcento(Parametros.CRUZAMENTO_MAX), 1));
        torneio = new JSpinner(new SpinnerNumberModel(inicial.tamanhoTorneio(),
                Parametros.TORNEIO_MIN, Parametros.TORNEIO_MAX, 1));

        // mutação: lista fechada 0,5% ... 1,0% (com setinhas, somar 0.1 várias vezes dá 0.7000000001)
        mutacao = new JComboBox<>();
        for (int milesimos = 5; milesimos <= 10; milesimos++) {
            mutacao.addItem(milesimos / 1000.0);
        }
        mutacao.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                    boolean selecionado, boolean foco) {
                String texto = valor == null ? "" : String.format("%.1f%%", (Double) valor * 100);
                return super.getListCellRendererComponent(lista, texto, indice, selecionado, foco);
            }
        });
        mutacao.setSelectedItem(inicial.taxaMutacao());

        tipoCruzamento = new JComboBox<>(Cruzamento.Tipo.values());
        tipoCruzamento.setSelectedItem(inicial.tipoCruzamento());
        tipoMutacao = new JComboBox<>(Mutacao.Tipo.values());
        tipoMutacao.setSelectedItem(inicial.tipoMutacao());
        criterio = new JComboBox<>(AlgoritmoGenetico.CriterioParada.values());
        criterio.setSelectedItem(inicial.criterioParada());
        semente = new JTextField(inicial.semente() == null ? "" : inicial.semente().toString());

        // gerações só valem no critério "limite de gerações"
        criterio.addActionListener(e -> atualizarCampoGeracoes());
        atualizarCampoGeracoes();
    }

    /**
     * Abre o formulário e espera o usuário. Devolve os parâmetros escolhidos,
     * ou null se ele cancelar. Pode ser chamado de qualquer thread.
     */
    public static Parametros perguntar(Parametros inicial) {
        Parametros[] resposta = new Parametros[1];
        try {
            SwingUtilities.invokeAndWait(() -> resposta[0] = new TelaParametros(inicial).mostrar());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new RuntimeException(e.getCause());
        }
        return resposta[0];
    }

    private Parametros mostrar() {
        JPanel painel = new JPanel(new GridLayout(0, 2, 10, 6));
        linha(painel, "Tamanho da população (mín. 100)", populacao);
        linha(painel, "Critério de parada", criterio);
        linha(painel, "Máximo de gerações (mín. 50)", geracoes);
        linha(painel, "Intervalo de geração (% substituída)", intervalo);
        linha(painel, "Taxa de cruzamento (60% a 80%)", cruzamento);
        linha(painel, "Operador de cruzamento", tipoCruzamento);
        linha(painel, "Taxa de mutação por gene (0,5% a 1%)", mutacao);
        linha(painel, "Operador de mutação", tipoMutacao);
        linha(painel, "Tamanho do torneio", torneio);
        linha(painel, "Semente (vazio = aleatória)", semente);

        // repete enquanto a semente digitada não for um número
        while (true) {
            int escolha = JOptionPane.showConfirmDialog(null, painel, "Parâmetros do Algoritmo Genético",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (escolha != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                return lerCampos();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "A semente deve ser um número inteiro (ou ficar vazia).",
                        "Semente inválida", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Parametros lerCampos() {
        String textoSemente = semente.getText().trim();
        return new Parametros(
                (Integer) populacao.getValue(),
                (Integer) geracoes.getValue(),
                (Integer) intervalo.getValue() / 100.0,
                (Integer) cruzamento.getValue() / 100.0,
                (Double) mutacao.getSelectedItem(),
                (Integer) torneio.getValue(),
                (Cruzamento.Tipo) tipoCruzamento.getSelectedItem(),
                (Mutacao.Tipo) tipoMutacao.getSelectedItem(),
                (AlgoritmoGenetico.CriterioParada) criterio.getSelectedItem(),
                textoSemente.isEmpty() ? null : Long.valueOf(textoSemente));
    }

    private void atualizarCampoGeracoes() {
        geracoes.setEnabled(criterio.getSelectedItem() == AlgoritmoGenetico.CriterioParada.LIMITE_DE_GERACOES);
    }

    private static void linha(JPanel painel, String rotulo, JComponent campo) {
        painel.add(new JLabel(rotulo));
        painel.add(campo);
    }

    private static int emPorcento(double fracao) {
        return (int) Math.round(fracao * 100);
    }
}
