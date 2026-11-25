package explorador.model;

public final class Archivo extends ElementoSistema {
    private long tamanoBytes;

    public Archivo(int id, String nombre, long tamanoBytes) {
        super(id, nombre);
        setTamanoBytes(tamanoBytes);
    }

    public long getTamanoBytes() {
        return tamanoBytes;
    }

    public void setTamanoBytes(long tamanoBytes) {
        if (tamanoBytes < 0)
            throw new IllegalArgumentException("Tamano negativo");
        this.tamanoBytes = tamanoBytes;
    }
}
