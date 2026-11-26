package explorador.experiment;

import explorador.structure.abb.ArbolABB;
import explorador.structure.avl.ArbolAVL;
import java.util.Random;

public final class ComparadorArboles {

    public ResultadoExperimento ejecutarExperimento(
            int n, boolean aleatorio) {

        if (n <= 0) {
            throw new IllegalArgumentException(
                    "n debe ser positivo");
        }

        String[] claves = new String[n];

        for (int i = 0; i < n; i++) {
            claves[i] = String.format("%08d", i);
        }

        // Algoritmo Mezcla Fisher-Yates(aleatorio)
        if (aleatorio) {
            Random random = new Random(2026); // Semilla fija

            for (int i = n - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);

                String temporal = claves[i];
                claves[i] = claves[j];
                claves[j] = temporal;
            }
        }

        // Insertamos mismas claves en ambos arboles
        ArbolABB<String> abb = new ArbolABB<>();
        ArbolAVL<String> avl = new ArbolAVL<>();

        for (String clave : claves) {
            abb.insertar(clave);
            avl.insertar(clave);
        }

        // Se reinician contadores
        abb.reiniciarComparaciones();
        avl.reiniciarComparaciones();

        for (String clave : claves) {
            abb.buscar(clave);
            avl.buscar(clave);
        }

        return new ResultadoExperimento(
                n,
                aleatorio ? "ALEATORIO" : "ASCENDENTE",
                abb.calcularAltura(),
                avl.calcularAltura(),
                (double) abb.obtenerComparaciones() / n,
                (double) avl.obtenerComparaciones() / n,
                avl.obtenerRotaciones());
    }
}
