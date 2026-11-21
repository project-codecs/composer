package com.codex.composer.internal.networking.handler;

import com.codex.composer.api.v1.networking.context.ClientContext;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.internal.client.screen.ModifiedCreditsScreen;
import net.minecraft.client.MinecraftClient;

public class ShowCreditsHandler implements PacketHandler.Handler2<ClientContext, Boolean, Boolean> {
    public void handle(Boolean credits, Boolean poem, ClientContext context) {
        MinecraftClient.getInstance().setScreenAndRender(new ModifiedCreditsScreen(credits, poem,
                () -> MinecraftClient.getInstance().setScreenAndRender(null)));
    }
}