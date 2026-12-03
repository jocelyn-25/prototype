package universidad.prototipo.pruebas;

import java.util.List;
import universidad.prototipo.aplicacion.AperturaSemestre;
import universidad.prototipo.dominio.Evaluacion;
import universidad.prototipo.dominio.PlantillaCurso;
import universidad.prototipo.nucleo.Prototipo;
import universidad.prototipo.nucleo.RegistroPrototipos;
import universidad.prototipo.pruebas.marco.SuiteDePruebas;

/**
 * Criterio de desacoplamiento: el cliente (registro y caso de uso) obtiene objetos
 * nuevos copiando prototipos, sin acoplarse a la clase concreta ni ejecutar {@code new} sobre ella.
 */
public class PruebasRegistroYCliente extends SuiteDePruebas {

    /**
     * Prototipo de mentira, de otra clase totalmente distinta al dominio: sirve para
     * demostrar que el registro funciona con cualquier tipo que implemente Prototipo.
     */
    private static class FormatoConstancia implements Prototipo<FormatoConstancia> {
        private final StringBuilder texto; // Estado mutable que debe copiarse.

        FormatoConstancia(String texto) { this.texto = new StringBuilder(texto); }

        @Override
        public FormatoConstancia clonar() { return new FormatoConstancia(texto.toString()); }

        void agregar(String extra) { texto.append(extra); }

        String contenido() { return texto.toString(); }
    }

    @Override
    public String nombreSuite() { return "Registro de prototipos y cliente desacoplado"; }

