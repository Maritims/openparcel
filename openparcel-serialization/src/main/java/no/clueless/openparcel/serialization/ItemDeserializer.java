package no.clueless.openparcel.serialization;

import no.clueless.openparcel.core.Item;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.util.List;

public class ItemDeserializer {
    private final JsonMapper jsonMapper;

    public ItemDeserializer(JsonMapper jsonMapper) {
        if (jsonMapper == null) {
            throw new IllegalArgumentException("jsonMapper must not be null");
        }
        this.jsonMapper = jsonMapper;
    }

    public ItemDeserializer() {
        this(new JsonMapper());
    }

    public List<Item> deserializeItems(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("json must not be null or blank");
        }
        return jsonMapper.readValue(json, new TypeReference<>() {});
    }

    public List<Item> deserializeItems(InputStream inputStream) {
        if (inputStream == null) {
            throw new IllegalArgumentException("inputStream must not be null");
        }
        return jsonMapper.readValue(inputStream, new TypeReference<>() {});
    }

    public List<Item> deserializeItems(byte[] bytes) {
        if (bytes == null) {
            throw new IllegalArgumentException("bytes must not be null");
        }
        return jsonMapper.readValue(bytes, new TypeReference<>() {});
    }
}
