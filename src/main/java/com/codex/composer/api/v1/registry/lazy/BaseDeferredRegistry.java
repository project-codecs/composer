package com.codex.composer.api.v1.registry.lazy;

import net.minecraft.registry.Registry;

public class BaseDeferredRegistry<T> extends EmptyDeferredRegistry {
    private final Registry<T> registry;

    public BaseDeferredRegistry(Registry<T> registry, String modId) {
        super(modId);
        this.registry = registry;
    }

    public <W extends T> W register(String name, W what) {
        return Registry.register(registry, id(name), what);
    }
}
