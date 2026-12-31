package com.codex.composer.api.v1.networking.struct.packet.builder;

import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler8;

import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.struct.packet.Packet8;
import com.codex.composer.api.v1.registry.lazy.DeferredPacketRegistry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class PacketBuilder8<C, A1, A2, A3, A4, A5, A6, A7, A8> {
    private final Identifier id;
    private final Side side;
    private final DeferredPacketRegistry registry;
    private final List<Param<?>> params;
    private Supplier<Handler8<C, A1, A2, A3, A4, A5, A6, A7, A8>> handler;
    private int splitLimit = -1;

    PacketBuilder8(Identifier id, Side side, DeferredPacketRegistry registry, List<Param<?>> params) {
        this.id = id;
        this.side = side;
        this.registry = registry;
        this.params = params;
    }

    public <A9> PacketBuilder9<C, A1, A2, A3, A4, A5, A6, A7, A8, A9> parameter(String name, PacketEndec<A9> endec) {
        return parameter(name, endec, null);
    }

    public <A9> PacketBuilder9<C, A1, A2, A3, A4, A5, A6, A7, A8, A9> parameter(String name, PacketEndec<A9> endec, A9 def) {
        List<Param<?>> next = new ArrayList<>(params);
        next.add(new Param<>(name, endec, def));
        return new PacketBuilder9<>(id, side, registry, next);
    }

    public PacketBuilder8<C, A1, A2, A3, A4, A5, A6, A7, A8> handler(Supplier<Handler8<C, A1, A2, A3, A4, A5, A6, A7, A8>> handler) {
        this.handler = handler;
        return this;
    }

    //? if >=1.21.11 {
    /*public PacketBuilder8<C, A1, A2, A3, A4, A5, A6, A7, A8> split(int at) {
        this.splitLimit = at;
        return this;
    }

    public PacketBuilder8<C, A1, A2, A3, A4, A5, A6, A7, A8> split() {
        this.splitLimit = side.serverbound() ? 32_000 : 1_000_000;
        return this;
    }
    *///? }

    public Packet8<C, A1, A2, A3, A4, A5, A6, A7, A8> build() {
        Objects.requireNonNull(handler);
        Packet8<C, A1, A2, A3, A4, A5, A6, A7, A8> packet = new Packet8<>(id, side, params, PacketHandler.shouldMakeHandler(side) ? handler.get() : null, splitLimit);
        registry.track(packet);
        return packet;
    }
}
