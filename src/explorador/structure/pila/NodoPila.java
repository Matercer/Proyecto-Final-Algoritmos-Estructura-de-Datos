package explorador.structure.pila;

public class NodoPila<T> {
    private final T dato;
    private NodoPila<T> siguiente;

    public NodoPila(T dato) {
        this.dato = dato;
    }

    public T getDato() {
        return dato;
    }

    public NodoPila<T> getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoPila<T> nodo) {
        this.siguiente = nodo;
    }
}
