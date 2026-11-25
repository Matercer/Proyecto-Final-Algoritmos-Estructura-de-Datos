package explorador.structure.abb;

import explorador.structure.cola.Cola;
import explorador.structure.pila.Pila;

public class ArbolABB<T extends Comparable<T>> {
    private NodoABB<T> raiz;
    private long comparaciones;

    public NodoABB<T> getRaiz() {
        return raiz;
    }

    public boolean insertar(T dato) {
        if (dato == null)
            throw new IllegalArgumentException();
        if (raiz == null) {
            raiz = new NodoABB<>(dato);
            return true;
        }
        NodoABB<T> actual = raiz;
        while (true) {
            int c = dato.compareTo(actual.getDato());
            if (c == 0)
                return false;
            if (c < 0) {
                if (actual.getIzquierdo() == null) {
                    actual.setIzquierdo(new NodoABB<>(dato));
                    return true;
                }
                actual = actual.getIzquierdo();
            } else {
                if (actual.getDerecho() == null) {
                    actual.setDerecho(new NodoABB<>(dato));
                    return true;
                }
                actual = actual.getDerecho();
            }
        }
    }

    public NodoABB<T> buscar(T dato) {
        if (dato == null)
            throw new IllegalArgumentException();
        NodoABB<T> n = raiz;
        while (n != null) {
            comparaciones++;
            int c = dato.compareTo(n.getDato());
            if (c == 0)
                return n;
            n = c < 0 ? n.getIzquierdo() : n.getDerecho();
        }
        return null;
    }

    public boolean eliminar(T dato) {
        if (dato == null)
            throw new IllegalArgumentException();
        if (buscar(dato) == null)
            return false;
        raiz = eliminarNodo(raiz, dato);
        return true;
    }

    private NodoABB<T> eliminarNodo(NodoABB<T> n, T dato) {
        if (n == null)
            return null;
        int c = dato.compareTo(n.getDato());
        if (c < 0)
            n.setIzquierdo(eliminarNodo(n.getIzquierdo(), dato));
        else if (c > 0)
            n.setDerecho(eliminarNodo(n.getDerecho(), dato));
        else {
            if (n.getIzquierdo() == null)
                return n.getDerecho();
            if (n.getDerecho() == null)
                return n.getIzquierdo();
            NodoABB<T> s = n.getDerecho();
            while (s.getIzquierdo() != null)
                s = s.getIzquierdo();
            n.setDato(s.getDato());
            n.setDerecho(eliminarNodo(n.getDerecho(), s.getDato()));
        }
        return n;
    }

    public int calcularAltura() {
        return altura(raiz);
    }

    private int altura(NodoABB<T> n) {
        return n == null ? 0 : 1 + Math.max(altura(n.getIzquierdo()), altura(n.getDerecho()));
    }

    public long obtenerComparaciones() {
        return comparaciones;
    }

    public void reiniciarComparaciones() {
        comparaciones = 0;
    }

    public void preorden() {
        pre(raiz);
        System.out.println();
    }

    private void pre(NodoABB<T> n) {
        if (n == null)
            return;
        System.out.print(n.getDato() + " ");
        pre(n.getIzquierdo());
        pre(n.getDerecho());
    }

    public void inorden() {
        in(raiz);
        System.out.println();
    }

    private void in(NodoABB<T> n) {
        if (n == null)
            return;
        in(n.getIzquierdo());
        System.out.print(n.getDato() + " ");
        in(n.getDerecho());
    }

    public void postorden() {
        post(raiz);
        System.out.println();
    }

    private void post(NodoABB<T> n) {
        if (n == null)
            return;
        post(n.getIzquierdo());
        post(n.getDerecho());
        System.out.print(n.getDato() + " ");
    }

    public void recorrerNiveles() {
        if (raiz == null)
            return;
        Cola<NodoABB<T>> c = new Cola<>();
        c.encolar(raiz);
        while (!c.estaVacia()) {
            NodoABB<T> n = c.desencolar();
            System.out.print(n.getDato() + " ");
            if (n.getIzquierdo() != null)
                c.encolar(n.getIzquierdo());
            if (n.getDerecho() != null)
                c.encolar(n.getDerecho());
        }
        System.out.println();
    }

    public void recorridoIterativo() {
        Pila<NodoABB<T>> p = new Pila<>();
        if (raiz != null)
            p.apilar(raiz);
        while (!p.estaVacia()) {
            NodoABB<T> n = p.desapilar();
            System.out.print(n.getDato() + " ");
            if (n.getDerecho() != null)
                p.apilar(n.getDerecho());
            if (n.getIzquierdo() != null)
                p.apilar(n.getIzquierdo());
        }
        System.out.println();
    }

    public void mostrarArbol() {
        mostrar(raiz, 0);
    }

    private void mostrar(NodoABB<T> n, int nivel) {
        if (n == null)
            return;
        mostrar(n.getDerecho(), nivel + 1);
        System.out.println("    ".repeat(nivel) + n.getDato() + " (FE="
                + (altura(n.getIzquierdo()) - altura(n.getDerecho())) + ")");
        mostrar(n.getIzquierdo(), nivel + 1);
    }
}
