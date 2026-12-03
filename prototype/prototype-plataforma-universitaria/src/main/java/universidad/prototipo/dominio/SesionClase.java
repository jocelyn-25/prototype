package universidad.prototipo.dominio;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;

/**
 * Una sesión semanal de clase: día, horario y aula. Es un {@code record}
 * inmutable, así que las copias de un {@link Horario} la comparten sin riesgo.
 *
 * @param dia    día de la semana
 * @param inicio hora de inicio
 * @param fin    hora de término (posterior al inicio)
 * @param aula   aula o espacio virtual asignado
 */
public record SesionClase(DayOfWeek dia, LocalTime inicio, LocalTime fin, String aula) {

    /** Valida que los datos estén completos y que la sesión termine después de empezar. */
    public SesionClase {
        if (dia == null || inicio == null || fin == null) {
            throw new IllegalArgumentException("El día y las horas de la sesión son obligatorios.");
        }
        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException("La sesión debe terminar después de empezar.");
        }
        if (aula == null || aula.isBlank()) {
            throw new IllegalArgumentException("El aula de la sesión no puede estar vacía.");
        }
    }

    /** Duración de la sesión en horas (puede tener decimales, por ejemplo 1.5). */
    public double horas() {
        return Duration.between(inicio, fin).toMinutes() / 60.0;
    }

    /** Indica si esta sesión se empalma con otra el mismo día. */
    public boolean seEmpalmaCon(SesionClase otra) {
        return dia == otra.dia && inicio.isBefore(otra.fin) && otra.inicio.isBefore(fin);
    }
}
