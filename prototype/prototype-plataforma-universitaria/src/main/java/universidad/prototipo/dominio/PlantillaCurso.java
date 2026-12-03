package universidad.prototipo.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import universidad.prototipo.nucleo.Prototipo;

/**
 * Plantilla de un curso universitario: clave, nombre, créditos, unidades temáticas,
 * rubros de evaluación y horario. Es el <b>prototipo concreto</b> del caso de uso
 * "apertura de semestre": en lugar de capturar de nuevo todo el curso cada periodo,
 * se clona la plantilla ya configurada y solo se cambian docente, periodo o aula.
 *
 * <p><b>Qué se copia y cómo:</b></p>
 * <ul>
 *   <li>Atributos simples ({@code String}, {@code int}): se copian por valor.</li>
 *   <li>{@link UnidadTematica}: se comparte (copia superficial) porque es inmutable.</li>
 *   <li>{@link Evaluacion} y {@link Horario}: se clonan (copia profunda) porque son mutables.</li>
 * </ul>
 */
public class PlantillaCurso implements Prototipo<PlantillaCurso> {

    private final String clave;
    private final String nombre;
    private final int creditos;
    private String docente = "Por asignar";
    private String periodo = "Sin periodo";
    private final List<UnidadTematica> unidades = new ArrayList<>();
    private final List<Evaluacion> evaluaciones = new ArrayList<>();
    private final Horario horario;

    /**
     * Crea una plantilla vacía; las unidades, evaluaciones y sesiones se agregan después.
     *
     * @param clave    clave del curso (por ejemplo "ISC-301")
     * @param nombre   nombre del curso
     * @param creditos créditos del curso (positivos)
     */
    public PlantillaCurso(String clave, String nombre, int creditos) {
        if (clave == null || clave.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("La clave y el nombre del curso son obligatorios.");
        }
        if (creditos <= 0) {
            throw new IllegalArgumentException("Los créditos deben ser positivos.");
        }
        this.clave = clave;
        this.nombre = nombre;
        this.creditos = creditos;
        this.horario = new Horario();
    }

    /** Constructor de copia privado: aquí ocurre la combinación de copia superficial y profunda. */
    private PlantillaCurso(PlantillaCurso otra) {
        this.clave = otra.clave;
        this.nombre = otra.nombre;
        this.creditos = otra.creditos;
        this.docente = otra.docente;   // String inmutable: se comparte.
        this.periodo = otra.periodo;   // String inmutable: se comparte.
        this.unidades.addAll(otra.unidades); // Lista nueva; UnidadTematica es inmutable: se comparte.
        for (Evaluacion evaluacion : otra.evaluaciones) {
            this.evaluaciones.add(evaluacion.clonar()); // Mutable: copia profunda, una por una.
        }
        this.horario = otra.horario.clonar(); // Mutable con lista propia: copia profunda.
    }

    @Override
    public PlantillaCurso clonar() {
        return new PlantillaCurso(this);
    }

    /** Agrega una unidad temática al curso. */
    public void agregarUnidad(UnidadTematica unidad) {
        unidades.add(Objects.requireNonNull(unidad, "La unidad no puede ser nula."));
    }

    /** Agrega un rubro de evaluación al curso. */
    public void agregarEvaluacion(Evaluacion evaluacion) {
        evaluaciones.add(Objects.requireNonNull(evaluacion, "La evaluación no puede ser nula."));
    }

    /**
     * Busca un rubro de evaluación por nombre.
     *
     * @throws IllegalArgumentException si no existe
     */
    public Evaluacion buscarEvaluacion(String nombreRubro) {
        return evaluaciones.stream()
                .filter(e -> e.getNombre().equals(nombreRubro))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No existe la evaluación: " + nombreRubro));
    }

    /** Suma de las ponderaciones de todos los rubros. */
    public int totalPonderacion() {
        return evaluaciones.stream().mapToInt(Evaluacion::getPonderacion).sum();
    }

    /**
     * Verifica que los rubros sumen exactamente 100 %.
     *
     * @throws IllegalStateException si la suma es distinta de 100
     */
    public void validarPonderacion() {
        if (totalPonderacion() != 100) {
            throw new IllegalStateException("Las evaluaciones del curso " + clave
                    + " suman " + totalPonderacion() + "% y deben sumar 100%.");
        }
    }

    public String getClave() { return clave; }
    public String getNombre() { return nombre; }
    public int getCreditos() { return creditos; }
    public String getDocente() { return docente; }
    public String getPeriodo() { return periodo; }

    /** Asigna el docente que impartirá el curso. */
    public void setDocente(String docente) { this.docente = Objects.requireNonNull(docente); }

    /** Asigna el periodo escolar (por ejemplo "2027-1"). */
    public void setPeriodo(String periodo) { this.periodo = Objects.requireNonNull(periodo); }

    /** Horario del curso (objeto mutable propio de cada plantilla o copia). */
    public Horario getHorario() { return horario; }

    /** Vista de solo lectura de las unidades. */
    public List<UnidadTematica> getUnidades() { return Collections.unmodifiableList(unidades); }

    /** Vista de solo lectura de la lista; los rubros en sí siguen siendo modificables. */
    public List<Evaluacion> getEvaluaciones() { return Collections.unmodifiableList(evaluaciones); }

    // Igualdad por contenido: dos plantillas son iguales si todos sus datos coinciden.
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) return true;
        if (!(objeto instanceof PlantillaCurso otra)) return false;
        return creditos == otra.creditos && clave.equals(otra.clave) && nombre.equals(otra.nombre)
                && docente.equals(otra.docente) && periodo.equals(otra.periodo)
                && unidades.equals(otra.unidades) && evaluaciones.equals(otra.evaluaciones)
                && horario.equals(otra.horario);
    }

    @Override
    public int hashCode() {
        return Objects.hash(clave, nombre, creditos, docente, periodo, unidades, evaluaciones, horario);
    }

    @Override
    public String toString() {
        return clave + " - " + nombre + " | " + periodo + " | docente: " + docente
                + " | unidades: " + unidades.size() + " | evaluaciones: " + evaluaciones
                + " | horario: " + horario;
    }
}
