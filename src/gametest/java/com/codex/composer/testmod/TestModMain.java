package com.codex.composer.testmod;

//? if 1.21.4 {
import com.codex.composer.testmod.registry.TestBlockEntities;
import com.codex.composer.testmod.registry.TestBlocks;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public class TestModMain implements ModInitializer {
    public static final String MOD_ID = "composer-test";

    @Override
    public void onInitialize() {
        TestBlockEntities.initialize();
        TestBlocks.initialize();
    }

    public static Identifier identify(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
//? }