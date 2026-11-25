package explorador.structure.abb;

public final class NodoABB<T> {
    private T dato;
    private NodoABB<T> izquierdo, derecho;

    public NodoABB(T dato) {
        this.dato = dato;
    }

    public T getDato() {
        return dato;
    }

    public void setDato(T dato) {
        this.dato = dato;
    }

    public NodoABB<T> getIzquierdo() {
        return izquierdo;
    }

    public NodoABB<T> getDerecho() {
        return derecho;
    }

    public void setIzquierdo(NodoABB<T> n) {
        izquierdo = n;
    }

    public void setDerecho(NodoABB<T> n) {
        derecho = n;
    }
}
