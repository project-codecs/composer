package com.codex.composer.api.v1.datagen;

import com.codex.composer.api.v1.datagen.lang.SemiLanguageProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataWriter;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

public abstract class ComposerLanguageProvider extends SemiLanguageProvider implements DataProvider {
    private final FabricLanguageProvider delegate;

    //? if <=1.20.4 {
    /*public ComposerLanguageProvider(FabricDataOutput output) {
        this.delegate = new FabricLanguageProvider(output) {
            @Override
            public void generateTranslations(TranslationBuilder builder) {
                ComposerLanguageProvider.this.setBuilder(builder);
                ComposerLanguageProvider.this.generate();
            }
        };
    }
    *///?} else {
    public ComposerLanguageProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        this.delegate = new FabricLanguageProvider(output, registryLookup) {
            @Override
            public void generateTranslations(RegistryWrapper.WrapperLookup lookup, TranslationBuilder builder) {
                ComposerLanguageProvider.this.setBuilder(builder);
                ComposerLanguageProvider.this.generate();
            }
        };
    }
    //?}

    @Override
    public final void generate(CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        generate();
    }

    public abstract void generate();

    @Override
    public CompletableFuture<?> run(DataWriter writer) {
        return delegate.run(writer);
    }

    @Override
    public String getName() {
        return delegate.getName();
    }
}