package explorador.ui;

import explorador.experiment.ComparadorArboles;
import explorador.experiment.ResultadoExperimento;
import explorador.ui.componentes.ComponentesUI;
import explorador.ui.componentes.TemaUI;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/* Ejecucion de RT-09 sin bloquear el hilo de eventos de Swing. */
public final class PanelExperimento extends JPanel {
    private final ComparadorArboles comparador;
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[] {
            "n", "Orden", "Altura ABB", "Altura AVL", "Promedio ABB", "Promedio AVL", "Rotaciones"
    }, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JTextArea interpretacion = new JTextArea();
    private final JButton ejecutar = ComponentesUI.crearBoton("Ejecutar las 6 pruebas");
    private final JLabel estado = ComponentesUI.crearEtiqueta("Listo para ejecutar", Color.WHITE);
    private final JProgressBar progreso = new JProgressBar();
    private final GraficoAlturas grafico = new GraficoAlturas();

    public PanelExperimento(ComparadorArboles comparador) {
        this.comparador = comparador;
        setLayout(new BorderLayout(12, 12));
        setBackground(TemaUI.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        construirInterfaz();
    }

    private void construirInterfaz() {
        JPanel superior = new JPanel(new BorderLayout(6, 8));
        superior.setOpaque(false);
        superior.add(ComponentesUI.crearTitulo("Comparacion ABB vs AVL", TemaUI.COLOR_TEXTO), BorderLayout.NORTH);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 4));
        acciones.setOpaque(false);
        acciones.add(ejecutar);
        acciones.add(ComponentesUI.crearEtiqueta(
                "100, 1 000 y 10 000 claves | ascendente y aleatorio", TemaUI.COLOR_TEXTO));
        superior.add(acciones, BorderLayout.CENTER);
        add(superior, BorderLayout.NORTH);

        tabla.setFont(TemaUI.FUENTE_NORMAL);
        tabla.setForeground(TemaUI.COLOR_TEXTO);
        tabla.setBackground(Color.WHITE);
        tabla.setRowHeight(28);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setFont(TemaUI.FUENTE_BOTON);
        tabla.setAutoCreateRowSorter(true);

        JPanel tablaContenedor = ComponentesUI.crearPanel();
        tablaContenedor.setLayout(new BorderLayout(0, 7));
        tablaContenedor.add(ComponentesUI.crearEtiqueta("MEDICIONES", Color.WHITE), BorderLayout.NORTH);
        JScrollPane scrollTabla = ComponentesUI.crearScroll(tabla);
        scrollTabla.getViewport().setBackground(Color.WHITE);
        tablaContenedor.add(scrollTabla, BorderLayout.CENTER);
        tablaContenedor.setPreferredSize(new Dimension(700, 230));

        JPanel graficoContenedor = ComponentesUI.crearPanel();
        graficoContenedor.setLayout(new BorderLayout(0, 7));
        graficoContenedor.add(ComponentesUI.crearEtiqueta("ALTURAS (ESCALA LOGARITMICA)", Color.WHITE),
                BorderLayout.NORTH);
        grafico.setPreferredSize(new Dimension(450, 150));
        graficoContenedor.add(grafico, BorderLayout.CENTER);

