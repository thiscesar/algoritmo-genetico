/**
 * Um nó do grafo. Tem um número (o rótulo do enunciado: 1, 2, 3, 4, 8...)
 * e uma posição (x, y) em pixels, usada só para desenhar.
 * Quanto custa ir de uma cidade a outra quem sabe é o Grafo.
 */
public class Cidade {
    private final int id;
    private final int x;
    private final int y;

    public Cidade(int id, int x, int y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public int getId() {
        return id;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    @Override
    public String toString() {
        return String.valueOf(id);
    }
}
