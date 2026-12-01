package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrettyPrintDecoratorTest {

    private final JsonTransformer pretty = new PrettyPrintDecorator(new BaseJsonTransformer());

    @Test
    void addsIndentation() {
        String result = pretty.transform("{\"id\":1,\"name\":\"Jan\"}");

        assertEquals("{\n  \"id\" : 1,\n  \"name\" : \"Jan\"\n}", result.replace("\r\n", "\n"));
    }

    @Test
    void indentsNestedStructures() {
        String result = pretty.transform("{\"a\":{\"b\":[1,2]}}").replace("\r\n", "\n");

        assertTrue(result.contains("\n  \"a\" : {\n    \"b\" : [ 1, 2 ]\n  }"));
    }

    @Test
    void keepsDataShape() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String minified = "{\"a\":1,\"b\":{\"c\":[1,2]},\"d\":null,\"e\":true}";

        String result = pretty.transform(minified);

        assertEquals(mapper.readTree(minified), mapper.readTree(result));
    }

    @Test
    void isReverseOfMinify() {
        JsonTransformer minify = new MinifyDecorator(new BaseJsonTransformer());
        String minified = "{\"id\":1,\"tags\":[\"a\",\"b\"],\"price\":1.10}";

        assertEquals(minified, minify.transform(pretty.transform(minified)));
    }

    @Test
    void reportsInvalidJson() {
        assertThrows(InvalidJsonException.class, () -> pretty.transform("[1,2"));
        assertThrows(InvalidJsonException.class, () -> pretty.transform(""));
    }
}