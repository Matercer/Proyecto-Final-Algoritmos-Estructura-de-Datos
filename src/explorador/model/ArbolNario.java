package aed.modelo;

import aed.estructuras.Cola;
import aed.estructuras.Pila;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ArbolNario {
    private static final int ID_RAIZ = 0;

    private final NodoNario raiz;
    private final Map<Integer, NodoNario> nodosPorId = new HashMap<>();
    private int siguienteId = ID_RAIZ + 1;

    public ArbolNario(String nombreRaiz) {
        raiz = new NodoNario(ID_RAIZ, nombreRaiz, TipoNodo.CARPETA, 0, null);
        nodosPorId.put(ID_RAIZ, raiz);
    }

    public NodoNario agregar(int padreId, String nombre, TipoNodo tipo, long tamanio) {
        NodoNario padre = nodosPorId.get(padreId);
        if (padre == null || !padre.esCarpeta() || existeHijo(padre, nombre)) {
            return null;
        }
        NodoNario nodo = new NodoNario(siguienteId++, nombre, tipo, tamanio, padre);
        padre.agregarHijo(nodo);
        nodosPorId.put(nodo.getId(), nodo);
        return nodo;
    }

    public NodoNario buscarPorId(int id) {
        return nodosPorId.get(id);
    }

    public String obtenerRuta(int id) {
        NodoNario actual = nodosPorId.get(id);
        if (actual == null) {
            return null;
        }
        Pila<String> nombres = new Pila<>();
        while (actual != null && actual != raiz) {
            nombres.apilar(actual.getNombre());
            actual = actual.getPadre();
        }
        StringBuilder ruta = new StringBuilder("/");
        while (!nombres.estaVacia()) {
            ruta.append(nombres.desapilar());
            if (!nombres.estaVacia()) {
                ruta.append('/');
            }
        }
        return ruta.toString();
    }

    public long calcularTamanio(int id) {
        NodoNario inicio = nodosPorId.get(id);
        if (inicio == null) {
            return -1;
        }
        long total = 0;
        Pila<NodoNario> pendientes = new Pila<>();
        pendientes.apilar(inicio);
        while (!pendientes.estaVacia()) {
            NodoNario nodo = pendientes.desapilar();
            if (nodo.esCarpeta()) {
                for (NodoNario hijo : nodo.getHijos()) {
                    pendientes.apilar(hijo);
                }
            } else {
                total += nodo.getTamanio();
            }
        }
        return total;
    }

    public List<NodoNario> recorrerAnchura() {
        List<NodoNario> recorrido = new ArrayList<>(nodosPorId.size());
        Cola<NodoNario> pendientes = new Cola<>();
        pendientes.encolar(raiz);
        while (!pendientes.estaVacia()) {
            NodoNario nodo = pendientes.desencolar();
            recorrido.add(nodo);
            for (NodoNario hijo : nodo.getHijos()) {
                pendientes.encolar(hijo);
            }
        }
        return recorrido;
    }

    public List<NodoNario> recorrerProfundidad() {
        List<NodoNario> recorrido = new ArrayList<>(nodosPorId.size());
        Pila<NodoNario> pendientes = new Pila<>();
        pendientes.apilar(raiz);
        while (!pendientes.estaVacia()) {
            NodoNario nodo = pendientes.desapilar();
            recorrido.add(nodo);
            List<NodoNario> hijos = nodo.getHijos();
            for (int i = hijos.size() - 1; i >= 0; i--) {
                pendientes.apilar(hijos.get(i));
            }
        }
        return recorrido;
    }

    public NodoNario getRaiz() {
        return raiz;
    }

    public int getCantidadNodos() {
        return nodosPorId.size();
    }

    public int getUltimoIdAsignado() {
        return siguienteId - 1;
    }

    private boolean existeHijo(NodoNario padre, String nombre) {
        for (NodoNario hijo : padre.getHijos()) {
            if (hijo.getNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }
}
