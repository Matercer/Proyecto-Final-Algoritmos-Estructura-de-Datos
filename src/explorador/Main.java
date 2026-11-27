package explorador;

import explorador.service.SistemaExplorador;
import explorador.ui.VentanaPrincipal;
import javax.swing.*;
import java.io.IOException;
import java.nio.file.Path;

/* Punto de entrada: lanzar desde la raiz del proyecto, donde existe data/. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        String rutaCSV = Path.of("data", "archivos.csv").toString();
        SistemaExplorador sistema = new SistemaExplorador();
        try {
            sistema.cargarDatos(rutaCSV);
        } catch (IOException | RuntimeException ex) {
            System.err.println("No se pudo cargar " + rutaCSV + ": " + ex.getMessage());
            if (!java.awt.GraphicsEnvironment.isHeadless()) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo cargar '" + rutaCSV + "'.\n"
                                + "Ejecute la aplicacion desde la carpeta raiz del proyecto.\n\n"
                                + ex.getMessage(),
                        "Error de carga CSV", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Swing dispone de un Look and Feel por defecto.
            }
            new VentanaPrincipal(sistema, rutaCSV).setVisible(true);
        });
    }
}
