package explorador.ui.componentes;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.plaf.basic.BasicButtonUI;

public final class ComponentesUI {

    private ComponentesUI() {

    }

    // Botones

    public static JButton crearBoton(String texto) {
        return crearBoton(texto, TemaUI.COLOR_BOTON, TemaUI.COLOR_HOVER);
    }

    public static JButton crearBoton(String texto, Color colorNormal, Color colorHover) {
        JButton boton = new JButton(texto);

        boton.setUI(new BasicButtonUI());
        boton.setBackground(colorNormal);
        boton.setForeground(TemaUI.COLOR_TEXTO_BOTON);
        boton.setFont(TemaUI.FUENTE_BOTON);

        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(true);
        boton.setFocusPainted(false);

        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Evita que el texto se acorte en barras de herramientas Swing.
        int anchoTexto = boton.getFontMetrics(boton.getFont()).stringWidth(texto);
        boton.setPreferredSize(new java.awt.Dimension(Math.max(114, anchoTexto + 38), 39));

        boton.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                TemaUI.COLOR_BORDE_BOTON),
                        BorderFactory.createEmptyBorder(9, 14, 9, 14)));

        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (boton.isEnabled()) {
                    boton.setBackground(colorHover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(colorNormal);
            }
        });

        return boton;
    }

    // Titulos
    public static JLabel crearTitulo(String texto) {
        JLabel titulo = new JLabel(texto);

        titulo.setFont(TemaUI.FUENTE_TITULO);
        titulo.setForeground(TemaUI.COLOR_TITULO);

        return titulo;
    }

    public static JLabel crearTitulo(String texto, Color color) {
        JLabel titulo = new JLabel(texto);

        titulo.setFont(TemaUI.FUENTE_TITULO);
        titulo.setForeground(color);

        return titulo;
    }

    // Etiquetas
    public static JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);

        etiqueta.setFont(TemaUI.FUENTE_NORMAL);
        etiqueta.setForeground(TemaUI.COLOR_TEXTO);

        return etiqueta;
    }

    public static JLabel crearEtiqueta(String texto, Color color) {
        JLabel etiqueta = new JLabel(texto);

        etiqueta.setFont(TemaUI.FUENTE_NORMAL);
        etiqueta.setForeground(color);

        return etiqueta;
    }

    // Campo Texto
    public static JTextField crearCampoTexto(int columnas) {
        JTextField campo = new JTextField(columnas);

        campo.setFont(TemaUI.FUENTE_NORMAL);
        campo.setForeground(TemaUI.COLOR_TEXTO);
        campo.setBackground(Color.WHITE);

        campo.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(TemaUI.COLOR_BORDE),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        return campo;
    }

    // Paneles
    public static JPanel crearPanel() {
        JPanel panel = new JPanel();

        panel.setBackground(TemaUI.COLOR_PANEL);
        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        TemaUI.ESPACIADO,
                        TemaUI.ESPACIADO,
                        TemaUI.ESPACIADO,
                        TemaUI.ESPACIADO));

        return panel;
    }

    // Scroll
    public static JScrollPane crearScroll(Component componente) {
        JScrollPane scroll = new JScrollPane(componente);

        scroll.setBorder(
                BorderFactory.createLineBorder(TemaUI.COLOR_BORDE));

        scroll.getViewport().setBackground(TemaUI.COLOR_PANEL);

        scroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        return scroll;
    }
}
