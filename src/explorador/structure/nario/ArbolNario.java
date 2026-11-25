package explorador.structure.nario;

import explorador.model.*;
import explorador.structure.cola.Cola;

public final class ArbolNario {
    private final NodoNario raiz;

    public ArbolNario(Carpeta carpeta) {
        raiz = new NodoNario(carpeta);
    }

    public NodoNario getRaiz() {
        return raiz;
    }

    public NodoNario buscarPorId(int id) {
        return buscar(raiz, id);
    }

    private NodoNario buscar(NodoNario nodo, int id) {
        if (nodo == null)
            return null;
        if (nodo.getElemento().getId() == id)
            return nodo;
        for (NodoNario hijo = nodo.getPrimerHijo(); hijo != null; hijo = hijo.getHermanoDerecho()) {
            NodoNario resultado = buscar(hijo, id);
            if (resultado != null)
                return resultado;
        }
        return null;
    }

    public boolean agregarElemento(int padreId, ElementoSistema elemento) {
        NodoNario padre = buscarPorId(padreId);
        if (padre == null || !(padre.getElemento() instanceof Carpeta) || elemento == null
                || buscarPorId(elemento.getId()) != null)
            return false;
        padre.agregarHijo(new NodoNario(elemento));
        return true;
    }

    public boolean eliminarElemento(int id) {
        NodoNario nodo = buscarPorId(id);
        if (nodo == null || nodo == raiz)
            return false;
        nodo.getPadre().quitarHijo(nodo);
        return true;
    }

    public String obtenerRuta(int id) {
        NodoNario n = buscarPorId(id);
        if (n == null)
            return null;
        StringBuilder ruta = new StringBuilder();
        while (n != null) {
            ruta.insert(0, "/" + n.getElemento().getNombre());
            n = n.getPadre();
        }
        return ruta.toString();
    }

    public long calcularTamano(int id) {
        NodoNario n = buscarPorId(id);
        if (n == null)
            throw new IllegalArgumentException("ID inexistente");
        return tamano(n);
    }

    private long tamano(NodoNario n) {
        if (n.getElemento() instanceof Archivo)
            return ((Archivo) n.getElemento()).getTamanoBytes();
        long total = 0;
        for (NodoNario h = n.getPrimerHijo(); h != null; h = h.getHermanoDerecho())
            total = Math.addExact(total, tamano(h));
        return total;
    }

    public void recorrerNiveles() {
        Cola<NodoNario> cola = new Cola<>();
        cola.encolar(raiz);
        while (!cola.estaVacia()) {
            NodoNario actual = cola.desencolar();
            System.out.println(obtenerRuta(actual.getElemento().getId()));
            for (NodoNario h = actual.getPrimerHijo(); h != null; h = h.getHermanoDerecho())
                cola.encolar(h);
        }
    }

    public int contarNodos() {
        return contar(raiz);
    }

    private int contar(NodoNario n) {
        if (n == null)
            return 0;
        int t = 1;
        for (NodoNario h = n.getPrimerHijo(); h != null; h = h.getHermanoDerecho())
            t += contar(h);
        return t;
    }
}
