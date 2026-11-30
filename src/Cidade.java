/**
 * Um nó do grafo. Tem um número (o rótulo do enunciado: 1, 2, 3, 4, 8...)
 * e uma posição (x, y), usada só para desenhar.
 * Quanto custa ir de uma cidade a outra quem sabe é o Grafo.
 */
public class Cidade {
    private final int id;
    private final float x;
    private final float y;

    public Cidade(int id, float x, float y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public int getId() {
        return id;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    @Override
    public String toString() {
        return String.valueOf(id);
    }
}
