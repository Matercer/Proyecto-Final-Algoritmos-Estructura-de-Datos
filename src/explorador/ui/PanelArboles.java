package explorador.ui;

import explorador.service.SistemaExplorador;
import explorador.structure.abb.NodoABB;
import explorador.structure.avl.NodoAVL;
import explorador.structure.cola.Cola;
import explorador.structure.pila.Pila;
import explorador.ui.componentes.ComponentesUI;
import explorador.ui.componentes.TemaUI;
import javax.swing.*;
import java.awt.*;

/* Vista de los indices ABB y AVL; las estructuras originales no se modifican. */
public final class PanelArboles extends JPanel {
    private final SistemaExplorador sistema;
    private final JComboBox<String> selectorArbol = new JComboBox<>(new String[] { "AVL", "ABB" });
    private final JComboBox<String> selectorRecorrido = new JComboBox<>(new String[] {
            "Preorden", "Inorden", "Postorden", "Por niveles", "Iterativo (preorden)" });
    private final JTextArea areaArbol = new JTextArea();
    private final JTextArea areaRecorrido = new JTextArea();
    private final JLabel etiquetaDatos = ComponentesUI.crearEtiqueta("", Color.WHITE);

    public PanelArboles(SistemaExplorador sistema) {
        this.sistema = sistema;
        setLayout(new BorderLayout(12, 12));
        setBackground(TemaUI.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        construirInterfaz();
        actualizarVista();
    }

    private void construirInterfaz() {
        JPanel superior = new JPanel(new BorderLayout(5, 10));
        superior.setOpaque(false);
        superior.add(ComponentesUI.crearTitulo("Indices ABB y AVL", TemaUI.COLOR_TEXTO), BorderLayout.NORTH);
        JPanel controles = new JPanel(new BorderLayout(4, 5));
        controles.setOpaque(false);
        JPanel seleccion = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        seleccion.setOpaque(false);
        selectorArbol.setPreferredSize(new Dimension(80, 30));
        selectorRecorrido.setPreferredSize(new Dimension(180, 30));
        seleccion.add(ComponentesUI.crearEtiqueta("Arbol:", TemaUI.COLOR_TEXTO));
        seleccion.add(selectorArbol);
        seleccion.add(ComponentesUI.crearEtiqueta("Recorrido:", TemaUI.COLOR_TEXTO));
        seleccion.add(selectorRecorrido);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        acciones.setOpaque(false);
        JButton botonActualizar = ComponentesUI.crearBoton("Actualizar",
                TemaUI.COLOR_ACTUALIZAR, TemaUI.COLOR_ACTUALIZAR_HOVER);
        JButton botonRecorrido = ComponentesUI.crearBoton("Ver recorrido");
        JButton botonConsola = ComponentesUI.crearBoton("Imprimir arbol en consola",
                TemaUI.COLOR_DETALLES, TemaUI.COLOR_DETALLES_HOVER);
        acciones.add(botonRecorrido);
        acciones.add(botonActualizar);
        acciones.add(botonConsola);

        controles.add(seleccion, BorderLayout.NORTH);
        controles.add(acciones, BorderLayout.CENTER);
        superior.add(controles, BorderLayout.CENTER);
        add(superior, BorderLayout.NORTH);

        configurarTexto(areaArbol);
        configurarTexto(areaRecorrido);
        JPanel seccionArbol = ComponentesUI.crearPanel();
        seccionArbol.setLayout(new BorderLayout(0, 7));
        seccionArbol.add(ComponentesUI.crearEtiqueta("ARBOL ROTADO 90 GRADOS (CON FE)", Color.WHITE),
                BorderLayout.NORTH);
        JScrollPane scrollArbol = ComponentesUI.crearScroll(areaArbol);
        scrollArbol.getViewport().setBackground(Color.WHITE);
        seccionArbol.add(scrollArbol, BorderLayout.CENTER);

        JPanel seccionRecorridos = ComponentesUI.crearPanel();
        seccionRecorridos.setLayout(new BorderLayout(0, 7));
        seccionRecorridos.add(ComponentesUI.crearEtiqueta("RECORRIDO DEL ARBOL", Color.WHITE), BorderLayout.NORTH);
        JScrollPane scrollRecorrido = ComponentesUI.crearScroll(areaRecorrido);
        scrollRecorrido.getViewport().setBackground(Color.WHITE);
        seccionRecorridos.add(scrollRecorrido, BorderLayout.CENTER);

        JSplitPane division = new JSplitPane(JSplitPane.VERTICAL_SPLIT, seccionArbol, seccionRecorridos);
        division.setResizeWeight(0.72);
        division.setBorder(null);
        add(division, BorderLayout.CENTER);
        JPanel pie = ComponentesUI.crearPanel();
        pie.setLayout(new BorderLayout());
        pie.add(etiquetaDatos, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);

        selectorArbol.addActionListener(e -> actualizarVista());
        selectorRecorrido.addActionListener(e -> mostrarRecorrido());
        botonActualizar.addActionListener(e -> actualizarVista());
        botonRecorrido.addActionListener(e -> mostrarRecorrido());
        botonConsola.addActionListener(e -> {
            if (esAVL())
                sistema.getIndiceAVL().mostrarArbol();
            else
                sistema.getIndiceABB().mostrarArbol();
            JOptionPane.showMessageDialog(this, "Arbol impreso en la terminal de VS Code.");
        });
    }

    private void configurarTexto(JTextArea area) {
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setForeground(TemaUI.COLOR_TEXTO);
        area.setBackground(Color.WHITE);
        area.setEditable(false);
        area.setTabSize(4);
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        area.setLineWrap(false);
    }

    private boolean esAVL() {
        return "AVL".equals(selectorArbol.getSelectedItem());
    }

    /**
     * Usa una representacion efimera de lectura: no reimplementa operaciones del
     * indice.
     */
    private NodoVista obtenerVista() {
        return esAVL() ? desdeAVL(sistema.getIndiceAVL().getRaiz()) : desdeABB(sistema.getIndiceABB().getRaiz());
    }

    private NodoVista desdeABB(NodoABB<String> n) {
        if (n == null)
            return null;
        return new NodoVista(n.getDato(), desdeABB(n.getIzquierdo()), desdeABB(n.getDerecho()));
    }

    private NodoVista desdeAVL(NodoAVL<String> n) {
        if (n == null)
            return null;
        return new NodoVista(n.getDato(), desdeAVL(n.getIzquierdo()), desdeAVL(n.getDerecho()));
    }

    public void actualizarVista() {
        NodoVista raiz = obtenerVista();
        StringBuilder sb = new StringBuilder();
        mostrarRotado(raiz, 0, sb);
        areaArbol.setText(sb.length() == 0 ? "Arbol vacio. Cree archivos en el Explorador." : sb.toString());
        areaArbol.setCaretPosition(0);
        int altura = esAVL() ? sistema.getIndiceAVL().calcularAltura() : sistema.getIndiceABB().calcularAltura();
        etiquetaDatos.setText("Indice: " + selectorArbol.getSelectedItem()
                + " | Altura: " + altura
                + " | Nodos: " + contar(raiz)
                + (esAVL() ? " | Rotaciones AVL: " + sistema.getIndiceAVL().obtenerRotaciones() : ""));
        mostrarRecorrido();
    }

    private int contar(NodoVista nodo) {
        return nodo == null ? 0 : 1 + contar(nodo.izquierdo) + contar(nodo.derecho);
    }

    private void mostrarRotado(NodoVista n, int profundidad, StringBuilder salida) {
        if (n == null)
            return;
        mostrarRotado(n.derecho, profundidad + 1, salida);
        salida.append("    ".repeat(profundidad)).append(n.nombre)
                .append("  (FE=").append(n.factorEquilibrio()).append(")\n");
        mostrarRotado(n.izquierdo, profundidad + 1, salida);
    }

    private void mostrarRecorrido() {
        NodoVista raiz = obtenerVista();
        StringBuilder sb = new StringBuilder();
        String modo = (String) selectorRecorrido.getSelectedItem();
        if (modo == null)
            return;
        switch (modo) {
            case "Preorden" -> preorden(raiz, sb);
            case "Inorden" -> inorden(raiz, sb);
            case "Postorden" -> postorden(raiz, sb);
            case "Por niveles" -> niveles(raiz, sb);
            case "Iterativo (preorden)" -> iterativo(raiz, sb);
            default -> {
            }
        }
        areaRecorrido.setText(sb.length() == 0 ? "No hay archivos indexados." : sb.toString());
        areaRecorrido.setCaretPosition(0);
    }

    private void agregar(StringBuilder sb, NodoVista n) {
        if (sb.length() > 0)
            sb.append("  ->  ");
        sb.append(n.nombre);
    }

    private void preorden(NodoVista n, StringBuilder sb) {
        if (n == null)
            return;
        agregar(sb, n);
        preorden(n.izquierdo, sb);
        preorden(n.derecho, sb);
    }

    private void inorden(NodoVista n, StringBuilder sb) {
        if (n == null)
            return;
        inorden(n.izquierdo, sb);
        agregar(sb, n);
        inorden(n.derecho, sb);
    }

    private void postorden(NodoVista n, StringBuilder sb) {
        if (n == null)
            return;
        postorden(n.izquierdo, sb);
        postorden(n.derecho, sb);
        agregar(sb, n);
    }

    private void niveles(NodoVista raiz, StringBuilder sb) {
        if (raiz == null)
            return;
        Cola<NodoVista> cola = new Cola<>();
        cola.encolar(raiz);
        while (!cola.estaVacia()) {
            NodoVista n = cola.desencolar();
            agregar(sb, n);
            if (n.izquierdo != null)
                cola.encolar(n.izquierdo);
            if (n.derecho != null)
                cola.encolar(n.derecho);
        }
    }

    private void iterativo(NodoVista raiz, StringBuilder sb) {
        if (raiz == null)
            return;
        Pila<NodoVista> pila = new Pila<>();
        pila.apilar(raiz);
        while (!pila.estaVacia()) {
            NodoVista n = pila.desapilar();
            agregar(sb, n);
            if (n.derecho != null)
                pila.apilar(n.derecho);
            if (n.izquierdo != null)
                pila.apilar(n.izquierdo);
        }
    }

    private static final class NodoVista {
        final String nombre;
        final NodoVista izquierdo, derecho;
        final int altura;

        NodoVista(String nombre, NodoVista izquierdo, NodoVista derecho) {
            this.nombre = nombre;
            this.izquierdo = izquierdo;
            this.derecho = derecho;
            this.altura = Math.max(izquierdo == null ? 0 : izquierdo.altura,
                    derecho == null ? 0 : derecho.altura) + 1;
        }

        int factorEquilibrio() {
            return (izquierdo == null ? 0 : izquierdo.altura) - (derecho == null ? 0 : derecho.altura);
        }
    }
}
