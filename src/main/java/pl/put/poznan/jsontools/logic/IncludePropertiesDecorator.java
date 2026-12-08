package pl.put.poznan.jsontools.logic;

import java.util.Set;

/**
 * Dekorator zachowujący tylko wskazane własności (rola "Konkretny dekorator" we wzorcu Dekorator).
 * <p>
 * Usuwa z całego dokumentu (również z zagnieżdżonych obiektów i obiektów w tablicach)
 * wszystkie własności poza tymi o podanych nazwach. Kształt danych nie ulega zmianie.
 * Jest przeciwieństwem {@link ExcludePropertiesDecorator}.
 */
public class IncludePropertiesDecorator extends PropertyFilterDecorator {

    /**
     * Tworzy dekorator zachowujący tylko podane własności.
     *
     * @param wrapped    transformacja wykonywana przed filtrowaniem
     * @param properties nazwy własności do zachowania
     */
    public IncludePropertiesDecorator(JsonTransformer wrapped, Set<String> properties) {
        super(wrapped, properties);
    }

    /**
     * Zachowuje własność, jeśli jest na liście do zachowania.
     *
     * @param name nazwa własności
     * @return {@code true}, jeśli własność jest w zbiorze do zachowania
     */
    @Override
    protected boolean keep(String name) {
        return properties.contains(name);
    }
}
