package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MinifyDecoratorTest {

    private static final String PRETTY_INPUT = "{\n"
            + "  \"id\" : 1,\n"
            + "  \"name\" : \"Jan Kowalski\",\n"
            + "  \"price\" : 1.10,\n"
            + "  \"tags\" : [ \"a\", \"b\" ],\n"
            + "  \"address\" : {\n"
            + "    \"city\" : \"Poznań\",\n"
            + "    \"zip\" : \"60-965\"\n"
            + "  }\n"
            + "}";

    private final JsonTransformer minify = new MinifyDecorator(new BaseJsonTransformer());

    @Test
    void removesWhitespaceAndFitsInOneLine() {
        String result = minify.transform(PRETTY_INPUT);

        assertEquals("{\"id\":1,\"name\":\"Jan Kowalski\",\"price\":1.10,\"tags\":[\"a\",\"b\"],"
                + "\"address\":{\"city\":\"Poznań\",\"zip\":\"60-965\"}}", result);
        assertFalse(result.contains("\n"));
    }

    @Test
    void keepsDataShape() throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        String result = minify.transform(PRETTY_INPUT);

        assertEquals(mapper.readTree(PRETTY_INPUT), mapper.readTree(result));
    }

    @Test
    void reportsInvalidJson() {
        assertThrows(InvalidJsonException.class, () -> minify.transform("{\"a\":1"));
        assertThrows(InvalidJsonException.class, () -> minify.transform("{a:1}"));
        assertThrows(InvalidJsonException.class, () -> minify.transform("{\"a\":1} śmieci"));
        assertThrows(InvalidJsonException.class, () -> minify.transform(""));
        assertThrows(InvalidJsonException.class, () -> minify.transform(null));
    }
}