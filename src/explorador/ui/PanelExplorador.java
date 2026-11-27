package explorador.ui;

import explorador.model.Archivo;
import explorador.model.Carpeta;
import explorador.model.ElementoSistema;
import explorador.service.SistemaExplorador;
import explorador.structure.nario.NodoNario;
import explorador.ui.componentes.ComponentesUI;
import explorador.ui.componentes.TemaUI;
import javax.swing.*;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreePath;
import java.awt.*;

/* Presentacion de la jerarquia N-aria. No modifica los nodos directamente. */
public final class PanelExplorador extends JPanel {
    private final SistemaExplorador sistema;
    private final Runnable alModificar;
    private final JTree arbolCarpetas = new JTree();
    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[] { "ID", "Nombre", "Tipo", "Tamano (bytes)" }, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modeloTabla);
    private final JTextField campoBuscar = ComponentesUI.crearCampoTexto(18);
    private final JLabel etiquetaRuta = ComponentesUI.crearEtiqueta("", Color.WHITE);
    private final JLabel etiquetaEstado = ComponentesUI.crearEtiqueta("", Color.WHITE);
    private int carpetaActualId;

    public PanelExplorador(SistemaExplorador sistema, Runnable alModificar) {
        this.sistema = sistema;
        this.alModificar = alModificar;
        this.carpetaActualId = sistema.getJerarquia().getRaiz().getElemento().getId();
        setLayout(new BorderLayout(12, 12));
        setBackground(TemaUI.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        construirInterfaz();
        refrescar();
    }

    private void construirInterfaz() {
        JPanel superior = new JPanel(new BorderLayout(8, 10));
        superior.setOpaque(false);
        superior.add(ComponentesUI.crearTitulo("Explorador de archivos", TemaUI.COLOR_TEXTO), BorderLayout.NORTH);

        // Busqueda superior y operaciones en una segunda fila.
        JPanel barra = new JPanel(new BorderLayout(8, 8));
        barra.setOpaque(false);
        campoBuscar.setToolTipText("Nombre completo o parcial, con o sin extension");
        JButton botonBuscar = ComponentesUI.crearBoton("Buscar archivo");
        barra.add(campoBuscar, BorderLayout.CENTER);
        barra.add(botonBuscar, BorderLayout.EAST);

        JPanel acciones = new JPanel(new GridLayout(1, 5, 8, 0));
        acciones.setOpaque(false);
        JButton botonCarpeta = ComponentesUI.crearBoton("Nueva carpeta",
                TemaUI.COLOR_CARPETA, TemaUI.COLOR_CARPETA_HOVER);
        JButton botonArchivo = ComponentesUI.crearBoton("Nuevo archivo",
                TemaUI.COLOR_ARCHIVO, TemaUI.COLOR_ARCHIVO_HOVER);
        JButton botonEliminar = ComponentesUI.crearBoton("Eliminar",
                TemaUI.COLOR_ELIMINAR, TemaUI.COLOR_ELIMINAR_HOVER);
        JButton botonDetalles = ComponentesUI.crearBoton("Ver detalles",
                TemaUI.COLOR_DETALLES, TemaUI.COLOR_DETALLES_HOVER);
        JButton botonActualizar = ComponentesUI.crearBoton("Actualizar",
                TemaUI.COLOR_ACTUALIZAR, TemaUI.COLOR_ACTUALIZAR_HOVER);
        acciones.add(botonCarpeta);
        acciones.add(botonArchivo);
        acciones.add(botonEliminar);
        acciones.add(botonDetalles);
        acciones.add(botonActualizar);

        JPanel controles = new JPanel(new BorderLayout(0, 8));
        controles.setOpaque(false);
        controles.add(barra, BorderLayout.NORTH);
        controles.add(acciones, BorderLayout.CENTER);
        superior.add(controles, BorderLayout.CENTER);
        add(superior, BorderLayout.NORTH);

        arbolCarpetas.setFont(TemaUI.FUENTE_NORMAL);
        arbolCarpetas.setBackground(Color.WHITE);
        arbolCarpetas.setRowHeight(25);
        DefaultTreeCellRenderer renderer = (DefaultTreeCellRenderer) arbolCarpetas.getCellRenderer();
        renderer.setLeafIcon(renderer.getClosedIcon()); // Las hojas del JTree tambien son carpetas.
        renderer.setBackgroundNonSelectionColor(Color.WHITE);
        arbolCarpetas.addTreeSelectionListener(this::alSeleccionarCarpeta);

        tabla.setFont(TemaUI.FUENTE_NORMAL);
        tabla.setForeground(TemaUI.COLOR_TEXTO);
        tabla.setBackground(Color.WHITE);
        tabla.setRowHeight(28);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getTableHeader().setFont(TemaUI.FUENTE_BOTON);
        tabla.setFillsViewportHeight(true);
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evento) {
                if (evento.getClickCount() == 2) {
                    abrirElementoSeleccionado();
                }
            }
        });

        JPanel panelIzquierdo = crearSeccion("CARPETAS", arbolCarpetas);
        JPanel panelDerecho = crearSeccion("CONTENIDO DE LA CARPETA", tabla);
        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelIzquierdo, panelDerecho);
        division.setResizeWeight(0.32);
        division.setBorder(null);
        add(division, BorderLayout.CENTER);

        JPanel inferior = ComponentesUI.crearPanel();
        inferior.setLayout(new GridLayout(2, 1, 0, 7));
        inferior.add(etiquetaRuta);
        inferior.add(etiquetaEstado);
        add(inferior, BorderLayout.SOUTH);

        botonBuscar.addActionListener(e -> buscarArchivo());
        campoBuscar.addActionListener(e -> buscarArchivo());
        botonCarpeta.addActionListener(e -> crearCarpeta());
        botonArchivo.addActionListener(e -> crearArchivo());
        botonEliminar.addActionListener(e -> eliminarSeleccion());
        botonDetalles.addActionListener(e -> verDetalles());
        botonActualizar.addActionListener(e -> refrescar());
    }

    private JPanel crearSeccion(String titulo, JComponent contenido) {
        JPanel panel = ComponentesUI.crearPanel();
        panel.setLayout(new BorderLayout(0, 8));
        panel.add(ComponentesUI.crearEtiqueta(titulo, Color.WHITE), BorderLayout.NORTH);
        JScrollPane scroll = ComponentesUI.crearScroll(contenido);
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private DefaultMutableTreeNode crearNodoVisual(NodoNario origen) {
        DefaultMutableTreeNode visual = new DefaultMutableTreeNode(new CarpetaVisual(origen));
        for (NodoNario hijo = origen.getPrimerHijo(); hijo != null; hijo = hijo.getHermanoDerecho()) {
            if (hijo.getElemento() instanceof Carpeta) {
                visual.add(crearNodoVisual(hijo));
            }
        }
        return visual;
    }

    /* Reconstruye solo la vista, preservando la carpeta seleccionada por ID. */
    public void refrescar() {
        NodoNario raiz = sistema.getJerarquia().getRaiz();
        DefaultMutableTreeNode visual = crearNodoVisual(raiz);
        arbolCarpetas.setModel(new DefaultTreeModel(visual));
        TreePath seleccion = encontrarCarpeta(visual, carpetaActualId);
        if (seleccion == null) {
            carpetaActualId = raiz.getElemento().getId();
            seleccion = new TreePath(visual.getPath());
        }
        arbolCarpetas.setSelectionPath(seleccion);
        arbolCarpetas.scrollPathToVisible(seleccion);
        actualizarTabla();
    }

    private TreePath encontrarCarpeta(DefaultMutableTreeNode actual, int id) {
        CarpetaVisual dato = (CarpetaVisual) actual.getUserObject();
        if (dato.nodo.getElemento().getId() == id) {
            return new TreePath(actual.getPath());
        }
        for (int i = 0; i < actual.getChildCount(); i++) {
            TreePath resultado = encontrarCarpeta((DefaultMutableTreeNode) actual.getChildAt(i), id);
            if (resultado != null)
                return resultado;
        }
        return null;
    }

    private void seleccionarCarpeta(int id) {
        DefaultMutableTreeNode raiz = (DefaultMutableTreeNode) arbolCarpetas.getModel().getRoot();
        TreePath ruta = encontrarCarpeta(raiz, id);
        if (ruta != null) {
            arbolCarpetas.setSelectionPath(ruta);
            arbolCarpetas.scrollPathToVisible(ruta);
        }
    }

    private void alSeleccionarCarpeta(TreeSelectionEvent evento) {
        DefaultMutableTreeNode seleccionado = (DefaultMutableTreeNode) arbolCarpetas.getLastSelectedPathComponent();
        if (seleccionado == null)
            return;
        CarpetaVisual visual = (CarpetaVisual) seleccionado.getUserObject();
        carpetaActualId = visual.nodo.getElemento().getId();
        actualizarTabla();
    }

    private void actualizarTabla() {
        modeloTabla.setRowCount(0);
        NodoNario carpeta = sistema.getJerarquia().buscarPorId(carpetaActualId);
        if (carpeta == null)
            return;
        int cantidad = 0;
        for (NodoNario hijo = carpeta.getPrimerHijo(); hijo != null; hijo = hijo.getHermanoDerecho()) {
            ElementoSistema elemento = hijo.getElemento();
            boolean esCarpeta = elemento instanceof Carpeta;
            modeloTabla.addRow(new Object[] {
                    elemento.getId(), elemento.getNombre(), esCarpeta ? "Carpeta" : "Archivo",
                    esCarpeta ? sistema.calcularTamanoCarpeta(elemento.getId())
                            : ((Archivo) elemento).getTamanoBytes()
            });
            cantidad++;
        }
        etiquetaRuta.setText("Ruta: " + sistema.obtenerRuta(carpetaActualId));
        etiquetaEstado.setText(cantidad + " elementos | Tamano total: "
                + sistema.calcularTamanoCarpeta(carpetaActualId) + " bytes");
    }

    private int idSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0)
            return carpetaActualId;
        int indiceModelo = tabla.convertRowIndexToModel(fila);
        return (Integer) modeloTabla.getValueAt(indiceModelo, 0);
    }

    private void abrirElementoSeleccionado() {
        NodoNario nodo = sistema.getJerarquia().buscarPorId(idSeleccionado());
        if (nodo == null)
            return;
        if (nodo.getElemento() instanceof Carpeta)
            seleccionarCarpeta(nodo.getElemento().getId());
        else
            verDetalles();
    }

    private void buscarArchivo() {
        String nombre = campoBuscar.getText().trim();
        if (nombre.isEmpty()) {
            advertir("Escribe un nombre completo o una parte del nombre del archivo.");
            return;
        }

        // Primero se utiliza el indice AVL para la coincidencia exacta.
        NodoNario encontrado = sistema.buscarArchivo(nombre);
        if (encontrado == null) {
            // Si no hay coincidencia exacta: busqueda parcial en el N-ario.
            NodoNario[] resultados = sistema.buscarArchivos(nombre);
            if (resultados.length == 0) {
                advertir("No se encontraron archivos que contengan: " + nombre);
                return;
            }
            if (resultados.length == 1) {
                encontrado = resultados[0];
            } else {
                // Mostrar todas las coincidencias, no elegir una arbitrariamente.
                String[] rutas = new String[resultados.length];
                for (int i = 0; i < resultados.length; i++) {
                    rutas[i] = sistema.obtenerRuta(resultados[i].getElemento().getId());
                }
                JList<String> lista = new JList<>(rutas);
                lista.setFont(TemaUI.FUENTE_NORMAL);
                lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                lista.setSelectedIndex(0);
                JScrollPane desplazamiento = new JScrollPane(lista);
                desplazamiento.setPreferredSize(new Dimension(540, 190));
                int opcion = JOptionPane.showConfirmDialog(this, desplazamiento,
                        resultados.length + " coincidencias - selecciona un archivo",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (opcion != JOptionPane.OK_OPTION || lista.getSelectedIndex() < 0)
                    return;
                encontrado = resultados[lista.getSelectedIndex()];
            }
        }
        mostrarResultadoBusqueda(encontrado);
    }

    private void mostrarResultadoBusqueda(NodoNario encontrado) {
        if (encontrado.getPadre() == null)
            return;
        int idCarpeta = encontrado.getPadre().getElemento().getId();
        seleccionarCarpeta(idCarpeta);
        carpetaActualId = idCarpeta;
        actualizarTabla();
        tabla.clearSelection();
        for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {
            if (((Integer) modeloTabla.getValueAt(fila, 0)).intValue()
                    == encontrado.getElemento().getId()) {
                int indiceVista = tabla.convertRowIndexToView(fila);
                tabla.setRowSelectionInterval(indiceVista, indiceVista);
                tabla.scrollRectToVisible(tabla.getCellRect(indiceVista, 0, true));
                break;
            }
        }
        verDetalles();
    }

    private void crearCarpeta() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre de la nueva carpeta:", "Nueva carpeta",
                JOptionPane.QUESTION_MESSAGE);
        if (nombre == null)
            return;
        try {
            if (!sistema.crearCarpeta(carpetaActualId, nombre.trim())) {
                advertir("No se pudo crear: nombre duplicado o carpeta padre invalida.");
                return;
            }
            notificarCambio();
        } catch (IllegalArgumentException ex) {
            advertir("Nombre invalido: " + ex.getMessage());
        }
    }

    private void crearArchivo() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre del archivo (ej. prueba.txt):", "Nuevo archivo",
                JOptionPane.QUESTION_MESSAGE);
        if (nombre == null)
            return;
        String textoTamano = JOptionPane.showInputDialog(this, "Tamano en bytes (0 o mayor):", "0");
        if (textoTamano == null)
            return;
        try {
            long tamano = Long.parseLong(textoTamano.trim());
            if (!sistema.agregarArchivo(carpetaActualId, nombre.trim(), tamano)) {
                advertir("No se pudo crear: nombre duplicado o carpeta padre invalida.");
                return;
            }
            notificarCambio();
        } catch (NumberFormatException ex) {
            advertir("El tamano debe ser un numero entero valido.");
        } catch (IllegalArgumentException ex) {
            advertir("Datos invalidos: " + ex.getMessage());
        }
    }

    private void eliminarSeleccion() {
        int id = idSeleccionado();
        NodoNario nodo = sistema.getJerarquia().buscarPorId(id);
        if (nodo == null || nodo == sistema.getJerarquia().getRaiz()) {
            advertir("Selecciona un archivo o carpeta distinta de la raiz.");
            return;
        }
        String aviso = nodo.getElemento() instanceof Carpeta
                ? "Se eliminara la carpeta y todo su contenido: "
                : "Se eliminara el archivo: ";
        int opcion = JOptionPane.showConfirmDialog(this, aviso + nodo.getElemento().getNombre(),
                "Confirmar eliminacion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION)
            return;
        int padre = nodo.getPadre().getElemento().getId();
        if (sistema.eliminarElemento(id)) {
            if (carpetaActualId == id)
                carpetaActualId = padre;
            notificarCambio();
        } else
            advertir("No se pudo eliminar el elemento.");
    }

    private void verDetalles() {
        int id = idSeleccionado();
        NodoNario nodo = sistema.getJerarquia().buscarPorId(id);
        if (nodo == null)
            return;
        ElementoSistema elemento = nodo.getElemento();
        boolean carpeta = elemento instanceof Carpeta;
        String detalle = "Nombre: " + elemento.getNombre()
                + "\nID: " + elemento.getId()
                + "\nTipo: " + (carpeta ? "Carpeta" : "Archivo")
                + "\nRuta: " + sistema.obtenerRuta(id)
                + "\nTamano: " + sistema.calcularTamanoCarpeta(id) + " bytes";
        JOptionPane.showMessageDialog(this, detalle, "Informacion del elemento", JOptionPane.INFORMATION_MESSAGE);
    }

    private void notificarCambio() {
        refrescar();
        if (alModificar != null)
            alModificar.run();
    }

    private void advertir(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Explorador", JOptionPane.WARNING_MESSAGE);
    }

    private static final class CarpetaVisual {
        final NodoNario nodo;

        CarpetaVisual(NodoNario nodo) {
            this.nodo = nodo;
        }

        @Override
        public String toString() {
            return nodo.getElemento().getNombre();
        }
    }
}
