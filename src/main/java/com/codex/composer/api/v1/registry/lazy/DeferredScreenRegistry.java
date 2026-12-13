package com.codex.composer.api.v1.registry.lazy;

import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;

//? if >=26.4
//import net.minecraft.client.registry.ClientRegistries;

public class DeferredScreenRegistry extends EmptyDeferredRegistry {
    public DeferredScreenRegistry(String modId) {
        super(modId);
    }

    public <T extends ScreenHandler> ScreenHandlerType<T> register(String name, ScreenHandlerType.Factory<T> factory) {
        return Registry.register(Registries.SCREEN_HANDLER, id(name), new ScreenHandlerType<>(factory, FeatureFlags.VANILLA_FEATURES));
    }

    public <T extends ScreenHandler> void registerClient(ScreenHandlerType<T> type, HandledScreens.Provider<T, ?> screenProvider) {
        //? if <=26.3
        HandledScreens.register(type, screenProvider);

        //? if >=26.4
        //Registry.register(ClientRegistries.MENU_SCREEN, HandledScreens.getKey(type), screenProvider);
    }
}
