package universidad.prototipo.dominio;

/**
 * Unidad temática de un curso (por ejemplo, "Patrones creacionales", 12 horas).
 *
 * <p>Es un {@code record} <b>inmutable</b>: al clonar un curso, la copia puede
 * <b>compartir</b> estas unidades con el original (copia superficial) sin riesgo,
 * porque nadie puede modificarlas.</p>
 *
 * @param titulo nombre de la unidad
 * @param horas  horas de clase asignadas
 */
public record UnidadTematica(String titulo, int horas) {

    /** Valida los datos al construir el record. */
    public UnidadTematica {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título de la unidad no puede estar vacío.");
        }
        if (horas <= 0) {
            throw new IllegalArgumentException("Las horas de la unidad deben ser positivas.");
        }
    }
}
