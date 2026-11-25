package explorador.structure.cola;

public class NodoCola<T> {
    private final T dato;
    private NodoCola<T> siguiente;

    public NodoCola(T dato) {
        this.dato = dato;
    }

    public T getDato() {
        return dato;
    }

    public NodoCola<T> getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoCola<T> nodo) {
        this.siguiente = nodo;
    }
}
