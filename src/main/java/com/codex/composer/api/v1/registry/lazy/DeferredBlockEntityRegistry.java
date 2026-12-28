package com.codex.composer.api.v1.registry.lazy;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

//? if >=26.4 {
/*import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.registry.ClientRegistries;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
*///? }

public class DeferredBlockEntityRegistry extends EmptyDeferredRegistry {
    public DeferredBlockEntityRegistry(String modId) {
        super(modId);
    }

    public final <T extends BlockEntity> BlockEntityType<T> register(String name, FabricBlockEntityTypeBuilder.Factory<T> factory, Block... blocks) {
        return Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                id(name),
                FabricBlockEntityTypeBuilder.create(factory, blocks).build()
        );
    }

    //? if >=26.4 {
    /*@Environment(EnvType.CLIENT)
    public final <T extends BlockEntity, S extends BlockEntityRenderState> void register(BlockEntityType<T> type, BlockEntityRendererFactory<T, S> renderer) {
        Registry.register(ClientRegistries.BLOCK_ENTITY_RENDERER, BlockEntityRendererFactories.getKey(type), renderer);
    }
    *///? }
}
