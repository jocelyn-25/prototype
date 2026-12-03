package universidad.prototipo.pruebas;

import java.time.DayOfWeek;
import java.time.LocalTime;
import universidad.prototipo.dominio.Evaluacion;
import universidad.prototipo.dominio.Horario;
import universidad.prototipo.dominio.PlantillaCurso;
import universidad.prototipo.dominio.SesionClase;
import universidad.prototipo.dominio.UnidadTematica;
import universidad.prototipo.nucleo.Prototipo;
import universidad.prototipo.pruebas.marco.SuiteDePruebas;

/**
 * Criterio 1 y primera parte del criterio 2: se puede clonar un prototipo ya
 * configurado mediante la interfaz {@link Prototipo}, y la copia conserva todos los valores.
 */
public class PruebasClonacion extends SuiteDePruebas {

    @Override
    public String nombreSuite() { return "Clonación mediante la interfaz Prototipo"; }

    /** Construye el prototipo configurado que usan todas las pruebas (3 niveles de estado). */
    static PlantillaCurso prototipoConfigurado() {
        PlantillaCurso curso = new PlantillaCurso("ISC-301", "Patrones de diseño", 6);
        curso.setDocente("Dra. Ramírez");
        curso.setPeriodo("2026-2");
        curso.agregarUnidad(new UnidadTematica("Creacionales", 12));
        curso.agregarUnidad(new UnidadTematica("Estructurales", 12));
        curso.agregarEvaluacion(new Evaluacion("Proyecto", 40));
        curso.agregarEvaluacion(new Evaluacion("Examen final", 40));
        curso.agregarEvaluacion(new Evaluacion("Tareas", 20));
        curso.getHorario().agregarSesion(
                new SesionClase(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(11, 0), "Aula 12"));
        curso.getHorario().agregarSesion(
                new SesionClase(DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), LocalTime.of(10, 30), "Aula 12"));
        return curso;
    }

    /**
     * Función genérica que representa al cliente: solo conoce la interfaz {@link Prototipo},
     * no la clase concreta del objeto que duplica.
     */
    private static <T extends Prototipo<T>> T duplicar(T modelo) {
        return modelo.clonar();
    }

    @Override
    protected void definirPruebas() {

        prueba("Las clases del dominio implementan la interfaz Prototipo", () -> {
            afirmar(prototipoConfigurado() instanceof Prototipo, "PlantillaCurso debe ser un Prototipo");
            afirmar(new Evaluacion("Tareas", 20) instanceof Prototipo, "Evaluacion debe ser un Prototipo");
            afirmar(new Horario() instanceof Prototipo, "Horario debe ser un Prototipo");
        });

        prueba("Un cliente genérico clona sin conocer la clase concreta", () -> {
            // Se duplican tres tipos distintos con el mismo método, sin ningún "new" ni cast.
            afirmarIgual(prototipoConfigurado(), duplicar(prototipoConfigurado()), "Clon de PlantillaCurso");
            afirmarIgual(new Evaluacion("Tareas", 20), duplicar(new Evaluacion("Tareas", 20)), "Clon de Evaluacion");
            afirmarIgual(new Horario(), duplicar(new Horario()), "Clon de Horario");
        });

        prueba("La copia es un objeto distinto al original", () -> {
            PlantillaCurso original = prototipoConfigurado();
            afirmarNoEsMismo(original, original.clonar(), "El clon debe ser otra instancia");
        });

        prueba("La copia conserva los atributos simples", () -> {
            PlantillaCurso original = prototipoConfigurado();
            PlantillaCurso copia = original.clonar();
            afirmarIgual("ISC-301", copia.getClave(), "Clave");
            afirmarIgual("Patrones de diseño", copia.getNombre(), "Nombre");
            afirmarIgual(6, copia.getCreditos(), "Créditos");
            afirmarIgual("Dra. Ramírez", copia.getDocente(), "Docente");
            afirmarIgual("2026-2", copia.getPeriodo(), "Periodo");
        });

        prueba("La copia conserva las unidades, evaluaciones y horario", () -> {
            PlantillaCurso original = prototipoConfigurado();
            PlantillaCurso copia = original.clonar();
            afirmarIgual(original.getUnidades(), copia.getUnidades(), "Unidades");
            afirmarIgual(original.getEvaluaciones(), copia.getEvaluaciones(), "Evaluaciones");
            afirmarIgual(original.getHorario(), copia.getHorario(), "Horario");
            afirmarIgual(100, copia.totalPonderacion(), "La copia mantiene las ponderaciones (100%)");
            afirmarIgual(3.5, copia.getHorario().horasPorSemana(), "La copia mantiene las horas por semana");
        });

        prueba("La copia es igual por contenido y tiene el mismo hashCode", () -> {
            PlantillaCurso original = prototipoConfigurado();
            PlantillaCurso copia = original.clonar();
            afirmarIgual(original, copia, "equals por contenido");
            afirmarIgual(original.hashCode(), copia.hashCode(), "hashCode coherente con equals");
        });

        prueba("Clonar no modifica el prototipo", () -> {
            PlantillaCurso original = prototipoConfigurado();
            PlantillaCurso referencia = prototipoConfigurado(); // Otro objeto armado igual, como testigo.
            original.clonar();
            original.clonar();
            afirmarIgual(referencia, original, "El prototipo debe quedar intacto tras clonarlo");
        });

        prueba("Se puede clonar una copia (copia de copia) conservando los valores", () -> {
            PlantillaCurso original = prototipoConfigurado();
            PlantillaCurso nieta = original.clonar().clonar();
            afirmarIgual(original, nieta, "La copia de la copia debe ser igual al original");
            afirmarNoEsMismo(original, nieta, "Pero es otro objeto");
        });
    }
}
