package universidad.prototipo.pruebas;

import java.time.DayOfWeek;
import java.time.LocalTime;
import universidad.prototipo.dominio.Evaluacion;
import universidad.prototipo.dominio.PlantillaCurso;
import universidad.prototipo.dominio.SesionClase;
import universidad.prototipo.dominio.UnidadTematica;
import universidad.prototipo.pruebas.marco.SuiteDePruebas;

/**
 * Segunda parte del criterio 2: modificar la copia no cambia el original (ni al revés),
 * incluso en el estado mutable anidado (evaluaciones y horario con su lista de sesiones).
 */
public class PruebasIndependenciaDeLaCopia extends SuiteDePruebas {

    @Override
    public String nombreSuite() { return "Independencia de la copia y estado mutable anidado"; }

    @Override
    protected void definirPruebas() {

        prueba("Cambiar docente y periodo de la copia no cambia el original", () -> {
            PlantillaCurso original = PruebasClonacion.prototipoConfigurado();
            PlantillaCurso copia = original.clonar();
            copia.setDocente("Mtro. Hernández");
            copia.setPeriodo("2027-1");
            afirmarIgual("Dra. Ramírez", original.getDocente(), "El docente original no cambia");
            afirmarIgual("2026-2", original.getPeriodo(), "El periodo original no cambia");
        });

        prueba("Agregar una unidad a la copia no cambia la lista del original", () -> {
            PlantillaCurso original = PruebasClonacion.prototipoConfigurado();
            PlantillaCurso copia = original.clonar();
            copia.agregarUnidad(new UnidadTematica("Patrones de comportamiento", 10));
            afirmarIgual(2, original.getUnidades().size(), "El original conserva 2 unidades");
            afirmarIgual(3, copia.getUnidades().size(), "La copia tiene 3 unidades");
        });

        prueba("Agregar una evaluación a la copia no cambia la lista del original", () -> {
            PlantillaCurso original = PruebasClonacion.prototipoConfigurado();
            PlantillaCurso copia = original.clonar();
            copia.agregarEvaluacion(new Evaluacion("Participación", 10));
            afirmarIgual(3, original.getEvaluaciones().size(), "El original conserva 3 evaluaciones");
            afirmarIgual(100, original.totalPonderacion(), "El original sigue sumando 100%");
        });

        prueba("Nivel 1 mutable: cambiar una evaluación de la copia no afecta al original", () -> {
            PlantillaCurso original = PruebasClonacion.prototipoConfigurado();
            PlantillaCurso copia = original.clonar();
            copia.buscarEvaluacion("Examen final").setPonderacion(10);
            afirmarIgual(40, original.buscarEvaluacion("Examen final").getPonderacion(),
                    "El examen original debe seguir valiendo 40%");
            afirmarIgual(10, copia.buscarEvaluacion("Examen final").getPonderacion(), "La copia sí cambió");
        });

        prueba("Nivel 2 mutable: agregar una sesión al horario de la copia no afecta al original", () -> {
            PlantillaCurso original = PruebasClonacion.prototipoConfigurado();
            PlantillaCurso copia = original.clonar();
            copia.getHorario().agregarSesion(
                    new SesionClase(DayOfWeek.FRIDAY, LocalTime.of(9, 0), LocalTime.of(10, 0), "Aula 3"));
            afirmarIgual(2, original.getHorario().getSesiones().size(), "El horario original conserva 2 sesiones");
            afirmarIgual(3, copia.getHorario().getSesiones().size(), "El horario de la copia tiene 3 sesiones");
        });

        prueba("Nivel 2 mutable: cambiar el aula en la copia no cambia el aula del original", () -> {
            PlantillaCurso original = PruebasClonacion.prototipoConfigurado();
            PlantillaCurso copia = original.clonar();
            copia.getHorario().cambiarAula(DayOfWeek.MONDAY, "Laboratorio 3");
            afirmarIgual("Aula 12", original.getHorario().getSesiones().get(0).aula(),
                    "El lunes del original sigue en el Aula 12");
            afirmarIgual("Laboratorio 3", copia.getHorario().getSesiones().get(0).aula(),
                    "El lunes de la copia cambió al laboratorio");
        });

        prueba("Independencia inversa: cambiar el original después de clonar no afecta a la copia", () -> {
            PlantillaCurso original = PruebasClonacion.prototipoConfigurado();
            PlantillaCurso copia = original.clonar();
            original.buscarEvaluacion("Proyecto").setPonderacion(5);
            original.getHorario().cambiarAula(DayOfWeek.WEDNESDAY, "Aula 99");
            original.setDocente("Otra persona");
            afirmarIgual(40, copia.buscarEvaluacion("Proyecto").getPonderacion(), "La copia conserva 40%");
            afirmarIgual("Aula 12", copia.getHorario().getSesiones().get(1).aula(), "La copia conserva el aula");
            afirmarIgual("Dra. Ramírez", copia.getDocente(), "La copia conserva el docente");
        });

        prueba("Dos copias del mismo prototipo son independientes entre sí", () -> {
            PlantillaCurso original = PruebasClonacion.prototipoConfigurado();
            PlantillaCurso primera = original.clonar();
            PlantillaCurso segunda = original.clonar();
            primera.buscarEvaluacion("Tareas").setPonderacion(0);
            afirmarIgual(20, segunda.buscarEvaluacion("Tareas").getPonderacion(), "La segunda copia no se afecta");
        });

        prueba("Copia profunda en objetos mutables y compartición en objetos inmutables", () -> {
            PlantillaCurso original = PruebasClonacion.prototipoConfigurado();
            PlantillaCurso copia = original.clonar();
            // Mutables: cada copia tiene sus propios objetos.
            afirmarNoEsMismo(original.getEvaluaciones().get(0), copia.getEvaluaciones().get(0),
                    "Las evaluaciones (mutables) se copian en profundidad");
            afirmarNoEsMismo(original.getHorario(), copia.getHorario(), "El horario (mutable) se copia");
            // Inmutables: compartirlos es seguro y ahorra memoria.
            afirmarMismo(original.getUnidades().get(0), copia.getUnidades().get(0),
                    "Las unidades (record inmutable) se comparten");
            afirmarMismo(original.getHorario().getSesiones().get(0), copia.getHorario().getSesiones().get(0),
                    "Las sesiones (record inmutable) se comparten");
        });

        prueba("Las vistas de lista no permiten modificar la copia por la puerta de atrás", () -> {
            PlantillaCurso copia = PruebasClonacion.prototipoConfigurado().clonar();
            afirmarLanza(UnsupportedOperationException.class,
                    () -> copia.getUnidades().add(new UnidadTematica("Intrusa", 1)),
                    "getUnidades() devuelve una vista de solo lectura");
            afirmarLanza(UnsupportedOperationException.class,
                    () -> copia.getHorario().getSesiones().clear(),
                    "getSesiones() devuelve una vista de solo lectura");
        });
    }
}