        JSplitPane central = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tablaContenedor, graficoContenedor);
        central.setResizeWeight(0.60);
        central.setBorder(null);
        add(central, BorderLayout.CENTER);

        JPanel inferior = ComponentesUI.crearPanel();
        inferior.setLayout(new BorderLayout(6, 6));
        inferior.add(estado, BorderLayout.NORTH);
        interpretacion.setEditable(false);
        interpretacion.setRows(3);
        interpretacion.setFont(TemaUI.FUENTE_NORMAL);
        interpretacion.setLineWrap(true);
        interpretacion.setWrapStyleWord(true);
        interpretacion.setBackground(Color.WHITE);
        interpretacion.setForeground(TemaUI.COLOR_TEXTO);
        interpretacion.setText("La tabla y el grafico se completaran al ejecutar el experimento.");
        inferior.add(ComponentesUI.crearScroll(interpretacion), BorderLayout.CENTER);
        progreso.setIndeterminate(false);
        progreso.setVisible(false);
        inferior.add(progreso, BorderLayout.SOUTH);
        add(inferior, BorderLayout.SOUTH);
        ejecutar.addActionListener(e -> ejecutarPruebas());
    }

    private void ejecutarPruebas() {
        ejecutar.setEnabled(false);
        progreso.setVisible(true);
        progreso.setIndeterminate(true);
        estado.setText("Ejecutando los 6 escenarios; la interfaz sigue disponible...");
        modelo.setRowCount(0);
        interpretacion.setText("Calculando datos...");
        grafico.actualizar(null);

        SwingWorker<ResultadoExperimento[], Void> trabajo = new SwingWorker<>() {
            @Override
            protected ResultadoExperimento[] doInBackground() {
                ResultadoExperimento[] resultados = new ResultadoExperimento[6];
                int indice = 0;
                for (int n : new int[] { 100, 1000, 10000 }) {
                    for (boolean aleatorio : new boolean[] { false, true }) {
                        resultados[indice++] = comparador.ejecutarExperimento(n, aleatorio);
                    }
                }
                return resultados;
            }

            @Override
            protected void done() {
                progreso.setIndeterminate(false);
                progreso.setVisible(false);
                ejecutar.setEnabled(true);
                try {
                    ResultadoExperimento[] resultados = get();
                    for (ResultadoExperimento r : resultados) {
                        modelo.addRow(new Object[] { r.cantidad(), r.orden(), r.alturaABB(), r.alturaAVL(),
                                String.format("%.2f", r.promedioABB()),
                                String.format("%.2f", r.promedioAVL()), r.rotacionesAVL() });
                    }
                    grafico.actualizar(resultados);
                    ResultadoExperimento r = resultados[4];
                    interpretacion.setText("Con 10 000 claves ascendentes: ABB alcanza altura " + r.alturaABB()
                            + " y AVL altura " + r.alturaAVL() + ". "
                            + "Promedio de comparaciones por busqueda: "
                            + String.format("%.2f (ABB) frente a %.2f (AVL).", r.promedioABB(), r.promedioAVL())
                            + " El AVL mantiene menor altura mediante rotaciones. El grafico usa escala log10.");
                    estado.setText("Completado: seis escenarios, sin modificar los datos del explorador.");
                } catch (Exception ex) {
                    estado.setText("No se pudo ejecutar el experimento.");
                    JOptionPane.showMessageDialog(PanelExperimento.this,
                            "Error en el experimento: " + ex.getMessage(), "Experimento",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        trabajo.execute();
    }

    /**
     * Dibujo de alturas mediante Java2D; el eje se transforma con log10(valor+1).
     */
    private static final class GraficoAlturas extends JPanel {
        private ResultadoExperimento[] resultados;

        GraficoAlturas() {
            setBackground(Color.WHITE);
        }

        void actualizar(ResultadoExperimento[] nuevos) {
            resultados = nuevos;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (resultados == null) {
                    g2.setColor(TemaUI.COLOR_TEXTO);
                    g2.drawString("Ejecute el experimento para visualizar las alturas.", 20, 35);
                    return;
                }
                int ancho = getWidth(), alto = getHeight();
                int izq = 56, sup = 25, inf = Math.max(sup + 30, alto - 42);
                int anchoGrafico = Math.max(80, ancho - izq - 20);
                int altoGrafico = Math.max(25, inf - sup);
                // Calcular alturas visuales
                double maxLog = Math.log10(10000 + 1.0);
                g2.setColor(TemaUI.COLOR_TEXTO);
                g2.drawLine(izq, sup, izq, inf);
                g2.drawLine(izq, inf, izq + anchoGrafico, inf);
                Font font = TemaUI.FUENTE_NORMAL.deriveFont(10f);
                g2.setFont(font);
                for (int i = 0; i <= 4; i++) {
                    int y = inf - i * altoGrafico / 4;
                    int valor = (int) Math.round(Math.pow(10, i) - 1);
                    g2.setColor(new Color(224, 224, 224));
                    g2.drawLine(izq, y, izq + anchoGrafico, y);
                    g2.setColor(TemaUI.COLOR_TEXTO);
                    g2.drawString(Integer.toString(valor), 8, y + 4);
                }
                int anchoGrupo = anchoGrafico / resultados.length;
                int anchoBarra = Math.max(5, Math.min(19, (anchoGrupo - 7) / 2));
                for (int i = 0; i < resultados.length; i++) {
                    ResultadoExperimento r = resultados[i];
                    // Impresion de las alturas divididas para que no sean tan altas
                    int centro = izq + i * anchoGrupo + anchoGrupo / 2;
                    int hAbb = (int) (Math.log10(r.alturaABB() + 1.0) / maxLog * altoGrafico);
                    int hAvl = (int) (Math.log10(r.alturaAVL() + 1.0) / maxLog * altoGrafico);
                    g2.setColor(TemaUI.COLOR_PRIMARIO);
                    g2.fillRect(centro - anchoBarra - 1, inf - hAbb, anchoBarra, hAbb);
                    g2.setColor(new Color(42, 145, 133));
                    g2.fillRect(centro + 1, inf - hAvl, anchoBarra, hAvl);
                    g2.setColor(TemaUI.COLOR_TEXTO);
                    String etiqueta = r.cantidad() + ("ALEATORIO".equals(r.orden()) ? " A" : " O");
                    int anchuraEtiqueta = g2.getFontMetrics().stringWidth(etiqueta);
                    g2.drawString(etiqueta, centro - anchuraEtiqueta / 2, inf + 15);
                }
                g2.setColor(TemaUI.COLOR_PRIMARIO);
                g2.fillRect(izq, 5, 9, 9);
                g2.setColor(TemaUI.COLOR_TEXTO);
                g2.drawString("ABB", izq + 13, 13);
                g2.setColor(new Color(42, 145, 133));
                g2.fillRect(izq + 60, 5, 9, 9);
                g2.setColor(TemaUI.COLOR_TEXTO);
                g2.drawString("AVL", izq + 73, 13);
            } finally {
                g2.dispose();
            }
        }
    }
}
