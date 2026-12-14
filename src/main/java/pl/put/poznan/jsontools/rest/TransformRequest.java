package pl.put.poznan.jsontools.rest;

import java.util.ArrayList;
import java.util.List;

/**
 * Treść żądania dla endpointu {@code POST /api/transform}.
 * <p>
 * Przykład:
 * <pre>{@code
 * {
 *   "json": "{\"a\":1,\"b\":2}",
 *   "operations": [
 *     {"type": "exclude", "properties": ["b"]},
 *     {"type": "pretty"}
 *   ]
 * }
 * }</pre>
 * Operacje są wykonywane w podanej kolejności.
 */
public class TransformRequest {

    /** Tekst JSON do przetworzenia. */
    private String json;

    /** Lista operacji do wykonania, w kolejności. */
    private List<Operation> operations = new ArrayList<>();

    /** @return tekst JSON do przetworzenia */
    public String getJson() {
        return json;
    }

    /** @param json tekst JSON do przetworzenia */
    public void setJson(String json) {
        this.json = json;
    }

    /** @return operacje do wykonania */
    public List<Operation> getOperations() {
        return operations;
    }

    /** @param operations operacje do wykonania */
    public void setOperations(List<Operation> operations) {
        this.operations = operations;
    }

    /**
     * Jedna operacja: {@code minify}, {@code pretty}, {@code include} lub {@code exclude}.
     * Dla {@code include} i {@code exclude} wymagana jest lista własności.
     */
    public static class Operation {

        /** Nazwa operacji. */
        private String type;

        /** Nazwy własności (dla include / exclude). */
        private List<String> properties = new ArrayList<>();

        /** @return nazwa operacji */
        public String getType() {
            return type;
        }

        /** @param type nazwa operacji */
        public void setType(String type) {
            this.type = type;
        }

        /** @return nazwy własności */
        public List<String> getProperties() {
            return properties;
        }

        /** @param properties nazwy własności */
        public void setProperties(List<String> properties) {
            this.properties = properties;
        }
    }
}