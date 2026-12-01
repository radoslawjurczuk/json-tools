package pl.put.poznan.jsontools.logic;

import java.util.Objects;

/**
 * Abstrakcyjny dekorator transformacji JSON (rola "Dekorator" we wzorcu Dekorator).
 * <p>
 * Najpierw wywołuje opakowaną transformację, a potem nakłada na jej wynik
 * własną operację zdefiniowaną w {@link #decorate(String)}. Dzięki temu łańcuch
 * operacji (np. filtr, a potem minifikacja) jest budowany dynamicznie,
 * na podstawie opcji wybranych przez użytkownika.
 */
public abstract class JsonTransformerDecorator implements JsonTransformer {

    /** Transformacja wykonywana przed bieżącą. */
    protected final JsonTransformer wrapped;

    /**
     * Tworzy dekorator opakowujący podaną transformację.
     *
     * @param wrapped transformacja, którą dekorator opakowuje (nie może być {@code null})
     */
    protected JsonTransformerDecorator(JsonTransformer wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "wrapped");
    }

    /**
     * Wykonuje opakowaną transformację, a następnie własną operację dekoratora.
     *
     * @param json wejściowy tekst JSON
     * @return wynik po obu operacjach
     */
    @Override
    public final String transform(String json) {
        return decorate(wrapped.transform(json));
    }

    /**
     * Operacja dodawana przez konkretny dekorator.
     *
     * @param json wynik opakowanej transformacji (poprawny JSON)
     * @return wynik po operacji dekoratora
     */
    protected abstract String decorate(String json);
}