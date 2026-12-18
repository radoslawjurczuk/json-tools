package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SortKeysDecoratorTest {

    private final JsonTransformer sort = new SortKeysDecorator(new BaseJsonTransformer());

    @Test
    void sortsTopLevelKeys() {
        assertEquals("{\"a\":2,\"b\":1,\"c\":3}", sort.transform("{\"c\":3,\"b\":1,\"a\":2}"));
    }

    @Test
    void sortsKeysAtEveryLevel() {
        String result = sort.transform("{\"z\":{\"y\":1,\"x\":2},\"a\":[{\"d\":1,\"c\":2}]}");

        assertEquals("{\"a\":[{\"c\":2,\"d\":1}],\"z\":{\"x\":2,\"y\":1}}", result);
    }

    @Test
    void keepsArrayOrder() {
        assertEquals("{\"list\":[3,1,2]}", sort.transform("{\"list\":[3,1,2]}"));
    }

    @Test
    void keepsDataShape() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String input = "{\"b\":{\"d\":null,\"c\":true},\"a\":1.10,\"e\":[\"x\",{\"g\":1,\"f\":2}]}";

        String result = sort.transform(input);

        assertEquals(mapper.readTree(input), mapper.readTree(result));
        assertEquals("{\"a\":1.10,\"b\":{\"c\":true,\"d\":null},\"e\":[\"x\",{\"f\":2,\"g\":1}]}", result);
    }

    @Test
    void worksWithPrettyPrint() {
        JsonTransformer sortThenPretty = new PrettyPrintDecorator(new SortKeysDecorator(new BaseJsonTransformer()));

        String result = sortThenPretty.transform("{\"b\":1,\"a\":2}").replace("\r\n", "\n");

        assertEquals("{\n  \"a\" : 2,\n  \"b\" : 1\n}", result);
    }

    @Test
    void builderAddsSortStep() {
        JsonTransformer t = new JsonTransformerBuilder().exclude("haslo").sortKeys().build();

        assertEquals("{\"imie\":\"Jan\",\"wiek\":20}",
                t.transform("{\"wiek\":20,\"haslo\":\"x\",\"imie\":\"Jan\"}"));
    }

    @Test
    void reportsInvalidJson() {
        assertThrows(InvalidJsonException.class, () -> sort.transform("{\"a\":1"));
        assertThrows(InvalidJsonException.class, () -> sort.transform(""));
    }
}