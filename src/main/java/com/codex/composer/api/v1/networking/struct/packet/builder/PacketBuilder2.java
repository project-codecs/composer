package com.codex.composer.api.v1.networking.struct.packet.builder;

import static com.codex.composer.api.v1.networking.struct.PacketHandler.Handler2;

import com.codex.composer.api.v1.networking.struct.PacketEndec;
import com.codex.composer.api.v1.networking.struct.PacketHandler;
import com.codex.composer.api.v1.networking.struct.Param;
import com.codex.composer.api.v1.networking.struct.Side;
import com.codex.composer.api.v1.networking.struct.packet.Packet2;
import com.codex.composer.api.v1.registry.lazy.DeferredPacketRegistry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class PacketBuilder2<C, A1, A2> {
    private final Identifier id;
    private final Side side;
    private final DeferredPacketRegistry registry;
    private final List<Param<?>> params;
    private Supplier<Handler2<C, A1, A2>> handler;
    private int splitLimit = -1;

    PacketBuilder2(Identifier id, Side side, DeferredPacketRegistry registry, List<Param<?>> params) {
        this.id = id;
        this.side = side;
        this.registry = registry;
        this.params = params;
    }

    public <A3> PacketBuilder3<C, A1, A2, A3> parameter(String name, PacketEndec<A3> endec) {
        return parameter(name, endec, null);
    }

    public <A3> PacketBuilder3<C, A1, A2, A3> parameter(String name, PacketEndec<A3> endec, A3 def) {
        List<Param<?>> next = new ArrayList<>(params);
        next.add(new Param<>(name, endec, def));
        return new PacketBuilder3<>(id, side, registry, next);
    }

    public PacketBuilder2<C, A1, A2> handler(Supplier<Handler2<C, A1, A2>> handler) {
        this.handler = handler;
        return this;
    }

    //? if >=1.21.11 {
    /*public PacketBuilder2<C, A1, A2> split(int at) {
        this.splitLimit = at;
        return this;
    }

    public PacketBuilder2<C, A1, A2> split() {
        this.splitLimit = side.serverbound() ? 32_000 : 1_000_000;
        return this;
    }
    *///? }

    public Packet2<C, A1, A2> build() {
        Objects.requireNonNull(handler);
        Packet2<C, A1, A2> packet = new Packet2<>(id, side, params, PacketHandler.shouldMakeHandler(side) ? handler.get() : null, splitLimit);
        registry.track(packet);
        return packet;
    }
}
