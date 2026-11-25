package explorador.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NodoNario {
    private final int id;
    private final String nombre;
    private final TipoNodo tipo;
    private final long tamanio;
    private final NodoNario padre;
    private final List<NodoNario> hijos = new ArrayList<>();

    NodoNario(int id, String nombre, TipoNodo tipo, long tamanio, NodoNario padre) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.tamanio = tamanio;
        this.padre = padre;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoNodo getTipo() {
        return tipo;
    }

    public long getTamanio() {
        return tamanio;
    }

    public NodoNario getPadre() {
        return padre;
    }

    public List<NodoNario> getHijos() {
        return Collections.unmodifiableList(hijos);
    }

    public boolean esCarpeta() {
        return tipo == TipoNodo.CARPETA;
    }

    void agregarHijo(NodoNario hijo) {
        hijos.add(hijo);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
