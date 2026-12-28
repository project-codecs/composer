package com.codex.composer.api.v1.registry.lazy.struct;

import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Objects;

public interface RegisteredEntries {
    List<Entry> registeredEntries();

    record Entry(Identifier id, Object value) {
        public Entry {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(value, "value");
        }
    }
}
