package universidad.prototipo.pruebas.marco;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Mini marco de pruebas en español, sin dependencias externas: así el proyecto
 * se prueba con solo un JDK (sin Maven, Gradle ni JUnit).
 *
 * <p>Cada suite hereda de esta clase, registra sus casos con
 * {@link #prueba(String, CuerpoPrueba)} dentro de {@link #definirPruebas()} y usa
 * las aserciones {@code afirmar...}.</p>
 */
public abstract class SuiteDePruebas {

    /** Cuerpo de una prueba: código que puede lanzar excepciones. */
    @FunctionalInterface
    public interface CuerpoPrueba {
        void ejecutar() throws Exception;
    }

    /** Resultado de una prueba individual. */
    public record ResultadoPrueba(String nombre, boolean exitosa, String detalle) { }

    /** Resultados acumulados de la última ejecución. */
    private final List<ResultadoPrueba> resultados = new ArrayList<>();

    /** Nombre legible de la suite (aparece en el informe). */
    public abstract String nombreSuite();

    /** Las subclases registran aquí sus pruebas llamando a {@link #prueba}. */
    protected abstract void definirPruebas();

    /** Ejecuta todas las pruebas de la suite y devuelve sus resultados. */
    public List<ResultadoPrueba> ejecutar() {
        resultados.clear();
        definirPruebas();
        return List.copyOf(resultados);
    }

    /** Ejecuta un caso de prueba y registra si pasó o falló. */
    protected void prueba(String nombre, CuerpoPrueba cuerpo) {
        try {
            cuerpo.ejecutar();
            resultados.add(new ResultadoPrueba(nombre, true, ""));
        } catch (AssertionError e) {
            // Una aserción no se cumplió: la prueba falla con su mensaje.
            resultados.add(new ResultadoPrueba(nombre, false, e.getMessage()));
        } catch (Exception e) {
            // Cualquier otra excepción no prevista también hace fallar la prueba.
            resultados.add(new ResultadoPrueba(nombre, false, "Excepción inesperada: " + e));
        }
    }

    /** Falla si la condición es falsa. */
    protected static void afirmar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    /** Falla si los valores no son iguales según {@code equals}. */
    protected static void afirmarIgual(Object esperado, Object actual, String mensaje) {
        if (!Objects.equals(esperado, actual)) {
            throw new AssertionError(mensaje + " (esperado: " + esperado + ", actual: " + actual + ")");
        }
    }

    /** Falla si los valores sí son iguales según {@code equals}. */
    protected static void afirmarDiferente(Object a, Object b, String mensaje) {
        if (Objects.equals(a, b)) {
            throw new AssertionError(mensaje + " (se esperaban valores diferentes, ambos: " + a + ")");
        }
    }

    /** Falla si los dos valores no son exactamente el mismo objeto en memoria. */
    protected static void afirmarMismo(Object a, Object b, String mensaje) {
        if (a != b) {
            throw new AssertionError(mensaje + " (se esperaba la misma instancia)");
        }
    }

    /** Falla si los dos valores son exactamente el mismo objeto en memoria. */
    protected static void afirmarNoEsMismo(Object a, Object b, String mensaje) {
        if (a == b) {
            throw new AssertionError(mensaje + " (se esperaban instancias distintas)");
        }
    }

    /** Falla si el cuerpo no lanza una excepción del tipo indicado. */
    protected static void afirmarLanza(Class<? extends Throwable> tipo, CuerpoPrueba cuerpo, String mensaje) {
        try {
            cuerpo.ejecutar();
        } catch (Throwable t) {
            if (tipo.isInstance(t)) {
                return; // Se lanzó lo esperado.
            }
            throw new AssertionError(mensaje + " (se esperaba " + tipo.getSimpleName()
                    + " pero se lanzó " + t.getClass().getSimpleName() + ")");
        }
        throw new AssertionError(mensaje + " (se esperaba " + tipo.getSimpleName()
                + " pero no se lanzó ninguna excepción)");
    }
}
