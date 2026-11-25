package explorador.structure.avl;

public final class NodoAVL<T> {
    private T dato;
    private NodoAVL<T> izquierdo, derecho;
    private int altura = 1;

    public NodoAVL(T dato) {
        this.dato = dato;
    }

    public T getDato() {
        return dato;
    }

    public void setDato(T d) {
        dato = d;
    }

    public NodoAVL<T> getIzquierdo() {
        return izquierdo;
    }

    public NodoAVL<T> getDerecho() {
        return derecho;
    }

    public void setIzquierdo(NodoAVL<T> n) {
        izquierdo = n;
    }

    public void setDerecho(NodoAVL<T> n) {
        derecho = n;
    }

    public int getAltura() {
        return altura;
    }

    public void setAltura(int a) {
        altura = a;
    }
}
