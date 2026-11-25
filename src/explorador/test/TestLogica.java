package explorador.test;

import explorador.structure.abb.*;
import explorador.structure.avl.*;
import explorador.structure.cola.*;
import explorador.structure.pila.*;
import explorador.service.*;
import explorador.experiment.*;
import java.nio.file.*;

public final class TestLogica {
    private static int total;

    private static void verificar(boolean condicion, String descripcion) {
        total++;
        if (!condicion)
            throw new AssertionError("Fallo: " + descripcion);
    }

    private static void validarAVL(NodoAVL<Integer> n, Integer min, Integer max) {
        if (n == null)
            return;
        int valor = n.getDato();
        verificar((min == null || valor > min) && (max == null || valor < max), "Orden AVL");
        int hi = n.getIzquierdo() == null ? 0 : n.getIzquierdo().getAltura();
        int hd = n.getDerecho() == null ? 0 : n.getDerecho().getAltura();
        verificar(Math.abs(hi - hd) <= 1, "Equilibrio AVL");
        verificar(n.getAltura() == Math.max(hi, hd) + 1, "Altura AVL");
        validarAVL(n.getIzquierdo(), min, valor);
        validarAVL(n.getDerecho(), valor, max);
    }

    public static void main(String[] args) throws Exception {
        Cola<Integer> c = new Cola<>();
        c.encolar(1);
        c.encolar(2);
        verificar(c.desencolar() == 1 && c.desencolar() == 2 && c.estaVacia(), "FIFO");
        Pila<Integer> p = new Pila<>();
        p.apilar(1);
        p.apilar(2);
        verificar(p.desapilar() == 2 && p.desapilar() == 1, "LIFO");
        ArbolABB<Integer> abb = new ArbolABB<>();
        for (int v : new int[] { 20, 10, 30, 5, 15, 25, 35 })
            verificar(abb.insertar(v), "Insertar ABB");
        verificar(!abb.insertar(20), "Duplicado ABB");
        verificar(abb.eliminar(5), "Eliminar hoja");
        verificar(abb.eliminar(10), "Eliminar un hijo");
        verificar(abb.eliminar(20), "Eliminar dos hijos/raiz");
        verificar(abb.buscar(20) == null, "Busqueda ABB");
        for (int[] caso : new int[][] { { 30, 20, 10 }, { 10, 20, 30 }, { 30, 10, 20 }, { 10, 30, 20 } }) {
            ArbolAVL<Integer> avl = new ArbolAVL<>();
            for (int v : caso)
                avl.insertar(v);
            verificar(avl.getRaiz().getDato() == 20, "Rotacion AVL");
            validarAVL(avl.getRaiz(), null, null);
        }
        ArbolAVL<Integer> avl = new ArbolAVL<>();
        for (int i = 0; i < 350; i++)
            avl.insertar(i);
        validarAVL(avl.getRaiz(), null, null);
        for (int i = 0; i < 350; i += 2) {
            verificar(avl.eliminar(i), "Eliminar AVL");
            validarAVL(avl.getRaiz(), null, null);
        }
        SistemaExplorador sistema = new SistemaExplorador();
        sistema.cargarDatos("data/archivos.csv");
        verificar(sistema.getJerarquia().contarNodos() >= 50, "CSV >=50 registros");
        verificar(sistema.buscarArchivo("notas_01.txt") != null, "Buscar nombre en AVL");
        verificar(sistema.getJerarquia().calcularTamano(sistema.getJerarquia().getRaiz().getElemento().getId()) > 0,
                "Tamano total");
        int antes = sistema.getJerarquia().contarNodos();
        verificar(sistema.crearCarpeta(1, "PruebasNuevas"), "Crear carpeta");
        verificar(sistema.agregarArchivo(1, "archivoPrueba.tmp", 99), "Crear archivo");
        verificar(sistema.getJerarquia().contarNodos() == antes + 2, "Recuento insercion");
        Path temporal = Files.createTempFile("aed-prueba-", ".csv");
        try {
            sistema.guardarDatos(temporal.toString());
            SistemaExplorador recargado = new SistemaExplorador();
            recargado.cargarDatos(temporal.toString());
            verificar(recargado.getJerarquia().contarNodos() == antes + 2, "Roundtrip CSV");
            verificar(recargado.buscarArchivo("archivoPrueba.tmp") != null, "Indice reconstruido");
        } finally {
            Files.deleteIfExists(temporal);
        }
        ComparadorArboles comparador = new ComparadorArboles();
        for (int n : new int[] { 100, 1000, 10000 }) {
            for (boolean aleatorio : new boolean[] { false, true }) {
                ResultadoExperimento r = comparador.ejecutarExperimento(n, aleatorio);
                verificar(r.alturaAVL() <= r.alturaABB(), "Comparacion alturas");
                System.out.printf("n=%d orden=%s altura ABB=%d AVL=%d promedio ABB=%.2f AVL=%.2f rotaciones=%d%n",
                        n, r.orden(), r.alturaABB(), r.alturaAVL(), r.promedioABB(), r.promedioAVL(),
                        r.rotacionesAVL());
            }
        }
        System.out.println("PRUEBAS CORRECTAS: " + total + " verificaciones");
    }
}
