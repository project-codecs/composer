package com.codex.composer.api.v1.registry.lazy;

//? if >=26.4 {
/*import net.minecraft.command.argument.Argument;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class DeferredArgumentTypeRegistry extends DeferredEntityRegistry {
    public DeferredArgumentTypeRegistry(String modId) {
        super(modId);
    }
    
    public <V, A extends Argument<V>, T extends Argument.Serializer<A>> T register(String name, T type) {
        return Registry.register(Registries.COMMAND_ARGUMENT_TYPE, id(name), type);
    }
}
*///?}
