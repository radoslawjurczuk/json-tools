package pl.put.poznan.jsontools.rest;

import java.util.ArrayList;
import java.util.List;

public class TransformRequest {
    private String json;

    private List<Operation> operations = new ArrayList<>();

    public String getJson() {
        return json;
    }

    public void setJson(String json) {
        this.json = json;
    }

    public List<Operation> getOperations() {
        return operations;
    }

    public void setOperations(List<Operation> operations) {
        this.operations = operations;
    }

    public static class Operation {
        private String type;

        private List<String> properties = new ArrayList<>();

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public List<String> getProperties() {
            return properties;
        }

        public void setProperties(List<String> properties) {
            this.properties = properties;
        }
    }
}