    @Override
    protected void definirPruebas() {

        prueba("El registro entrega una copia nueva en cada solicitud", () -> {
            RegistroPrototipos<PlantillaCurso> registro = new RegistroPrototipos<>();
            registro.registrar("patrones", PruebasClonacion.prototipoConfigurado());
            PlantillaCurso primera = registro.crear("patrones");
            PlantillaCurso segunda = registro.crear("patrones");
            afirmarNoEsMismo(primera, segunda, "Cada creación debe ser un objeto distinto");
            afirmarIgual(primera, segunda, "Pero ambos conservan el contenido del modelo");
        });

        prueba("El registro guarda su propia copia: cambiar el modelo externo no lo altera", () -> {
            RegistroPrototipos<PlantillaCurso> registro = new RegistroPrototipos<>();
            PlantillaCurso modelo = PruebasClonacion.prototipoConfigurado();
            registro.registrar("patrones", modelo);
            modelo.buscarEvaluacion("Proyecto").setPonderacion(99); // Se altera el objeto externo.
            afirmarIgual(40, registro.crear("patrones").buscarEvaluacion("Proyecto").getPonderacion(),
                    "El registro debe conservar el modelo tal como se registró");
        });

        prueba("Modificar lo que entrega el registro no cambia los pedidos siguientes", () -> {
            RegistroPrototipos<PlantillaCurso> registro = new RegistroPrototipos<>();
            registro.registrar("patrones", PruebasClonacion.prototipoConfigurado());
            registro.crear("patrones").buscarEvaluacion("Proyecto").setPonderacion(1);
            afirmarIgual(40, registro.crear("patrones").buscarEvaluacion("Proyecto").getPonderacion(),
                    "El modelo del registro nunca se entrega directamente");
        });

        prueba("El registro rechaza claves inexistentes, duplicadas y valores nulos", () -> {
            RegistroPrototipos<PlantillaCurso> registro = new RegistroPrototipos<>();
            registro.registrar("patrones", PruebasClonacion.prototipoConfigurado());
            afirmarLanza(IllegalArgumentException.class, () -> registro.crear("no-existe"), "Clave inexistente");
            afirmarLanza(IllegalStateException.class,
                    () -> registro.registrar("patrones", PruebasClonacion.prototipoConfigurado()), "Clave duplicada");
            afirmarLanza(NullPointerException.class, () -> registro.registrar(null, PruebasClonacion.prototipoConfigurado()),
                    "Clave nula");
            afirmarLanza(NullPointerException.class, () -> registro.registrar("otra", null), "Prototipo nulo");
        });

        prueba("El registro funciona con cualquier clase que implemente Prototipo", () -> {
            // El registro no tiene ninguna referencia a FormatoConstancia: solo a la interfaz.
            RegistroPrototipos<FormatoConstancia> registro = new RegistroPrototipos<>();
            registro.registrar("constancia", new FormatoConstancia("Se hace constar que "));
            FormatoConstancia copia = registro.crear("constancia");
            copia.agregar("Ana López cursó Patrones de diseño.");
            afirmarIgual("Se hace constar que Ana López cursó Patrones de diseño.", copia.contenido(), "Copia editada");
            afirmarIgual("Se hace constar que ", registro.crear("constancia").contenido(),
                    "El modelo no se contaminó con la edición");
        });

        prueba("Las claves del registro se listan en orden alfabético", () -> {
            RegistroPrototipos<PlantillaCurso> registro = new RegistroPrototipos<>();
            registro.registrar("zeta", PruebasClonacion.prototipoConfigurado());
            registro.registrar("alfa", PruebasClonacion.prototipoConfigurado());
            afirmarIgual(List.of("alfa", "zeta"), List.copyOf(registro.claves()), "Claves ordenadas");
        });

        prueba("AperturaSemestre abre cursos copiando la plantilla con periodo y docente", () -> {
            RegistroPrototipos<PlantillaCurso> registro = new RegistroPrototipos<>();
            registro.registrar("patrones", PruebasClonacion.prototipoConfigurado());
            List<PlantillaCurso> cursos = new AperturaSemestre(registro).abrirSemestre("2027-1", List.of(
                    new AperturaSemestre.Solicitud("patrones", "Dra. Ramírez"),
                    new AperturaSemestre.Solicitud("patrones", "Mtro. Hernández")));
            afirmarIgual(2, cursos.size(), "Se esperaban 2 cursos abiertos");
            afirmarIgual("2027-1", cursos.get(0).getPeriodo(), "Periodo del primer curso");
            afirmarIgual("Mtro. Hernández", cursos.get(1).getDocente(), "Docente del segundo curso");
            afirmarNoEsMismo(cursos.get(0), cursos.get(1), "Los cursos abiertos son objetos independientes");
            afirmarIgual(cursos.get(0).getHorario(), cursos.get(1).getHorario(), "Ambos heredan el horario de la plantilla");
        });

        prueba("Ajustar un curso abierto no afecta a otros cursos ni a la plantilla registrada", () -> {
            RegistroPrototipos<PlantillaCurso> registro = new RegistroPrototipos<>();
            registro.registrar("patrones", PruebasClonacion.prototipoConfigurado());
            AperturaSemestre apertura = new AperturaSemestre(registro);
            PlantillaCurso a = apertura.abrirCurso("patrones", "2027-1", "Docente A");
            PlantillaCurso b = apertura.abrirCurso("patrones", "2027-1", "Docente B");
            a.buscarEvaluacion("Proyecto").setPonderacion(50);
            afirmarIgual(40, b.buscarEvaluacion("Proyecto").getPonderacion(), "El curso B no se afecta");
            afirmarIgual(40, registro.crear("patrones").buscarEvaluacion("Proyecto").getPonderacion(),
                    "La plantilla registrada no se afecta");
        });

        prueba("No se abre un curso cuyas evaluaciones no suman 100 %", () -> {
            RegistroPrototipos<PlantillaCurso> registro = new RegistroPrototipos<>();
            PlantillaCurso incompleta = new PlantillaCurso("ISC-100", "Curso incompleto", 4);
            incompleta.agregarEvaluacion(new Evaluacion("Examen", 50));
            registro.registrar("incompleta", incompleta);
            afirmarLanza(IllegalStateException.class,
                    () -> new AperturaSemestre(registro).abrirCurso("incompleta", "2027-1", "Alguien"),
                    "Debe rechazar ponderaciones que no suman 100");
        });

        prueba("AperturaSemestre exige un registro", () ->
                afirmarLanza(NullPointerException.class, () -> new AperturaSemestre(null), "Registro nulo"));
    }
}
