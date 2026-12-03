package universidad.prototipo.aplicacion;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import universidad.prototipo.dominio.PlantillaCurso;
import universidad.prototipo.nucleo.RegistroPrototipos;

/**
 * Caso de uso: abrir los cursos de un nuevo semestre a partir de plantillas
 * ya configuradas. Es el <b>cliente</b> del patrón: nunca ejecuta {@code new} sobre
 * un curso ni sabe cómo se configuró; solo pide copias al registro por clave.
 */
public class AperturaSemestre {

    /**
     * Solicitud de apertura de un curso.
     *
     * @param clavePlantilla clave del modelo en el registro
     * @param docente        docente que impartirá el curso en el periodo
     */
    public record Solicitud(String clavePlantilla, String docente) { }

    private final RegistroPrototipos<PlantillaCurso> registro;

    /** Recibe por constructor el registro de plantillas con el que se crearán los cursos. */
    public AperturaSemestre(RegistroPrototipos<PlantillaCurso> registro) {
        this.registro = Objects.requireNonNull(registro, "El registro es obligatorio.");
    }

    /**
     * Abre un curso: clona la plantilla, asigna periodo y docente y valida el resultado.
     *
     * @throws IllegalStateException si las evaluaciones no suman 100 %
     */
    public PlantillaCurso abrirCurso(String clavePlantilla, String periodo, String docente) {
        PlantillaCurso curso = registro.crear(clavePlantilla); // Copia nueva e independiente.
        curso.setPeriodo(periodo);
        curso.setDocente(docente);
        curso.validarPonderacion(); // Un curso mal configurado no se abre.
        return curso;
    }

    /** Abre varios cursos del mismo periodo. */
    public List<PlantillaCurso> abrirSemestre(String periodo, List<Solicitud> solicitudes) {
        List<PlantillaCurso> abiertos = new ArrayList<>();
        for (Solicitud solicitud : solicitudes) {
            abiertos.add(abrirCurso(solicitud.clavePlantilla(), periodo, solicitud.docente()));
        }
        return abiertos;
    }
}
