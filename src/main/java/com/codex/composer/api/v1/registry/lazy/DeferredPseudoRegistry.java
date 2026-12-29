package com.codex.composer.api.v1.registry.lazy;

import com.codex.composer.api.v1.util.misc.AbstractPseudoRegistry;

public class DeferredPseudoRegistry<W> extends EmptyDeferredRegistry {
    private final AbstractPseudoRegistry<W> registry;

    public DeferredPseudoRegistry(AbstractPseudoRegistry<W> registry, String modId) {
        super(modId);
        this.registry = registry;
    }

    public W register(String path, W what) {
        return registry.register(id(path), what);
    }
}
