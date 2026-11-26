package explorador.test;

import explorador.service.SistemaExplorador;
import explorador.structure.nario.NodoNario;

public final class TestBusquedaParcial {
    private static void verificar(boolean condicion, String descripcion) {
        if (!condicion)
            throw new AssertionError("Fallo: " + descripcion);
    }

    public static void main(String[] args) throws Exception {
        SistemaExplorador sistema = new SistemaExplorador();
        sistema.cargarDatos("data/archivos.csv");
        int antes = sistema.getJerarquia().contarNodos();

        verificar(sistema.buscarArchivo("fotografia_12.jpg") != null,
                "AVL: nombre exacto");
        verificar(sistema.buscarArchivos("fotografia_12").length == 1,
                "Nombre sin extension");
        verificar(sistema.buscarArchivos("fotografia").length >= 2,
                "Varias coincidencias");
        verificar(sistema.buscarArchivos("FOTOGRAFIA").length == sistema.buscarArchivos("fotografia").length,
                "No distingue mayusculas");
        verificar(sistema.buscarArchivos("__no_existe__").length == 0,
                "Sin coincidencias");
        verificar(sistema.buscarArchivos(" ").length == 0,
                "Consulta vacia");
        verificar(sistema.buscarArchivos("java").length > 0,
                "Busqueda por extension");
        for (NodoNario n : sistema.buscarArchivos("fotografia")) {
            verificar(n.getElemento().getNombre().toLowerCase().contains("fotografia"),
                    "Resultado coincide");
            verificar(sistema.obtenerRuta(n.getElemento().getId()) != null,
                    "Ruta encontrada");
        }
        verificar(sistema.getJerarquia().contarNodos() == antes,
                "Busqueda no altera arbol");
        verificar(sistema.buscarArchivo("fotografia_12.jpg") != null,
                "Indice AVL sigue funcionando");
        System.out.println("BUSQUEDA PARCIAL: PRUEBAS CORRECTAS");
    }
}
