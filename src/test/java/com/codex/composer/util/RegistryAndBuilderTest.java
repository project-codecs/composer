package com.codex.composer.util;

import com.codex.composer.api.v1.util.builder.BuilderFields;
import com.codex.composer.api.v1.util.builder.Optional;
import com.codex.composer.api.v1.util.exception.NotAllFieldsFilledException;
import com.codex.composer.api.v1.util.misc.AbstractPseudoRegistry;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegistryAndBuilderTest {
    private static final Identifier CODE = Identifier.of("test", "code");
    private static final Identifier FILE = Identifier.of("test", "file");

    @Test
    void registryTracksFileLoadedValuesSeparately() {
        var registry = new AbstractPseudoRegistry.Impl<String>();
        registry.register(CODE, "code");
        registry.setLoadingFiles();
        registry.register(FILE, "file");
        registry.finishedLoadingFiles();

        assertEquals(2, registry.getAll().size());
        assertEquals(1, registry.getAllFileLoadedValues().size());
        assertEquals("file", registry.getAllFileLoadedValues().get(FILE));
    }

    @Test
    void lockBlocksRegistrationUntilCleared() {
        var registry = new AbstractPseudoRegistry.Impl<String>();
        registry.lock();
        assertThrows(RuntimeException.class, () -> registry.register(CODE, "a"));
        registry.clear();
        assertDoesNotThrow(() -> registry.register(CODE, "a"));
    }

    static class Base { String required; }
    static class Child extends Base { @Optional String optional; }

    @Test
    void verifyChecksInheritedFieldsAndSkipsOptionalOnes() {
        Child child = new Child();
        assertThrows(NotAllFieldsFilledException.class, () -> BuilderFields.verify(child));
        child.required = "set";
        assertDoesNotThrow(() -> BuilderFields.verify(child));
    }
}
