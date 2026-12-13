package com.codex.composer.internal.registry;

//? if >=1.21 {
import net.minecraft.component.ComponentType;
//? } elif >=1.20.6 {
/*import net.minecraft.component.DataComponentType;
*///? }

//? if >=1.20.6 {
import com.codex.composer.api.v1.registry.lazy.DeferredDataComponentTypeRegistry;
import com.codex.composer.internal.Composer;

public class ModDataComponentTypes {
    private static final DeferredDataComponentTypeRegistry REGISTRY = new DeferredDataComponentTypeRegistry(Composer.MOD_ID);

    public static final /*? if >=1.21 {*/ComponentType/*? } else {*//*DataComponentType*//*? }*/<Boolean> SOULBOUND = REGISTRY.register(
            "soulbound",
            DeferredDataComponentTypeRegistry.TypePrefab.BOOLEAN
    );

    public static final /*? if >=1.21 {*/ComponentType/*? } else {*//*DataComponentType*//*? }*/<Boolean> SOULBOUND_CAN_DROP = REGISTRY.register(
            "soulbound_can_drop",
            DeferredDataComponentTypeRegistry.TypePrefab.BOOLEAN
    );

    public static void initialize() {

    }
}
//? }
