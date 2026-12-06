package pl.put.poznan.jsontools.logic;

import java.util.Set;

public class IncludePropertiesDecorator extends PropertyFilterDecorator {

    /**
     * Tworzy dekorator zachowujacy tylko podane własnosci
     * @param wrapped    transformacja wykonywana przed filtrowaniem
     * @param properties nazwy własności do zachowania
     */
    public IncludePropertiesDecorator(JsonTransformer wrapped, Set<String> properties) {
        super(wrapped, properties);
    }

    /**
     * @param name nazwa własności
     */
    @Override
    protected boolean keep(String name) {
        return properties.contains(name);
    }
}
