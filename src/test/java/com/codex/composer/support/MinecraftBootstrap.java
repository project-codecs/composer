package com.codex.composer.support;

import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class MinecraftBootstrap implements BeforeAllCallback {
    @Override
    public void beforeAll(@NonNull ExtensionContext context) {
        SharedConstants.createGameVersion();
        Bootstrap.initialize();
    }
}
