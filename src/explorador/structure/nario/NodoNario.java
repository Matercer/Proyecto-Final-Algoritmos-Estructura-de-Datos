package explorador.structure.nario;

import explorador.model.ElementoSistema;

public final class NodoNario {
    private final ElementoSistema elemento;
    private NodoNario primerHijo, hermanoDerecho, padre;

    public NodoNario(ElementoSistema elemento) {
        if (elemento == null)
            throw new IllegalArgumentException();
        this.elemento = elemento;
    }

    public ElementoSistema getElemento() {
        return elemento;
    }

    public NodoNario getPrimerHijo() {
        return primerHijo;
    }

    public NodoNario getHermanoDerecho() {
        return hermanoDerecho;
    }

    public NodoNario getPadre() {
        return padre;
    }

    public void agregarHijo(NodoNario hijo) {
        if (hijo == null || hijo.padre != null || hijo.hermanoDerecho != null || hijo == this)
            throw new IllegalArgumentException("Nodo ya enlazado");
        hijo.padre = this;
        if (primerHijo == null)
            primerHijo = hijo;
        else {
            NodoNario actual = primerHijo;
            while (actual.hermanoDerecho != null)
                actual = actual.hermanoDerecho;
            actual.hermanoDerecho = hijo;
        }
    }

    void quitarHijo(NodoNario hijo) {
        NodoNario anterior = null, actual = primerHijo;
        while (actual != null && actual != hijo) {
            anterior = actual;
            actual = actual.hermanoDerecho;
        }
        if (actual == null)
            throw new IllegalArgumentException("No es hijo");
        if (anterior == null)
            primerHijo = actual.hermanoDerecho;
        else
            anterior.hermanoDerecho = actual.hermanoDerecho;
        actual.hermanoDerecho = null;
        actual.padre = null;
    }
}
