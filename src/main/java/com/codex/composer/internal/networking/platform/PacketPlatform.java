package com.codex.composer.internal.networking.platform;

import com.codex.composer.api.v1.networking.ComposedPacket;
import com.codex.composer.api.v1.networking.context.ServerConfigContext;
import com.codex.composer.api.v1.networking.context.ServerContext;
//~ if <=1.20.4 'Configuration' -> 'Login'
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

//? if >=1.20.6 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
//?} elif <=1.20.4
 //import com.codex.composer.api.v1.networking.struct.Side;

public final class PacketPlatform {
    private PacketPlatform() {}

    public static void registerPayloadType(ComposedPacket<?> p) {
        //? if >=1.20.6 {
        if (p.side().play) {
            PayloadTypeRegistry<RegistryByteBuf> registry = p.side().serverbound() ?
                    //~ if legacy 'serverboundPlay' -> 'playC2S'
                    PayloadTypeRegistry.playC2S() :
                    //~ if legacy 'clientboundPlay' -> 'playS2C'
                    PayloadTypeRegistry.playS2C();

            //? if >=1.21.11 {
            /*if (p.isLarge()) registry.registerLarge(p.payloadId(), p.codec(), p.maxPart());
            else registry.register(p.payloadId(), p.codec());
            *///? } else {
            registry.register(p.payloadId(), p.codec());
            //? }
        } else {
            PayloadTypeRegistry<PacketByteBuf> registry = p.side().serverbound() ?
                    //~ if legacy 'serverboundConfiguration' -> 'configurationC2S'
                    PayloadTypeRegistry.configurationC2S() :
                    //~ if legacy 'clientboundConfiguration' -> 'configurationS2C'
                    PayloadTypeRegistry.configurationS2C();

            //? if >=1.21.11 {
            /*if (p.isLarge()) registry.registerLarge(p.payloadId(), p.codec(), p.maxPart());
            else registry.register(p.payloadId(), p.codec());
            *///? } else {
            registry.register(p.payloadId(), p.codec());
            //? }
        }
        //? }
    }

    public static void registerServerReceiver(ComposedPacket<?> p) {
        if (p.side().play) {
            //? if <=1.20.4 {
            /*ServerPlayNetworking.registerGlobalReceiver(p.type(), (payload, player, sender) ->
                    p.dispatch(payload.values(), new ServerContext(player, player.getServer(), sender)));
            *///?} else {
            ServerPlayNetworking.registerGlobalReceiver(p.payloadId(), (payload, ctx) ->
                    //~ if >=1.21.9 '.getServer' -> '.getEntityWorld().getServer'
                    p.dispatch(payload.values(), new ServerContext(ctx.player(), ctx.player().getServer(), ctx.responseSender())));
            //?}
        } else {
            //? if <=1.20.4 {
            /*ServerLoginNetworking.registerGlobalReceiver(p.id(), ((server, handler, understood, buf, synchronizer, responseSender) -> {
                if (!understood) return;
                p.dispatch(p.read(buf), new ServerConfigContext(handler, responseSender));
            }));
            *///?} else {
            ServerConfigurationNetworking.registerGlobalReceiver(p.payloadId(), (payload, ctx) ->
                    //~ if !legacy 'ctx.networkHandler' -> 'ctx.packetListener'
                    p.dispatch(payload.values(), new ServerConfigContext(ctx.networkHandler(), ctx.responseSender())));
            //?}
        }
    }

    public static void registerClientboundAck(ComposedPacket<?> p) {
        //? if <=1.20.4
        //if (p.side() == Side.CC2S) ServerLoginNetworking.registerGlobalReceiver(p.id(), ((server, handler, understood, buf, synchronizer, responseSender) -> {}));
    }
}
