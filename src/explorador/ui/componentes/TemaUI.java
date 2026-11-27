package explorador.ui.componentes;

import java.awt.Color;
import java.awt.Font;

public final class TemaUI {
    // Colores Generales

    public static final Color COLOR_FONDO = new Color(245, 117, 95);

    public static final Color COLOR_PANEL = new Color(130, 103, 99);

    public static final Color COLOR_PRIMARIO = new Color(122, 115, 98);

    public static final Color COLOR_HOVER = new Color(16, 73, 80);

    public static final Color COLOR_TEXTO = new Color(79, 68, 68);

    public static final Color COLOR_TEXTO_SECUNDARIO = new Color(135, 88, 88);

    public static final Color COLOR_TEXTO_HOVER = Color.WHITE;

    public static final Color COLOR_TEXTO_BOTON = Color.WHITE;

    public static final Color COLOR_BORDE_BOTON = new Color(12, 58, 64);

    public static final Color COLOR_BORDE = new Color(250, 127, 127);

    public static final Color COLOR_BOTON = new Color(23, 107, 114);

    // Colores semanticos: identifican la finalidad de cada accion
    public static final Color COLOR_CARPETA = new Color(41, 107, 73);
    public static final Color COLOR_CARPETA_HOVER = new Color(29, 78, 53);
    public static final Color COLOR_ARCHIVO = new Color(52, 87, 143);
    public static final Color COLOR_ARCHIVO_HOVER = new Color(37, 65, 107);
    public static final Color COLOR_ELIMINAR = new Color(171, 51, 66);
    public static final Color COLOR_ELIMINAR_HOVER = new Color(126, 35, 48);
    public static final Color COLOR_DETALLES = new Color(90, 70, 125);
    public static final Color COLOR_DETALLES_HOVER = new Color(65, 49, 94);
    public static final Color COLOR_ACTUALIZAR = new Color(99, 83, 64);
    public static final Color COLOR_ACTUALIZAR_HOVER = new Color(70, 57, 43);

    public static final Color COLOR_TITULO = Color.WHITE;

    // Fuentes
    public static final Font FUENTE_TITULO = new Font("Arial Black", Font.BOLD, 20);

    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.PLAIN, 15);

    public static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);

    public static final Font FUENTE_BOTON = new Font("Segoe UI", Font.PLAIN, 13);

    // Dimensiones
    public static final int ANCHO_VENTANA = 1200;

    public static final int ALTO_VENTANA = 750;

    public static final int ESPACIADO = 15;

    private TemaUI() {

    }

}
