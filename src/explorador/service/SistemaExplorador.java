package explorador.service;

import explorador.model.*;
import explorador.structure.nario.*;
import explorador.structure.abb.*;
import explorador.structure.avl.*;
import explorador.persistence.GestorCSV;
import java.io.IOException;
import java.util.Locale;

public final class SistemaExplorador {
    private ArbolNario jerarquia;
    private ArbolAVL<String> indiceAVL = new ArbolAVL<>();
    private ArbolABB<String> indiceABB = new ArbolABB<>();
    private int proximoId = 1;

    public ArbolNario getJerarquia() {
        return jerarquia;
    }

    public ArbolAVL<String> getIndiceAVL() {
        return indiceAVL;
    }

    public ArbolABB<String> getIndiceABB() {
        return indiceABB;
    }

    public void inicializarRaiz(Carpeta carpeta) {
        if (jerarquia != null)
            throw new IllegalStateException("Raiz ya creada");
        jerarquia = new ArbolNario(carpeta);
        proximoId = Math.max(proximoId, carpeta.getId() + 1);
    }

    public boolean registrar(int padreId, ElementoSistema elemento) {
        if (jerarquia == null)
            throw new IllegalStateException("Primero cargar raiz");
        if (elemento == null || buscarNombreGlobal(elemento.getNombre()) != null)
            return false;
        if (!jerarquia.agregarElemento(padreId, elemento))
            return false;
        if (elemento instanceof Archivo) {
            indiceAVL.insertar(elemento.getNombre());
            indiceABB.insertar(elemento.getNombre());
        }
        proximoId = Math.max(proximoId, elemento.getId() + 1);
        return true;
    }

    private NodoNario buscarNombreGlobal(String nombre) {
        return jerarquia == null ? null : buscarNombre(jerarquia.getRaiz(), nombre);
    }

    private NodoNario buscarNombre(NodoNario n, String nombre) {
        if (n.getElemento().getNombre().equals(nombre))
            return n;
        for (NodoNario h = n.getPrimerHijo(); h != null; h = h.getHermanoDerecho()) {
            NodoNario r = buscarNombre(h, nombre);
            if (r != null)
                return r;
        }
        return null;
    }

    public NodoNario buscarArchivo(String nombre) {
        if (indiceAVL.buscar(nombre) == null)
            return null;
        NodoNario n = buscarNombreGlobal(nombre);
        return n != null && n.getElemento() instanceof Archivo ? n : null;
    }

    /**
     * Busqueda flexible: encuentra archivos por parte de su nombre sin importar su
     * extension y sin distinguir mayusculas de minusculas.
     * No modifica ni reemplaza el indice AVL (que sigue siendo de clave exacta).
     * Complejidad: O(N) sobre la jerarquia N-aria.
     */
    public NodoNario[] buscarArchivos(String consulta) {
        if (jerarquia == null || consulta == null || consulta.isBlank()) {
            return new NodoNario[0];
        }
        String filtro = consulta.trim().toLowerCase(Locale.ROOT);
        NodoNario[] temporal = new NodoNario[jerarquia.contarNodos()];
        int cantidad = reunirCoincidencias(jerarquia.getRaiz(), filtro, temporal, 0);
        NodoNario[] resultados = new NodoNario[cantidad];
        System.arraycopy(temporal, 0, resultados, 0, cantidad);
        return resultados;
    }

    private int reunirCoincidencias(NodoNario nodo, String filtro,
            NodoNario[] resultados, int cantidad) {
        if (nodo.getElemento() instanceof Archivo
                && nodo.getElemento().getNombre().toLowerCase(Locale.ROOT).contains(filtro)) {
            resultados[cantidad++] = nodo;
        }
        for (NodoNario hijo = nodo.getPrimerHijo(); hijo != null; hijo = hijo.getHermanoDerecho()) {
            cantidad = reunirCoincidencias(hijo, filtro, resultados, cantidad);
        }
        return cantidad;
    }

    public boolean crearCarpeta(int padreId, String nombre) {
        if (buscarNombreGlobal(nombre) != null)
            return false;
        return registrar(padreId, new Carpeta(proximoId, nombre));
    }

    public boolean agregarArchivo(int padreId, String nombre, long tamano) {
        if (buscarNombreGlobal(nombre) != null)
            return false;
        return registrar(padreId, new Archivo(proximoId, nombre, tamano));
    }

    private void eliminarIndices(NodoNario nodo) {
        if (nodo.getElemento() instanceof Archivo) {
            indiceAVL.eliminar(nodo.getElemento().getNombre());
            indiceABB.eliminar(nodo.getElemento().getNombre());
        }
        for (NodoNario h = nodo.getPrimerHijo(); h != null; h = h.getHermanoDerecho())
            eliminarIndices(h);
    }

    public boolean eliminarElemento(int id) {
        if (jerarquia == null)
            return false;
        NodoNario n = jerarquia.buscarPorId(id);
        if (n == null || n == jerarquia.getRaiz())
            return false;
        eliminarIndices(n);
        return jerarquia.eliminarElemento(id);
    }

    public String obtenerRuta(int id) {
        return jerarquia.obtenerRuta(id);
    }

    public long calcularTamanoCarpeta(int id) {
        return jerarquia.calcularTamano(id);
    }

    public void cargarDatos(String archivo) throws IOException {
        GestorCSV.cargar(archivo, this);
    }

    public void guardarDatos(String archivo) throws IOException {
        GestorCSV.guardar(archivo, jerarquia);
    }
}
