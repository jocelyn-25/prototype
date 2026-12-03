package universidad.prototipo.dominio;

import java.util.Objects;
import universidad.prototipo.nucleo.Prototipo;

/**
 * Rubro de evaluación de un curso (por ejemplo, "Examen final" con 40 %).
 *
 * <p>Es <b>mutable</b> (la ponderación puede cambiar), por eso implementa
 * {@link Prototipo}: al clonar un curso cada evaluación se <b>copia en profundidad</b>
 * para que la copia pueda ajustar sus porcentajes sin tocar al original.</p>
 */
public class Evaluacion implements Prototipo<Evaluacion> {

    private final String nombre;
    private int ponderacion; // Porcentaje de 0 a 100.

    /**
     * Crea un rubro de evaluación.
     *
     * @param nombre      nombre del rubro
     * @param ponderacion porcentaje de la calificación final (0 a 100)
     */
    public Evaluacion(String nombre, int ponderacion) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la evaluación no puede estar vacío.");
        }
        validarPonderacion(ponderacion);
        this.nombre = nombre;
        this.ponderacion = ponderacion;
    }

    /** Constructor de copia privado: lo usa {@link #clonar()}. */
    private Evaluacion(Evaluacion otra) {
        this.nombre = otra.nombre;           // String es inmutable: se comparte sin problema.
        this.ponderacion = otra.ponderacion; // int es un valor primitivo: se copia.
    }

    @Override
    public Evaluacion clonar() {
        return new Evaluacion(this);
    }

    public String getNombre() { return nombre; }

    public int getPonderacion() { return ponderacion; }

    /** Cambia el porcentaje de este rubro (debe estar entre 0 y 100). */
    public void setPonderacion(int ponderacion) {
        validarPonderacion(ponderacion);
        this.ponderacion = ponderacion;
    }

    /** Verifica que un porcentaje esté entre 0 y 100. */
    private static void validarPonderacion(int valor) {
        if (valor < 0 || valor > 100) {
            throw new IllegalArgumentException("La ponderación debe estar entre 0 y 100.");
        }
    }

    // Igualdad por contenido: mismo nombre y mismo porcentaje.
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) return true;
        if (!(objeto instanceof Evaluacion otra)) return false;
        return ponderacion == otra.ponderacion && nombre.equals(otra.nombre);
    }

    @Override
    public int hashCode() { return Objects.hash(nombre, ponderacion); }

    @Override
    public String toString() { return nombre + " (" + ponderacion + "%)"; }
}
