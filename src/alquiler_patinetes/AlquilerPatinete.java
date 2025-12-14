package alquiler_patinetes;

public class AlquilerPatinete {
    private String nombre;
    private String numeroSerie;
    private String fechaRecogida;
    private String fechaDevolucion;

    public AlquilerPatinete(String nombre, String numeroSerie, String fechaRecogida, String fechaDevolucion) {
        this.nombre = nombre;
        this.numeroSerie = numeroSerie;
        // Formatea la fecha para eliminar la hora si viene con timestamp
        this.fechaRecogida = formatearFecha(fechaRecogida);
        this.fechaDevolucion = formatearFecha(fechaDevolucion);
    }

    private String formatearFecha(String fecha) {
        // Si la fecha viene con hora (formato "yyyy-MM-dd HH:mm:ss"), quita la hora
        return fecha != null && fecha.contains(" ") ? fecha.split(" ")[0] : fecha;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public String getFechaRecogida() {
        return fechaRecogida;
    }

    public String getFechaDevolucion() {
        return fechaDevolucion;
    }
}
