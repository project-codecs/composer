package com.codex.composer.internal.registry;

import com.codex.composer.api.v1.block.entity.AbstractPlushieBlockEntity;
import com.codex.composer.internal.block.entity.PlushBlockEntity;
import com.codex.composer.internal.client.render.block_entity.PlushBlockEntityRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntityType;
import com.codex.composer.api.v1.registry.lazy.DeferredBlockEntityRegistry;
import com.codex.composer.internal.Composer;

public class ModBlockEntities {
    private static final DeferredBlockEntityRegistry REGISTRY = new DeferredBlockEntityRegistry(Composer.MOD_ID);

    public static final BlockEntityType<AbstractPlushieBlockEntity> PLUSH = REGISTRY.register(
            "plush",
            PlushBlockEntity::new,
            ModBlocks.PLUSH
    );

    @SuppressWarnings("EmptyMethod")
    public static void initialize() {

    }

    //? if >=26.4 {
    /*@Environment(EnvType.CLIENT)
    public static void initializeClient() {
        REGISTRY.register(PLUSH, PlushBlockEntityRenderer::new);
    }
    *///? }
}
