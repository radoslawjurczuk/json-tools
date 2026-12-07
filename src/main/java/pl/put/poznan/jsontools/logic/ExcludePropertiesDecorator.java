package pl.put.poznan.jsontools.logic;

import java.util.Set;

/**
 * Dekorator usuwający wskazane własności (rola "Konkretny dekorator" we wzorcu Dekorator).
 * <p>
 * Usuwa z całego dokumentu (również z zagnieżdżonych obiektów i obiektów w tablicach)
 * własności o podanych nazwach. Pozostałe własności i kształt danych nie ulegają zmianie.
 * Jest przeciwieństwem {@link IncludePropertiesDecorator}.
 */
public class ExcludePropertiesDecorator extends PropertyFilterDecorator {

    /**
     * Tworzy dekorator usuwający podane własności.
     *
     * @param wrapped    transformacja wykonywana przed filtrowaniem
     * @param properties nazwy własności do usunięcia
     */
    public ExcludePropertiesDecorator(JsonTransformer wrapped, Set<String> properties) {
        super(wrapped, properties);
    }

    /**
     * Zachowuje własność, jeśli nie ma jej na liście do usunięcia.
     *
     * @param name nazwa własności
     * @return {@code true}, jeśli własności nie ma w zbiorze do usunięcia
     */
    @Override
    protected boolean keep(String name) {
        return !properties.contains(name);
    }
}