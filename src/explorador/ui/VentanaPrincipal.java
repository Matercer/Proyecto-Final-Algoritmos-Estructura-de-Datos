package explorador.ui;

import explorador.experiment.ComparadorArboles;
import explorador.service.SistemaExplorador;
import explorador.ui.componentes.ComponentesUI;
import explorador.ui.componentes.TemaUI;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

/* Un solo JFrame con los tres paneles del proyecto. */
public final class VentanaPrincipal extends JFrame {
    private final SistemaExplorador sistema;
    private final String rutaCSV;
    private final PanelExplorador panelExplorador;
    private final PanelArboles panelArboles;
    private final PanelExperimento panelExperimento;
    private final JLabel etiquetaEstado = ComponentesUI.crearEtiqueta("", Color.WHITE);
    private boolean cambiosPendientes;

    public VentanaPrincipal(SistemaExplorador sistema, String rutaCSV) {
        super("Explorador de Archivos - Algoritmos y Estructuras de Datos");
        this.sistema = sistema;
        this.rutaCSV = rutaCSV;
        if (sistema == null || sistema.getJerarquia() == null)
            throw new IllegalArgumentException("Debe cargar primero el CSV.");

        setSize(TemaUI.ANCHO_VENTANA, TemaUI.ALTO_VENTANA);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        getContentPane().setBackground(TemaUI.COLOR_FONDO);
        setLayout(new BorderLayout(8, 8));

        panelArboles = new PanelArboles(sistema);
        panelExplorador = new PanelExplorador(sistema, this::alCambiarDatos);
        panelExperimento = new PanelExperimento(new ComparadorArboles());
        construirInterfaz();
        actualizarEstado();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarConGuardado();
            }
        });
    }

    private void construirInterfaz() {
        JPanel cabecera = new JPanel(new BorderLayout(8, 8));
        cabecera.setBackground(TemaUI.COLOR_PANEL);
        cabecera.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        cabecera.add(ComponentesUI.crearTitulo("Explorador AED"), BorderLayout.WEST);
        JButton botonGuardar = ComponentesUI.crearBoton("Guardar CSV");
        botonGuardar.addActionListener(e -> guardarCambios());
        cabecera.add(botonGuardar, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);

        JTabbedPane pestanias = new JTabbedPane();
        pestanias.setFont(TemaUI.FUENTE_SUBTITULO);
        pestanias.addTab("Explorador", panelExplorador);
        pestanias.addTab("ABB y AVL", panelArboles);
        pestanias.addTab("Experimento", panelExperimento);
        pestanias.addChangeListener(e -> {
            if (pestanias.getSelectedComponent() == panelExplorador)
                panelExplorador.refrescar();
            if (pestanias.getSelectedComponent() == panelArboles)
                panelArboles.actualizarVista();
        });
        add(pestanias, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setBackground(TemaUI.COLOR_PANEL);
        pie.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        pie.add(etiquetaEstado, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);
    }

    private void alCambiarDatos() {
        cambiosPendientes = true;
        panelArboles.actualizarVista();
        actualizarEstado();
    }

    private void actualizarEstado() {
        etiquetaEstado.setText("CSV: " + rutaCSV + "   |   Registros: "
                + sistema.getJerarquia().contarNodos() + "   |   "
                + (cambiosPendientes ? "Cambios pendientes de guardar" : "Datos guardados"));
    }

    private boolean guardarCambios() {
        try {
            sistema.guardarDatos(rutaCSV);
            cambiosPendientes = false;
            actualizarEstado();
            return true;
        } catch (IOException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudieron guardar los cambios en:\n" + rutaCSV + "\n\n" + ex.getMessage(),
                    "Error al guardar", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void cerrarConGuardado() {
        if (cambiosPendientes) {
            boolean guardado = guardarCambios();
            if (!guardado) {
                return;
            }
        }

        dispose();

        System.exit(0);
    }
}
