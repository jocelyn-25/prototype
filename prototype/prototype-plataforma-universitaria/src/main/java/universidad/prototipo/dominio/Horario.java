package universidad.prototipo.dominio;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import universidad.prototipo.nucleo.Prototipo;

/**
 * Horario semanal de un curso: lista <b>mutable</b> de sesiones.
 *
 * <p>Es el segundo nivel de estado mutable anidado del ejemplo
 * ({@code PlantillaCurso → Horario → lista de sesiones}). Al clonar el curso, el
 * horario se clona también y su lista se copia; las sesiones, al ser records
 * inmutables, se comparten.</p>
 */
public class Horario implements Prototipo<Horario> {

    private final List<SesionClase> sesiones = new ArrayList<>();

    /** Crea un horario vacío. */
    public Horario() { }

    /** Constructor de copia privado: aquí se copia la lista de sesiones. */
    private Horario(Horario otro) {
        this.sesiones.addAll(otro.sesiones); // Lista nueva; los elementos son inmutables, se comparten.
    }

    @Override
    public Horario clonar() {
        return new Horario(this);
    }

    /**
     * Agrega una sesión al horario.
     *
     * @throws IllegalStateException si se empalma con una sesión existente
     */
    public void agregarSesion(SesionClase nueva) {
        Objects.requireNonNull(nueva, "La sesión no puede ser nula.");
        for (SesionClase existente : sesiones) {
            if (existente.seEmpalmaCon(nueva)) {
                throw new IllegalStateException("La sesión se empalma con otra el " + nueva.dia() + ".");
            }
        }
        sesiones.add(nueva);
    }

    /**
     * Cambia el aula de todas las sesiones de un día. Como las sesiones son
     * inmutables, se reemplaza cada una por una nueva con el aula actualizada.
     */
    public void cambiarAula(DayOfWeek dia, String nuevaAula) {
        for (int i = 0; i < sesiones.size(); i++) {
            SesionClase actual = sesiones.get(i);
            if (actual.dia() == dia) {
                sesiones.set(i, new SesionClase(actual.dia(), actual.inicio(), actual.fin(), nuevaAula));
            }
        }
    }

    /** Total de horas de clase por semana. */
    public double horasPorSemana() {
        return sesiones.stream().mapToDouble(SesionClase::horas).sum();
    }

    /** Vista de solo lectura de las sesiones. */
    public List<SesionClase> getSesiones() { return Collections.unmodifiableList(sesiones); }

    @Override
    public boolean equals(Object objeto) {
        return objeto instanceof Horario otro && sesiones.equals(otro.sesiones);
    }

    @Override
    public int hashCode() { return sesiones.hashCode(); }

    @Override
    public String toString() { return sesiones.size() + " sesiones, " + horasPorSemana() + " h/semana"; }
}
