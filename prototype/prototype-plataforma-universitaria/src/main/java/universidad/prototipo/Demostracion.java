package universidad.prototipo;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import universidad.prototipo.aplicacion.AperturaSemestre;
import universidad.prototipo.dominio.Evaluacion;
import universidad.prototipo.dominio.PlantillaCurso;
import universidad.prototipo.dominio.SesionClase;
import universidad.prototipo.dominio.UnidadTematica;
import universidad.prototipo.nucleo.RegistroPrototipos;

/**
 * Programa principal: demuestra el patrón Prototype en la plataforma universitaria.
 * Configura una plantilla una sola vez, abre dos cursos copiándola y comprueba que
 * ajustar una copia no cambia a las demás ni al prototipo.
 */
public class Demostracion {

    /** Punto de entrada: ejecuta la demostración paso a paso e imprime el resultado. */
    public static void main(String[] args) {
        System.out.println("=== Prototype: apertura de semestre en la plataforma universitaria ===");

        // 1) Se configura UNA sola vez el prototipo, con todo su estado anidado.
        PlantillaCurso prototipo = new PlantillaCurso("ISC-301", "Patrones de diseño", 6);
        prototipo.agregarUnidad(new UnidadTematica("Patrones creacionales", 12));
        prototipo.agregarUnidad(new UnidadTematica("Patrones estructurales", 12));
        prototipo.agregarEvaluacion(new Evaluacion("Proyecto", 40));
        prototipo.agregarEvaluacion(new Evaluacion("Examen final", 40));
        prototipo.agregarEvaluacion(new Evaluacion("Tareas", 20));
        prototipo.getHorario().agregarSesion(
                new SesionClase(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(11, 0), "Aula 12"));
        prototipo.getHorario().agregarSesion(
                new SesionClase(DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), LocalTime.of(11, 0), "Aula 12"));

        // 2) Se registra: el registro guarda su propia copia del modelo.
        RegistroPrototipos<PlantillaCurso> registro = new RegistroPrototipos<>();
        registro.registrar("patrones-diseno", prototipo);

        // 3) El cliente abre cursos pidiendo copias por clave, sin conocer cómo se armó la plantilla.
        AperturaSemestre apertura = new AperturaSemestre(registro);
        List<PlantillaCurso> cursos = apertura.abrirSemestre("2027-1", List.of(
                new AperturaSemestre.Solicitud("patrones-diseno", "Dra. Ramírez"),
                new AperturaSemestre.Solicitud("patrones-diseno", "Mtro. Hernández")));
        cursos.forEach(c -> System.out.println("Curso abierto: " + c));

        // 4) Se modifica SOLO la segunda copia, en tres niveles distintos.
        PlantillaCurso segunda = cursos.get(1);
        segunda.setDocente("Mtro. Hernández (suplente)");                       // Atributo simple.
        segunda.buscarEvaluacion("Proyecto").setPonderacion(50);                // Objeto mutable anidado.
        segunda.getHorario().cambiarAula(DayOfWeek.MONDAY, "Laboratorio 3");    // Lista mutable anidada.

        System.out.println();
        System.out.println("--- Después de modificar solo la segunda copia ---");
        System.out.println("Primera copia   : proyecto = " + cursos.get(0).buscarEvaluacion("Proyecto")
                + ", lunes en " + cursos.get(0).getHorario().getSesiones().get(0).aula());
        System.out.println("Segunda copia   : proyecto = " + segunda.buscarEvaluacion("Proyecto")
                + ", lunes en " + segunda.getHorario().getSesiones().get(0).aula());
        System.out.println("Prototipo origen: proyecto = " + prototipo.buscarEvaluacion("Proyecto")
                + ", lunes en " + prototipo.getHorario().getSesiones().get(0).aula());
        System.out.println("¿Se compartieron las unidades inmutables? "
                + (prototipo.getUnidades().get(0) == cursos.get(0).getUnidades().get(0)));
        System.out.println("¿Se compartió el objeto Evaluacion mutable? "
                + (prototipo.buscarEvaluacion("Proyecto") == cursos.get(0).buscarEvaluacion("Proyecto")));
    }
}
