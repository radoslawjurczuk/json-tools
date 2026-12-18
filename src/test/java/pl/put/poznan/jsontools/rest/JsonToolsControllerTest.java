package pl.put.poznan.jsontools.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.put.poznan.jsontools.app.JsonToolsApplication;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = JsonToolsApplication.class)
@AutoConfigureMockMvc
class JsonToolsControllerTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void minifyRemovesWhitespace() throws Exception {
        mvc.perform(post("/api/minify").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"a\" : 1,\n \"b\" : [ 1, 2 ] }"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"a\":1,\"b\":[1,2]}"));
    }

    @Test
    void prettyAddsNewLinesAndIndentation() throws Exception {
        mvc.perform(post("/api/pretty").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"a\":1}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"a\" : 1")))
                .andExpect(content().string(containsString("\n")));
    }

    @Test
    void includeKeepsOnlyGivenProperties() throws Exception {
        mvc.perform(post("/api/include").param("properties", "a")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"a\":1,\"b\":2}"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"a\":1}"));
    }

    @Test
    void excludeRemovesGivenProperties() throws Exception {
        mvc.perform(post("/api/exclude").param("properties", "a,c")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"a\":1,\"b\":2,\"c\":3}"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"b\":2}"));
    }

    @Test
    void sortOrdersKeysAlphabetically() throws Exception {
        mvc.perform(post("/api/sort").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"c\":3,\"a\":{\"z\":1,\"y\":2},\"b\":2}"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"a\":{\"y\":2,\"z\":1},\"b\":2,\"c\":3}"));
    }

    @Test
    void transformSupportsSortOperation() throws Exception {
        mvc.perform(post("/api/transform").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"json\":\"{\\\"b\\\":1,\\\"a\\\":2}\",\"operations\":[{\"type\":\"sort\"}]}"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"a\":2,\"b\":1}"));
    }

    @Test
    void transformRunsOperationsInOrder() throws Exception {
        String body = "{\"json\":\"{\\\"a\\\":1,\\\"b\\\":2}\","
                + "\"operations\":[{\"type\":\"exclude\",\"properties\":[\"b\"]},{\"type\":\"pretty\"}]}";
        mvc.perform(post("/api/transform").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"a\" : 1")))
                .andExpect(content().string(not(containsString("\"b\""))));
    }

    @Test
    void transformWithoutOperationsOnlyValidates() throws Exception {
        mvc.perform(post("/api/transform").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"json\":\"{\\\"a\\\":1}\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"a\":1}"));
    }

    @Test
    void invalidJsonGives400() throws Exception {
        mvc.perform(post("/api/minify").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"a\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void invalidJsonInTransformGives400() throws Exception {
        mvc.perform(post("/api/transform").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"json\":\"nie json\",\"operations\":[{\"type\":\"minify\"}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void emptyBodyGives400() throws Exception {
        mvc.perform(post("/api/minify").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void unknownOperationGives400() throws Exception {
        mvc.perform(post("/api/transform").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"json\":\"{}\",\"operations\":[{\"type\":\"foo\"}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void includeWithoutPropertiesGives400() throws Exception {
        mvc.perform(post("/api/include").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"a\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}