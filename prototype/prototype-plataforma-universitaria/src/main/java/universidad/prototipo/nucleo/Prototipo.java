package universidad.prototipo.nucleo;

/**
 * Rol <b>Prototype</b> (interfaz del prototipo) del patrón GoF.
 *
 * <p>Cualquier objeto que sepa crear una copia independiente de sí mismo implementa
 * esta interfaz. El cliente trabaja solo con este tipo: pide {@link #clonar()} y
 * recibe un objeto nuevo sin necesidad de conocer su clase concreta ni de usar
 * {@code new}.</p>
 *
 * <p>Se usa un método de copia explícito en lugar de {@link Cloneable}, porque
 * {@code Cloneable} no declara {@code clone()}, obliga a usar casts y su copia por
 * defecto es superficial.</p>
 *
 * @param <T> tipo del objeto que se clona (el mismo que implementa la interfaz)
 */
public interface Prototipo<T> {

    /**
     * Crea una copia independiente de este objeto. Todo el estado mutable (listas y
     * objetos modificables, a cualquier nivel de anidamiento) debe copiarse, de modo
     * que modificar la copia nunca altere al original, ni al revés.
     *
     * @return un objeto nuevo con los mismos valores que este
     */
    T clonar();
}
