package com.codex.composer.api.v1.registry.lazy;

import net.minecraft.fluid.Fluid;
import net.minecraft.registry.Registries;

public class DeferredFluidRegistry extends BaseDeferredRegistry<Fluid> {
    public DeferredFluidRegistry(String modId) {
        super(Registries.FLUID, modId);
    }
}
