package explorador.structure.avl;

import explorador.structure.cola.Cola;
import explorador.structure.pila.Pila;

public class ArbolAVL<T extends Comparable<T>> {
    private NodoAVL<T> raiz;
    private long comparaciones;
    private int contadorRotaciones;

    public NodoAVL<T> getRaiz() {
        return raiz;
    }

    private int h(NodoAVL<T> n) {
        return n == null ? 0 : n.getAltura();
    }

    private void actualizar(NodoAVL<T> n) {
        n.setAltura(1 + Math.max(h(n.getIzquierdo()), h(n.getDerecho())));
    }

    // Factor Equilibrio
    private int fe(NodoAVL<T> n) {
        return n == null ? 0 : h(n.getIzquierdo()) - h(n.getDerecho());
    }

    public int factorEquilibrio(NodoAVL<T> n) {
        return fe(n);
    }

    private NodoAVL<T> rotarDerecha(NodoAVL<T> y) {
        NodoAVL<T> x = y.getIzquierdo(), t = x.getDerecho();
        x.setDerecho(y);
        y.setIzquierdo(t);
        actualizar(y);
        actualizar(x);
        contadorRotaciones++;
        return x;
    }

    private NodoAVL<T> rotarIzquierda(NodoAVL<T> x) {
        NodoAVL<T> y = x.getDerecho(), t = y.getIzquierdo();
        y.setIzquierdo(x);
        x.setDerecho(t);
        actualizar(x);
        actualizar(y);
        contadorRotaciones++;
        return y;
    }

    private NodoAVL<T> balancear(NodoAVL<T> n) {
        if (n == null)
            return null;
        actualizar(n);
        int f = fe(n);
        if (f > 1) {
            if (fe(n.getIzquierdo()) < 0)
                n.setIzquierdo(rotarIzquierda(n.getIzquierdo()));
            return rotarDerecha(n);
        }
        if (f < -1) {
            if (fe(n.getDerecho()) > 0)
                n.setDerecho(rotarDerecha(n.getDerecho()));
            return rotarIzquierda(n);
        }
        return n;
    }

    public boolean insertar(T dato) {
        if (dato == null)
            throw new IllegalArgumentException();
        if (existe(dato))
            return false;
        raiz = insertarRec(raiz, dato);
        return true;
    }

    private NodoAVL<T> insertarRec(NodoAVL<T> n, T d) {
        if (n == null)
            return new NodoAVL<>(d);
        if (d.compareTo(n.getDato()) < 0)
            n.setIzquierdo(insertarRec(n.getIzquierdo(), d));
        else
            n.setDerecho(insertarRec(n.getDerecho(), d));
        return balancear(n);
    }

    private boolean existe(T dato) {
        NodoAVL<T> n = raiz;
        while (n != null) {
            int c = dato.compareTo(n.getDato());
            if (c == 0)
                return true;
            n = c < 0 ? n.getIzquierdo() : n.getDerecho();
        }
        return false;
    }

    public NodoAVL<T> buscar(T dato) {
        if (dato == null)
            throw new IllegalArgumentException();
        NodoAVL<T> n = raiz;
        while (n != null) {
            comparaciones++;
            int c = dato.compareTo(n.getDato());
            if (c == 0)
                return n;
            n = c < 0 ? n.getIzquierdo() : n.getDerecho();
        }
        return null;
    }

    public boolean eliminar(T d) {
        if (d == null)
            throw new IllegalArgumentException();
        if (!existe(d))
            return false;
        raiz = eliminarRec(raiz, d);
        return true;
    }

    private NodoAVL<T> eliminarRec(NodoAVL<T> n, T d) {
        if (n == null)
            return null;
        int c = d.compareTo(n.getDato());
        if (c < 0)
            n.setIzquierdo(eliminarRec(n.getIzquierdo(), d));
        else if (c > 0)
            n.setDerecho(eliminarRec(n.getDerecho(), d));
        else {
            if (n.getIzquierdo() == null)
                return n.getDerecho();
            if (n.getDerecho() == null)
                return n.getIzquierdo();
            NodoAVL<T> s = n.getDerecho();
            while (s.getIzquierdo() != null)
                s = s.getIzquierdo();
            n.setDato(s.getDato());
            n.setDerecho(eliminarRec(n.getDerecho(), s.getDato()));
        }
        return balancear(n);
    }

    public int calcularAltura() {
        return h(raiz);
    }

    public int obtenerRotaciones() {
        return contadorRotaciones;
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

    private void pre(NodoAVL<T> n) {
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

    private void in(NodoAVL<T> n) {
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

    private void post(NodoAVL<T> n) {
        if (n == null)
            return;
        post(n.getIzquierdo());
        post(n.getDerecho());
        System.out.print(n.getDato() + " ");
    }

    public void recorrerNiveles() {
        if (raiz == null)
            return;
        Cola<NodoAVL<T>> c = new Cola<>();
        c.encolar(raiz);
        while (!c.estaVacia()) {
            NodoAVL<T> n = c.desencolar();
            System.out.print(n.getDato() + " ");
            if (n.getIzquierdo() != null)
                c.encolar(n.getIzquierdo());
            if (n.getDerecho() != null)
                c.encolar(n.getDerecho());
        }
        System.out.println();
    }

    public void recorridoIterativo() {
        Pila<NodoAVL<T>> p = new Pila<>();
        if (raiz != null)
            p.apilar(raiz);
        while (!p.estaVacia()) {
            NodoAVL<T> n = p.desapilar();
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

    private void mostrar(NodoAVL<T> n, int nivel) {
        if (n == null)
            return;
        mostrar(n.getDerecho(), nivel + 1);
        System.out.println("    ".repeat(nivel) + n.getDato() + " (FE=" + fe(n) + ")");
        mostrar(n.getIzquierdo(), nivel + 1);
    }
}
