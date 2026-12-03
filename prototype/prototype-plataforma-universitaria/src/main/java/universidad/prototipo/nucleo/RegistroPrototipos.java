package universidad.prototipo.nucleo;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Catálogo de prototipos configurados: guarda un modelo por clave y entrega siempre
 * una <b>copia nueva</b> al pedirlo. Es la pieza que desacopla al cliente: para
 * obtener un objeto solo necesita una clave, nunca el nombre de la clase concreta.
 *
 * @param <T> tipo de prototipo que almacena el registro
 */
public class RegistroPrototipos<T extends Prototipo<T>> {

    /** Modelos registrados, en el orden en que se agregaron. */
    private final Map<String, T> prototipos = new LinkedHashMap<>();

    /**
     * Registra un modelo. Se guarda una copia propia para que los cambios posteriores
     * al objeto que se pasó no alteren lo que hay en el registro.
     *
     * @param clave     nombre con el que se pedirá el modelo
     * @param prototipo modelo ya configurado
     * @throws IllegalStateException si ya existe un modelo con esa clave
     */
    public void registrar(String clave, T prototipo) {
        Objects.requireNonNull(clave, "La clave no puede ser nula.");
        Objects.requireNonNull(prototipo, "El prototipo no puede ser nulo.");
        if (prototipos.containsKey(clave)) {
            throw new IllegalStateException("Ya existe un prototipo con la clave: " + clave);
        }
        prototipos.put(clave, prototipo.clonar()); // El registro conserva su propia copia.
    }

    /**
     * Crea un objeto nuevo clonando el modelo registrado.
     *
     * @param clave nombre del modelo solicitado
     * @return una copia independiente del modelo
     * @throws IllegalArgumentException si no hay un modelo con esa clave
     */
    public T crear(String clave) {
        T modelo = prototipos.get(clave);
        if (modelo == null) {
            throw new IllegalArgumentException("No existe un prototipo registrado con la clave: " + clave);
        }
        return modelo.clonar(); // Nunca se entrega el modelo original, solo copias.
    }

    /** Claves disponibles en orden alfabético. */
    public Set<String> claves() {
        return new TreeSet<>(prototipos.keySet());
    }
}
