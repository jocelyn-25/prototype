package universidad.prototipo.pruebas;

import java.time.DayOfWeek;
import java.time.LocalTime;
import universidad.prototipo.dominio.Evaluacion;
import universidad.prototipo.dominio.Horario;
import universidad.prototipo.dominio.PlantillaCurso;
import universidad.prototipo.dominio.SesionClase;
import universidad.prototipo.dominio.UnidadTematica;
import universidad.prototipo.pruebas.marco.SuiteDePruebas;

/**
 * Criterio 3: comportamiento de los atributos relevantes del dominio. Verifica que las
 * reglas de negocio (validaciones, sumas, empalmes) se mantengan también en las copias.
 */
public class PruebasAtributosRelevantes extends SuiteDePruebas {

    @Override
    public String nombreSuite() { return "Comportamiento de los atributos relevantes"; }

    /** Crea una sesión de lunes con las horas indicadas. */
    private static SesionClase lunes(int horaInicio, int horaFin) {
        return new SesionClase(DayOfWeek.MONDAY, LocalTime.of(horaInicio, 0), LocalTime.of(horaFin, 0), "Aula 1");
    }

    @Override
    protected void definirPruebas() {

        prueba("La ponderación de una evaluación debe estar entre 0 y 100", () -> {
            afirmarLanza(IllegalArgumentException.class, () -> new Evaluacion("Tarea", 120), "Mayor a 100");
            afirmarLanza(IllegalArgumentException.class, () -> new Evaluacion("Tarea", -1), "Menor a 0");
            afirmarLanza(IllegalArgumentException.class, () -> new Evaluacion(" ", 10), "Nombre vacío");
            // La validación también protege a las copias.
            Evaluacion copia = new Evaluacion("Tarea", 20).clonar();
            afirmarLanza(IllegalArgumentException.class, () -> copia.setPonderacion(101), "setPonderacion en la copia");
        });

        prueba("Los datos de una unidad temática se validan", () -> {
            afirmarLanza(IllegalArgumentException.class, () -> new UnidadTematica(" ", 4), "Título vacío");
            afirmarLanza(IllegalArgumentException.class, () -> new UnidadTematica("Tema", 0), "Cero horas");
        });

        prueba("Los datos de la plantilla de curso se validan", () -> {
            afirmarLanza(IllegalArgumentException.class, () -> new PlantillaCurso("", "Curso", 4), "Clave vacía");
            afirmarLanza(IllegalArgumentException.class, () -> new PlantillaCurso("X", "Curso", 0), "Créditos en cero");
            afirmarLanza(NullPointerException.class,
                    () -> PruebasClonacion.prototipoConfigurado().setDocente(null), "Docente nulo");
        });

        prueba("Las evaluaciones del prototipo y de la copia suman 100 % y validan igual", () -> {
            PlantillaCurso copia = PruebasClonacion.prototipoConfigurado().clonar();
            afirmarIgual(100, copia.totalPonderacion(), "Suma de la copia");
            copia.validarPonderacion(); // No debe lanzar excepción.
            copia.buscarEvaluacion("Tareas").setPonderacion(10);
            afirmarIgual(90, copia.totalPonderacion(), "La suma cambia solo en la copia");
            afirmarLanza(IllegalStateException.class, copia::validarPonderacion, "90% no es válido");
        });

        prueba("Buscar una evaluación inexistente falla con un mensaje claro", () ->
                afirmarLanza(IllegalArgumentException.class,
                        () -> PruebasClonacion.prototipoConfigurado().buscarEvaluacion("Inexistente"),
                        "Evaluación inexistente"));

        prueba("Una sesión debe terminar después de empezar y tener aula", () -> {
            afirmarLanza(IllegalArgumentException.class, () -> lunes(11, 9), "Fin antes del inicio");
            afirmarLanza(IllegalArgumentException.class,
                    () -> new SesionClase(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0), " "),
                    "Aula vacía");
        });

        prueba("El horario rechaza sesiones empalmadas, también en la copia", () -> {
            Horario original = new Horario();
            original.agregarSesion(lunes(9, 11));
            Horario copia = original.clonar();
            afirmarLanza(IllegalStateException.class, () -> copia.agregarSesion(lunes(10, 12)),
                    "La copia hereda la sesión de 9 a 11, así que 10 a 12 se empalma");
            copia.agregarSesion(lunes(11, 13)); // Pegada pero sin empalmar: es válida.
            afirmarIgual(2, copia.getSesiones().size(), "La sesión contigua sí se acepta");
        });

        prueba("El horario calcula las horas por semana", () -> {
            Horario horario = new Horario();
            horario.agregarSesion(lunes(9, 11));
            horario.agregarSesion(new SesionClase(DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), LocalTime.of(10, 30), "Aula 1"));
            afirmarIgual(3.5, horario.horasPorSemana(), "2 h + 1.5 h");
        });

        prueba("Cambiar el aula afecta solo a las sesiones de ese día", () -> {
            PlantillaCurso curso = PruebasClonacion.prototipoConfigurado();
            curso.getHorario().cambiarAula(DayOfWeek.MONDAY, "Laboratorio 3");
            afirmarIgual("Laboratorio 3", curso.getHorario().getSesiones().get(0).aula(), "Lunes cambió");
            afirmarIgual("Aula 12", curso.getHorario().getSesiones().get(1).aula(), "Miércoles no cambió");
        });

        prueba("Una copia modificada deja de ser igual al original (equals por contenido)", () -> {
            PlantillaCurso original = PruebasClonacion.prototipoConfigurado();
            PlantillaCurso copia = original.clonar();
            afirmarIgual(original, copia, "Al inicio son iguales");
            copia.buscarEvaluacion("Proyecto").setPonderacion(41);
            afirmarDiferente(original, copia, "Después de modificar la copia ya no son iguales");
        });

        prueba("toString de la plantilla muestra clave, periodo y docente", () -> {
            String texto = PruebasClonacion.prototipoConfigurado().toString();
            afirmar(texto.contains("ISC-301") && texto.contains("2026-2") && texto.contains("Dra. Ramírez"),
                    "El texto debe incluir clave, periodo y docente: " + texto);
        });
    }
}
