package no.clueless.openparcel.core;

import java.util.UUID;

public record BinId(UUID id, String name) {
    public BinId {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be null or blank");
        }
    }

    public BinId(String name) {
        this(UUID.randomUUID(), name);
    }
}
