package ag;

/**
 * Responsabilidade: guardar a configuração escolhida pelo usuário.
 * Taxas são guardadas como fração (0.70 = 70%). Semente 0 = aleatória.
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
        int semente) {

    /** Os valores que funcionaram bem nos testes. */
    public static Parametros padrao() {
        return new Parametros(100, 50, 0.60, 0.70, 0.01, 3,
                Cruzamento.Tipo.PMX, Mutacao.Tipo.INVERSAO, 0);
    }
}
