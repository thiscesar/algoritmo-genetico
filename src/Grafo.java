import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Responsabilidade: guardar o grafo do trabalho e responder "quanto custa ir de A até B?".
 * Ligações que não existem custam CUSTO_INFINITO, assim uma rota impossível
 * continua sendo uma rota válida para o AG, só que muito cara.
 * Não sabe nada de algoritmo genético nem de desenho.
 */
public final class Grafo {
    public static final double CUSTO_INFINITO = 99999;

    private static final int ID_DEPOSITO = 1;

    /** Uma ligação que existe no grafo (usada para desenhar). */
    public record Aresta(Cidade a, Cidade b, double peso) {
    }

    private final Map<Integer, Cidade> cidades = new LinkedHashMap<>(); // id -> cidade
    private final double[][] custos; // custos[idA][idB]
    private final List<Aresta> arestas = new ArrayList<>();

    private Grafo(int maiorId) {
        custos = new double[maiorId + 1][maiorId + 1];
        for (double[] linha : custos) {
            Arrays.fill(linha, CUSTO_INFINITO); // começa tudo "sem ligação"
        }
    }

    /** O grafo do enunciado (atividade-ag-pcv.pdf). As posições imitam o desenho do PDF. */
    public static Grafo doTrabalho() {
        Grafo g = new Grafo(14);

        g.adicionarCidade(1, 300, 340);
        g.adicionarCidade(2, 328, 255);
        g.adicionarCidade(3, 437, 230);
        g.adicionarCidade(4, 556, 217);
        g.adicionarCidade(8, 410, 355);
        g.adicionarCidade(9, 515, 315);
        g.adicionarCidade(10, 620, 340);
        g.adicionarCidade(12, 350, 438);
        g.adicionarCidade(13, 483, 440);
        g.adicionarCidade(14, 578, 448);

        g.adicionarAresta(1, 2, 20);
        g.adicionarAresta(1, 8, 29);
        g.adicionarAresta(1, 12, 29);
        g.adicionarAresta(1, 13, 37);
        g.adicionarAresta(2, 3, 25);
        g.adicionarAresta(2, 8, 28);
        g.adicionarAresta(2, 12, 39);
        g.adicionarAresta(3, 4, 25);
        g.adicionarAresta(3, 8, 30);
        g.adicionarAresta(3, 13, 54);
        g.adicionarAresta(4, 9, 23);
        g.adicionarAresta(4, 10, 33);
        g.adicionarAresta(4, 14, 56);
        g.adicionarAresta(8, 12, 25);
        g.adicionarAresta(8, 13, 22);
        g.adicionarAresta(9, 10, 26);
        g.adicionarAresta(9, 13, 34);
        g.adicionarAresta(9, 14, 32);
        g.adicionarAresta(10, 14, 30);
        g.adicionarAresta(12, 13, 27);
        g.adicionarAresta(13, 14, 24);

        return g;
    }

    private void adicionarCidade(int id, float x, float y) {
        cidades.put(id, new Cidade(id, x, y));
    }

    /** O grafo não é direcionado: A -> B custa o mesmo que B -> A. */
    private void adicionarAresta(int idA, int idB, double peso) {
        custos[idA][idB] = peso;
        custos[idB][idA] = peso;
        arestas.add(new Aresta(cidades.get(idA), cidades.get(idB), peso));
    }

    public double custo(Cidade a, Cidade b) {
        return custos[a.getId()][b.getId()];
    }

    public boolean temAresta(Cidade a, Cidade b) {
        return custo(a, b) < CUSTO_INFINITO;
    }

    /** O nó 1: toda rota começa e termina nele. */
    public Cidade getDeposito() {
        return cidades.get(ID_DEPOSITO);
    }

    /** As cidades que o AG vai embaralhar: todas menos o depósito. */
    public List<Cidade> getCidadesVisitaveis() {
        List<Cidade> visitaveis = new ArrayList<>(cidades.values());
        visitaveis.remove(getDeposito());
        return visitaveis;
    }

    public List<Cidade> getCidades() {
        return List.copyOf(cidades.values());
    }

    public List<Aresta> getArestas() {
        return List.copyOf(arestas);
    }
}
