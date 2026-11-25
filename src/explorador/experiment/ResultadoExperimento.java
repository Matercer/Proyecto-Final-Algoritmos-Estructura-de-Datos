package explorador.experiment;

public record ResultadoExperimento(
        int cantidad,
        String orden,
        int alturaABB,
        int alturaAVL,
        double promedioABB,
        double promedioAVL,
        int rotacionesAVL) {
}
