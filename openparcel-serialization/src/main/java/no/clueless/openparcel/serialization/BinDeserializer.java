package no.clueless.openparcel.serialization;

import no.clueless.openparcel.core.Bin;
import no.clueless.openparcel.core.BinId;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.util.Map;

public class BinDeserializer {
    private final JsonMapper jsonMapper;

    public BinDeserializer(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public BinDeserializer() {
        this(new JsonMapper());
    }

    public Map<BinId, Bin> deserializeBins(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("json must not be null or blank");
        }

        return jsonMapper.readValue(json, new TypeReference<>() {
        });
    }

    public Map<BinId, Bin> deserializeBins(InputStream inputStream) {
        if (inputStream == null) {
            throw new IllegalArgumentException("inputStream must not be null");
        }

        return jsonMapper.readValue(inputStream, new TypeReference<>() {
        });
    }

    public Map<BinId, Bin> deserializeBins(byte[] bytes) {
        if (bytes == null) {
            throw new IllegalArgumentException("bytes must not be null");
        }

        return jsonMapper.readValue(bytes, new TypeReference<>() {
        });
    }
}
