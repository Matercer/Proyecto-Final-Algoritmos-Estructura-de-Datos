package explorador.persistence;

import explorador.model.*;
import explorador.service.SistemaExplorador;
import explorador.structure.nario.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public final class GestorCSV {
    private GestorCSV() {
    }

    private static final String CABECERA = "id,nombre,tipo,padreId,tamanoBytes";

    // CSV simple: los nombres no permiten comas, separadores de ruta ni saltos de
    // linea.
    public static void cargar(String ruta, SistemaExplorador sistema) throws IOException {
        if (sistema.getJerarquia() != null)
            throw new IllegalStateException("Sistema ya cargado");
        String[] filas = Files.readString(Path.of(ruta), StandardCharsets.UTF_8).replace("\r", "").split("\n");
        if (filas.length < 2 || !CABECERA.equals(filas[0].replace("\uFEFF", "")))
            throw new IOException("Encabezado CSV incompatible");
        // Procesar primero la raiz y despues admitir cualquier orden padre/hijo.
        boolean[] procesado = new boolean[filas.length];
        procesado[0] = true;
        int restantes = filas.length - 1;
        for (int i = 1; i < filas.length; i++) {
            String[] c = filas[i].split(",", -1);
            if (c.length != 5)
                throw new IOException("Fila " + (i + 1) + ": numero de columnas invalido");
            if (c[3].isBlank()) {
                if (sistema.getJerarquia() != null || !"CARPETA".equals(c[2]))
                    throw new IOException("Raiz duplicada/invalida en fila " + (i + 1));
                try {
                    sistema.inicializarRaiz(new Carpeta(Integer.parseInt(c[0]), c[1]));
                } catch (RuntimeException e) {
                    throw new IOException("Raiz invalida, fila " + (i + 1), e);
                }
                procesado[i] = true;
                restantes--;
            }
        }
        if (sistema.getJerarquia() == null)
            throw new IOException("CSV sin carpeta raiz");
        while (restantes > 0) {
            int avances = 0;
            for (int i = 1; i < filas.length; i++) {
                if (procesado[i])
                    continue;
                String[] c = filas[i].split(",", -1);
                try {
                    int padreId = Integer.parseInt(c[3]);
                    if (sistema.getJerarquia().buscarPorId(padreId) == null)
                        continue;
                    int id = Integer.parseInt(c[0]);
                    long tamano = Long.parseLong(c[4]);
                    ElementoSistema elemento = switch (c[2]) {
                        case "CARPETA" -> {
                            if (tamano != 0)
                                throw new IllegalArgumentException("Carpeta con tamano no cero");
                            yield new Carpeta(id, c[1]);
                        }
                        case "ARCHIVO" -> new Archivo(id, c[1], tamano);
                        default -> throw new IllegalArgumentException("Tipo desconocido");
                    };
                    if (!sistema.registrar(padreId, elemento))
                        throw new IOException("Duplicado o padre no carpeta en fila " + (i + 1));
                    procesado[i] = true;
                    restantes--;
                    avances++;
                } catch (NumberFormatException e) {
                    throw new IOException("Numero invalido en fila " + (i + 1), e);
                } catch (IllegalArgumentException e) {
                    throw new IOException("Registro invalido en fila " + (i + 1) + ": " + e.getMessage(), e);
                }
            }
            if (avances == 0)
                throw new IOException("CSV con padres inexistentes, ciclos o filas invalidas");
        }
    }

    public static void guardar(String ruta, ArbolNario arbol) throws IOException {
        if (arbol == null)
            throw new IllegalArgumentException("Arbol sin inicializar");
        Path p = Path.of(ruta);
        if (p.getParent() != null)
            Files.createDirectories(p.getParent());
        // Escritura atomica si el sistema de archivos la soporta.
        Path tmp = Files.createTempFile(p.toAbsolutePath().getParent(), "explorador-", ".tmp");
        try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            w.write(CABECERA);
            w.newLine();
            escribir(arbol.getRaiz(), w);
        }
        try {
            Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void escribir(NodoNario n, BufferedWriter w) throws IOException {
        ElementoSistema e = n.getElemento();
        String tipo = e instanceof Carpeta ? "CARPETA" : "ARCHIVO";
        String padre = n.getPadre() == null ? "" : Integer.toString(n.getPadre().getElemento().getId());
        long tam = e instanceof Archivo ? ((Archivo) e).getTamanoBytes() : 0;
        w.write(e.getId() + "," + e.getNombre() + "," + tipo + "," + padre + "," + tam);
        w.newLine();
        for (NodoNario h = n.getPrimerHijo(); h != null; h = h.getHermanoDerecho())
            escribir(h, w);
    }
}
