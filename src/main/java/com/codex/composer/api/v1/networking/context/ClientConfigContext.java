package com.codex.composer.api.v1.networking.context;

import net.minecraft.client.MinecraftClient;

//? if <=1.20.4 {
/*import java.util.function.Consumer;
import com.codex.composer.api.v1.networking.ComposedPayload;
*///? } else
import net.fabricmc.fabric.api.networking.v1.PacketSender;

//~ if <=1.20.4 'PacketSender' -> 'Consumer<ComposedPayload>'
public record ClientConfigContext(MinecraftClient client, PacketSender responder) {
    //? if <=1.20.4 {
    /*public void reply(ComposedPayload payload) {
        responder.accept(payload);
    }
    *///? }
}
