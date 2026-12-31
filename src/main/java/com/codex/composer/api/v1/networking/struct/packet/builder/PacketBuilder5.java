package com.codex.composer.api.v1.networking.struct.packet.builder;

import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler5;

import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.struct.packet.Packet5;
import com.codex.composer.api.v1.registry.lazy.DeferredPacketRegistry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class PacketBuilder5<C, A1, A2, A3, A4, A5> {
    private final Identifier id;
    private final Side side;
    private final DeferredPacketRegistry registry;
    private final List<Param<?>> params;
    private Supplier<Handler5<C, A1, A2, A3, A4, A5>> handler;
    private int splitLimit = -1;

    PacketBuilder5(Identifier id, Side side, DeferredPacketRegistry registry, List<Param<?>> params) {
        this.id = id;
        this.side = side;
        this.registry = registry;
        this.params = params;
    }

    public <A6> PacketBuilder6<C, A1, A2, A3, A4, A5, A6> parameter(String name, PacketEndec<A6> endec) {
        return parameter(name, endec, null);
    }

    public <A6> PacketBuilder6<C, A1, A2, A3, A4, A5, A6> parameter(String name, PacketEndec<A6> endec, A6 def) {
        List<Param<?>> next = new ArrayList<>(params);
        next.add(new Param<>(name, endec, def));
        return new PacketBuilder6<>(id, side, registry, next);
    }

    public PacketBuilder5<C, A1, A2, A3, A4, A5> handler(Supplier<Handler5<C, A1, A2, A3, A4, A5>> handler) {
        this.handler = handler;
        return this;
    }

    //? if >=1.21.11 {
    /*public PacketBuilder5<C, A1, A2, A3, A4, A5> split(int at) {
        this.splitLimit = at;
        return this;
    }

    public PacketBuilder5<C, A1, A2, A3, A4, A5> split() {
        this.splitLimit = side.serverbound() ? 32_000 : 1_000_000;
        return this;
    }
    *///? }

    public Packet5<C, A1, A2, A3, A4, A5> build() {
        Objects.requireNonNull(handler);
        Packet5<C, A1, A2, A3, A4, A5> packet = new Packet5<>(id, side, params, PacketHandler.shouldMakeHandler(side) ? handler.get() : null, splitLimit);
        registry.track(packet);
        return packet;
    }
}
