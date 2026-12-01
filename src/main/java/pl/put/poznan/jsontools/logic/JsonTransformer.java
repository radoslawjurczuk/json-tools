package pl.put.poznan.jsontools.logic;

/**
 * Wspólny interfejs wszystkich transformacji JSON (rola "Komponent" we wzorcu Dekorator).
 * <p>
 * Każda implementacja przyjmuje tekst w formacie JSON i zwraca tekst w formacie JSON.
 * Transformacje można dowolnie składać, opakowując jedną w drugą: każda kolejna
 * operacja działa na wyniku poprzedniej.
 */
public interface JsonTransformer {

    /**
     * Przekształca strukturę JSON.
     * Dla niepoprawnego JSON-a implementacje zgłaszają wyjątek.
     *
     * @param json wejściowy tekst w formacie JSON
     * @return wynik transformacji w formacie JSON
     */
    String transform(String json);
}