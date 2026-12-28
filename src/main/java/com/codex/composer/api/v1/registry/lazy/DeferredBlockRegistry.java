package com.codex.composer.api.v1.registry.lazy;

import com.codex.composer.api.v1.registry.util.ComposedBlockFamily;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;

import java.util.function.UnaryOperator;

//? if >=1.21.3 {
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
//? }

public class DeferredBlockRegistry extends BaseDeferredRegistry<Block> {
    public DeferredBlockRegistry(String modId) {
        super(Registries.BLOCK, modId);
    }

    public <T extends Block> T register(String name, BlockProvider<T> newBlock, AbstractBlock.Settings settings) {
        //? if >=1.21.3 {
        return register(name, newBlock.provide(settings.registryKey(RegistryKey.of(RegistryKeys.BLOCK, id(name)))));
        //? } else {
        /*return register(name, newBlock.provide(settings));
        *///? }
    }

    public Block register(String name, AbstractBlock.Settings settings) {
        return register(name, Block::new, settings);
    }

    public Block register(String name, UnaryOperator<AbstractBlock.Settings> settings) {
        return register(name, settings.apply(AbstractBlock.Settings.create()));
    }

    public ComposedBlockFamily family(String baseName, ComposedBlockFamily.BaseType type) {
        return new ComposedBlockFamily(modId, baseName, null, type);
    }

    public ComposedBlockFamily family(String baseName, Block existingBase, ComposedBlockFamily.BaseType type) {
        return new ComposedBlockFamily(modId, baseName, existingBase, type);
    }

    @FunctionalInterface
    public interface BlockProvider<T extends Block> {
        T provide(AbstractBlock.Settings settings);
    }
}
