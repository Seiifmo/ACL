package tools.jackson.databind.json;

import tools.jackson.core.type.TypeReference;

public class JsonMapper {

    private final com.fasterxml.jackson.databind.json.JsonMapper delegate;

    public JsonMapper() {
        this.delegate = com.fasterxml.jackson.databind.json.JsonMapper.builder()
                .findAndAddModules()
                .build();
    }

    private JsonMapper(com.fasterxml.jackson.databind.json.JsonMapper delegate) {
        this.delegate = delegate;
    }

    public static Builder builder() {
        return new Builder();
    }

    public <T> T readValue(String content, TypeReference<T> valueTypeRef) throws java.io.IOException {
        return delegate.readValue(content, valueTypeRef);
    }

    public <T> T readValue(java.io.File src, TypeReference<T> valueTypeRef) throws java.io.IOException {
        return delegate.readValue(src, valueTypeRef);
    }

    public <T> T readValue(java.io.InputStream src, TypeReference<T> valueTypeRef) throws java.io.IOException {
        return delegate.readValue(src, valueTypeRef);
    }

    public <T> T readValue(String content, Class<T> valueType) throws java.io.IOException {
        return delegate.readValue(content, valueType);
    }

    public String writeValueAsString(Object value) throws java.io.IOException {
        return delegate.writeValueAsString(value);
    }

    public static class Builder {
        private final com.fasterxml.jackson.databind.json.JsonMapper.Builder delegate =
                com.fasterxml.jackson.databind.json.JsonMapper.builder();

        public Builder findAndAddModules() {
            delegate.findAndAddModules();
            return this;
        }

        public JsonMapper build() {
            return new JsonMapper(delegate.build());
        }
    }
}

