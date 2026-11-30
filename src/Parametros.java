/**
 * Responsabilidade: guardar a configuração do AG e garantir que ela respeita o enunciado.
 * As faixas ficam aqui como constantes: a TelaParametros usa as mesmas,
 * então a regra existe num lugar só.
 * Taxas são guardadas como fração (0.70 = 70%).
 * semente null = aleatória (quem decide o número é o Main).
 */
public record Parametros(
        int tamanhoPopulacao,
        int maxGeracoes,
        double intervaloGeracao,
        double taxaCruzamento,
        double taxaMutacao,
        int tamanhoTorneio,
        Cruzamento.Tipo tipoCruzamento,
        Mutacao.Tipo tipoMutacao,
        AlgoritmoGenetico.CriterioParada criterioParada,
        Long semente) {

    // faixas do enunciado
    public static final int POPULACAO_MIN = 100;
    public static final int GERACOES_MIN = 50;
    public static final double CRUZAMENTO_MIN = 0.60;
    public static final double CRUZAMENTO_MAX = 0.80;
    public static final double MUTACAO_MIN = 0.005;
    public static final double MUTACAO_MAX = 0.01;

    // faixas nossas (o enunciado não fixa)
    public static final int POPULACAO_MAX = 10000;
    public static final int GERACOES_MAX = 10000;
    public static final double INTERVALO_MIN = 0.01;
    public static final double INTERVALO_MAX = 1.00;
    public static final int TORNEIO_MIN = 2;
    public static final int TORNEIO_MAX = 10;

    /** Confere as faixas assim que o record é criado. */
    public Parametros {
        exigir(tamanhoPopulacao >= POPULACAO_MIN && tamanhoPopulacao <= POPULACAO_MAX,
                "população deve estar entre " + POPULACAO_MIN + " e " + POPULACAO_MAX);
        exigir(maxGeracoes >= GERACOES_MIN && maxGeracoes <= GERACOES_MAX,
                "gerações devem estar entre " + GERACOES_MIN + " e " + GERACOES_MAX);
        exigir(intervaloGeracao >= INTERVALO_MIN && intervaloGeracao <= INTERVALO_MAX,
                "intervalo de geração deve estar entre 1% e 100%");
        exigir(taxaCruzamento >= CRUZAMENTO_MIN && taxaCruzamento <= CRUZAMENTO_MAX,
                "taxa de cruzamento deve estar entre 60% e 80%");
        exigir(taxaMutacao >= MUTACAO_MIN && taxaMutacao <= MUTACAO_MAX,
                "taxa de mutação deve estar entre 0,5% e 1%");
        exigir(tamanhoTorneio >= TORNEIO_MIN && tamanhoTorneio <= TORNEIO_MAX,
                "torneio deve estar entre " + TORNEIO_MIN + " e " + TORNEIO_MAX);
        exigir(tipoCruzamento != null && tipoMutacao != null && criterioParada != null,
                "escolha o cruzamento, a mutação e o critério de parada");
    }

    /** Os valores que os testes mostraram funcionar bem (ver CLAUDE.md). */
    public static Parametros padrao() {
        return new Parametros(100, 50, 0.60, 0.70, 0.01, 3,
                Cruzamento.Tipo.PMX, Mutacao.Tipo.INVERSAO,
                AlgoritmoGenetico.CriterioParada.LIMITE_DE_GERACOES, null);
    }

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new IllegalArgumentException(mensagem);
        }
    }
}
