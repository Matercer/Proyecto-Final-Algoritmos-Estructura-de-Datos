package explorador.model;

public abstract class ElementoSistema {
    private final int id;
    private String nombre;

    protected ElementoSistema(int id, String nombre) {
        if (id < 1 || nombre == null || nombre.isBlank() || nombre.contains(",") || nombre.contains("/")
                || nombre.contains("\\"))
            throw new IllegalArgumentException("ID o nombre invalido");
        this.id = id;
        this.nombre = nombre.trim();
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.contains(",") || nombre.contains("/") || nombre.contains("\\"))
            throw new IllegalArgumentException("Nombre invalido");
        this.nombre = nombre.trim();
    }
}
