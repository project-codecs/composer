package com.codex.composer.internal.networking.platform;

import com.codex.composer.api.v1.networking.context.ClientConfigContext;
import com.codex.composer.api.v1.networking.context.ClientContext;
import com.codex.composer.api.v1.networking.ComposedPacket;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
//~ if <=1.20.4 'Configuration' -> 'Login'
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

//? if <=1.20.4 {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;
import java.util.concurrent.CompletableFuture;
*///? }

@Environment(EnvType.CLIENT)
public final class ClientPacketPlatform {
    private ClientPacketPlatform() {}

    public static void registerClientReceiver(ComposedPacket<?> p) {
        if (p.side().play) {
            //? if <=1.20.4 {
            /*ClientPlayNetworking.registerGlobalReceiver(p.type(), (payload, player, sender) ->
                    p.dispatch(payload.values(), new ClientContext(MinecraftClient.getInstance(), player, sender)));
            *///?} else {
            ClientPlayNetworking.registerGlobalReceiver(p.payloadId(), (payload, ctx) ->
                    p.dispatch(payload.values(), new ClientContext(ctx.client(), ctx.player(), ctx.responseSender())));
            //?}
        } else {
            //? if <=1.20.4 {
            /*ClientLoginNetworking.registerGlobalReceiver(p.id(), (client, handler, buf, listenerAdder) -> {
               Object[] values = p.read(buf);
               PacketByteBuf[] reply = new PacketByteBuf[1];

               p.dispatch(values, new ClientConfigContext(client, payload -> {
                   if (!payload.packet().id().equals(p.id())) throw new IllegalArgumentException("A login-backed reply must use the same id as the request (" + p.id() + ")");
                   if (reply[0] != null) throw new IllegalStateException("Already replied to " + p.id());
                   reply[0] = PacketByteBufs.create();
                   payload.write(reply[0]);
               }));

               return CompletableFuture.completedFuture(reply[0] != null ? reply[0] : PacketByteBufs.create());
            });
            *///?} else {
            ClientConfigurationNetworking.registerGlobalReceiver(p.payloadId(), (payload, ctx) ->
                    p.dispatch(payload.values(), new ClientConfigContext(ctx.client(), ctx.responseSender())));
            //?}
        }
        }
}
