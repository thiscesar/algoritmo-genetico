package ag;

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

    public static Parametros padrao() {
        return new Parametros(100, 50, 0.60, 0.70, 0.01, 3,
                Cruzamento.Tipo.PMX, Mutacao.Tipo.INVERSAO, 0);
    }
}
