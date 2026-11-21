package com.codex.composer.api.v1.registry.lazy;

import com.codex.composer.api.v1.networking.ComposedPacket;
import com.codex.composer.api.v1.networking.context.ClientConfigContext;
import com.codex.composer.api.v1.networking.context.ServerConfigContext;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.context.ClientContext;
import com.codex.composer.api.v1.networking.context.ServerContext;
import com.codex.composer.api.v1.networking.struct.packet.builder.PacketBuilder0;
import com.codex.composer.internal.networking.platform.ClientPacketPlatform;
import com.codex.composer.internal.networking.platform.PacketPlatform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.ArrayList;
import java.util.List;

public class DeferredPacketRegistry extends EmptyDeferredRegistry {
    private final List<ComposedPacket<?>> packets = new ArrayList<>();
    private boolean registered, clientRegistered;

    public DeferredPacketRegistry(String modId) {
        super(modId);
    }

    public PacketBuilder0<ServerContext> playC2S(String name) {
        return new PacketBuilder0<>(id(name), Side.PC2S, this, List.of());
    }

    public PacketBuilder0<ClientContext> playS2C(String name) {
        return new PacketBuilder0<>(id(name), Side.PS2C, this, List.of());
    }

    public PacketBuilder0<ServerConfigContext> configurationC2S(String name) {
        return new PacketBuilder0<>(id(name), Side.CC2S, this, List.of());
    }

    public PacketBuilder0<ClientConfigContext> configurationS2C(String name) {
        return new PacketBuilder0<>(id(name), Side.CS2C, this, List.of());
    }

    public void track(ComposedPacket<?> packet) {
        packets.add(packet);
    }

    public void register() {
        if (registered) return;
        registered = true;
        for (ComposedPacket<?> p : packets) {
            PacketPlatform.registerPayloadType(p);
            if (p.side().serverbound()) PacketPlatform.registerServerReceiver(p);
        }

        for (ComposedPacket<?> p : packets) PacketPlatform.registerClientboundAck(p);
    }

    @Environment(EnvType.CLIENT)
    public void registerClient() {
        if (clientRegistered) return;
        clientRegistered = true;
        for (ComposedPacket<?> p : packets) if (p.side().clientbound()) ClientPacketPlatform.registerClientReceiver(p);
    }
}
